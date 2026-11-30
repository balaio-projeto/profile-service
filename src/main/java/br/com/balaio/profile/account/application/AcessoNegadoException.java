package br.com.balaio.profile.account.application;

public class AcessoNegadoException extends RuntimeException {
    public enum Motivo {
        NAO_AUTENTICADO("Entre na sua conta para continuar."),
        CONTA_INDISPONIVEL("Sua conta está indisponível no momento. Entre novamente para continuar."),
        PRIVILEGIO_INSUFICIENTE("Sua conta não tem permissão para realizar esta ação."),
        TROCA_SENHA_OBRIGATORIA("Altere a senha inicial antes de usar as funções de administração."),
        FALHA_VERIFICACAO("Não foi possível confirmar suas permissões agora. Tente novamente em alguns instantes.");

        private final String mensagem;

        Motivo(String mensagem) { this.mensagem = mensagem; }
    }

    private final Motivo motivo;

    public AcessoNegadoException(Motivo motivo) {
        super(motivo.mensagem);
        this.motivo = motivo;
    }

    public Motivo motivo() { return motivo; }
}
