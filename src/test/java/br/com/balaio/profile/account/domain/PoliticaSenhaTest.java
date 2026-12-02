package br.com.balaio.profile.account.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;

import java.io.PrintWriter;
import java.io.StringWriter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PoliticaSenhaTest {
    @Test
    void aceitaLimitesDe8CaracteresE72BytesAscii() {
        assertThatCode(() -> PoliticaSenha.validar("a".repeat(7) + "b")).doesNotThrowAnyException();
        assertThatIllegalArgumentException().isThrownBy(() -> PoliticaSenha.validar("a".repeat(6) + "b"));
        assertThatCode(() -> PoliticaSenha.validar("a".repeat(71) + "b")).doesNotThrowAnyException();
    }

    @Test
    void contaCodepointsEmVezDeUnidadesUtf16() {
        String emoji = "\uD83D\uDD12";

        assertThatCode(() -> PoliticaSenha.validar("a" + emoji.repeat(7))).doesNotThrowAnyException();
        assertThatIllegalArgumentException().isThrownBy(() -> PoliticaSenha.validar("a" + emoji.repeat(6)));
    }

    @Test
    void aplicaLimiteDeBytesUtf8ParaCaracteresMultibyte() {
        assertThatCode(() -> PoliticaSenha.validar("é".repeat(35) + "ab")).doesNotThrowAnyException();
        assertThatIllegalArgumentException().isThrownBy(() -> PoliticaSenha.validar("é".repeat(37)));
        assertThatIllegalArgumentException().isThrownBy(() -> PoliticaSenha.validar("a".repeat(71) + "é"));
    }

    @Test
    void aceitaEspacosLiteraisSemTrimOuInterpretacaoDePlaceholders() {
        String senha = " ${SEGREDO} ";

        assertThat(senha.codePointCount(0, senha.length())).isEqualTo(12);
        assertThat(senha.strip().codePointCount(0, senha.strip().length())).isEqualTo(10);
        assertThatCode(() -> PoliticaSenha.validar(senha)).doesNotThrowAnyException();
    }

    @Test
    void rejeitaAusenciaVazioBrancosComprimentoInvalidoEControles() {
        String[] invalidas = {
                null, "", " \t\n", " ".repeat(12), "a".repeat(7), "Xk9#mPq", "a".repeat(73),
                "a".repeat(12) + "\n", "a".repeat(12) + "\t",
                "a".repeat(12) + '\0', "a".repeat(12) + (char) 127, "a".repeat(12) + (char) 0x85
        };

        for (String senha : invalidas) {
            assertThatIllegalArgumentException().isThrownBy(() -> PoliticaSenha.validar(senha))
                    .withMessage("Senha inválida.").withNoCause();
        }
    }

    @ParameterizedTest
    @ValueSource(strings = { "12345678", "123456789", "87654321", "11111111", "senha123", "SENHA123", "Qwerty123",
            "abcd1234", "Brasil123", "artesanato", "BALAIO123", "1234567890", "aaaaaaaa", "AaAaAaAa", "zzzzzzzzzzzz",
            "🔒🔒🔒🔒🔒🔒🔒🔒", "abcdefgh", "ABCDEFGH",
            "hgfedcba", "0123456789", "98765432", "mnopqrst" })
    void rejeitaSenhasComunsRepetidasESequenciasComMensagemPropria(String senha) {
        assertThatThrownBy(() -> PoliticaSenha.validar(senha))
                .isInstanceOf(SenhaFacilDeAdivinharException.class)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Esta senha é fácil de adivinhar. Escolha uma combinação diferente.")
                .hasNoCause();
    }

    @ParameterizedTest
    @ValueSource(strings = { "1234567a", "abcdefgi", "aaaaaaab", "13579135", "senha-da-feira", "balaio2026!",
            "artesanato de barro", "a1a1a1a1", "Recife-Antigo" })
    void aceitaCombinacoesQueNaoSaoObvias(String senha) {
        assertThatCode(() -> PoliticaSenha.validar(senha)).doesNotThrowAnyException();
    }

    @Test
    void rejeitaUtf16MalformadoSemSubstituirCaracteresNaCodificacao() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> PoliticaSenha.validar("a".repeat(12) + "\uD800"));
        assertThatIllegalArgumentException()
                .isThrownBy(() -> PoliticaSenha.validar("a".repeat(12) + "\uDC00"));
    }

    @Test
    void falhaNaoIncluiSenhaOuCausaNaMensagemOuStackTrace() {
        String segredo = "Segredo-literal-que-nao-deve-aparecer\n";

        Throwable falha = catchThrowable(() -> PoliticaSenha.validar(segredo));

        assertThat(falha).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Senha inválida.").hasNoCause();
        StringWriter representacao = new StringWriter();
        falha.printStackTrace(new PrintWriter(representacao));
        assertThat(representacao.toString()).doesNotContain(segredo, segredo.strip());
    }
}
