package com.mycompany.smartaccessgym.Controller;

import com.mycompany.smartaccessgym.Model.Aluno;
import com.mycompany.smartaccessgym.Model.Matricula;
import com.mycompany.smartaccessgym.Model.Plano;
import com.mycompany.smartaccessgym.Model.Usuario;
import com.mycompany.smartaccessgym.Model.persistence.AlunoDAO;
import com.mycompany.smartaccessgym.Model.persistence.MatriculaDAO;
import com.mycompany.smartaccessgym.Model.persistence.PagamentoDAO;
import com.mycompany.smartaccessgym.Model.persistence.PlanoDAO;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Matricular alunos em planos e cancelar matrículas (tela "Matricular"). */
public class MatriculaController {

    public static final int SUCESSO = 0;
    public static final int ALUNO_NAO_ENCONTRADO = 1;
    public static final int PLANO_NAO_ENCONTRADO = 2;
    public static final int JA_ADQUIRIDO = 3;
    public static final int ERRO = 4;
    public static final int MATRICULA_NAO_ENCONTRADA = 5;
    public static final int JA_CANCELADA = 6;

    private final AlunoDAO alunoDAO = new AlunoDAO();
    private final PlanoDAO planoDAO = new PlanoDAO();
    private final MatriculaDAO matriculaDAO = new MatriculaDAO();
    private final PagamentoDAO pagamentoDAO = new PagamentoDAO();

    /** Número = ID exato do aluno; texto = busca pelo nome. */
    public List<Aluno> localizarAlunos(String termo) {
        List<Aluno> resultado = new ArrayList<>();
        if (termo == null || termo.trim().isEmpty()) {
            return resultado;
        }
        String t = termo.trim();
        if (t.matches("\\d{1,9}")) {
            Aluno a = alunoDAO.buscarPorId(Integer.parseInt(t));
            if (a != null) {
                resultado.add(a);
            }
            return resultado;
        }
        return alunoDAO.buscarPorNomeOuId(t);
    }

    public List<Plano> listarPlanos() {
        return planoDAO.listar();
    }

    /** idPlano -> matrícula ativa do aluno naquele plano. */
    public Map<Integer, Matricula> matriculasAtivasPorPlano(int idAluno) {
        Map<Integer, Matricula> mapa = new HashMap<>();
        for (Matricula m : matriculaDAO.listarPorAluno(idAluno)) {
            if (m.isAtiva()) {
                mapa.put(m.getIdPlano(), m);
            }
        }
        return mapa;
    }

    /** Quantas cobranças pendentes seriam canceladas junto com a matrícula. */
    public int pendentesDaMatricula(int idMatricula) {
        return pagamentoDAO.contarPendentes(idMatricula);
    }

    // Retorno: 0 sucesso | 1 aluno não encontrado | 2 plano não encontrado | 3 já adquirido | 4 erro
    public int adquirir(int idAluno, int idPlano, Usuario usuario) {
        if (alunoDAO.buscarPorId(idAluno) == null) {
            return ALUNO_NAO_ENCONTRADO;
        }
        Plano plano = planoDAO.buscarPorId(idPlano);
        if (plano == null) {
            return PLANO_NAO_ENCONTRADO;
        }
        if (matriculasAtivasPorPlano(idAluno).containsKey(idPlano)) {
            return JA_ADQUIRIDO;
        }
        return matriculaDAO.matricular(idAluno, plano, usuario.getIdUsuario()) ? SUCESSO : ERRO;
    }

    // Retorno: 0 sucesso | 4 erro | 5 matrícula não encontrada | 6 já cancelada
    public int cancelar(int idMatricula) {
        Matricula m = matriculaDAO.buscarPorId(idMatricula);
        if (m == null) {
            return MATRICULA_NAO_ENCONTRADA;
        }
        if (!m.isAtiva()) {
            return JA_CANCELADA;
        }
        return matriculaDAO.cancelar(idMatricula) ? SUCESSO : ERRO;
    }
}
