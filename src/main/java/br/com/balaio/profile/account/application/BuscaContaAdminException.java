package br.com.balaio.profile.account.application;

public class BuscaContaAdminException extends RuntimeException {
    public enum Motivo {
        EMAIL_INVALIDO("Informe um e-mail válido."),
        CONTA_NAO_ENCONTRADA("Nenhuma conta encontrada com este e-mail."),
        FALHA_CONSULTA("Não foi possível consultar a conta agora. Tente novamente em alguns instantes."),
        FILTRO_INVALIDO("Confira os filtros da busca e tente novamente.");

        private final String mensagem;

        Motivo(String mensagem) { this.mensagem = mensagem; }
    }

    private final Motivo motivo;

    public BuscaContaAdminException(Motivo motivo) {
        super(motivo.mensagem);
        this.motivo = motivo;
    }

    public Motivo motivo() { return motivo; }
}
