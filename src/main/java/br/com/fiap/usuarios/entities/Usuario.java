package br.com.fiap.usuarios.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class Usuario {
    private Long id;
    private String nome;
    private String email;
    private String login;
    @JsonIgnore
    private String senha;
    private String tipo;
    private LocalDateTime dataUltimaAlteracao;
    private Endereco endereco;
}
