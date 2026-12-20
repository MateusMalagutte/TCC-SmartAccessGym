package com.mycompany.smartaccessgym.Controller;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.mycompany.smartaccessgym.Model.Usuario;
import com.mycompany.smartaccessgym.Model.persistence.UsuarioDAO;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Gestão de funcionários: cadastrar, editar, definir cargo e remover (somente administrador). */
public class FuncionarioController {

    public static final int SUCESSO = 0;
    public static final int CAMPO_VAZIO = 1;
    public static final int EMAIL_INVALIDO = 2;
    public static final int EMAIL_DUPLICADO = 3;
    public static final int CPF_INVALIDO = 4;
    public static final int CPF_DUPLICADO = 5;
    public static final int DATA_INVALIDA = 6;
    public static final int CARGO_INVALIDO = 7;
    public static final int SENHA_CURTA = 8;
    public static final int NAO_ENCONTRADO = 9;
    public static final int ERRO = 10;
    public static final int ULTIMO_ADMIN = 11;
    public static final int PROPRIO_USUARIO = 12;

    public static final int TAMANHO_MIN_SENHA = 6;

    private static final DateTimeFormatter BR = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(java.time.format.ResolverStyle.STRICT);

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public List<Usuario> listarFuncionarios() {
        return usuarioDAO.listarAtivos();
    }

    // O objeto traz dataNascimento como dd/MM/aaaa (como digitado); aqui vira ISO no banco.
    // Retorno: 0 sucesso | 1 campo vazio | 2 email inválido | 3 email já cadastrado | 4 cpf inválido
    //          5 cpf já cadastrado | 6 data inválida | 7 cargo inválido | 8 senha curta | 10 erro
    public int cadastrar(Usuario u, String senhaPlana) {
        int erro = validar(u);
        if (erro != SUCESSO) {
            return erro;
        }
        if (senhaPlana == null || senhaPlana.isEmpty()) {
            return CAMPO_VAZIO;
        }
        if (senhaPlana.length() < TAMANHO_MIN_SENHA) {
            return SENHA_CURTA;
        }
        erro = verificarDuplicidade(u);
        if (erro != SUCESSO) {
            return erro;
        }

        u.setSenha(BCrypt.withDefaults().hashToString(12, senhaPlana.toCharArray()));
        return usuarioDAO.cadastrar(u) ? SUCESSO : ERRO;
    }

    // novaSenha vazia = mantém a senha atual. Mesmos retornos de cadastrar, mais
    // 9 não encontrado | 11 deixaria o sistema sem administrador | 12 rebaixar o próprio cargo
    public int editar(Usuario logado, Usuario u, String novaSenha) {
        int erro = validar(u);
        if (erro != SUCESSO) {
            return erro;
        }

        Usuario atual = usuarioDAO.buscarAtivoPorId(u.getIdUsuario());
        if (atual == null) {
            return NAO_ENCONTRADO;
        }

        boolean perdeAdmin = atual.isAdmin() && !Usuario.CARGO_ADMIN.equals(u.getCargo());
        if (perdeAdmin) {
            if (logado != null && logado.getIdUsuario() == u.getIdUsuario()) {
                return PROPRIO_USUARIO;
            }
            if (usuarioDAO.contarAdminsAtivos() <= 1) {
                return ULTIMO_ADMIN;
            }
        }

        String hash = null;
        if (novaSenha != null && !novaSenha.isEmpty()) {
            if (novaSenha.length() < TAMANHO_MIN_SENHA) {
                return SENHA_CURTA;
            }
            hash = BCrypt.withDefaults().hashToString(12, novaSenha.toCharArray());
        }

        erro = verificarDuplicidade(u);
        if (erro != SUCESSO) {
            return erro;
        }
        return usuarioDAO.atualizar(u, hash) ? SUCESSO : ERRO;
    }

    // Retorno: 0 sucesso | 9 não encontrado | 10 erro | 11 último administrador | 12 o próprio usuário
    public int remover(Usuario logado, int idAlvo) {
        if (logado != null && logado.getIdUsuario() == idAlvo) {
            return PROPRIO_USUARIO;
        }
        Usuario alvo = usuarioDAO.buscarAtivoPorId(idAlvo);
        if (alvo == null) {
            return NAO_ENCONTRADO;
        }
        if (alvo.isAdmin() && usuarioDAO.contarAdminsAtivos() <= 1) {
            return ULTIMO_ADMIN;
        }
        return usuarioDAO.desativar(idAlvo) ? SUCESSO : ERRO;
    }

    /** Recarrega do banco os dados do usuário logado (nome, senha...) depois de ele editar a si mesmo. */
    public void sincronizar(Usuario logado) {
        Usuario atual = usuarioDAO.buscarAtivoPorId(logado.getIdUsuario());
        if (atual == null) {
            return;
        }
        logado.setNome(atual.getNome());
        logado.setEmail(atual.getEmail());
        logado.setTelefone(atual.getTelefone());
        logado.setEndereco(atual.getEndereco());
        logado.setCpf(atual.getCpf());
        logado.setDataNascimento(atual.getDataNascimento());
        logado.setCargo(atual.getCargo());
        logado.setSenha(atual.getSenha());
    }

    /** ISO (yyyy-MM-dd) -> dd/MM/aaaa para exibir; devolve o texto original se não for ISO. */
    public static String paraDataBr(String iso) {
        try {
            return LocalDate.parse(iso).format(BR);
        } catch (DateTimeParseException | NullPointerException e) {
            return iso == null ? "" : iso;
        }
    }

    // ---------------------------------------------------------------------

    private int validar(Usuario u) {
        if (vazio(u.getNome()) || vazio(u.getEmail()) || vazio(u.getTelefone())
                || vazio(u.getEndereco()) || vazio(u.getCpf()) || vazio(u.getDataNascimento())) {
            return CAMPO_VAZIO;
        }

        String email = u.getEmail().trim();
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            return EMAIL_INVALIDO;
        }

        String digitos = u.getCpf().replaceAll("\\D", "");
        if (digitos.length() != 11) {
            return CPF_INVALIDO;
        }

        LocalDate nascimento;
        try {
            nascimento = LocalDate.parse(u.getDataNascimento().trim(), BR);
        } catch (DateTimeParseException e) {
            return DATA_INVALIDA;
        }
        if (nascimento.isAfter(LocalDate.now())) {
            return DATA_INVALIDA;
        }

        if (!Usuario.CARGO_ADMIN.equals(u.getCargo()) && !Usuario.CARGO_RECEPCIONISTA.equals(u.getCargo())) {
            return CARGO_INVALIDO;
        }

        u.setNome(u.getNome().trim());
        u.setEmail(email);
        u.setTelefone(u.getTelefone().trim());
        u.setEndereco(u.getEndereco().trim());
        u.setCpf(digitos.substring(0, 3) + "." + digitos.substring(3, 6) + "."
                + digitos.substring(6, 9) + "-" + digitos.substring(9));
        u.setDataNascimento(nascimento.toString());
        return SUCESSO;
    }

    private int verificarDuplicidade(Usuario u) {
        if (usuarioDAO.existePorEmail(u.getEmail(), u.getIdUsuario())) {
            return EMAIL_DUPLICADO;
        }
        if (usuarioDAO.existePorCpf(u.getCpf(), u.getIdUsuario())) {
            return CPF_DUPLICADO;
        }
        return SUCESSO;
    }

    private boolean vazio(String s) {
        return s == null || s.trim().isEmpty();
    }
}
