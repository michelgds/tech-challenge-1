package br.com.fiap.usuarios.services;

import br.com.fiap.usuarios.dtos.LoginRequestDTO;
import br.com.fiap.usuarios.dtos.SenhaUpdateDTO;
import br.com.fiap.usuarios.dtos.UsuarioRequestDTO;
import br.com.fiap.usuarios.dtos.UsuarioUpdateDTO;
import br.com.fiap.usuarios.entities.Endereco;
import br.com.fiap.usuarios.entities.Usuario;
import br.com.fiap.usuarios.exceptions.AuthenticationException;
import br.com.fiap.usuarios.exceptions.BusinessException;
import br.com.fiap.usuarios.exceptions.ResourceNotFoundException;
import br.com.fiap.usuarios.repositories.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<Usuario> findAll(int page, int size) {
        int offset = (page - 1) * size;
        return usuarioRepository.findAll(size, offset);
    }

    public Optional<Usuario> findById(Long id) {
        return Optional.ofNullable(
                usuarioRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com id: " + id))
        );
    }

    public List<Usuario> findByNome(String nome) {
        return usuarioRepository.findByNome(nome);
    }

    public void save(UsuarioRequestDTO dto) {
        usuarioRepository.findByEmail(dto.email()).ifPresent(u -> {
            throw new BusinessException("E-mail já cadastrado: " + dto.email());
        });

        Endereco endereco = new Endereco(
                dto.endereco().rua(),
                dto.endereco().numero(),
                dto.endereco().cidade(),
                dto.endereco().estado(),
                dto.endereco().cep()
        );

        Usuario usuario = new Usuario();
        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());
        usuario.setLogin(dto.login());
        usuario.setSenha(dto.senha());
        usuario.setTipo(dto.tipo());
        usuario.setDataUltimaAlteracao(LocalDateTime.now());
        usuario.setEndereco(endereco);

        var saved = usuarioRepository.save(usuario);
        Assert.state(saved == 1, "Erro ao salvar usuário " + dto.nome());
    }

    public void update(Long id, UsuarioUpdateDTO dto) {
        // ⚠️ SEGURANÇA: Este método intencionalmente NÃO atualiza a senha
        // A senha deve ser alterada através do método updateSenha() via endpoint PATCH /v1/usuarios/{id}/senha
        usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com id: " + id));

        usuarioRepository.findByEmail(dto.email()).ifPresent(u -> {
            if (!u.getId().equals(id)) {
                throw new BusinessException("E-mail já cadastrado: " + dto.email());
            }
        });

        Endereco endereco = new Endereco(
                dto.endereco().rua(),
                dto.endereco().numero(),
                dto.endereco().cidade(),
                dto.endereco().estado(),
                dto.endereco().cep()
        );

        Usuario usuario = new Usuario();
        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());
        usuario.setLogin(dto.login());
        usuario.setTipo(dto.tipo());
        usuario.setEndereco(endereco);

        var updated = usuarioRepository.update(usuario, id);
        if (updated == 0) {
            throw new ResourceNotFoundException("Usuário não encontrado com id: " + id);
        }
    }

    public void updateSenha(Long id, SenhaUpdateDTO dto) {
        var usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com id: " + id));

        if (!usuario.getSenha().equals(dto.senhaAtual())) {
            throw new BusinessException("Senha atual incorreta");
        }

        var updated = usuarioRepository.updateSenha(id, dto.novaSenha());
        if (updated == 0) {
            throw new ResourceNotFoundException("Usuário não encontrado com id: " + id);
        }
    }

    public void delete(Long id) {
        usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com id: " + id));
        usuarioRepository.delete(id);
    }

    public Usuario login(LoginRequestDTO dto) {
        return usuarioRepository.findByLoginAndSenha(dto.login(), dto.senha())
                .orElseThrow(() -> new AuthenticationException());
    }
}
