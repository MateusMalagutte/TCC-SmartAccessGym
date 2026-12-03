package com.mycompany.smartaccessgym.View;

import com.mycompany.smartaccessgym.Controller.AlunoController;
import com.mycompany.smartaccessgym.Model.Aluno;
import com.mycompany.smartaccessgym.Model.Elements.Icons;
import com.mycompany.smartaccessgym.Model.Elements.LabeledIconField;
import com.mycompany.smartaccessgym.Model.Elements.Sidebar;
import com.mycompany.smartaccessgym.Model.Elements.UiEffects;
import com.mycompany.smartaccessgym.Model.Usuario;
import java.util.List;
import java.util.Set;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Tela "Alunos": lista com busca por nome ou ID, cadastro de novos alunos com seus dados,
 * edição e exclusão (alunos sem matrícula).
 */
public class AlunosView extends PaginaBase {

    private final AlunoController controller = new AlunoController();

    private final TextField buscaField = new TextField();
    private final Button novoButton = botao("Novo aluno", "toggle-button");
    private final StackPane area = new StackPane();
    private final HBox barraBusca;

    private final Label tituloForm = new Label("Novo aluno");
    private final LabeledIconField nomeField = new LabeledIconField("Nome Completo", "Digite o nome completo", Icons.PERSON);
    private final LabeledIconField nascimentoField = new LabeledIconField("Data de nascimento", "dd/mm/aaaa", Icons.CALENDAR);
    private final LabeledIconField enderecoField = new LabeledIconField("Endereço", "Digite o endereço", Icons.PIN);
    private final LabeledIconField cpfField = new LabeledIconField("CPF", "000.000.000-00", Icons.ID_CARD);
    private final LabeledIconField telefoneField = new LabeledIconField("Telefone", "(00) 00000-0000", Icons.PHONE);
    private final LabeledIconField emailField = new LabeledIconField("Email", "email@exemplo.com", Icons.EMAIL);
    private final Button salvarButton = new Button("Salvar", Icons.of(Icons.CHECK, 16, "#0a2a0a"));
    private final Button excluirButton = botao("Excluir", "danger-button");
    private final Button voltarButton = botao("Voltar", "secondary-button");

    private final VBox formulario;
    private final VBox listaBox = new VBox(10);
    private final ScrollPane listaScroll = new ScrollPane(listaBox);

    private Aluno emEdicao;

    public AlunosView(Usuario usuario) {
        super(usuario, Sidebar.ALUNOS);

        formulario = construirFormulario();
        listaScroll.setFitToWidth(true);
        listaScroll.getStyleClass().add("transparent-scroll");
        listaBox.setPadding(new Insets(4));

        // Busca por nome ou ID; atualiza a lista enquanto digita
        buscaField.setPromptText("Nome ou ID");
        buscaField.getStyleClass().add("field-input");
        HBox.setHgrow(buscaField, Priority.ALWAYS);
        buscaField.textProperty().addListener((obs, antigo, novo) -> recarregarLista());

        barraBusca = new HBox(12, new StackPane(Icons.of(Icons.SEARCH, 22, "#111827")), buscaField);
        barraBusca.setAlignment(Pos.CENTER_LEFT);
        barraBusca.setPadding(new Insets(8, 14, 8, 14));
        barraBusca.getStyleClass().add("field-box");
        HBox.setHgrow(barraBusca, Priority.ALWAYS);

        novoButton.setOnAction(e -> abrirFormulario(null));

        Label titulo = new Label("Alunos");
        titulo.getStyleClass().add("section-title");

        HBox topo = new HBox(14, barraBusca, novoButton);
        topo.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(20, titulo, topo, area);
        card.getStyleClass().add("form-card");
        card.setPadding(new Insets(36, 44, 36, 44));
        VBox.setVgrow(area, Priority.ALWAYS);

        definirConteudo(card);
        abrirLista();
    }

