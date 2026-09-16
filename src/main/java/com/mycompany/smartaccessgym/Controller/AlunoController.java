    package com.mycompany.smartaccessgym.Controller;

    import com.mycompany.smartaccessgym.Model.Aluno;
    import com.mycompany.smartaccessgym.Model.persistence.AlunoDAO;
    import java.util.List;
    import at.favre.lib.crypto.bcrypt.BCrypt;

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
        
        
// RF03 - Cadastra um novo aluno
// Retorno: 0 = sucesso | 1 = campo obrigatório vazio | 2 = email inválido
//          3 = email já cadastrado | 4 = cpf já cadastrado | 5 = erro ao salvar
        public int cadastrarAluno(Aluno aluno) {
            if (aluno.getNome() == null || aluno.getNome().trim().isEmpty()
                    || aluno.getTelefone() == null || aluno.getTelefone().trim().isEmpty()
                    || aluno.getEmail() == null || aluno.getEmail().trim().isEmpty()
                    || aluno.getEndereco() == null || aluno.getEndereco().trim().isEmpty()
                    || aluno.getCpf() == null || aluno.getCpf().trim().isEmpty()
                    || aluno.getDataNascimento() == null || aluno.getDataNascimento().trim().isEmpty()
                    || aluno.getSenha() == null || aluno.getSenha().trim().isEmpty()) {
                return 1;
            }

            if (!aluno.getEmail().contains("@")) {
                return 2;
            }

            if (alunoDAO.existePorEmail(aluno.getEmail())) {
                return 3;
            }

            if (alunoDAO.existePorCpf(aluno.getCpf())) {
                return 4;
            }

            String hashSenha = BCrypt.withDefaults().hashToString(12, aluno.getSenha().toCharArray());
            aluno.setSenha(hashSenha);

            boolean sucesso = alunoDAO.cadastrar(aluno);
            return sucesso ? 0 : 5;
        }
        
        // RF04 - Edita os dados de um aluno já cadastrado
// Retorno: 0 = sucesso | 1 = campo obrigatório vazio | 2 = email inválido
//          3 = email já usado por outro aluno | 4 = cpf já usado por outro aluno
//          5 = aluno não encontrado | 6 = erro ao salvar
        public int editarAluno(Aluno aluno) {
            if (aluno.getNome() == null || aluno.getNome().trim().isEmpty()
                    || aluno.getTelefone() == null || aluno.getTelefone().trim().isEmpty()
                    || aluno.getEmail() == null || aluno.getEmail().trim().isEmpty()
                    || aluno.getEndereco() == null || aluno.getEndereco().trim().isEmpty()
                    || aluno.getCpf() == null || aluno.getCpf().trim().isEmpty()
                    || aluno.getDataNascimento() == null || aluno.getDataNascimento().trim().isEmpty()) {
                return 1;
            }

            if (!aluno.getEmail().contains("@")) {
                return 2;
            }

            if (alunoDAO.existePorEmailExcluindo(aluno.getEmail(), aluno.getIdAluno())) {
                return 3;
            }

            if (alunoDAO.existePorCpfExcluindo(aluno.getCpf(), aluno.getIdAluno())) {
                return 4;
            }

            if (alunoDAO.buscarPorId(aluno.getIdAluno()) == null) {
                return 5;
            }

            boolean sucesso = alunoDAO.atualizar(aluno);
            return sucesso ? 0 : 6;
        }
        
    }
