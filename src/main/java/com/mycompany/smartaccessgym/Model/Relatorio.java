package com.mycompany.smartaccessgym.Model;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Dados consolidados da tela de relatórios para um mês de referência. */
public class Relatorio {

    public static class EntradaDia {
        public final String data;   // yyyy-MM-dd
        public final int entradas;

        public EntradaDia(String data, int entradas) {
            this.data = data;
            this.entradas = entradas;
        }
    }

    public static class LinhaPlano {
        public final String plano;
        public final int matriculasAtivas;
        public final double valorMensal;

        public LinhaPlano(String plano, int matriculasAtivas, double valorMensal) {
            this.plano = plano;
            this.matriculasAtivas = matriculasAtivas;
            this.valorMensal = valorMensal;
        }

        public double getReceitaMensal() {
            return matriculasAtivas * valorMensal;
        }
    }

    public static class LinhaInadimplente {
        public final String aluno;
        public final String plano;
        public final String vencimento; // yyyy-MM-dd
        public final double valor;
        public final long diasAtraso;

        public LinhaInadimplente(String aluno, String plano, String vencimento, double valor, long diasAtraso) {
            this.aluno = aluno;
            this.plano = plano;
            this.vencimento = vencimento;
            this.valor = valor;
            this.diasAtraso = diasAtraso;
        }
    }

    public YearMonth mes;
    public int totalAlunos;
    public int matriculasAtivas;
    public double receitaRecebida;
    public double receitaPrevista;
    public int pagamentosEmAtraso;
    public double valorEmAtraso;
    public int totalEntradas;
    public int alunosDistintos;
    public final List<EntradaDia> entradasPorDia = new ArrayList<>();
    public final List<LinhaPlano> planos = new ArrayList<>();
    public final List<LinhaInadimplente> inadimplentes = new ArrayList<>();

    /** Média de entradas por dia do mês (dias do mês inteiro, ou só até hoje se for o mês corrente). */
    public double getMediaEntradasPorDia() {
        YearMonth atual = YearMonth.now();
        int dias = mes.equals(atual) ? java.time.LocalDate.now().getDayOfMonth() : mes.lengthOfMonth();
        return dias == 0 ? 0 : (double) totalEntradas / dias;
    }
}
