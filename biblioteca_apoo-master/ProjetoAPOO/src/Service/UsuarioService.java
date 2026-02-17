package Service;

import model.Usuario;
import util.Conexao;
import org.springframework.stereotype.Service;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Service
public class UsuarioService {

    // LISTAR
    public List<Usuario> listarUsuarios() {
        String sql = "SELECT * FROM USUARIO WHERE id_status = 1";
        List<Usuario> lista = new ArrayList<>();
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Usuario u = new Usuario();
                u.setId_usuario(rs.getString("id_usuario"));
                u.setNome(rs.getString("nome"));
                u.setEmail(rs.getString("email"));
                u.setCpf(rs.getString("cpf"));
                u.setTelefone(rs.getString("telefone"));
                u.setTipoUsuario(rs.getString("tipo_usuario"));
                lista.add(u);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    // CADASTRAR
    public boolean cadastrarUsuario(Usuario u) {
        String sql = "INSERT INTO USUARIO (nome, email, senha, cpf, telefone, tipo_usuario, id_status) VALUES (?, ?, ?, ?, ?, ?::tipo_usuario_enum, 1)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, u.getNome());
            stmt.setString(2, u.getEmail());
            stmt.setString(3, u.getSenha());
            stmt.setString(4, u.getCpf());
            stmt.setString(5, u.getTelefone());
            stmt.setString(6, u.getTipoUsuario() != null ? u.getTipoUsuario().toUpperCase() : "COMUM");
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // LOGIN
    public Usuario login(String cpf, String senha) {
        String sql = "SELECT * FROM USUARIO WHERE CPF = ? AND senha = ? AND id_status = 1";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cpf);
            stmt.setString(2, senha);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Usuario u = new Usuario();
                u.setId_usuario(rs.getString("id_usuario"));
                u.setNome(rs.getString("nome"));
                u.setCpf(rs.getString("cpf"));
                u.setTipoUsuario(rs.getString("tipo_usuario"));
                return u;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // --- MÉTODOS QUE FALTAVAM ---

    // EXCLUIR (Inativar)
    public boolean excluirUsuario(String cpf) {
        String sql = "UPDATE USUARIO SET id_status = 2 WHERE cpf = ?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cpf);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ATUALIZAR
    public boolean atualizarUsuario(String cpfAntigo, Usuario u) {
        String sql = "UPDATE USUARIO SET nome=?, email=?, cpf=?, telefone=?, tipo_usuario=?::tipo_usuario_enum, senha=? WHERE cpf=?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, u.getNome());
            stmt.setString(2, u.getEmail());
            stmt.setString(3, u.getCpf());
            stmt.setString(4, u.getTelefone());
            stmt.setString(5, u.getTipoUsuario());
            stmt.setString(6, u.getSenha());

            // Where
            stmt.setString(7, cpfAntigo);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}