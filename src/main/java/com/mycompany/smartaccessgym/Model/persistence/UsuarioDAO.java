package com.mycompany.smartaccessgym.Model.persistence;

import com.mycompany.smartaccessgym.Model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import at.favre.lib.crypto.bcrypt.BCrypt;

/**
 *
 * @author jefer
 */
public class UsuarioDAO {

    public UsuarioDAO() {
        cadastrarAdminPadrao();
    }

    // Método responsável pela autenticação no login
    public Usuario autenticar(String email, String senha) {
        String sql = "SELECT * FROM Usuario WHERE email = ?";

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


    private void cadastrarAdminPadrao() {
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