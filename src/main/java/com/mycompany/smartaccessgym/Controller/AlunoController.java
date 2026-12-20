    package com.mycompany.smartaccessgym.Controller;

    import com.mycompany.smartaccessgym.Model.Aluno;
    import com.mycompany.smartaccessgym.Model.persistence.AlunoDAO;
    import java.security.SecureRandom;
    import java.time.LocalDate;
    import java.time.format.DateTimeFormatter;
    import java.time.format.DateTimeParseException;
    import java.time.format.ResolverStyle;
    import java.util.List;
    import java.util.Set;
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
        
    
        // ===================== TELA "ALUNOS" =====================
        // Códigos de retorno de salvarAluno / excluirAluno
        public static final int SUCESSO = 0;
        public static final int CAMPO_VAZIO = 1;
        public static final int EMAIL_INVALIDO = 2;
        public static final int EMAIL_DUPLICADO = 3;
        public static final int CPF_DUPLICADO = 4;
        public static final int ERRO = 5;
        public static final int CPF_INVALIDO = 6;
        public static final int DATA_INVALIDA = 7;
        public static final int NAO_ENCONTRADO = 8;
        public static final int COM_MATRICULA = 9;

        private static final DateTimeFormatter BR = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                .withResolverStyle(ResolverStyle.STRICT);

        // Ids dos alunos com matrícula ativa (indicador na listagem)
        public Set<Integer> alunosComMatriculaAtiva() {
            return alunoDAO.idsComMatriculaAtiva();
        }

        // Cadastra (idAluno == 0) ou atualiza um aluno. A data de nascimento vem como dd/MM/aaaa
        // (como digitada) e é gravada em ISO. Alunos novos recebem uma senha aleatória (só existe por
        // exigência da tabela; o aluno entra pela catraca, não pelo sistema).
        // Retorno: 0 sucesso | 1 campo vazio | 2 email inválido | 3 email já cadastrado | 4 cpf já cadastrado
        //          5 erro ao salvar | 6 cpf inválido | 7 data inválida | 8 aluno não encontrado
        public int salvarAluno(Aluno aluno) {
            if (vazio(aluno.getNome()) || vazio(aluno.getTelefone()) || vazio(aluno.getEmail())
                    || vazio(aluno.getEndereco()) || vazio(aluno.getCpf()) || vazio(aluno.getDataNascimento())) {
                return CAMPO_VAZIO;
            }

            String email = aluno.getEmail().trim();
            if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                return EMAIL_INVALIDO;
            }

            String digitos = aluno.getCpf().replaceAll("\\D", "");
            if (digitos.length() != 11) {
                return CPF_INVALIDO;
            }

            LocalDate nascimento;
            try {
                nascimento = LocalDate.parse(aluno.getDataNascimento().trim(), BR);
            } catch (DateTimeParseException e) {
                return DATA_INVALIDA;
            }
            if (nascimento.isAfter(LocalDate.now())) {
                return DATA_INVALIDA;
            }

            aluno.setNome(aluno.getNome().trim());
            aluno.setEmail(email);
            aluno.setTelefone(aluno.getTelefone().trim());
            aluno.setEndereco(aluno.getEndereco().trim());
            aluno.setCpf(digitos.substring(0, 3) + "." + digitos.substring(3, 6) + "."
                    + digitos.substring(6, 9) + "-" + digitos.substring(9));
            aluno.setDataNascimento(nascimento.toString());

            boolean novo = aluno.getIdAluno() == 0;
            if (!novo && alunoDAO.buscarPorId(aluno.getIdAluno()) == null) {
                return NAO_ENCONTRADO;
            }
            if (alunoDAO.existePorEmailExcluindo(aluno.getEmail(), aluno.getIdAluno())) {
                return EMAIL_DUPLICADO;
            }
            if (alunoDAO.existePorCpfExcluindo(aluno.getCpf(), aluno.getIdAluno())) {
                return CPF_DUPLICADO;
            }

            if (novo) {
                aluno.setSenha(BCrypt.withDefaults().hashToString(12, senhaAleatoria().toCharArray()));
                return alunoDAO.cadastrar(aluno) ? SUCESSO : ERRO;
            }
            return alunoDAO.atualizar(aluno) ? SUCESSO : ERRO;
        }

        // Retorno: 0 sucesso | 5 erro | 8 não encontrado | 9 aluno tem matrículas (não pode excluir)
        public int excluirAluno(int idAluno) {
            if (alunoDAO.buscarPorId(idAluno) == null) {
                return NAO_ENCONTRADO;
            }
            if (alunoDAO.contarMatriculas(idAluno) > 0) {
                return COM_MATRICULA;
            }
            return alunoDAO.excluir(idAluno) ? SUCESSO : ERRO;
        }

        /** ISO (yyyy-MM-dd) -> dd/MM/aaaa; devolve o texto original se já estiver em outro formato. */
        public static String paraDataBr(String data) {
            try {
                return LocalDate.parse(data).format(BR);
            } catch (DateTimeParseException | NullPointerException e) {
                return data == null ? "" : data;
            }
        }

        private String senhaAleatoria() {
            String alfabeto = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
            SecureRandom r = new SecureRandom();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 12; i++) {
                sb.append(alfabeto.charAt(r.nextInt(alfabeto.length())));
            }
            return sb.toString();
        }

        private boolean vazio(String s) {
            return s == null || s.trim().isEmpty();
        }

    }
