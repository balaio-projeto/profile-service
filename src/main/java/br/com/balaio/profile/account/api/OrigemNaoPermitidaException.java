package br.com.balaio.profile.account.api;

public class OrigemNaoPermitidaException extends RuntimeException {
    public OrigemNaoPermitidaException() {
        super("Não foi possível confirmar a origem da solicitação. Atualize a página e tente novamente.");
    }
}
