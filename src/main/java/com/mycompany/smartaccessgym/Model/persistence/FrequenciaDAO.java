package com.mycompany.smartaccessgym.Model.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Consultas de frequência usadas pelo Dashboard.
 *
 * Convenções (tabelas Matricula e registroFrequencia):
 *  - Matricula.status = "ATIVA" para matrículas em vigor;
 *  - registroFrequencia.tipo = "ENTRADA" quando a catraca registra a entrada;
 *  - registroFrequencia.data no formato ISO (yyyy-MM-dd).
 */
public class FrequenciaDAO {

    public static final String STATUS_ATIVA = "ATIVA";
    public static final String TIPO_ENTRADA = "ENTRADA";

    // Total de alunos com matrícula ativa
    public int contarMatriculasAtivas() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Matricula WHERE status = ?";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, STATUS_ATIVA);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // Matrículas ativas que passaram pela catraca (entrada) na data informada
    public int contarPresentesNaData(String dataIso) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT m.idMatricula) "
                + "FROM Matricula m "
                + "JOIN registroFrequencia r ON r.idMatricula = m.idMatricula "
                + "WHERE m.status = ? AND r.tipo = ? AND r.data = ?";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, STATUS_ATIVA);
            stmt.setString(2, TIPO_ENTRADA);
            stmt.setString(3, dataIso);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
