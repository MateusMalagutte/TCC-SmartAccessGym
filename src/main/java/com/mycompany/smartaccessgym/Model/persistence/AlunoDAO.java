package com.mycompany.smartaccessgym.Model.persistence;

import com.mycompany.smartaccessgym.Model.Aluno;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AlunoDAO {

    // RF02 - Lista todos os alunos cadastrados
    public List<Aluno> listarTodos() {
        List<Aluno> alunos = new ArrayList<>();
        String sql = "SELECT * FROM Aluno ORDER BY nome";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                alunos.add(montarAluno(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return alunos;
    }

    // RF02 - Busca um aluno específico pelo id
    public Aluno buscarPorId(int idAluno) {
        String sql = "SELECT * FROM Aluno WHERE idAluno = ?";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idAluno);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return montarAluno(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // RF02 - Busca alunos pelo nome (busca parcial) ou pelo id exato
    public List<Aluno> buscarPorNomeOuId(String termo) {
        List<Aluno> alunos = new ArrayList<>();
        String sql = "SELECT * FROM Aluno WHERE nome LIKE ? OR CAST(idAluno AS TEXT) = ? ORDER BY nome";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + termo + "%");
            stmt.setString(2, termo);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    alunos.add(montarAluno(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return alunos;
    }

    // RF02 - Verifica se já existe um aluno cadastrado com esse email
    // (usado também pelo RF03 - Cadastrar alunos, para evitar duplicidade)
    public boolean existePorEmail(String email) {
        String sql = "SELECT COUNT(*) FROM Aluno WHERE email = ?";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    private Aluno montarAluno(ResultSet rs) throws SQLException {
        Aluno aluno = new Aluno();

        aluno.setIdAluno(rs.getInt("idAluno"));
        aluno.setNome(rs.getString("nome"));
        aluno.setTelefone(rs.getString("telefone"));
        aluno.setEmail(rs.getString("email"));
        aluno.setEndereco(rs.getString("endereco"));
        aluno.setCpf(rs.getString("cpf"));
        aluno.setDataNascimento(rs.getString("dataNascimento"));
        aluno.setSenha(rs.getString("senha"));

        return aluno;
    }
}
