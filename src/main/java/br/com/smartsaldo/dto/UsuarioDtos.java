package br.com.smartsaldo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class UsuarioDtos {
    private UsuarioDtos() {
    }

    public record UsuarioUpdateRequest(
            @NotBlank @Size(max = 150) String nome,
            @NotBlank @Email @Size(max = 150) String email
    ) {
    }

    public record AlterarSenhaRequest(
            @NotBlank String senhaAtual,
            @NotBlank @Size(min = 6, max = 80) String novaSenha
    ) {
    }
}
