package br.com.balaio.profile.artisan.application;

import java.util.Map;

public class PerfilInvalidoException extends RuntimeException {
    private final Map<String, String> campos;
    public PerfilInvalidoException(Map<String, String> campos) {
        super("Confira os dados do perfil e tente novamente.");
        this.campos = Map.copyOf(campos);
    }
    public Map<String, String> campos() { return campos; }
}
