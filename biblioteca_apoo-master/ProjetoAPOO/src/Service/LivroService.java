package Service;

import model.Livro;
import util.Conexao;
import org.springframework.stereotype.Service;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Service
public class LivroService {

    // --- LISTAR LIVROS ---
    public List<Livro> listarLivros() {
        // SQL atualizado para buscar também a imagem_url
        String sql = "SELECT * FROM livro WHERE id_status = 1";
        List<Livro> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Livro l = new Livro();
                l.setId_livro(rs.getString("id_livro"));
                l.setTitulo(rs.getString("titulo"));
                l.setAutor(rs.getString("autor"));
                l.setIsbn(rs.getString("isbn"));
                l.setGenero(rs.getString("genero"));
                l.setSinopse(rs.getString("sinopse"));
                l.setEdicao(rs.getString("edicao"));
                l.setAno_publicacao(rs.getInt("ano_publicado"));
                l.setQuantidade_disponivel(rs.getInt("quantidade_disponivel"));

                // Pega a URL da imagem do banco (pode vir null)
                l.setImagemUrl(rs.getString("imagem_url"));

                lista.add(l);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // --- ADICIONAR LIVRO ---
    public boolean adicionarLivro(Livro l) {
        // CORREÇÃO AQUI: Adicionei 'imagem_url' e o 10º '?'
        String sql = "INSERT INTO LIVRO (titulo, autor, genero, edicao, sinopse, categoria, isbn, ano_publicado, quantidade_disponivel, imagem_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, l.getTitulo());
            stmt.setString(2, l.getAutor());
            stmt.setString(3, l.getGenero());
            stmt.setString(4, l.getEdicao());
            stmt.setString(5, l.getSinopse());
            stmt.setString(6, "Geral"); // Categoria padrão
            stmt.setString(7, l.getIsbn());
            stmt.setInt(8, l.getAno_publicacao());
            stmt.setInt(9, l.getQuantidade_disponivel());

            // Agora o índice 10 existe no SQL acima, então isso vai funcionar:
            stmt.setString(10, l.getImagemUrl());

            int linhasAfetadas = stmt.executeUpdate();
            return linhasAfetadas > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            // Lança o erro para aparecer no alerta do site
            throw new RuntimeException(e.getMessage());
        }
    }

    // --- EXCLUIR LIVRO ---
    public boolean excluirLivro(String isbn) {
        String sql = "UPDATE LIVRO set id_status = 2 WHERE isbn = ?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, isbn);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    // Adicione dentro de LivroService.java

    public boolean atualizarLivro(String isbnAntigo, Livro livroEditado) {
        String sql = "UPDATE livro SET titulo=?, autor=?, genero=?, edicao=?, sinopse=?, categoria=?, isbn=?, ano_publicado=?, quantidade_disponivel=?, imagem_url=? WHERE isbn=?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, livroEditado.getTitulo());
            stmt.setString(2, livroEditado.getAutor());
            stmt.setString(3, livroEditado.getGenero());
            stmt.setString(4, livroEditado.getEdicao());
            stmt.setString(5, livroEditado.getSinopse());
            stmt.setString(6, "Geral");
            stmt.setString(7, livroEditado.getIsbn()); // Novo ISBN (se mudou)
            stmt.setInt(8, livroEditado.getAno_publicacao());
            stmt.setInt(9, livroEditado.getQuantidade_disponivel());
            stmt.setString(10, livroEditado.getImagemUrl());

            // Onde o ISBN for igual ao ANTIGO
            stmt.setString(11, isbnAntigo);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}