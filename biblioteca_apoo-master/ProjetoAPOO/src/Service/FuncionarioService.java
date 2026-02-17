package Service;

import model.Funcionario;
import util.Conexao;
import org.springframework.stereotype.Service;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Service
public class FuncionarioService {

    // LISTAR
    public List<Funcionario> listarFuncionarios() {
        String sql = "SELECT * FROM funcionario WHERE id_status = 1";
        List<Funcionario> lista = new ArrayList<>();
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Funcionario f = new Funcionario();
                f.setId_funcionario(rs.getString("id_funcionario"));
                f.setNome(rs.getString("nome"));
                f.setCpf(rs.getString("cpf"));
                f.setCargo(rs.getString("cargo"));
                f.setEmail(rs.getString("email"));
                f.setTelefone(rs.getString("telefone"));
                lista.add(f);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    // CADASTRAR
    public boolean cadastrarFuncionario(Funcionario f) {
        String sql = "INSERT INTO funcionario (nome, cpf, endereco, telefone, email, cargo, senha_hash, id_status) VALUES (?, ?, ?, ?, ?, ?, ?, 1)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, f.getNome());
            stmt.setString(2, f.getCpf());
            stmt.setString(3, "Endereço Padrão");
            stmt.setString(4, f.getTelefone());
            stmt.setString(5, f.getEmail());
            stmt.setString(6, f.getCargo());
            stmt.setString(7, f.getSenha());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // LOGIN
    public Funcionario login(String cpf, String senha) {
        String sql = "SELECT * FROM funcionario WHERE cpf = ? AND senha_hash = ? AND id_status = 1";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cpf);
            stmt.setString(2, senha);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Funcionario f = new Funcionario();
                f.setId_funcionario(rs.getString("id_funcionario"));
                f.setNome(rs.getString("nome"));
                f.setCpf(rs.getString("cpf"));
                f.setCargo(rs.getString("cargo"));
                f.setEmail(rs.getString("email"));
                return f;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // --- MÉTODOS QUE FALTAVAM ---

    // EXCLUIR (Inativar)
    public boolean excluirFuncionario(String cpf) {
        String sql = "UPDATE funcionario SET id_status = 2 WHERE cpf = ?";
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
    public boolean atualizarFuncionario(String cpfAntigo, Funcionario f) {
        String sql = "UPDATE funcionario SET nome=?, email=?, cargo=?, telefone=?, senha_hash=?, cpf=? WHERE cpf=?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, f.getNome());
            stmt.setString(2, f.getEmail());
            stmt.setString(3, f.getCargo());
            stmt.setString(4, f.getTelefone());
            stmt.setString(5, f.getSenha());
            stmt.setString(6, f.getCpf()); // Novo CPF
            stmt.setString(7, cpfAntigo);  // CPF Antigo (Where)
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}