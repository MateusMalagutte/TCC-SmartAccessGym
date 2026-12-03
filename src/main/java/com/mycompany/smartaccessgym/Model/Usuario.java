package com.mycompany.smartaccessgym.Model;

public class Usuario {

    private int idUsuario;
    private String nome;
    private String email;
    private String telefone;
    private String endereco;
    private String cpf;
    private String dataNascimento;
    private String cargo;
    private String senha;


    public Usuario() {
    }


    public Usuario(String nome, String email, String telefone,
               String endereco, String cpf, String dataNascimento,
               String cargo, String senha) {
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.endereco = endereco;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
        this.cargo = cargo;
        this.senha = senha;
    }


    public Usuario(int idUsuario, String nome, String email,
               String telefone, String endereco, String cpf,
               String dataNascimento, String cargo, String senha) {
        this.idUsuario = idUsuario;
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.endereco = endereco;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
        this.cargo = cargo;
        this.senha = senha;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(String dataNascimento) {
        this.dataNascimento = dataNascimento;
    }
    
    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public static final String CARGO_ADMIN = "ADMIN";
    public static final String CARGO_RECEPCIONISTA = "RECEPCIONISTA";

    public boolean isAdmin() {
        return CARGO_ADMIN.equalsIgnoreCase(cargo);
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
}
