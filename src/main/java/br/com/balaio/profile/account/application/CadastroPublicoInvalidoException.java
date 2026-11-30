package br.com.balaio.profile.account.application;

public class CadastroPublicoInvalidoException extends IllegalArgumentException {
    public CadastroPublicoInvalidoException() {
        super("Confira os dados do cadastro e tente novamente.");
    }
}
