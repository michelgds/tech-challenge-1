package br.com.fiap.usuarios.repositories;

import br.com.fiap.usuarios.entities.Usuario;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class UsuarioRepositoryImpl implements UsuarioRepository {

    private final JdbcClient jdbcClient;
    private final UsuarioRowMapper usuarioRowMapper;

    public UsuarioRepositoryImpl(JdbcClient jdbcClient, UsuarioRowMapper usuarioRowMapper) {
        this.jdbcClient = jdbcClient;
        this.usuarioRowMapper = usuarioRowMapper;
    }

    @Override
    public Optional<Usuario> findById(Long id) {
        return jdbcClient.sql("SELECT * FROM usuarios WHERE id = :id")
                .param("id", id)
                .query(usuarioRowMapper)
                .optional();
    }

    @Override
    public List<Usuario> findAll(int size, int offset) {
        return jdbcClient.sql("SELECT * FROM usuarios LIMIT :size OFFSET :offset")
                .param("size", size)
                .param("offset", offset)
                .query(usuarioRowMapper)
                .list();
    }

    @Override
    public List<Usuario> findByNome(String nome) {
        return jdbcClient.sql("SELECT * FROM usuarios WHERE nome ILIKE :nome")
                .param("nome", "%" + nome + "%")
                .query(usuarioRowMapper)
                .list();
    }

    @Override
    public Optional<Usuario> findByEmail(String email) {
        return jdbcClient.sql("SELECT * FROM usuarios WHERE email = :email")
                .param("email", email)
                .query(usuarioRowMapper)
                .optional();
    }

    @Override
    public Optional<Usuario> findByLoginAndSenha(String login, String senha) {
        return jdbcClient.sql("SELECT * FROM usuarios WHERE login = :login AND senha = :senha")
                .param("login", login)
                .param("senha", senha)
                .query(usuarioRowMapper)
                .optional();
    }

    @Override
    public Integer save(Usuario usuario) {
        return jdbcClient.sql("""
                INSERT INTO usuarios (nome, email, login, senha, tipo, data_ultima_alteracao,
                    rua, numero, cidade, estado, cep)
                VALUES (:nome, :email, :login, :senha, :tipo, :dataUltimaAlteracao,
                    :rua, :numero, :cidade, :estado, :cep)
                """)
                .param("nome", usuario.getNome())
                .param("email", usuario.getEmail())
                .param("login", usuario.getLogin())
                .param("senha", usuario.getSenha())
                .param("tipo", usuario.getTipo())
                .param("dataUltimaAlteracao", usuario.getDataUltimaAlteracao())
                .param("rua", usuario.getEndereco().getRua())
                .param("numero", usuario.getEndereco().getNumero())
                .param("cidade", usuario.getEndereco().getCidade())
                .param("estado", usuario.getEndereco().getEstado())
                .param("cep", usuario.getEndereco().getCep())
                .update();
    }

    @Override
    public Integer update(Usuario usuario, Long id) {
        return jdbcClient.sql("""
                UPDATE usuarios SET nome = :nome, email = :email, login = :login, tipo = :tipo,
                    data_ultima_alteracao = :dataUltimaAlteracao,
                    rua = :rua, numero = :numero, cidade = :cidade, estado = :estado, cep = :cep
                WHERE id = :id
                """)
                .param("nome", usuario.getNome())
                .param("email", usuario.getEmail())
                .param("login", usuario.getLogin())
                .param("tipo", usuario.getTipo())
                .param("dataUltimaAlteracao", LocalDateTime.now())
                .param("rua", usuario.getEndereco().getRua())
                .param("numero", usuario.getEndereco().getNumero())
                .param("cidade", usuario.getEndereco().getCidade())
                .param("estado", usuario.getEndereco().getEstado())
                .param("cep", usuario.getEndereco().getCep())
                .param("id", id)
                .update();
    }

    @Override
    public Integer updateSenha(Long id, String novaSenha) {
        return jdbcClient.sql("UPDATE usuarios SET senha = :senha, data_ultima_alteracao = :dataUltimaAlteracao WHERE id = :id")
                .param("senha", novaSenha)
                .param("dataUltimaAlteracao", LocalDateTime.now())
                .param("id", id)
                .update();
    }

    @Override
    public Integer delete(Long id) {
        return jdbcClient.sql("DELETE FROM usuarios WHERE id = :id")
                .param("id", id)
                .update();
    }
}
