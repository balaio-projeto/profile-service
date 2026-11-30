package br.com.balaio.profile.account.application;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.com.balaio.profile.account.domain.Email;

@Service
public class LimiteTentativasLogin {
    public static final int FALHAS_SEGUIDAS_POR_CONTA = 5;
    public static final List<Duration> BLOQUEIOS_PROGRESSIVOS_DA_CONTA =
            List.of(Duration.ofMinutes(1), Duration.ofMinutes(5), Duration.ofMinutes(15));
    public static final Duration ESQUECER_CONTA_SEM_FALHAS_APOS = Duration.ofHours(24);
    public static final int FALHAS_POR_ORIGEM_NA_JANELA = 20;
    public static final Duration JANELA_DA_ORIGEM = Duration.ofMinutes(10);
    public static final int MAXIMO_REGISTROS_PADRAO = 10_000;
    private static final Duration INTERVALO_ENTRE_LIMPEZAS = Duration.ofMinutes(1);

    private final Clock relogio;
    private final Map<String, TentativasDaConta> contas;
    private final Map<String, Deque<Instant>> origens;
    private Instant proximaLimpeza = Instant.MIN;

    @Autowired
    public LimiteTentativasLogin(Clock relogio) {
        this(relogio, MAXIMO_REGISTROS_PADRAO);
    }

    LimiteTentativasLogin(Clock relogio, int maximoRegistros) {
        this.relogio = relogio;
        this.contas = registrosLimitados(maximoRegistros);
        this.origens = registrosLimitados(maximoRegistros);
    }

    public synchronized void verificarLiberacao(String emailInformado, String origem) {
        Instant agora = relogio.instant();
        Duration espera = Duration.ZERO;
        TentativasDaConta conta = contaAtiva(chaveDaConta(emailInformado), agora);
        if (conta != null && conta.bloqueadaAte != null && agora.isBefore(conta.bloqueadaAte)) {
            espera = Duration.between(agora, conta.bloqueadaAte);
        }
        Deque<Instant> falhasDaOrigem = falhasRecentesDaOrigem(origem, agora);
        if (falhasDaOrigem != null && falhasDaOrigem.size() >= FALHAS_POR_ORIGEM_NA_JANELA) {
            Duration esperaDaOrigem = Duration.between(agora, falhasDaOrigem.peekFirst().plus(JANELA_DA_ORIGEM));
            if (esperaDaOrigem.compareTo(espera) > 0) {
                espera = esperaDaOrigem;
            }
        }
        if (espera.isPositive()) {
            throw new LoginBloqueadoException(espera);
        }
    }

    public synchronized void registrarFalha(String emailInformado, String origem) {
        Instant agora = relogio.instant();
        limparExpirados(agora);
        String chave = chaveDaConta(emailInformado);
        if (chave != null) {
            TentativasDaConta conta = contaAtiva(chave, agora);
            if (conta == null) {
                conta = new TentativasDaConta();
                contas.put(chave, conta);
            }
            conta.registrarFalha(agora);
        }
        if (origem != null && !origem.isBlank()) {
            Deque<Instant> falhas = falhasRecentesDaOrigem(origem, agora);
            if (falhas == null) {
                falhas = new ArrayDeque<>();
                origens.put(origem, falhas);
            }
            falhas.addLast(agora);
            while (falhas.size() > FALHAS_POR_ORIGEM_NA_JANELA) {
                falhas.pollFirst();
            }
        }
    }

    public synchronized void registrarSucesso(String emailInformado) {
        String chave = chaveDaConta(emailInformado);
        if (chave != null) {
            contas.remove(chave);
        }
    }

    public synchronized void esquecerTodasAsTentativas() {
        contas.clear();
        origens.clear();
    }

    private TentativasDaConta contaAtiva(String chave, Instant agora) {
        if (chave == null) {
            return null;
        }
        TentativasDaConta conta = contas.get(chave);
        if (conta != null && conta.expirada(agora)) {
            contas.remove(chave);
            return null;
        }
        return conta;
    }

    private Deque<Instant> falhasRecentesDaOrigem(String origem, Instant agora) {
        if (origem == null || origem.isBlank()) {
            return null;
        }
        Deque<Instant> falhas = origens.get(origem);
        if (falhas == null) {
            return null;
        }
        Instant inicioDaJanela = agora.minus(JANELA_DA_ORIGEM);
        while (!falhas.isEmpty() && !falhas.peekFirst().isAfter(inicioDaJanela)) {
            falhas.pollFirst();
        }
        if (falhas.isEmpty()) {
            origens.remove(origem);
            return null;
        }
        return falhas;
    }

    private void limparExpirados(Instant agora) {
        if (agora.isBefore(proximaLimpeza)) {
            return;
        }
        proximaLimpeza = agora.plus(INTERVALO_ENTRE_LIMPEZAS);
        contas.values().removeIf(conta -> conta.expirada(agora));
        Instant inicioDaJanela = agora.minus(JANELA_DA_ORIGEM);
        origens.values().removeIf(falhas -> falhas.isEmpty() || !falhas.peekLast().isAfter(inicioDaJanela));
    }

    private static String chaveDaConta(String emailInformado) {
        try {
            return new Email(emailInformado).valor();
        } catch (IllegalArgumentException emailInvalido) {
            return null;
        }
    }

    private static <V> Map<String, V> registrosLimitados(int maximoRegistros) {
        return new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, V> maisAntigo) {
                return size() > maximoRegistros;
            }
        };
    }

    private static final class TentativasDaConta {
        private int falhasSeguidas;
        private int bloqueiosAplicados;
        private Instant bloqueadaAte;
        private Instant ultimaFalha;

        void registrarFalha(Instant agora) {
            ultimaFalha = agora;
            falhasSeguidas++;
            if (falhasSeguidas < FALHAS_SEGUIDAS_POR_CONTA) {
                return;
            }
            int nivel = Math.min(bloqueiosAplicados, BLOQUEIOS_PROGRESSIVOS_DA_CONTA.size() - 1);
            bloqueadaAte = agora.plus(BLOQUEIOS_PROGRESSIVOS_DA_CONTA.get(nivel));
            bloqueiosAplicados++;
            falhasSeguidas = 0;
        }

        boolean expirada(Instant agora) {
            return ultimaFalha != null && !agora.isBefore(ultimaFalha.plus(ESQUECER_CONTA_SEM_FALHAS_APOS));
        }
    }
}
