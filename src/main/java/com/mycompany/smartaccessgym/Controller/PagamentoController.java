package com.mycompany.smartaccessgym.Controller;

import com.mycompany.smartaccessgym.Model.Aluno;
import com.mycompany.smartaccessgym.Model.Matricula;
import com.mycompany.smartaccessgym.Model.Pagamento;
import com.mycompany.smartaccessgym.Model.Plano;
import com.mycompany.smartaccessgym.Model.Usuario;
import com.mycompany.smartaccessgym.Model.persistence.AlunoDAO;
import com.mycompany.smartaccessgym.Model.persistence.MatriculaDAO;
import com.mycompany.smartaccessgym.Model.persistence.PagamentoDAO;
import com.mycompany.smartaccessgym.Model.persistence.PlanoDAO;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Registro de pagamentos dos planos dos alunos (RF07, tela "Pagamentos"). */
public class PagamentoController {

    public static final int SUCESSO = 0;
    public static final int NAO_ENCONTRADO = 1;
    public static final int JA_PAGO = 2;
    public static final int CANCELADO = 3;
    public static final int NAO_PENDENTE = 4;
    public static final int ERRO = 5;
    public static final int PENDENTE = 6;
    public static final int MATRICULA_INATIVA = 7;
    public static final int JA_EXISTE_PENDENTE = 8;

    private final AlunoDAO alunoDAO = new AlunoDAO();
    private final PlanoDAO planoDAO = new PlanoDAO();
    private final MatriculaDAO matriculaDAO = new MatriculaDAO();
    private final PagamentoDAO pagamentoDAO = new PagamentoDAO();

    public List<Aluno> pesquisarAlunos(String termo) {
        if (termo == null || termo.trim().isEmpty()) {
            return alunoDAO.listarTodos();
        }
        return alunoDAO.buscarPorNomeOuId(termo.trim());
    }

    /** idAluno -> {pendentes, em atraso, total de cobranças}. */
    public Map<Integer, int[]> resumoPorAluno() {
        return pagamentoDAO.resumoPorAluno();
    }

    public List<Matricula> matriculasDoAluno(int idAluno) {
        return matriculaDAO.listarPorAluno(idAluno);
    }

    public Map<Integer, Plano> planosPorId() {
        Map<Integer, Plano> mapa = new HashMap<>();
        for (Plano p : planoDAO.listar()) {
            mapa.put(p.getIdPlano(), p);
        }
        return mapa;
    }

    public List<Pagamento> listarPagamentos(int idMatricula) {
        return pagamentoDAO.listarPorMatricula(idMatricula);
    }

    // Retorno: 0 sucesso | 1 não encontrado | 2 já pago | 3 cancelado | 5 erro
    public int registrarPago(int idPagamento, Usuario usuario) {
        Pagamento p = pagamentoDAO.buscarPorId(idPagamento);
        if (p == null) {
            return NAO_ENCONTRADO;
        }
        if (Pagamento.PAGO.equalsIgnoreCase(p.getStatus())) {
            return JA_PAGO;
        }
        if (Pagamento.CANCELADO.equalsIgnoreCase(p.getStatus())) {
            return CANCELADO;
        }
        return pagamentoDAO.registrarPago(idPagamento, usuario.getIdUsuario()) ? SUCESSO : ERRO;
    }

    // Retorno: 0 sucesso | 1 não encontrado | 4 só cobranças pendentes podem ser canceladas | 5 erro
    public int cancelar(int idPagamento) {
        Pagamento p = pagamentoDAO.buscarPorId(idPagamento);
        if (p == null) {
            return NAO_ENCONTRADO;
        }
        if (!p.isPendente()) {
            return NAO_PENDENTE;
        }
        return pagamentoDAO.cancelar(idPagamento) ? SUCESSO : ERRO;
    }

    // Retorno: 0 sucesso | 1 não encontrado | 6 cobrança pendente (deve ser cancelada) | 5 erro
    public int excluir(int idPagamento) {
        Pagamento p = pagamentoDAO.buscarPorId(idPagamento);
        if (p == null) {
            return NAO_ENCONTRADO;
        }
        if (p.isPendente()) {
            return PENDENTE;
        }
        return pagamentoDAO.excluir(idPagamento) ? SUCESSO : ERRO;
    }

    // Retorno: 0 sucesso | 1 matrícula não encontrada | 7 matrícula inativa | 8 já há pendente | 5 erro
    public int gerarCobranca(int idMatricula, Usuario usuario) {
        Matricula m = matriculaDAO.buscarPorId(idMatricula);
        if (m == null) {
            return NAO_ENCONTRADO;
        }
        if (!m.isAtiva()) {
            return MATRICULA_INATIVA;
        }
        if (pagamentoDAO.contarPendentes(idMatricula) > 0) {
            return JA_EXISTE_PENDENTE;
        }
        return pagamentoDAO.gerarProximaCobranca(idMatricula, usuario.getIdUsuario()) ? SUCESSO : ERRO;
    }
}
