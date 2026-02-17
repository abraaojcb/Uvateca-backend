package Service;

import util.Conexao;
import org.springframework.stereotype.Service;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EmprestimoService {

    // --- 1. REALIZAR NOVO EMPRÉSTIMO ---
    public String realizarEmprestimo(int idFuncionario, int idUsuario, int idLivro) {
        // Verifica se o livro tem quantidade disponível antes de emprestar
        if (!verificarDisponibilidade(idLivro)) {
            return "Erro: Livro sem estoque disponível.";
        }

        String sql = "INSERT INTO EMPRESTIMO (fk_funcionario_responsavel, fk_id_usuario, fk_id_livro, data_emprestimo, data_devolucao_prevista, status_emprestimo) VALUES (?, ?, ?, ?, ?, ?::status_emprestimo_enum)";
        String sqlUpdateLivro = "UPDATE livro SET quantidade_disponivel = quantidade_disponivel - 1 WHERE id_livro = ?";

        try (Connection conn = Conexao.getConnection()) {
            conn.setAutoCommit(false); // Inicia transação

            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 PreparedStatement stmtLivro = conn.prepareStatement(sqlUpdateLivro)) {

                LocalDate dataEmprestimo = LocalDate.now();
                LocalDate dataDevolucao = dataEmprestimo.plusDays(14); // 14 dias de prazo

                stmt.setInt(1, idFuncionario);
                stmt.setInt(2, idUsuario);
                stmt.setInt(3, idLivro);
                stmt.setDate(4, Date.valueOf(dataEmprestimo));
                stmt.setDate(5, Date.valueOf(dataDevolucao));
                stmt.setString(6, "ATIVO");
                stmt.executeUpdate();

                // Deduz 1 do estoque
                stmtLivro.setInt(1, idLivro);
                stmtLivro.executeUpdate();

                conn.commit(); // Confirma tudo
                return "Empréstimo realizado com sucesso!";
            } catch (SQLException e) {
                conn.rollback(); // Desfaz se der erro
                e.printStackTrace();
                return "Erro ao realizar empréstimo: " + e.getMessage();
            }
        } catch (SQLException e) {
            return "Erro de conexão: " + e.getMessage();
        }
    }

    // --- 2. LISTAR EMPRÉSTIMOS ATIVOS (PAINEL ADMIN/FUNC) ---
    public List<Map<String, Object>> listarEmprestimosAtivos() {
        String sql = "SELECT e.id_emprestimo, u.nome as usuario, l.titulo as livro, e.data_devolucao_prevista " +
                "FROM emprestimo e " +
                "JOIN usuario u ON e.fk_id_usuario = u.id_usuario " +
                "JOIN livro l ON e.fk_id_livro = l.id_livro " +
                "WHERE e.status_emprestimo = 'ATIVO' " +
                "ORDER BY e.data_devolucao_prevista ASC";

        List<Map<String, Object>> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", rs.getInt("id_emprestimo"));
                item.put("usuario", rs.getString("usuario"));
                item.put("livro", rs.getString("livro"));
                item.put("devolucao", rs.getDate("data_devolucao_prevista"));
                lista.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // --- 3. REGISTRAR DEVOLUÇÃO ---
    public String registrarDevolucao(int idEmprestimo) {
        String sqlSelect = "SELECT fk_id_livro, data_devolucao_prevista FROM emprestimo WHERE id_emprestimo = ?";
        String sqlUpdate = "UPDATE emprestimo SET data_devolucao_real = ?, status_emprestimo = 'DEVOLVIDO' WHERE id_emprestimo = ?";
        String sqlUpdateLivro = "UPDATE livro SET quantidade_disponivel = quantidade_disponivel + 1 WHERE id_livro = ?";
        String sqlMulta = "INSERT INTO multa (valor, status_pagamento, data_geracao, fk_emprestimo, id_status) VALUES (?, 'PENDENTE', ?, ?, 1)";

        try (Connection conn = Conexao.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // 1. Busca dados do empréstimo
                int idLivro = 0;
                LocalDateTime dataPrevista = null;

                try (PreparedStatement stmtSelect = conn.prepareStatement(sqlSelect)) {
                    stmtSelect.setInt(1, idEmprestimo);
                    ResultSet rs = stmtSelect.executeQuery();
                    if (rs.next()) {
                        idLivro = rs.getInt("fk_id_livro");
                        dataPrevista = rs.getTimestamp("data_devolucao_prevista").toLocalDateTime();
                    } else {
                        return "Empréstimo não encontrado.";
                    }
                }

                LocalDateTime dataReal = LocalDateTime.now();

                // 2. Atualiza status do empréstimo
                try (PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate)) {
                    stmtUpdate.setTimestamp(1, Timestamp.valueOf(dataReal));
                    stmtUpdate.setInt(2, idEmprestimo);
                    stmtUpdate.executeUpdate();
                }

                // 3. Devolve estoque do livro
                try (PreparedStatement stmtLivro = conn.prepareStatement(sqlUpdateLivro)) {
                    stmtLivro.setInt(1, idLivro);
                    stmtLivro.executeUpdate();
                }

                // 4. Calcula e Gera Multa (se atrasado)
                if (dataReal.isAfter(dataPrevista)) {
                    long diasAtraso = java.time.Duration.between(dataPrevista, dataReal).toDays();
                    if (diasAtraso > 0) {
                        double valorMulta = diasAtraso * 2.50; // R$ 2,50 por dia
                        try (PreparedStatement stmtMulta = conn.prepareStatement(sqlMulta)) {
                            stmtMulta.setDouble(1, valorMulta);
                            stmtMulta.setDate(2, Date.valueOf(LocalDate.now()));
                            stmtMulta.setInt(3, idEmprestimo);
                            stmtMulta.executeUpdate();
                        }
                        conn.commit();
                        return "Devolução registrada com MULTA de R$ " + String.format("%.2f", valorMulta);
                    }
                }

                conn.commit();
                return "Devolução registrada com sucesso!";

            } catch (SQLException e) {
                conn.rollback();
                return "Erro ao processar devolução: " + e.getMessage();
            }
        } catch (SQLException e) {
            return "Erro de conexão: " + e.getMessage();
        }
    }

    // --- 4. LISTAR ALUGUÉIS POR USUÁRIO (PERFIL DO LEITOR) ---
    public List<Map<String, Object>> listarAlugueisPorCpf(String cpf) {
        String sql = "SELECT l.titulo, l.imagem_url, e.data_devolucao_prevista, e.data_devolucao_real, e.status_emprestimo " +
                "FROM emprestimo e " +
                "JOIN usuario u ON e.fk_id_usuario = u.id_usuario " +
                "JOIN livro l ON e.fk_id_livro = l.id_livro " +
                "WHERE u.cpf = ? " +
                "ORDER BY e.data_emprestimo DESC";

        List<Map<String, Object>> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cpf);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> item = new HashMap<>();
                item.put("titulo", rs.getString("titulo"));
                item.put("imagem", rs.getString("imagem_url"));
                item.put("dataPrevista", rs.getDate("data_devolucao_prevista"));
                item.put("dataReal", rs.getDate("data_devolucao_real"));
                item.put("status", rs.getString("status_emprestimo"));
                lista.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // Auxiliar: Verifica se tem estoque
    private boolean verificarDisponibilidade(int idLivro) {
        String sql = "SELECT quantidade_disponivel FROM livro WHERE id_livro = ?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idLivro);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("quantidade_disponivel") > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}