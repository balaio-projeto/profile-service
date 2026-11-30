package br.com.balaio.profile.settings;

import br.com.balaio.profile.account.api.OrigemNaoPermitidaException;
import br.com.balaio.profile.account.application.AcessoNegadoException;
import br.com.balaio.profile.account.domain.EmailJaCadastradoException;
import br.com.balaio.profile.artisan.application.PerfilNaoEncontradoException;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice(assignableTypes=PreferenciasController.class)
public class PreferenciasExceptionHandler {
    public record Erro(String codigo, String mensagem, Map<String,String> campos) { }
    public record Resposta(Object dados, Erro erro) { }
    @ExceptionHandler(CamposInvalidosException.class)
    ResponseEntity<Resposta> campos(CamposInvalidosException e) { return erro(400,"REQUISICAO_INVALIDA",e.getMessage(),e.campos()); }
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<Resposta> json() { return erro(400,"REQUISICAO_INVALIDA","Não foi possível processar os dados enviados. Confira as informações e tente novamente.",null); }
    @ExceptionHandler(EmailJaCadastradoException.class)
    ResponseEntity<Resposta> duplicado() { return erro(409,"EMAIL_EM_USO","Não foi possível usar este e-mail. Informe outro endereço ou, se você já tem conta, entre ou recupere sua senha.",null); }
    @ExceptionHandler(AcessoNegadoException.class)
    ResponseEntity<Resposta> acesso(AcessoNegadoException e) {
        boolean semSessao = e.motivo()==AcessoNegadoException.Motivo.NAO_AUTENTICADO || e.motivo()==AcessoNegadoException.Motivo.CONTA_INDISPONIVEL;
        return erro(semSessao?401:403,semSessao?"NAO_AUTENTICADO":"SEM_PERMISSAO","Sua conta não tem permissão para realizar esta ação.",null);
    }
    @ExceptionHandler(OrigemNaoPermitidaException.class)
    ResponseEntity<Resposta> origem() { return erro(403,"SEM_PERMISSAO","Não foi possível confirmar a origem da solicitação. Atualize a página e tente novamente.",null); }
    @ExceptionHandler(PerfilNaoEncontradoException.class)
    ResponseEntity<Resposta> inexistente() { return erro(404,"RECURSO_NAO_ENCONTRADO","Perfil não encontrado.",null); }
    @ExceptionHandler(Exception.class)
    ResponseEntity<Resposta> inesperado() { return erro(503,"SERVICO_INDISPONIVEL","Este serviço está temporariamente indisponível. Tente novamente em alguns instantes.",null); }
    private ResponseEntity<Resposta> erro(int status,String codigo,String mensagem,Map<String,String> campos) {
        return ResponseEntity.status(status).header("Cache-Control","no-store").body(new Resposta(null,new Erro(codigo,mensagem,campos)));
    }
}
