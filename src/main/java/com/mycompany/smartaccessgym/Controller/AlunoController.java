    package com.mycompany.smartaccessgym.Controller;

    import com.mycompany.smartaccessgym.Model.Aluno;
    import com.mycompany.smartaccessgym.Model.persistence.AlunoDAO;
    import java.util.List;

    public class AlunoController {

        private final AlunoDAO alunoDAO;

        public AlunoController() {
            this.alunoDAO = new AlunoDAO();
        }

        // RF02 - Retorna todos os alunos cadastrados, para popular a listagem inicial
        public List<Aluno> consultarAlunos() {
            return alunoDAO.listarTodos();
        }

        // RF02 - Pesquisa alunos pelo nome ou id, usada na barra de busca da tela de Alunos
        public List<Aluno> pesquisarAlunos(String termo) {
            if (termo == null || termo.trim().isEmpty()) {
                return consultarAlunos();
            }
            return alunoDAO.buscarPorNomeOuId(termo.trim());
        }

        // RF02 - Retorna os dados completos de um aluno, para a tela de detalhes/edição
        public Aluno consultarAlunoPorId(int idAluno) {
            return alunoDAO.buscarPorId(idAluno);
        }
    }
