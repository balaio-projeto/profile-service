package br.com.balaio.profile.account.api;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import br.com.balaio.profile.account.application.CadastroPublicoException;
import br.com.balaio.profile.account.application.AcessoNegadoException;
import br.com.balaio.profile.account.application.CadastroPublicoInvalidoException;
import br.com.balaio.profile.account.application.AutenticacaoException;
import br.com.balaio.profile.account.application.CredenciaisInvalidasException;
import br.com.balaio.profile.account.application.LoginBloqueadoException;
import br.com.balaio.profile.account.application.LoginInvalidoException;
import br.com.balaio.profile.account.domain.EmailJaCadastradoException;
import br.com.balaio.profile.account.domain.SenhaFacilDeAdivinharException;
import br.com.balaio.profile.account.application.AlteracaoSenhaException;

@RestControllerAdvice(assignableTypes = { CadastroPublicoController.class, AutenticacaoController.class,
        UsuarioAtualController.class })
public class CadastroPublicoExceptionHandler {

    @ExceptionHandler(AcessoNegadoException.class)
    public ResponseEntity<CadastroPublicoResposta<Void>> acessoNegado(
            AcessoNegadoException exception) {

        boolean naoAutenticado =
                exception.motivo() == AcessoNegadoException.Motivo.NAO_AUTENTICADO
                        || exception.motivo() == AcessoNegadoException.Motivo.CONTA_INDISPONIVEL;

        HttpStatus status = naoAutenticado
                ? HttpStatus.UNAUTHORIZED
                : HttpStatus.FORBIDDEN;

        String codigo = naoAutenticado
                ? "NAO_AUTENTICADO"
                : "SEM_PERMISSAO";

        String mensagem = naoAutenticado
                ? "Entre na sua conta para continuar."
                : "Sua conta não tem permissão para realizar esta ação.";

        return ResponseEntity.status(status)
                .header("Cache-Control", "no-store")
                .body(new CadastroPublicoResposta<>(
                        null,
                        new CadastroPublicoResposta.Erro(codigo, mensagem)
                ));
    }

    @ExceptionHandler({ CadastroPublicoInvalidoException.class, LoginInvalidoException.class,
            HttpMessageNotReadableException.class })
    public ResponseEntity<CadastroPublicoResposta<Void>> entradaInvalida() {
        return erro(HttpStatus.BAD_REQUEST, "REQUISICAO_INVALIDA", "Não foi possível processar os dados enviados. Confira as informações e tente novamente.");
    }

    @ExceptionHandler(EmailJaCadastradoException.class)
    public ResponseEntity<CadastroPublicoResposta<Void>> emailEmUso() {
        return erro(HttpStatus.CONFLICT, "EMAIL_EM_USO", "Não foi possível usar este e-mail. Informe outro endereço ou, se você já tem conta, entre ou recupere sua senha.");
    }

    @ExceptionHandler(CadastroPublicoException.class)
    public ResponseEntity<CadastroPublicoResposta<Void>> falhaCadastro() {
        return erro(HttpStatus.INTERNAL_SERVER_ERROR, "CADASTRO_INDISPONIVEL",
                new CadastroPublicoException().getMessage());
    }

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<CadastroPublicoResposta<Void>> credenciaisInvalidas() {
        return erro(HttpStatus.UNAUTHORIZED, "CREDENCIAIS_INVALIDAS", "E-mail ou senha incorretos. Confira os dados e tente novamente.");
    }

    @ExceptionHandler(LoginBloqueadoException.class)
    public ResponseEntity<CadastroPublicoResposta<Void>> loginBloqueado(LoginBloqueadoException exception) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, Long.toString(exception.segundosParaNovaTentativa()))
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(new CadastroPublicoResposta<>(null,
                        new CadastroPublicoResposta.Erro("MUITAS_TENTATIVAS", exception.getMessage())));
    }

    @ExceptionHandler(SenhaFacilDeAdivinharException.class)
    public ResponseEntity<CadastroPublicoResposta<Void>> senhaFacilDeAdivinhar() {
        return erro(HttpStatus.BAD_REQUEST, "SENHA_FACIL_DE_ADIVINHAR", SenhaFacilDeAdivinharException.MENSAGEM);
    }

    @ExceptionHandler(OrigemNaoPermitidaException.class)
    public ResponseEntity<CadastroPublicoResposta<Void>> origemNaoPermitida() {
        return erro(HttpStatus.FORBIDDEN, "SEM_PERMISSAO", "Não foi possível confirmar a origem da solicitação. Atualize a página e tente novamente.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<CadastroPublicoResposta<Void>> falhaInesperada() {
        return erro(HttpStatus.INTERNAL_SERVER_ERROR, "AUTENTICACAO_INDISPONIVEL",
                new AutenticacaoException().getMessage());
    }

    @ExceptionHandler(AlteracaoSenhaException.class)
    public ResponseEntity<CadastroPublicoResposta<Void>> erroAlteracaoSenha(
            AlteracaoSenhaException exception) {

        if (exception.motivo()
                == AlteracaoSenhaException.Motivo.CONFLITO_ATUALIZACAO) {
            return erro(
                    HttpStatus.CONFLICT,
                    "CONFLITO_ATUALIZACAO",
                    exception.getMessage()
            );
        }

        return erro(
                HttpStatus.BAD_REQUEST,
                "ALTERACAO_SENHA_INVALIDA",
                exception.getMessage()
        );
    }

    private ResponseEntity<CadastroPublicoResposta<Void>> erro(HttpStatus status, String codigo, String mensagem) {
        return ResponseEntity.status(status)
                .body(new CadastroPublicoResposta<>(null, new CadastroPublicoResposta.Erro(codigo, mensagem)));
    }
}
