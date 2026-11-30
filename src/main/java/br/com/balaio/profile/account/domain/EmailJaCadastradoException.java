package br.com.balaio.profile.account.domain;

public class EmailJaCadastradoException extends RuntimeException {
    public EmailJaCadastradoException() {
        super("Não foi possível usar este e-mail. Informe outro endereço ou, se você já tem conta, entre ou recupere sua senha.");
    }
}
