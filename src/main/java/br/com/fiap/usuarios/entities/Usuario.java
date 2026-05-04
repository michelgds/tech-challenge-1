package br.com.fiap.usuarios.entities;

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
    private String senha;
    private String tipo;
    private LocalDateTime dataUltimaAlteracao;
    private Endereco endereco;
}
