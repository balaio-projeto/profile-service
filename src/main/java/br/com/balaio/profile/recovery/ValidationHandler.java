package br.com.balaio.profile.recovery;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import br.com.balaio.profile.account.api.OrigemNaoPermitidaException;
import br.com.balaio.profile.account.domain.SenhaFacilDeAdivinharException;

@RestControllerAdvice(assignableTypes = RecoveryController.class)
public class ValidationHandler {
    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<ApiResponse<Void>> invalid() {
        return ResponseEntity.badRequest().body(ApiResponse.error("REQUISICAO_INVALIDA", "Confira os dados informados e tente novamente."));
    }

    @ExceptionHandler({IllegalArgumentException.class, RecoveryPasswordException.class})
    public ResponseEntity<ApiResponse<Void>> invalidValue() {
        return invalid();
    }

    @ExceptionHandler(SenhaFacilDeAdivinharException.class)
    public ResponseEntity<ApiResponse<Void>> obviousPassword(SenhaFacilDeAdivinharException exception) {
        return ResponseEntity.badRequest().body(ApiResponse.error("SENHA_FACIL_DE_ADIVINHAR", exception.getMessage()));
    }

    @ExceptionHandler(OrigemNaoPermitidaException.class)
    public ResponseEntity<ApiResponse<Void>> forbidden() {
        return ResponseEntity.status(403).body(ApiResponse.error("SEM_PERMISSAO", "Não foi possível confirmar a origem da solicitação. Atualize a página e tente novamente."));
    }
}
