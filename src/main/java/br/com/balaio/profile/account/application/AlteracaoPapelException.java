package br.com.balaio.profile.account.application;

public class AlteracaoPapelException extends RuntimeException {
    public enum Motivo {
        COMANDO_INVALIDO("Confira os dados da alteração de papel e tente novamente."),
        CONTA_ALVO_INDISPONIVEL("Esta conta não está disponível para alteração."),
        CONFLITO_ATUALIZACAO("Esta conta foi atualizada enquanto você fazia a alteração. Atualize a página e tente novamente."),
        TRANSICAO_NAO_PERMITIDA("Esta conta não pode receber o papel escolhido."),
        FALHA_ALTERACAO("Não foi possível alterar o papel da conta agora. Tente novamente em alguns instantes.");

        private final String mensagem;

        Motivo(String mensagem) { this.mensagem = mensagem; }
    }

    private final Motivo motivo;

    public AlteracaoPapelException(Motivo motivo) {
        super(motivo.mensagem);
        this.motivo = motivo;
    }

    public Motivo motivo() { return motivo; }
}
