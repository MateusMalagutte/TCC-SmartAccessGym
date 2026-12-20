package com.mycompany.smartaccessgym.Model.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import com.mycompany.smartaccessgym.Model.persistence.UsuarioDAO;

/**
 *
 * @author jefer
 */
public class DatabaseInitializer {


    public static void inicializar() {
        criarTabelasSAG();
        UsuarioDAO Usu = new UsuarioDAO();
        Usu.cadastrarAdminPadrao();
    }

    private static void criarTabelasSAG() {
        
        String sqlUsuario = "CREATE TABLE IF NOT EXISTS Usuario ("
                + "idUsuario INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nome TEXT NOT NULL, "
                + "email TEXT NOT NULL UNIQUE, "
                + "telefone TEXT NOT NULL, "
                + "endereco TEXT NOT NULL, "
                + "cpf TEXT NOT NULL UNIQUE, "
                + "dataNascimento TEXT NOT NULL, "
                + "cargo TEXT NOT NULL, "
                + "senha TEXT NOT NULL, "
                + "ativo INTEGER NOT NULL DEFAULT 1);";

        String sqlAluno = "CREATE TABLE IF NOT EXISTS Aluno ("
                + "idAluno INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nome TEXT NOT NULL, "
                + "telefone TEXT NOT NULL, "
                + "email TEXT NOT NULL UNIQUE, "
                + "endereco TEXT NOT NULL, "
                + "cpf TEXT NOT NULL UNIQUE, "
                + "dataNascimento TEXT NOT NULL, "
                + "senha TEXT NOT NULL);";

        String sqlPlano = "CREATE TABLE IF NOT EXISTS Plano ("
                + "idPlano INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nome TEXT NOT NULL DEFAULT '', "
                + "valor REAL NOT NULL, "
                + "descricao TEXT NOT NULL, "
                + "frequencia INTEGER NOT NULL);";

        String sqlMatricula = "CREATE TABLE IF NOT EXISTS Matricula ("
                + "idMatricula INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "idAluno INTEGER NOT NULL, "
                + "idPlano INTEGER NOT NULL, "
                + "TAG_Rfid TEXT NOT NULL UNIQUE, "
                + "status TEXT NOT NULL, "
                + "FOREIGN KEY (idAluno) REFERENCES Aluno (idAluno), "
                + "FOREIGN KEY (idPlano) REFERENCES Plano (idPlano));";

        String sqlPagamento = "CREATE TABLE IF NOT EXISTS Pagamento ("
                + "idPagamento INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "idMatricula INTEGER NOT NULL, "
                + "idUsuario INTEGER NOT NULL, "
                + "dataVencimento TEXT NOT NULL, "
                + "dataPagamento TEXT, "
                + "valor REAL NOT NULL, "
                + "status TEXT NOT NULL, "
                + "FOREIGN KEY (idMatricula) REFERENCES Matricula (idMatricula), "
                + "FOREIGN KEY (idUsuario) REFERENCES Usuario (idUsuario));";

        String sqlRegistroFrequencia = "CREATE TABLE IF NOT EXISTS registroFrequencia ("
                + "idRegistroFrequencia INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "idMatricula INTEGER NOT NULL, "
                + "data TEXT NOT NULL, "
                + "hora TEXT NOT NULL, "
                + "tipo TEXT NOT NULL, "
                + "FOREIGN KEY (idMatricula) REFERENCES Matricula (idMatricula));";


        String sqlLiberacaoCatraca = "CREATE TABLE IF NOT EXISTS LiberacaoCatraca ("
                + "idLiberacao INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "idUsuario INTEGER NOT NULL, "
                + "dataHora TEXT NOT NULL, "
                + "FOREIGN KEY (idUsuario) REFERENCES Usuario (idUsuario));";

        executar(sqlUsuario);
        executar(sqlAluno);
        executar(sqlPlano);
        executar(sqlMatricula);
        executar(sqlPagamento);
        executar(sqlRegistroFrequencia);
        executar(sqlLiberacaoCatraca);

        // Bancos criados por versões anteriores não têm estas colunas
        adicionarColunaSeNaoExiste("Usuario", "ativo", "INTEGER NOT NULL DEFAULT 1");
        adicionarColunaSeNaoExiste("Plano", "nome", "TEXT NOT NULL DEFAULT ''");
    }

    private static void adicionarColunaSeNaoExiste(String tabela, String coluna, String definicao) {
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement("PRAGMA table_info(" + tabela + ")");
             java.sql.ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                if (coluna.equalsIgnoreCase(rs.getString("name"))) {
                    return;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }
        executar("ALTER TABLE " + tabela + " ADD COLUMN " + coluna + " " + definicao);
    }

    private static void executar(String sql) {
        try (Connection conn = conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.execute();
        } catch (SQLException e) {
            System.err.println("Erro ao criar estrutura do banco.");
            e.printStackTrace();
        }
    }


    private static final String URL = "jdbc:sqlite:smartaccessgym.db";

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}