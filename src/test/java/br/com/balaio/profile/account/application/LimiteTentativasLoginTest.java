package br.com.balaio.profile.account.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

class LimiteTentativasLoginTest {
    private static final String EMAIL = "maria@example.test";
    private static final String ORIGEM = "198.51.100.10";
    private final RelogioAjustavel relogio = new RelogioAjustavel(Instant.parse("2026-11-30T12:00:00Z"));
    private final LimiteTentativasLogin limite = new LimiteTentativasLogin(relogio);

    @Test
    void quatroFalhasSeguidasAindaPermitemNovaTentativa() {
        falhar(EMAIL, ORIGEM, 4);

        assertThatCode(() -> limite.verificarLiberacao(EMAIL, ORIGEM)).doesNotThrowAnyException();
    }

    @Test
    void quintaFalhaSeguidaBloqueiaAContaPorUmMinutoComRetryAfter() {
        falhar(EMAIL, ORIGEM, 5);

        assertThat(bloqueio(EMAIL, ORIGEM).segundosParaNovaTentativa()).isEqualTo(60);
        relogio.avancar(Duration.ofSeconds(59));
        assertThat(bloqueio(EMAIL, ORIGEM).segundosParaNovaTentativa()).isEqualTo(1);
    }

    @Test
    void bloqueioValeParaOEmailNormalizadoEmQualquerOrigem() {
        falhar("  MARIA@Example.TEST ", "203.0.113.1", 5);

        assertThat(bloqueio(EMAIL, "203.0.113.99").segundosParaNovaTentativa()).isEqualTo(60);
        assertThatCode(() -> limite.verificarLiberacao("outra@example.test", "203.0.113.99"))
                .doesNotThrowAnyException();
    }

    @Test
    void desbloqueiaQuandoOTempoTermina() {
        falhar(EMAIL, ORIGEM, 5);
        relogio.avancar(Duration.ofMinutes(1));

        assertThatCode(() -> limite.verificarLiberacao(EMAIL, ORIGEM)).doesNotThrowAnyException();
    }

    @Test
    void bloqueiosSeguintesSaoProgressivosAteQuinzeMinutos() {
        falhar(EMAIL, ORIGEM, 5);
        assertThat(bloqueio(EMAIL, ORIGEM).segundosParaNovaTentativa()).isEqualTo(60);

        relogio.avancar(Duration.ofMinutes(1));
        falhar(EMAIL, ORIGEM, 4);
        assertThatCode(() -> limite.verificarLiberacao(EMAIL, ORIGEM)).doesNotThrowAnyException();
        falhar(EMAIL, ORIGEM, 1);
        assertThat(bloqueio(EMAIL, ORIGEM).segundosParaNovaTentativa()).isEqualTo(5 * 60);

        relogio.avancar(Duration.ofMinutes(5));
        falhar(EMAIL, ORIGEM, 5);
        assertThat(bloqueio(EMAIL, ORIGEM).segundosParaNovaTentativa()).isEqualTo(15 * 60);

        relogio.avancar(Duration.ofMinutes(15));
        falhar(EMAIL, ORIGEM, 5);
        assertThat(bloqueio(EMAIL, ORIGEM).segundosParaNovaTentativa()).isEqualTo(15 * 60);
    }

    @Test
    void loginBemSucedidoZeraFalhasEProgressaoDaConta() {
        falhar(EMAIL, ORIGEM, 5);
        relogio.avancar(Duration.ofMinutes(1));
        falhar(EMAIL, ORIGEM, 4);

        limite.registrarSucesso(EMAIL);
        falhar(EMAIL, ORIGEM, 4);
        assertThatCode(() -> limite.verificarLiberacao(EMAIL, ORIGEM)).doesNotThrowAnyException();
        falhar(EMAIL, ORIGEM, 1);
        assertThat(bloqueio(EMAIL, ORIGEM).segundosParaNovaTentativa()).isEqualTo(60);
    }

    @Test
    void progressaoEhEsquecidaAposUmDiaSemFalhas() {
        falhar(EMAIL, ORIGEM, 5);
        relogio.avancar(Duration.ofMinutes(1));
        falhar(EMAIL, ORIGEM, 5);
        relogio.avancar(Duration.ofHours(24));

        falhar(EMAIL, ORIGEM, 5);
        assertThat(bloqueio(EMAIL, ORIGEM).segundosParaNovaTentativa()).isEqualTo(60);
    }

    @Test
    void emailInexistenteEhContadoDoMesmoJeito() {
        falhar("nao.cadastrado@example.test", ORIGEM, 5);

        assertThat(bloqueio("nao.cadastrado@example.test", ORIGEM).segundosParaNovaTentativa()).isEqualTo(60);
    }

