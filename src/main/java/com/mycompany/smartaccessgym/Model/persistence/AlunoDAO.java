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
    
    
    public boolean existePorCpf(String cpf) {
        String sql = "SELECT COUNT(*) FROM Aluno WHERE cpf = ?";

        try (Connection conn = DatabaseInitializer.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cpf);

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

  
// RF04 - Verifica se o email já pertence a outro aluno (ignora o próprio id, para edição)
    public boolean existePorEmailExcluindo(String email, int idAluno) {
        String sql = "SELECT COUNT(*) FROM Aluno WHERE email = ? AND idAluno != ?";

        try (Connection conn = DatabaseInitializer.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setInt(2, idAluno);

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

// RF04 - Verifica se o cpf já pertence a outro aluno (ignora o próprio id, para edição)
    public boolean existePorCpfExcluindo(String cpf, int idAluno) {
        String sql = "SELECT COUNT(*) FROM Aluno WHERE cpf = ? AND idAluno != ?";

        try (Connection conn = DatabaseInitializer.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cpf);
            stmt.setInt(2, idAluno);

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

// RF04 - Atualiza os dados de um aluno já existente (não mexe na senha)
    public boolean atualizar(Aluno aluno) {
        String sql = "UPDATE Aluno SET nome = ?, telefone = ?, email = ?, "
                + "endereco = ?, cpf = ?, dataNascimento = ? WHERE idAluno = ?";

        try (Connection conn = DatabaseInitializer.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, aluno.getNome());
            stmt.setString(2, aluno.getTelefone());
            stmt.setString(3, aluno.getEmail());
            stmt.setString(4, aluno.getEndereco());
            stmt.setString(5, aluno.getCpf());
            stmt.setString(6, aluno.getDataNascimento());
            stmt.setInt(7, aluno.getIdAluno());

            int linhasAfetadas = stmt.executeUpdate();
            return linhasAfetadas > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean cadastrar(Aluno aluno) {
        String sql = "INSERT INTO Aluno (nome, telefone, email, endereco, cpf, dataNascimento, senha) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseInitializer.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, aluno.getNome());
            stmt.setString(2, aluno.getTelefone());
            stmt.setString(3, aluno.getEmail());
            stmt.setString(4, aluno.getEndereco());
            stmt.setString(5, aluno.getCpf());
            stmt.setString(6, aluno.getDataNascimento());
            stmt.setString(7, aluno.getSenha());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Alunos - Remove o aluno (só deve ser chamado se ele não tiver matrículas)
    public boolean excluir(int idAluno) {
        String sql = "DELETE FROM Aluno WHERE idAluno = ?";

        try (Connection conn = DatabaseInitializer.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idAluno);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Alunos - Quantas matrículas (de qualquer status) o aluno possui
    public int contarMatriculas(int idAluno) {
        String sql = "SELECT COUNT(*) FROM Matricula WHERE idAluno = ?";

        try (Connection conn = DatabaseInitializer.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idAluno);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    // Alunos - Ids de todos os alunos que têm matrícula ativa (para o indicador da listagem)
    public java.util.Set<Integer> idsComMatriculaAtiva() {
        java.util.Set<Integer> ids = new java.util.HashSet<>();
        String sql = "SELECT DISTINCT idAluno FROM Matricula WHERE status = 'ATIVA'";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                ids.add(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ids;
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
