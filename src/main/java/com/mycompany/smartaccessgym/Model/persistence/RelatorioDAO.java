package com.mycompany.smartaccessgym.Model.persistence;

import com.mycompany.smartaccessgym.Model.Relatorio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

/**
 * Consultas da tela de relatórios.
 *
 * Convenções (mesmas do restante do sistema):
 *  - datas no banco em ISO (yyyy-MM-dd), então comparar texto equivale a comparar datas;
 *  - Pagamento.status: "PAGO", "PENDENTE" ou "CANCELADO";
 *  - Matricula.status = "ATIVA"; registroFrequencia.tipo = "ENTRADA".
 */
public class RelatorioDAO {

    public static final String PAGO = "PAGO";
    public static final String CANCELADO = "CANCELADO";

    public Relatorio gerar(YearMonth mes) throws SQLException {
        Relatorio r = new Relatorio();
        r.mes = mes;
        String ini = mes.atDay(1).toString();
        String fim = mes.atEndOfMonth().toString();
        String hoje = LocalDate.now().toString();

        try (Connection conn = DatabaseInitializer.conectar()) {
            r.totalAlunos = inteiro(conn, "SELECT COUNT(*) FROM Aluno");
            r.matriculasAtivas = inteiro(conn,
                    "SELECT COUNT(*) FROM Matricula WHERE status = '" + FrequenciaDAO.STATUS_ATIVA + "'");

            r.receitaRecebida = decimal(conn,
                    "SELECT COALESCE(SUM(valor), 0) FROM Pagamento WHERE status = ? AND dataPagamento BETWEEN ? AND ?",
                    PAGO, ini, fim);
            r.receitaPrevista = decimal(conn,
                    "SELECT COALESCE(SUM(valor), 0) FROM Pagamento WHERE status <> ? AND dataVencimento BETWEEN ? AND ?",
                    CANCELADO, ini, fim);

            // Inadimplência: tudo que venceu antes de hoje e não foi pago (independe do mês escolhido)
            String sqlInad = "SELECT a.nome, p.nome, p.idPlano, pg.dataVencimento, pg.valor "
                    + "FROM Pagamento pg "
                    + "JOIN Matricula m ON m.idMatricula = pg.idMatricula "
                    + "JOIN Aluno a ON a.idAluno = m.idAluno "
                    + "JOIN Plano p ON p.idPlano = m.idPlano "
                    + "WHERE pg.status <> ? AND pg.status <> ? AND pg.dataVencimento < ? "
                    + "ORDER BY pg.dataVencimento";
            try (PreparedStatement stmt = conn.prepareStatement(sqlInad)) {
                stmt.setString(1, PAGO);
                stmt.setString(2, CANCELADO);
                stmt.setString(3, hoje);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        String nomePlano = rs.getString(2);
                        if (nomePlano == null || nomePlano.trim().isEmpty()) {
                            nomePlano = "Plano #" + rs.getInt(3);
                        }
                        String venc = rs.getString(4);
                        double valor = rs.getDouble(5);
                        long atraso = diasEntre(venc, LocalDate.now());
                        r.inadimplentes.add(new Relatorio.LinhaInadimplente(
                                rs.getString(1), nomePlano, venc, valor, atraso));
                        r.valorEmAtraso += valor;
                    }
                }
            }
            r.pagamentosEmAtraso = r.inadimplentes.size();

            // Frequência do mês
            String sqlFreq = "SELECT data, COUNT(*) FROM registroFrequencia "
                    + "WHERE tipo = ? AND data BETWEEN ? AND ? GROUP BY data ORDER BY data";
            try (PreparedStatement stmt = conn.prepareStatement(sqlFreq)) {
                stmt.setString(1, FrequenciaDAO.TIPO_ENTRADA);
                stmt.setString(2, ini);
                stmt.setString(3, fim);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        int qtd = rs.getInt(2);
                        r.entradasPorDia.add(new Relatorio.EntradaDia(rs.getString(1), qtd));
                        r.totalEntradas += qtd;
                    }
                }
            }
            r.alunosDistintos = inteiro(conn,
                    "SELECT COUNT(DISTINCT idMatricula) FROM registroFrequencia WHERE tipo = ? AND data BETWEEN ? AND ?",
                    FrequenciaDAO.TIPO_ENTRADA, ini, fim);

            // Matrículas ativas por plano
            String sqlPlanos = "SELECT p.idPlano, p.nome, p.valor, COUNT(m.idMatricula) "
                    + "FROM Plano p LEFT JOIN Matricula m ON m.idPlano = p.idPlano AND m.status = ? "
                    + "GROUP BY p.idPlano, p.nome, p.valor ORDER BY 4 DESC, p.nome";
            try (PreparedStatement stmt = conn.prepareStatement(sqlPlanos)) {
                stmt.setString(1, FrequenciaDAO.STATUS_ATIVA);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        String nome = rs.getString(2);
                        if (nome == null || nome.trim().isEmpty()) {
                            nome = "Plano #" + rs.getInt(1);
                        }
                        r.planos.add(new Relatorio.LinhaPlano(nome, rs.getInt(4), rs.getDouble(3)));
                    }
                }
            }
        }
        return r;
    }

    private long diasEntre(String isoInicio, LocalDate fim) {
        try {
            return Math.max(0, ChronoUnit.DAYS.between(LocalDate.parse(isoInicio), fim));
        } catch (RuntimeException e) {
            return 0;
        }
    }

    private int inteiro(Connection conn, String sql, String... params) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                stmt.setString(i + 1, params[i]);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private double decimal(Connection conn, String sql, String... params) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                stmt.setString(i + 1, params[i]);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }
}
