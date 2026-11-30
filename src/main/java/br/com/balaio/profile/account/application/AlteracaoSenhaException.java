package br.com.balaio.profile.account.application;

import br.com.balaio.profile.account.domain.SenhaFacilDeAdivinharException;

public class AlteracaoSenhaException extends RuntimeException {
    public enum Motivo {
        SENHA_ATUAL_OBRIGATORIA("Informe a senha atual."),
        SENHA_ATUAL_INCORRETA("A senha atual está incorreta. Confira e tente novamente."),
        NOVA_SENHA_INVALIDA("A nova senha não atende aos requisitos. Use ao menos 6 caracteres."),
        NOVA_SENHA_FACIL_DE_ADIVINHAR(SenhaFacilDeAdivinharException.MENSAGEM),
        SENHA_REUTILIZADA("A nova senha deve ser diferente da senha atual."),
        COMANDO_INVALIDO("Confira os dados informados e tente novamente."),
        CONFLITO_ATUALIZACAO("Esta conta foi atualizada enquanto você fazia a alteração. Atualize a página e tente novamente."),
        FALHA_ALTERACAO("Não foi possível alterar sua senha agora. Tente novamente em alguns instantes.");

        private final String mensagem;

        Motivo(String mensagem) { this.mensagem = mensagem; }
    }

    private final Motivo motivo;

    public AlteracaoSenhaException(Motivo motivo) {
        super(motivo.mensagem);
        this.motivo = motivo;
    }

    public Motivo motivo() { return motivo; }
}
