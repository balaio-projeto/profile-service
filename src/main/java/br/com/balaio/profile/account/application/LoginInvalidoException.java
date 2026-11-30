package br.com.balaio.profile.account.application;

public class LoginInvalidoException extends IllegalArgumentException {
    public LoginInvalidoException() {
        super("Informe seu e-mail e sua senha para entrar.");
    }
}
