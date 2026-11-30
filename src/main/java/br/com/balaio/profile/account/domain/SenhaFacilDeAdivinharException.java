package br.com.balaio.profile.account.domain;

public class SenhaFacilDeAdivinharException extends IllegalArgumentException {
    public static final String MENSAGEM = "Esta senha é fácil de adivinhar. Escolha uma combinação diferente.";

    public SenhaFacilDeAdivinharException() {
        super(MENSAGEM);
    }
}
