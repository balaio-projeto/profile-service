package br.com.balaio.profile.recovery;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class RecoveryController {
    private final RecoveryService service;
    public RecoveryController(RecoveryService service) { this.service = service; }

    public record Request(@NotBlank String email) {}
    public record Reset(String token, String novaSenha) {
        @Override public String toString() { return "Reset[REDACTED]"; }
    }
    public record Receipt(boolean recebida) {}
    public record ResetReceipt(boolean redefinida) {}

    @PostMapping("/recuperacao")
    public ResponseEntity<ApiResponse<Receipt>> request(@Valid @RequestBody Request request) {
        service.request(request.email());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(new Receipt(true)));
    }

    @PostMapping("/redefinicao")
    public ResponseEntity<ApiResponse<ResetReceipt>> reset(@RequestBody Reset request) {
        if (tokenMalformado(request.token()) || !service.reset(request.token(), request.novaSenha()))
            return ResponseEntity.badRequest().body(ApiResponse.error("TOKEN_INVALIDO", "Este link de redefinição é inválido ou expirou. Solicite um novo link para continuar."));
        return ResponseEntity.ok(ApiResponse.ok(new ResetReceipt(true)));
    }

    private boolean tokenMalformado(String token) {
        return token == null
                || token.isBlank()
                || token.length() > 128;
    }
}
