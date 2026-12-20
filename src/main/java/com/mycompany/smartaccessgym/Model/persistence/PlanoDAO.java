package com.mycompany.smartaccessgym.Model.persistence;

import com.mycompany.smartaccessgym.Model.Plano;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acesso à tabela Plano (tela de gestão de planos do administrador). */
public class PlanoDAO {

    public List<Plano> listar() {
        List<Plano> planos = new ArrayList<>();
        String sql = "SELECT * FROM Plano ORDER BY nome, idPlano";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                planos.add(montar(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return planos;
    }

    public Plano buscarPorId(int idPlano) {
        String sql = "SELECT * FROM Plano WHERE idPlano = ?";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPlano);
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

    /** Nome já usado por outro plano (idIgnorado = 0 ao cadastrar). Ignora maiúsculas/minúsculas. */
    public boolean existePorNome(String nome, int idIgnorado) {
        String sql = "SELECT COUNT(*) FROM Plano WHERE LOWER(nome) = LOWER(?) AND idPlano <> ?";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nome);
            stmt.setInt(2, idIgnorado);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean cadastrar(Plano plano) {
        String sql = "INSERT INTO Plano (nome, descricao, valor, frequencia) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, plano.getNome());
            stmt.setString(2, plano.getDescricao());
            stmt.setDouble(3, plano.getValor());
            stmt.setInt(4, plano.getFrequencia());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean atualizar(Plano plano) {
        String sql = "UPDATE Plano SET nome = ?, descricao = ?, valor = ?, frequencia = ? WHERE idPlano = ?";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, plano.getNome());
            stmt.setString(2, plano.getDescricao());
            stmt.setDouble(3, plano.getValor());
            stmt.setInt(4, plano.getFrequencia());
            stmt.setInt(5, plano.getIdPlano());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean excluir(int idPlano) {
        String sql = "DELETE FROM Plano WHERE idPlano = ?";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPlano);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Quantas matrículas (de qualquer status) usam o plano. */
    public int contarMatriculas(int idPlano) {
        String sql = "SELECT COUNT(*) FROM Matricula WHERE idPlano = ?";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPlano);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    private Plano montar(ResultSet rs) throws SQLException {
        return new Plano(
                rs.getInt("idPlano"),
                rs.getString("nome"),
                rs.getString("descricao"),
                rs.getDouble("valor"),
                rs.getInt("frequencia"));
    }
}
