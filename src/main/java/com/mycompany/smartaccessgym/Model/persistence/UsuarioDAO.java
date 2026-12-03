package com.mycompany.smartaccessgym.Model.persistence;

import com.mycompany.smartaccessgym.Model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import at.favre.lib.crypto.bcrypt.BCrypt;

/**
 *
 * @author jefer
 */
public class UsuarioDAO {

    public UsuarioDAO() {

    }

    // Método responsável pela autenticação no login
    public Usuario autenticar(String email, String senha) {
        String sql = "SELECT * FROM Usuario WHERE email = ? AND ativo = 1";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String hashSenhaBanco = rs.getString("senha");

                    BCrypt.Result resultado = BCrypt.verifyer().verify(senha.toCharArray(), hashSenhaBanco);

                    if (resultado.verified) {
                        return montarUsuario(rs);
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }


    public void cadastrarAdminPadrao() {
        String sqlConsulta = "SELECT COUNT(*) FROM Usuario WHERE email = ?";
        String sqlInserir = "INSERT INTO Usuario (nome, email, telefone, endereco, cpf, dataNascimento, cargo, senha) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        String emailAdmin = "admin@admin.com";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmtConsulta = conn.prepareStatement(sqlConsulta)) {

            stmtConsulta.setString(1, emailAdmin);
            ResultSet rs = stmtConsulta.executeQuery();

            // Insere o admin apenas se ele ainda não constar na tabela
            if (rs.next() && rs.getInt(1) == 0) {
                try (PreparedStatement stmtInserir = conn.prepareStatement(sqlInserir)) {


                    String hashSenha = BCrypt.withDefaults().hashToString(12, "admin123".toCharArray());

                    
                    stmtInserir.setString(1, "Administrador");
                    stmtInserir.setString(2, emailAdmin);
                    stmtInserir.setString(3, "0000000000");
                    stmtInserir.setString(4, "Sistema");
                    stmtInserir.setString(5, "000.000.000-00");
                    stmtInserir.setString(6, "2000-01-01");
                    stmtInserir.setString(7, "ADMIN");
                    stmtInserir.setString(8, hashSenha);

                    stmtInserir.executeUpdate();
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    // ===================== GESTÃO DE FUNCIONÁRIOS (admin) =====================

    /** Funcionários ativos. Remover = desativar, para preservar o histórico de pagamentos e liberações. */
    public List<Usuario> listarAtivos() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM Usuario WHERE ativo = 1 ORDER BY nome";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(montarUsuario(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public Usuario buscarAtivoPorId(int idUsuario) {
        String sql = "SELECT * FROM Usuario WHERE idUsuario = ? AND ativo = 1";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idUsuario);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return montarUsuario(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Email já usado por outro usuário (inclusive desativado, pois a coluna é UNIQUE). */
    public boolean existePorEmail(String email, int idIgnorado) {
        return existe("SELECT COUNT(*) FROM Usuario WHERE LOWER(email) = LOWER(?) AND idUsuario <> ?", email, idIgnorado);
    }

    public boolean existePorCpf(String cpf, int idIgnorado) {
        return existe("SELECT COUNT(*) FROM Usuario WHERE cpf = ? AND idUsuario <> ?", cpf, idIgnorado);
    }

    private boolean existe(String sql, String valor, int idIgnorado) {
        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, valor);
            stmt.setInt(2, idIgnorado);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** A senha do objeto já deve estar com hash BCrypt. */
    public boolean cadastrar(Usuario u) {
        String sql = "INSERT INTO Usuario (nome, email, telefone, endereco, cpf, dataNascimento, cargo, senha, ativo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 1)";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, u.getNome());
            stmt.setString(2, u.getEmail());
            stmt.setString(3, u.getTelefone());
            stmt.setString(4, u.getEndereco());
            stmt.setString(5, u.getCpf());
            stmt.setString(6, u.getDataNascimento());
            stmt.setString(7, u.getCargo());
            stmt.setString(8, u.getSenha());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Atualiza os dados; a senha só muda se novoHash != null. */
    public boolean atualizar(Usuario u, String novoHash) {
        String sql = "UPDATE Usuario SET nome = ?, email = ?, telefone = ?, endereco = ?, cpf = ?, "
                + "dataNascimento = ?, cargo = ?" + (novoHash != null ? ", senha = ?" : "")
                + " WHERE idUsuario = ? AND ativo = 1";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            int i = 1;
            stmt.setString(i++, u.getNome());
            stmt.setString(i++, u.getEmail());
            stmt.setString(i++, u.getTelefone());
            stmt.setString(i++, u.getEndereco());
            stmt.setString(i++, u.getCpf());
            stmt.setString(i++, u.getDataNascimento());
            stmt.setString(i++, u.getCargo());
            if (novoHash != null) {
                stmt.setString(i++, novoHash);
            }
            stmt.setInt(i, u.getIdUsuario());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean desativar(int idUsuario) {
        String sql = "UPDATE Usuario SET ativo = 0 WHERE idUsuario = ?";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idUsuario);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int contarAdminsAtivos() {
        String sql = "SELECT COUNT(*) FROM Usuario WHERE cargo = 'ADMIN' AND ativo = 1";

        try (Connection conn = DatabaseInitializer.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    private Usuario montarUsuario(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();

        usuario.setIdUsuario(rs.getInt("idUsuario"));
        usuario.setNome(rs.getString("nome"));
        usuario.setEmail(rs.getString("email"));
        usuario.setTelefone(rs.getString("telefone"));
        usuario.setEndereco(rs.getString("endereco"));
        usuario.setCpf(rs.getString("cpf"));
        usuario.setDataNascimento(rs.getString("dataNascimento"));
        usuario.setCargo(rs.getString("cargo"));
        usuario.setSenha(rs.getString("senha"));

        return usuario;
    }
}