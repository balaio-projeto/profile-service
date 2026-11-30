package br.com.balaio.profile.artisan.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** DTO para a criacao explicita, caso a rota temporaria POST /artesao/me seja mantida. */
public record PerfilArtesaoRequest(
        @NotBlank(message = "Informe seu nome.") @Size(max = 240, message = "Use até 240 caracteres.") String nome,
        @NotBlank(message = "Informe o nome do ateliê.") @Size(max = 240, message = "Use até 240 caracteres.") String atelie,
        @Size(max = 2000, message = "Use até 2.000 caracteres.") String historia,
        @Size(max = 120, message = "Use até 120 caracteres.") String territorio,
        @Size(max = 120, message = "Use até 120 caracteres.") String tecnica,
        @Size(max = 1024, message = "Envie a imagem pelo campo de foto do perfil.")
        @Pattern(regexp = "^(?!data:)[^\\r\\n]*$", message = "Envie a imagem pelo campo de foto do perfil.")
        String imagem) { }
