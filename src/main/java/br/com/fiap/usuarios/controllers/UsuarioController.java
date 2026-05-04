package br.com.fiap.usuarios.controllers;

import br.com.fiap.usuarios.dtos.LoginRequestDTO;
import br.com.fiap.usuarios.dtos.SenhaUpdateDTO;
import br.com.fiap.usuarios.dtos.UsuarioRequestDTO;
import br.com.fiap.usuarios.dtos.UsuarioUpdateDTO;
import br.com.fiap.usuarios.entities.Usuario;
import br.com.fiap.usuarios.services.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/v1/usuarios")
@Tag(name = "Usuários", description = "Gerenciamento de usuários (Donos de Restaurante e Clientes)")
public class UsuarioController {

    private static final Logger logger = LoggerFactory.getLogger(UsuarioController.class);
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @Operation(summary = "Listar usuários com paginação e filtro opcional por nome")
    public ResponseEntity<List<Usuario>> findAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String nome
    ) {
        logger.info("GET /v1/usuarios - page={}, size={}, nome={}", page, size, nome);
        if (nome != null && !nome.isBlank()) {
            return ResponseEntity.ok(usuarioService.findByNome(nome));
        }
        return ResponseEntity.ok(usuarioService.findAll(page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuário por ID")
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    public ResponseEntity<Optional<Usuario>> findById(@PathVariable Long id) {
        logger.info("GET /v1/usuarios/{}", id);
        return ResponseEntity.ok(usuarioService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cadastrar novo usuário",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(examples = @ExampleObject(value = """
                            {
                              "nome": "João Silva",
                              "email": "joao@email.com",
                              "login": "joao123",
                              "senha": "senha123",
                              "tipo": "CLIENTE",
                              "endereco": {
                                "rua": "Rua das Flores",
                                "numero": "123",
                                "cidade": "São Paulo",
                                "estado": "SP",
                                "cep": "01310-100"
                              }
                            }
                            """))
            ))
    public ResponseEntity<Void> save(@Valid @RequestBody UsuarioRequestDTO dto) {
        logger.info("POST /v1/usuarios");
        usuarioService.save(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

     @PutMapping("/{id}")
     @Operation(summary = "Atualizar informações do usuário (exceto senha)",
             description = "Atualiza nome, email, login, tipo e endereço. ⚠️ A senha NÃO pode ser alterada por este endpoint. Use PATCH /v1/usuarios/{id}/senha para alterar a senha.",
             requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                     content = @Content(examples = @ExampleObject(value = """
                             {
                               "nome": "João Silva Atualizado",
                               "email": "joao.novo@email.com",
                               "login": "joao123",
                               "tipo": "CLIENTE",
                               "endereco": {
                                 "rua": "Avenida Paulista",
                                 "numero": "1000",
                                 "cidade": "São Paulo",
                                 "estado": "SP",
                                 "cep": "01311-100"
                               }
                             }
                             """))
             ))
     public ResponseEntity<Void> update(@PathVariable Long id, @Valid @RequestBody UsuarioUpdateDTO dto) {
         logger.info("PUT /v1/usuarios/{}", id);
         usuarioService.update(id, dto);
         return ResponseEntity.noContent().build();
     }

     @PatchMapping("/{id}/senha")
     @Operation(summary = "Trocar senha do usuário",
             description = "Endpoint exclusivo para alteração de senha. Requer validação da senha atual.")
     public ResponseEntity<Void> updateSenha(@PathVariable Long id, @Valid @RequestBody SenhaUpdateDTO dto) {
         logger.info("PATCH /v1/usuarios/{}/senha", id);
         usuarioService.updateSenha(id, dto);
         return ResponseEntity.noContent().build();
     }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir usuário")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        logger.info("DELETE /v1/usuarios/{}", id);
        usuarioService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    @Operation(summary = "Validar login e senha do usuário",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(examples = @ExampleObject(value = """
                            {
                              "login": "admin",
                              "senha": "admin123"
                            }
                            """))
            ))
    public ResponseEntity<Usuario> login(@Valid @RequestBody LoginRequestDTO dto) {
        logger.info("POST /v1/usuarios/login");
        return ResponseEntity.ok(usuarioService.login(dto));
    }
}
