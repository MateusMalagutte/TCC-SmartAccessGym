package com.mycompany.smartaccessgym.Model.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * Auditoria: guarda quem liberou a catraca manualmente e quando.
 */
public class LiberacaoCatracaDAO {

    public boolean registrar(int idUsuario) {
        String sql = "INSERT INTO LiberacaoCatraca (idUsuario, dataHora) VALUES (?, ?)";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);
            stmt.setString(2, LocalDateTime.now().withNano(0).toString());
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
