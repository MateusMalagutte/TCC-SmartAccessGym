package com.mycompany.smartaccessgym.Model.persistence;

import com.mycompany.smartaccessgym.Model.Pagamento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Acesso à tabela Pagamento (RF07 - Registro de pagamentos).
 * Datas em ISO (yyyy-MM-dd); status: PENDENTE, PAGO ou CANCELADO.
 */
public class PagamentoDAO {

    public List<Pagamento> listarPorMatricula(int idMatricula) {
        List<Pagamento> lista = new ArrayList<>();
        String sql = "SELECT * FROM Pagamento WHERE idMatricula = ? ORDER BY dataVencimento, idPagamento";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idMatricula);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(montar(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public Pagamento buscarPorId(int idPagamento) {
        String sql = "SELECT * FROM Pagamento WHERE idPagamento = ?";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPagamento);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return montar(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Quantas cobranças pendentes a matrícula tem. */
    public int contarPendentes(int idMatricula) {
        String sql = "SELECT COUNT(*) FROM Pagamento WHERE idMatricula = ? AND status = ?";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idMatricula);
            stmt.setString(2, Pagamento.PENDENTE);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * Resumo por aluno para a listagem: idAluno -> {pendentes, em atraso, total}.
     * Cobranças canceladas não contam como pendentes.
     */
    public Map<Integer, int[]> resumoPorAluno() {
        Map<Integer, int[]> mapa = new HashMap<>();
        String sql = "SELECT m.idAluno, "
                + "SUM(CASE WHEN pg.status = 'PENDENTE' THEN 1 ELSE 0 END), "
                + "SUM(CASE WHEN pg.status = 'PENDENTE' AND pg.dataVencimento < ? THEN 1 ELSE 0 END), "
                + "COUNT(*) "
                + "FROM Pagamento pg JOIN Matricula m ON m.idMatricula = pg.idMatricula "
                + "GROUP BY m.idAluno";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, LocalDate.now().toString());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    mapa.put(rs.getInt(1), new int[]{rs.getInt(2), rs.getInt(3), rs.getInt(4)});
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return mapa;
    }

    /**
     * Marca a cobrança como paga (somente se estiver PENDENTE), grava a data de hoje e o
     * funcionário que registrou. Se a matrícula está ativa e não restou cobrança pendente,
     * gera automaticamente a próxima mensalidade (um mês após o último vencimento).
     */
    public boolean registrarPago(int idPagamento, int idUsuario) {
        String sqlInfo = "SELECT pg.idMatricula, m.status, p.valor "
                + "FROM Pagamento pg "
                + "JOIN Matricula m ON m.idMatricula = pg.idMatricula "
                + "JOIN Plano p ON p.idPlano = m.idPlano "
                + "WHERE pg.idPagamento = ?";
        String sqlPagar = "UPDATE Pagamento SET status = ?, dataPagamento = ?, idUsuario = ? "
                + "WHERE idPagamento = ? AND status = ?";

        try (Connection conn = DatabaseInitializer.conectar()) {
            conn.setAutoCommit(false);
            try {
                int idMatricula;
                String statusMatricula;
                double valorPlano;
                try (PreparedStatement stmt = conn.prepareStatement(sqlInfo)) {
                    stmt.setInt(1, idPagamento);
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        idMatricula = rs.getInt(1);
                        statusMatricula = rs.getString(2);
                        valorPlano = rs.getDouble(3);
                    }
                }

                try (PreparedStatement stmt = conn.prepareStatement(sqlPagar)) {
                    stmt.setString(1, Pagamento.PAGO);
                    stmt.setString(2, LocalDate.now().toString());
                    stmt.setInt(3, idUsuario);
                    stmt.setInt(4, idPagamento);
                    stmt.setString(5, Pagamento.PENDENTE);
                    if (stmt.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                }

                if (MatriculaDAO.STATUS_ATIVA.equalsIgnoreCase(statusMatricula)
                        && contarPendentes(conn, idMatricula) == 0) {
                    inserir(conn, idMatricula, idUsuario, proximoVencimento(conn, idMatricula), valorPlano);
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Gera uma nova cobrança pendente para a matrícula (vencimento: um mês após a última). */
    public boolean gerarProximaCobranca(int idMatricula, int idUsuario) {
        String sql = "SELECT p.valor FROM Matricula m JOIN Plano p ON p.idPlano = m.idPlano "
                + "WHERE m.idMatricula = ?";

        try (Connection conn = DatabaseInitializer.conectar()) {
            double valor;
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, idMatricula);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        return false;
                    }
                    valor = rs.getDouble(1);
                }
            }
            inserir(conn, idMatricula, idUsuario, proximoVencimento(conn, idMatricula), valor);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Cancela uma cobrança (somente PENDENTE). */
    public boolean cancelar(int idPagamento) {
        String sql = "UPDATE Pagamento SET status = ? WHERE idPagamento = ? AND status = ?";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, Pagamento.CANCELADO);
            stmt.setInt(2, idPagamento);
            stmt.setString(3, Pagamento.PENDENTE);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean excluir(int idPagamento) {
        String sql = "DELETE FROM Pagamento WHERE idPagamento = ?";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPagamento);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===================== USO INTERNO (dentro de transações) =====================

    /** Insere uma cobrança PENDENTE usando a conexão/transação recebida. */
    static void inserir(Connection conn, int idMatricula, int idUsuario,
            String dataVencimento, double valor) throws SQLException {
        String sql = "INSERT INTO Pagamento (idMatricula, idUsuario, dataVencimento, dataPagamento, valor, status) "
                + "VALUES (?, ?, ?, NULL, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idMatricula);
            stmt.setInt(2, idUsuario);
            stmt.setString(3, dataVencimento);
            stmt.setDouble(4, valor);
            stmt.setString(5, Pagamento.PENDENTE);
            stmt.executeUpdate();
        }
    }

    private static int contarPendentes(Connection conn, int idMatricula) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Pagamento WHERE idMatricula = ? AND status = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idMatricula);
            stmt.setString(2, Pagamento.PENDENTE);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Último vencimento não cancelado + 1 mês; sem histórico, vence hoje. */
    private static String proximoVencimento(Connection conn, int idMatricula) throws SQLException {
        String sql = "SELECT MAX(dataVencimento) FROM Pagamento WHERE idMatricula = ? AND status <> ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idMatricula);
            stmt.setString(2, Pagamento.CANCELADO);
            try (ResultSet rs = stmt.executeQuery()) {
                String ultimo = rs.next() ? rs.getString(1) : null;
                if (ultimo == null) {
                    return LocalDate.now().toString();
                }
                try {
                    return LocalDate.parse(ultimo).plusMonths(1).toString();
                } catch (RuntimeException e) {
                    return LocalDate.now().toString();
                }
            }
        }
    }

    private Pagamento montar(ResultSet rs) throws SQLException {
        Pagamento p = new Pagamento();
        p.setIdPagamento(rs.getInt("idPagamento"));
        p.setIdMatricula(rs.getInt("idMatricula"));
        p.setIdUsuario(rs.getInt("idUsuario"));
        p.setDataVencimento(rs.getString("dataVencimento"));
        p.setDataPagamento(rs.getString("dataPagamento"));
        p.setValor(rs.getDouble("valor"));
        p.setStatus(rs.getString("status"));
        return p;
    }
}
