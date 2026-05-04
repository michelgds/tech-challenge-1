package br.com.fiap.usuarios.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record UsuarioUpdateDTO(
        @NotBlank(message = "Nome é obrigatório") String nome,
        @NotBlank(message = "E-mail é obrigatório") @Email(message = "E-mail inválido") String email,
        @NotBlank(message = "Login é obrigatório") String login,
        @NotNull(message = "Tipo é obrigatório")
        @Pattern(regexp = "DONO_RESTAURANTE|CLIENTE", message = "Tipo deve ser DONO_RESTAURANTE ou CLIENTE")
        String tipo,
        @NotNull(message = "Endereço é obrigatório") @Valid EnderecoDTO endereco
) {}

