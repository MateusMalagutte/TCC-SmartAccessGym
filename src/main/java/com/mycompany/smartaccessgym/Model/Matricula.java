package com.mycompany.smartaccessgym.Model;

/** Matrícula de um aluno em um plano (tabela Matricula). */
public class Matricula {

    public static final String STATUS_ATIVA = "ATIVA";
    public static final String STATUS_CANCELADA = "CANCELADA";

    private int idMatricula;
    private int idAluno;
    private int idPlano;
    private String tagRfid;
    private String status;

    public Matricula() {
    }

    public Matricula(int idMatricula, int idAluno, int idPlano, String tagRfid, String status) {
        this.idMatricula = idMatricula;
        this.idAluno = idAluno;
        this.idPlano = idPlano;
        this.tagRfid = tagRfid;
        this.status = status;
    }

    public int getIdMatricula() { return idMatricula; }
    public void setIdMatricula(int idMatricula) { this.idMatricula = idMatricula; }
    public int getIdAluno() { return idAluno; }
    public void setIdAluno(int idAluno) { this.idAluno = idAluno; }
    public int getIdPlano() { return idPlano; }
    public void setIdPlano(int idPlano) { this.idPlano = idPlano; }
    public String getTagRfid() { return tagRfid; }
    public void setTagRfid(String tagRfid) { this.tagRfid = tagRfid; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isAtiva() {
        return STATUS_ATIVA.equalsIgnoreCase(status);
    }
}
