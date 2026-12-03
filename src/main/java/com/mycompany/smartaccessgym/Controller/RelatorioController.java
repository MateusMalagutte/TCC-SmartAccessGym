package com.mycompany.smartaccessgym.Controller;

import com.mycompany.smartaccessgym.Model.Relatorio;
import com.mycompany.smartaccessgym.Model.persistence.RelatorioDAO;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Relatórios gerenciais (somente administrador): financeiro, frequência e planos. */
public class RelatorioController {

    private static final Locale PT_BR = new Locale("pt", "BR");
    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final RelatorioDAO relatorioDAO = new RelatorioDAO();

    public Relatorio gerar(YearMonth mes) throws SQLException {
        return relatorioDAO.gerar(mes);
    }

    /** Meses disponíveis para escolha: do mês atual até 11 meses atrás. */
    public List<YearMonth> mesesDisponiveis() {
        List<YearMonth> meses = new ArrayList<>();
        YearMonth atual = YearMonth.now();
        for (int i = 0; i < 12; i++) {
            meses.add(atual.minusMonths(i));
        }
        return meses;
    }

    public static String moeda(double valor) {
        return NumberFormat.getCurrencyInstance(PT_BR).format(valor);
    }

    public static String dataBr(String iso) {
        try {
            return LocalDate.parse(iso).format(DATA_BR);
        } catch (RuntimeException e) {
            return iso;
        }
    }

    public static String mesBr(YearMonth mes) {
        return String.format("%02d/%d", mes.getMonthValue(), mes.getYear());
    }

    /** CSV com separador ";" e decimais com vírgula, para abrir direto no Excel em português. */
    public String paraCsv(Relatorio r) {
        StringBuilder sb = new StringBuilder();
        sb.append("Relatório SmartAccess GYM;").append(mesBr(r.mes)).append("\n\n");

        sb.append("RESUMO\n");
        linha(sb, "Alunos cadastrados", String.valueOf(r.totalAlunos));
        linha(sb, "Matrículas ativas", String.valueOf(r.matriculasAtivas));
        linha(sb, "Receita recebida no mês", decimal(r.receitaRecebida));
        linha(sb, "Receita prevista no mês", decimal(r.receitaPrevista));
        linha(sb, "Pagamentos em atraso", String.valueOf(r.pagamentosEmAtraso));
        linha(sb, "Valor em atraso", decimal(r.valorEmAtraso));
        linha(sb, "Entradas no mês", String.valueOf(r.totalEntradas));
        linha(sb, "Alunos distintos que frequentaram", String.valueOf(r.alunosDistintos));
        linha(sb, "Média de entradas por dia", decimal(r.getMediaEntradasPorDia()));

        sb.append("\nENTRADAS POR DIA\nData;Entradas\n");
        for (Relatorio.EntradaDia d : r.entradasPorDia) {
            sb.append(dataBr(d.data)).append(';').append(d.entradas).append('\n');
        }

        sb.append("\nMATRÍCULAS POR PLANO\nPlano;Matrículas ativas;Valor do plano;Receita mensal estimada\n");
        for (Relatorio.LinhaPlano p : r.planos) {
            sb.append(texto(p.plano)).append(';').append(p.matriculasAtivas).append(';')
                    .append(decimal(p.valorMensal)).append(';').append(decimal(p.getReceitaMensal())).append('\n');
        }

        sb.append("\nINADIMPLENTES\nAluno;Plano;Vencimento;Valor;Dias em atraso\n");
        for (Relatorio.LinhaInadimplente i : r.inadimplentes) {
            sb.append(texto(i.aluno)).append(';').append(texto(i.plano)).append(';')
                    .append(dataBr(i.vencimento)).append(';').append(decimal(i.valor)).append(';')
                    .append(i.diasAtraso).append('\n');
        }
        return sb.toString();
    }

    private void linha(StringBuilder sb, String rotulo, String valor) {
        sb.append(rotulo).append(';').append(valor).append('\n');
    }

    private String decimal(double v) {
        return String.format(PT_BR, "%.2f", v);
    }

    private String texto(String s) {
        if (s == null) {
            return "";
        }
        return s.contains(";") || s.contains("\"") || s.contains("\n")
                ? "\"" + s.replace("\"", "\"\"") + "\"" : s;
    }
}