    @Test
    void origemComVinteFalhasNaJanelaEhBloqueadaMesmoTrocandoDeEmail() {
        for (int indice = 0; indice < 20; indice++) {
            falhar("conta" + indice + "@example.test", ORIGEM, 1);
            relogio.avancar(Duration.ofSeconds(10));
        }

        LoginBloqueadoException bloqueio = bloqueio("nova@example.test", ORIGEM);
        assertThat(bloqueio.segundosParaNovaTentativa()).isEqualTo(Duration.ofMinutes(10).minusSeconds(200).toSeconds());
        assertThatCode(() -> limite.verificarLiberacao("nova@example.test", "198.51.100.11"))
                .doesNotThrowAnyException();
    }

    @Test
    void origemVoltaAPassarQuandoAsFalhasSaemDaJanela() {
        falhar("a@example.test", ORIGEM, 1);
        for (int indice = 0; indice < 19; indice++) {
            falhar("conta" + indice + "@example.test", ORIGEM, 1);
        }
        assertThat(bloqueio("nova@example.test", ORIGEM).segundosParaNovaTentativa()).isEqualTo(600);

        relogio.avancar(Duration.ofMinutes(10));

        assertThatCode(() -> limite.verificarLiberacao("nova@example.test", ORIGEM)).doesNotThrowAnyException();
    }

    @Test
    void sucessoNaoZeraAsFalhasDaOrigem() {
        for (int indice = 0; indice < 20; indice++) {
            falhar("conta" + indice + "@example.test", ORIGEM, 1);
        }

        limite.registrarSucesso("conta0@example.test");

        assertThat(bloqueio("conta0@example.test", ORIGEM).segundosParaNovaTentativa()).isEqualTo(600);
    }

    @Test
    void emailInvalidoOuAusenteContaSomenteParaAOrigem() {
        for (int indice = 0; indice < 20; indice++) {
            limite.registrarFalha(indice % 2 == 0 ? null : "sem-arroba", ORIGEM);
        }

        assertThat(bloqueio(null, ORIGEM).segundosParaNovaTentativa()).isEqualTo(600);
        assertThatCode(() -> limite.verificarLiberacao(EMAIL, "198.51.100.11")).doesNotThrowAnyException();
    }

    @Test
    void retryAfterUsaOMaiorBloqueioEntreContaEOrigem() {
        for (int indice = 0; indice < 15; indice++) {
            falhar("conta" + indice + "@example.test", ORIGEM, 1);
        }
        relogio.avancar(Duration.ofSeconds(570));
        falhar(EMAIL, ORIGEM, 5);

        assertThat(bloqueio(EMAIL, ORIGEM).segundosParaNovaTentativa()).isEqualTo(60);
    }

    @Test
    void retryAfterUsaAJanelaDaOrigemQuandoElaTerminaDepoisDoBloqueioDaConta() {
        falhar(EMAIL, ORIGEM, 5);
        for (int indice = 0; indice < 15; indice++) {
            falhar("conta" + indice + "@example.test", ORIGEM, 1);
        }

        assertThat(bloqueio(EMAIL, ORIGEM).segundosParaNovaTentativa()).isEqualTo(600);
    }

    @Test
    void registrosAntigosSaoDescartadosAoAtingirOLimiteDeTamanho() {
        LimiteTentativasLogin pequeno = new LimiteTentativasLogin(relogio, 2);
        for (int indice = 0; indice < 5; indice++) {
            pequeno.registrarFalha(EMAIL, "198.51.100." + indice);
        }
        pequeno.registrarFalha("b@example.test", null);
        pequeno.registrarFalha("c@example.test", null);

        assertThatCode(() -> pequeno.verificarLiberacao(EMAIL, "198.51.100.200")).doesNotThrowAnyException();
    }

    private void falhar(String email, String origem, int vezes) {
        for (int indice = 0; indice < vezes; indice++) {
            limite.registrarFalha(email, origem);
        }
    }

    private LoginBloqueadoException bloqueio(String email, String origem) {
        LoginBloqueadoException bloqueio = catchThrowableOfType(LoginBloqueadoException.class,
                () -> limite.verificarLiberacao(email, origem));
        assertThat(bloqueio).isNotNull();
        assertThat(bloqueio.getMessage()).isEqualTo("Muitas tentativas de acesso seguidas. Aguarde alguns minutos e tente novamente.");
        return bloqueio;
    }

    private static final class RelogioAjustavel extends Clock {
        private Instant agora;

        RelogioAjustavel(Instant inicio) {
            this.agora = inicio;
        }

        void avancar(Duration duracao) {
            agora = agora.plus(duracao);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return agora;
        }
    }
}
