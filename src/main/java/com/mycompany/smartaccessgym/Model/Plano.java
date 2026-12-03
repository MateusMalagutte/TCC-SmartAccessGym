package com.mycompany.smartaccessgym.Model;

/** Plano da academia (tabela Plano). "frequencia" = dias por semana permitidos. */
public class Plano {

    private int idPlano;
    private String nome;
    private String descricao;
    private double valor;
    private int frequencia;

    public Plano() {
    }

    public Plano(int idPlano, String nome, String descricao, double valor, int frequencia) {
        this.idPlano = idPlano;
        this.nome = nome;
        this.descricao = descricao;
        this.valor = valor;
        this.frequencia = frequencia;
    }

    public int getIdPlano() { return idPlano; }
    public void setIdPlano(int idPlano) { this.idPlano = idPlano; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }
    public int getFrequencia() { return frequencia; }
    public void setFrequencia(int frequencia) { this.frequencia = frequencia; }

    /** Nome para exibir; planos antigos (criados antes da coluna "nome") caem em "Plano #id". */
    public String getNomeExibicao() {
        return (nome == null || nome.trim().isEmpty()) ? "Plano #" + idPlano : nome;
    }
}
