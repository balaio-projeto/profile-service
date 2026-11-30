package br.com.balaio.profile.account.application;

import java.time.Duration;

public class LoginBloqueadoException extends RuntimeException {
    private final long segundosParaNovaTentativa;

    public LoginBloqueadoException(Duration espera) {
        super("Muitas tentativas de acesso seguidas. Aguarde alguns minutos e tente novamente.");
        long milissegundos = Math.max(0, espera.toMillis());
        this.segundosParaNovaTentativa = Math.max(1, (milissegundos + 999) / 1000);
    }

    public long segundosParaNovaTentativa() {
        return segundosParaNovaTentativa;
    }
}
