package com.mycompany.smartaccessgym.Model;

import java.time.LocalDate;

/**
 * Cobrança/pagamento de uma matrícula (tabela Pagamento).
 * Status gravados no banco: PENDENTE, PAGO ou CANCELADO.
 * "ATRASADO" é apenas uma situação de exibição (PENDENTE com vencimento já passado).
 */
public class Pagamento {

    public static final String PENDENTE = "PENDENTE";
    public static final String PAGO = "PAGO";
    public static final String CANCELADO = "CANCELADO";
    public static final String ATRASADO = "ATRASADO";

    private int idPagamento;
    private int idMatricula;
    private int idUsuario;
    private String dataVencimento;
    private String dataPagamento;
    private double valor;
    private String status;

    public Pagamento() {
    }

    public int getIdPagamento() { return idPagamento; }
    public void setIdPagamento(int idPagamento) { this.idPagamento = idPagamento; }
    public int getIdMatricula() { return idMatricula; }
    public void setIdMatricula(int idMatricula) { this.idMatricula = idMatricula; }
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public String getDataVencimento() { return dataVencimento; }
    public void setDataVencimento(String dataVencimento) { this.dataVencimento = dataVencimento; }
    public String getDataPagamento() { return dataPagamento; }
    public void setDataPagamento(String dataPagamento) { this.dataPagamento = dataPagamento; }
    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isPendente() {
        return PENDENTE.equalsIgnoreCase(status);
    }

    public boolean isAtrasado() {
        if (!isPendente() || dataVencimento == null) {
            return false;
        }
        try {
            return LocalDate.parse(dataVencimento).isBefore(LocalDate.now());
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** PAGO, PENDENTE, ATRASADO ou CANCELADO, para mostrar na tela. */
    public String getStatusExibicao() {
        return isAtrasado() ? ATRASADO : status;
    }
}
