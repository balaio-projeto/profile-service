package br.com.balaio.profile.account.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class EmailJaCadastradoExceptionTest {
    @Test
    void comunicaConflitoComMensagemGenerica() {
        EmailJaCadastradoException exception = new EmailJaCadastradoException();

        assertThat(exception).isInstanceOf(RuntimeException.class).hasMessage("Não foi possível usar este e-mail. Informe outro endereço ou, se você já tem conta, entre ou recupere sua senha.");
    }
}
