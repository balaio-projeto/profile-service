package br.com.balaio.profile.recovery;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import br.com.balaio.profile.notification.CorreioBalaio;
import br.com.balaio.profile.notification.EmailBalaio;

@Component
public class RecoveryMailSender {
    private static final Logger log = LoggerFactory.getLogger(RecoveryMailSender.class);
    private final CorreioBalaio correio;
    private final RecoveryConfiguration.Properties properties;

    public RecoveryMailSender(CorreioBalaio correio, RecoveryConfiguration.Properties properties) {
        this.correio = correio;
        this.properties = properties;
    }

    public record MailRequested(String email, String nome, String token) {
        @Override public String toString() { return "MailRequested[REDACTED]"; }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void send(MailRequested event) {
        String url = correio.frontend() + "/login/reset?token=" + URLEncoder.encode(event.token(), StandardCharsets.UTF_8);
        String primeiroNome = primeiroNome(event.nome());
        long minutos = properties.tokenTtl().toMinutes();
        var email = new EmailBalaio("Redefina sua senha no Balaio",
                "Use o link deste e-mail para criar uma nova senha. Ele vale por " + minutos + " minutos.",
                "Redefina sua senha",
                List.of((primeiroNome.isEmpty() ? "Olá." : "Olá, " + primeiroNome + ".")
                                + " Recebemos um pedido para redefinir a senha da sua conta no Balaio.",
                        "Para criar uma nova senha, use o botão abaixo. O link vale por " + minutos
                                + " minutos e só pode ser usado uma vez."),
                List.of(), "Criar nova senha", url,
                "Não pediu a redefinição? Ignore este e-mail. Sua senha atual continua válida.");
        try {
            correio.enviar(event.email(), email);
        } catch (Exception exception) {
            log.error("Falha no envio de e-mail de recuperação; verifique o servidor SMTP.");
        }
    }

    private static String primeiroNome(String nome) {
        String limpo = nome == null ? "" : nome.strip();
        int espaco = limpo.indexOf(' ');
        return espaco > 0 ? limpo.substring(0, espaco) : limpo;
    }
}
