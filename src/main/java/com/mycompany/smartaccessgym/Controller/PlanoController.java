package com.mycompany.smartaccessgym.Controller;

import com.mycompany.smartaccessgym.Model.Plano;
import com.mycompany.smartaccessgym.Model.persistence.PlanoDAO;
import java.util.List;

/** Gestão de planos (RF03): visualizar, criar, editar e apagar. */
public class PlanoController {

    public static final int SUCESSO = 0;
    public static final int CAMPO_VAZIO = 1;
    public static final int VALOR_INVALIDO = 2;
    public static final int FREQUENCIA_INVALIDA = 3;
    public static final int NOME_DUPLICADO = 4;
    public static final int ERRO = 5;
    public static final int NAO_ENCONTRADO = 6;
    public static final int EM_USO = 7;

    private final PlanoDAO planoDAO = new PlanoDAO();

    public List<Plano> listarPlanos() {
        return planoDAO.listar();
    }

    // Retorno: 0 sucesso | 1 campo vazio | 2 valor inválido | 3 frequência inválida
    //          4 nome duplicado | 5 erro ao salvar
    public int cadastrar(String nome, String descricao, String valorTexto, String frequenciaTexto) {
        return salvar(new Plano(), nome, descricao, valorTexto, frequenciaTexto);
    }

    // Mesmos retornos de cadastrar, mais 6 = plano não encontrado
    public int editar(int idPlano, String nome, String descricao, String valorTexto, String frequenciaTexto) {
        if (planoDAO.buscarPorId(idPlano) == null) {
            return NAO_ENCONTRADO;
        }
        Plano plano = new Plano();
        plano.setIdPlano(idPlano);
        return salvar(plano, nome, descricao, valorTexto, frequenciaTexto);
    }

    // Retorno: 0 sucesso | 5 erro | 6 não encontrado | 7 plano com matrículas (não pode apagar)
    public int excluir(int idPlano) {
        if (planoDAO.buscarPorId(idPlano) == null) {
            return NAO_ENCONTRADO;
        }
        if (planoDAO.contarMatriculas(idPlano) > 0) {
            return EM_USO;
        }
        return planoDAO.excluir(idPlano) ? SUCESSO : ERRO;
    }

    private int salvar(Plano plano, String nome, String descricao, String valorTexto, String frequenciaTexto) {
        if (vazio(nome) || vazio(descricao) || vazio(valorTexto) || vazio(frequenciaTexto)) {
            return CAMPO_VAZIO;
        }

        double valor;
        try {
            valor = lerValor(valorTexto);
        } catch (NumberFormatException e) {
            return VALOR_INVALIDO;
        }
        if (valor <= 0) {
            return VALOR_INVALIDO;
        }

        int frequencia;
        try {
            frequencia = Integer.parseInt(frequenciaTexto.trim());
        } catch (NumberFormatException e) {
            return FREQUENCIA_INVALIDA;
        }
        if (frequencia < 1 || frequencia > 7) {
            return FREQUENCIA_INVALIDA;
        }

        plano.setNome(nome.trim());
        plano.setDescricao(descricao.trim());
        plano.setValor(valor);
        plano.setFrequencia(frequencia);

        if (planoDAO.existePorNome(plano.getNome(), plano.getIdPlano())) {
            return NOME_DUPLICADO;
        }

        boolean ok = plano.getIdPlano() == 0 ? planoDAO.cadastrar(plano) : planoDAO.atualizar(plano);
        return ok ? SUCESSO : ERRO;
    }

    /** Aceita "3000", "3000.50", "3000,50" e "3.000,50" (com ou sem "R$"). */
    static double lerValor(String texto) {
        String t = texto.replace("R$", "").trim();
        if (t.contains(",")) {
            t = t.replace(".", "").replace(",", ".");
        }
        return Double.parseDouble(t);
    }

    private boolean vazio(String s) {
        return s == null || s.trim().isEmpty();
    }
}
