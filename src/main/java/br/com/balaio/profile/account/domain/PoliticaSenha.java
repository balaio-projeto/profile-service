package br.com.balaio.profile.account.domain;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;

public final class PoliticaSenha {
    private static final int MINIMO_CARACTERES = 6;
    private static final int MAXIMO_BYTES_UTF8 = 72;
    private static final Set<String> SENHAS_COMUNS = Set.of(
            "123456", "1234567", "12345678", "123456789", "1234567890", "654321", "123123", "123321",
            "112233", "111111", "000000", "121212", "101010", "102030", "147258", "147258369", "159753",
            "159357", "123abc", "abc123", "abcd1234", "a1b2c3", "1q2w3e", "1q2w3e4r", "qwerty", "qwerty123",
            "asdfgh", "asdfghjkl", "zxcvbn", "senha", "senha1", "senha12", "senha123", "senha1234", "mudar123",
            "123mudar", "password", "password1", "iloveyou", "brasil", "brasil123", "artesanato",
            "artesanato123", "artesao", "artesa", "balaio", "balaio123", "pernambuco", "recife", "olinda",
            "caruaru", "admin", "admin123", "teste", "teste123");

    private PoliticaSenha() {
    }

    public static void validar(String senha) {
        if (senha == null || senha.isBlank()) {
            throw new IllegalArgumentException("Senha inválida.");
        }
        if (senha.codePointCount(0, senha.length()) < MINIMO_CARACTERES
                || !StandardCharsets.UTF_8.newEncoder().canEncode(senha)
                || senha.getBytes(StandardCharsets.UTF_8).length > MAXIMO_BYTES_UTF8
                || senha.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Senha inválida.");
        }
        if (facilDeAdivinhar(senha)) {
            throw new SenhaFacilDeAdivinharException();
        }
    }

    static boolean facilDeAdivinhar(String senha) {
        String normalizada = senha.toLowerCase(Locale.ROOT);
        return SENHAS_COMUNS.contains(normalizada) || caractereUnicoRepetido(normalizada)
                || sequenciaSimples(normalizada);
    }

    private static boolean caractereUnicoRepetido(String senha) {
        return senha.codePoints().distinct().count() == 1;
    }

    private static boolean sequenciaSimples(String senha) {
        int[] caracteres = senha.codePoints().toArray();
        if (caracteres.length < 2 || !Arrays.stream(caracteres).allMatch(PoliticaSenha::letraOuDigitoAscii)) {
            return false;
        }
        int passo = caracteres[1] - caracteres[0];
        if (passo != 1 && passo != -1) {
            return false;
        }
        for (int indice = 2; indice < caracteres.length; indice++) {
            if (caracteres[indice] - caracteres[indice - 1] != passo) {
                return false;
            }
        }
        return true;
    }

    private static boolean letraOuDigitoAscii(int caractere) {
        return (caractere >= 'a' && caractere <= 'z') || (caractere >= '0' && caractere <= '9');
    }
}