    private VBox construirFormulario() {
        tituloForm.getStyleClass().add("subsection-title");

        GridPane grid = new GridPane();
        grid.setHgap(60);
        grid.setVgap(24);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(c1, c2);

        grid.add(nomeField, 0, 0);
        grid.add(nascimentoField, 1, 0);
        grid.add(enderecoField, 0, 1);
        grid.add(cpfField, 1, 1);
        grid.add(telefoneField, 0, 2);
        grid.add(emailField, 1, 2);

        salvarButton.getStyleClass().add("confirm-button");
        salvarButton.setContentDisplay(ContentDisplay.LEFT);
        salvarButton.setGraphicTextGap(10);
        salvarButton.setOnAction(e -> salvar());
        UiEffects.bindPressed(salvarButton, "confirm-button-pressed");

        excluirButton.setOnAction(e -> excluir());
        voltarButton.setOnAction(e -> abrirLista());

        Label espaco = new Label();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox botoes = new HBox(14, voltarButton, espaco, excluirButton, salvarButton);
        botoes.setAlignment(Pos.CENTER_LEFT);

        ScrollPane rolagem = new ScrollPane(new VBox(22, tituloForm, grid, botoes));
        rolagem.setFitToWidth(true);
        rolagem.getStyleClass().add("transparent-scroll");
        return new VBox(rolagem);
    }

    // ===================== NAVEGAÇÃO INTERNA =====================

    /** aluno == null: cadastro de novo aluno; senão, edição dos dados do aluno informado. */
    private void abrirFormulario(Aluno aluno) {
        emEdicao = aluno;
        if (aluno == null) {
            tituloForm.setText("Novo aluno");
            nomeField.setText("");
            nascimentoField.setText("");
            enderecoField.setText("");
            cpfField.setText("");
            telefoneField.setText("");
            emailField.setText("");
            salvarButton.setText("Cadastrar");
        } else {
            tituloForm.setText("Aluno #" + aluno.getIdAluno());
            nomeField.setText(aluno.getNome());
            nascimentoField.setText(AlunoController.paraDataBr(aluno.getDataNascimento()));
            enderecoField.setText(aluno.getEndereco());
            cpfField.setText(aluno.getCpf());
            telefoneField.setText(aluno.getTelefone());
            emailField.setText(aluno.getEmail());
            salvarButton.setText("Salvar");
        }
        excluirButton.setVisible(aluno != null);
        excluirButton.setManaged(aluno != null);
        barraBusca.setDisable(true);
        novoButton.setDisable(true);
        area.getChildren().setAll(formulario);
    }

    private void abrirLista() {
        emEdicao = null;
        barraBusca.setDisable(false);
        novoButton.setDisable(false);
        recarregarLista();
        area.getChildren().setAll(listaScroll);
    }

    private void recarregarLista() {
        List<Aluno> alunos = controller.pesquisarAlunos(buscaField.getText());
        Set<Integer> comMatricula = controller.alunosComMatriculaAtiva();
        listaBox.getChildren().clear();

        if (alunos.isEmpty()) {
            boolean buscando = buscaField.getText() != null && !buscaField.getText().trim().isEmpty();
            Label vazio = new Label(buscando
                    ? "Nenhum aluno encontrado para essa busca."
                    : "Nenhum aluno cadastrado. Use o botão \"Novo aluno\".");
            vazio.getStyleClass().add("row-sub");
            listaBox.getChildren().add(vazio);
            return;
        }
        for (Aluno a : alunos) {
            listaBox.getChildren().add(linhaAluno(a, comMatricula.contains(a.getIdAluno())));
        }
    }

