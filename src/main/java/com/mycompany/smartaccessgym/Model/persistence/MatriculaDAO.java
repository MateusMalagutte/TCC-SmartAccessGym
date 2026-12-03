package com.mycompany.smartaccessgym.Model.persistence;

import com.mycompany.smartaccessgym.Model.Matricula;
import com.mycompany.smartaccessgym.Model.Pagamento;
import com.mycompany.smartaccessgym.Model.Plano;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Acesso à tabela Matricula (matricular alunos em planos). */
public class MatriculaDAO {

    public static final String STATUS_ATIVA = Matricula.STATUS_ATIVA;
    public static final String STATUS_CANCELADA = Matricula.STATUS_CANCELADA;

    /** Matrículas do aluno (ativas primeiro). */
    public List<Matricula> listarPorAluno(int idAluno) {
        List<Matricula> lista = new ArrayList<>();
        String sql = "SELECT * FROM Matricula WHERE idAluno = ? "
                + "ORDER BY CASE WHEN status = 'ATIVA' THEN 0 ELSE 1 END, idMatricula";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idAluno);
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

    public Matricula buscarPorId(int idMatricula) {
        String sql = "SELECT * FROM Matricula WHERE idMatricula = ?";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idMatricula);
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

    /**
     * Matricula o aluno no plano e gera a primeira cobrança (PENDENTE, vence hoje).
     * Se o aluno já teve matrícula cancelada nesse plano, ela é reativada (mantém a tag RFID);
     * senão cria uma nova com tag provisória até a tag física ser vinculada.
     */
    public boolean matricular(int idAluno, Plano plano, int idUsuario) {
        try (Connection conn = DatabaseInitializer.conectar()) {
            conn.setAutoCommit(false);
            try {
                int idMatricula;
                Matricula existente = buscar(conn, idAluno, plano.getIdPlano());

                if (existente != null) {
                    idMatricula = existente.getIdMatricula();
                    try (PreparedStatement stmt = conn.prepareStatement(
                            "UPDATE Matricula SET status = ? WHERE idMatricula = ?")) {
                        stmt.setString(1, STATUS_ATIVA);
                        stmt.setInt(2, idMatricula);
                        stmt.executeUpdate();
                    }
                } else {
                    try (PreparedStatement stmt = conn.prepareStatement(
                            "INSERT INTO Matricula (idAluno, idPlano, TAG_Rfid, status) VALUES (?, ?, ?, ?)",
                            Statement.RETURN_GENERATED_KEYS)) {
                        stmt.setInt(1, idAluno);
                        stmt.setInt(2, plano.getIdPlano());
                        stmt.setString(3, "SEM-TAG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                        stmt.setString(4, STATUS_ATIVA);
                        stmt.executeUpdate();
                        try (ResultSet keys = stmt.getGeneratedKeys()) {
                            if (!keys.next()) {
                                conn.rollback();
                                return false;
                            }
                            idMatricula = keys.getInt(1);
                        }
                    }
                }

                PagamentoDAO.inserir(conn, idMatricula, idUsuario, LocalDate.now().toString(), plano.getValor());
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

    /**
     * Cancela a matrícula (mantém o histórico) e cancela as cobranças ainda pendentes.
     * Pagamentos já realizados permanecem registrados.
     */
    public boolean cancelar(int idMatricula) {
        try (Connection conn = DatabaseInitializer.conectar()) {
            conn.setAutoCommit(false);
            try {
                int linhas;
                try (PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE Matricula SET status = ? WHERE idMatricula = ? AND status = ?")) {
                    stmt.setString(1, STATUS_CANCELADA);
                    stmt.setInt(2, idMatricula);
                    stmt.setString(3, STATUS_ATIVA);
                    linhas = stmt.executeUpdate();
                }
                if (linhas == 0) {
                    conn.rollback();
                    return false;
                }
                try (PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE Pagamento SET status = ? WHERE idMatricula = ? AND status = ?")) {
                    stmt.setString(1, Pagamento.CANCELADO);
                    stmt.setInt(2, idMatricula);
                    stmt.setString(3, Pagamento.PENDENTE);
                    stmt.executeUpdate();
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

    /** Matrícula do par aluno/plano (a ativa tem prioridade). */
    private Matricula buscar(Connection conn, int idAluno, int idPlano) throws SQLException {
        String sql = "SELECT * FROM Matricula WHERE idAluno = ? AND idPlano = ? "
                + "ORDER BY CASE WHEN status = 'ATIVA' THEN 0 ELSE 1 END, idMatricula DESC LIMIT 1";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idAluno);
            stmt.setInt(2, idPlano);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? montar(rs) : null;
            }
        }
    }

    private Matricula montar(ResultSet rs) throws SQLException {
        return new Matricula(
                rs.getInt("idMatricula"),
                rs.getInt("idAluno"),
                rs.getInt("idPlano"),
                rs.getString("TAG_Rfid"),
                rs.getString("status"));
    }
}