    private HBox linhaAluno(Aluno a, boolean matriculaAtiva) {
        Label nome = new Label(a.getNome());
        nome.getStyleClass().add("row-title");
        Label detalhes = new Label("ID " + a.getIdAluno() + "  •  " + a.getEmail() + "  •  " + a.getTelefone());
        detalhes.getStyleClass().add("row-sub");

        VBox info = new VBox(4, nome, detalhes);
        HBox.setHgrow(info, Priority.ALWAYS);

        Label situacao = new Label(matriculaAtiva ? "Matrícula ativa" : "Sem matrícula ativa");
        situacao.getStyleClass().add("row-sub");

        Button editar = botao("Editar", "secondary-button");
        editar.setOnAction(e -> abrirFormulario(a));

        HBox linha = new HBox(16, info, situacao, editar);
        linha.setAlignment(Pos.CENTER_LEFT);
        linha.getStyleClass().add("list-row");
        linha.setPadding(new Insets(14, 18, 14, 18));
        return linha;
    }

    // ===================== AÇÕES =====================

    private void salvar() {
        Aluno a = new Aluno();
        a.setNome(nomeField.getValue());
        a.setDataNascimento(nascimentoField.getValue());
        a.setEndereco(enderecoField.getValue());
        a.setCpf(cpfField.getValue());
        a.setTelefone(telefoneField.getValue());
        a.setEmail(emailField.getValue());
        if (emEdicao != null) {
            a.setIdAluno(emEdicao.getIdAluno());
        }

        boolean edicao = emEdicao != null;
        switch (controller.salvarAluno(a)) {
            case AlunoController.SUCESSO:
                alerta(Alert.AlertType.INFORMATION,
                        edicao ? "Aluno atualizado" : "Aluno cadastrado com sucesso", "Dados salvos no sistema.");
                if (!edicao) {
                    buscaField.setText("");
                }
                abrirLista();
                break;
            case AlunoController.CAMPO_VAZIO:
                alerta(Alert.AlertType.ERROR, "Campo obrigatório vazio", "Preencha todos os campos.");
                break;
            case AlunoController.EMAIL_INVALIDO:
                alerta(Alert.AlertType.ERROR, "Email inválido", "Insira um email válido.");
                break;
            case AlunoController.EMAIL_DUPLICADO:
                alerta(Alert.AlertType.ERROR, "Email já cadastrado",
                        "Email já cadastrado no sistema - insira um email diferente.");
                break;
            case AlunoController.CPF_INVALIDO:
                alerta(Alert.AlertType.ERROR, "CPF inválido", "O CPF deve ter 11 dígitos.");
                break;
            case AlunoController.CPF_DUPLICADO:
                alerta(Alert.AlertType.ERROR, "CPF já cadastrado", "Já existe um aluno com esse CPF.");
                break;
            case AlunoController.DATA_INVALIDA:
                alerta(Alert.AlertType.ERROR, "Data de nascimento inválida",
                        "Use o formato dd/mm/aaaa, ex.: 21/07/2008.");
                break;
            case AlunoController.NAO_ENCONTRADO:
                alerta(Alert.AlertType.ERROR, "Aluno não encontrado", "A lista será recarregada.");
                abrirLista();
                break;
            default:
                alerta(Alert.AlertType.ERROR, "Erro ao salvar",
                        "Tente novamente ou contate o administrador do sistema.");
        }
    }

    private void excluir() {
        if (emEdicao == null) {
            return;
        }
        if (!confirmar("Excluir " + emEdicao.getNome() + "?",
                "Os dados do aluno serão removidos. Esta ação não pode ser desfeita.")) {
            return;
        }
        switch (controller.excluirAluno(emEdicao.getIdAluno())) {
            case AlunoController.SUCESSO:
            case AlunoController.NAO_ENCONTRADO:
                abrirLista();
                break;
            case AlunoController.COM_MATRICULA:
                alerta(Alert.AlertType.ERROR, "Aluno com matrícula",
                        "Este aluno possui matrículas registradas e não pode ser excluído.");
                break;
            default:
                alerta(Alert.AlertType.ERROR, "Erro ao excluir",
                        "Tente novamente ou contate o administrador do sistema.");
        }
    }
}
