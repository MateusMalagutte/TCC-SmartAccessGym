package com.mycompany.smartaccessgym.View;

import com.mycompany.smartaccessgym.Controller.FuncionarioController;
import com.mycompany.smartaccessgym.Model.Elements.Icons;
import com.mycompany.smartaccessgym.Model.Elements.LabeledIconField;
import com.mycompany.smartaccessgym.Model.Elements.Sidebar;
import com.mycompany.smartaccessgym.Model.Elements.UiEffects;
import com.mycompany.smartaccessgym.Model.Usuario;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Tela "Funcionários" (administrador): cadastrar, editar, definir cargo e remover funcionários.
 * Duas abas: "Novo funcionário" e "Funcionários cadastrados".
 */
public class FuncionariosView extends PaginaBase {

    private final FuncionarioController controller = new FuncionarioController();

    private final Button abaNovo = botao("Novo funcionário", "toggle-button");
    private final Button abaLista = botao("Funcionários cadastrados", "toggle-button");
    private final StackPane area = new StackPane();

    private final Label tituloForm = new Label("Novo funcionário");
    private final LabeledIconField nomeField = new LabeledIconField("Nome Completo", "Digite o nome completo", Icons.PERSON);
    private final LabeledIconField nascimentoField = new LabeledIconField("Data de nascimento", "dd/mm/aaaa", Icons.CALENDAR);
    private final LabeledIconField enderecoField = new LabeledIconField("Endereço", "Digite o endereço", Icons.PIN);
    private final LabeledIconField cpfField = new LabeledIconField("CPF", "000.000.000-00", Icons.ID_CARD);
    private final LabeledIconField telefoneField = new LabeledIconField("Telefone", "(00) 00000-0000", Icons.PHONE);
    private final LabeledIconField emailField = new LabeledIconField("Email", "email@exemplo.com", Icons.EMAIL);
    private final LabeledIconField senhaField = new LabeledIconField("Senha", "Mínimo 6 caracteres", Icons.LOCK, true);
    private final ComboBox<String> cargoBox = new ComboBox<>(
            FXCollections.observableArrayList(Usuario.CARGO_RECEPCIONISTA, Usuario.CARGO_ADMIN));
    private final Button salvarButton = new Button("Cadastrar", Icons.of(Icons.CHECK, 16, "#0a2a0a"));
    private final Button cancelarEdicao = botao("Cancelar edição", "secondary-button");

    private final VBox formulario;
    private final VBox listaBox = new VBox(12);
    private final ScrollPane listaScroll = new ScrollPane(listaBox);

    private Usuario emEdicao;

    public FuncionariosView(Usuario usuario) {
        super(usuario, Sidebar.FUNCIONARIOS);

        formulario = construirFormulario();
        listaScroll.setFitToWidth(true);
        listaScroll.getStyleClass().add("transparent-scroll");
        listaBox.setPadding(new Insets(4));

        abaNovo.setOnAction(e -> abrirFormulario(null));
        abaLista.setOnAction(e -> abrirLista());

        Label titulo = new Label("Funcionários");
        titulo.getStyleClass().add("section-title");

        HBox abas = new HBox(10, abaNovo, abaLista);
        abas.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(20, titulo, abas, area);
        card.getStyleClass().add("form-card");
        card.setPadding(new Insets(36, 44, 36, 44));
        VBox.setVgrow(area, Priority.ALWAYS);

        definirConteudo(card);
        abrirLista();
    }

    private VBox construirFormulario() {
        tituloForm.getStyleClass().add("subsection-title");

        cargoBox.setValue(Usuario.CARGO_RECEPCIONISTA);
        cargoBox.setMaxWidth(Double.MAX_VALUE);
        cargoBox.getStyleClass().add("combo-field");
        Label cargoLabel = new Label("Cargo");
        cargoLabel.getStyleClass().add("field-label");
        VBox cargoCampo = new VBox(8, cargoLabel, cargoBox);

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
        grid.add(cargoCampo, 0, 3);
        grid.add(senhaField, 1, 3);

        salvarButton.getStyleClass().add("confirm-button");
        salvarButton.setContentDisplay(ContentDisplay.LEFT);
        salvarButton.setGraphicTextGap(10);
        salvarButton.setOnAction(e -> salvar());
        UiEffects.bindPressed(salvarButton, "confirm-button-pressed");
        cancelarEdicao.setOnAction(e -> abrirFormulario(null));

        HBox botoes = new HBox(14, cancelarEdicao, salvarButton);
        botoes.setAlignment(Pos.CENTER_RIGHT);

        ScrollPane rolagem = new ScrollPane(new VBox(22, tituloForm, grid, botoes));
        rolagem.setFitToWidth(true);
        rolagem.getStyleClass().add("transparent-scroll");
        return new VBox(rolagem);
    }

    // ===================== ABAS =====================

    private void abrirFormulario(Usuario funcionario) {
        emEdicao = funcionario;
        if (funcionario == null) {
            tituloForm.setText("Novo funcionário");
            nomeField.setText("");
            nascimentoField.setText("");
            enderecoField.setText("");
            cpfField.setText("");
            telefoneField.setText("");
            emailField.setText("");
            cargoBox.setValue(Usuario.CARGO_RECEPCIONISTA);
            senhaField.getTextField().setPromptText("Mínimo 6 caracteres");
            salvarButton.setText("Cadastrar");
        } else {
            tituloForm.setText("Editar funcionário");
            nomeField.setText(funcionario.getNome());
            nascimentoField.setText(FuncionarioController.paraDataBr(funcionario.getDataNascimento()));
            enderecoField.setText(funcionario.getEndereco());
            cpfField.setText(funcionario.getCpf());
            telefoneField.setText(funcionario.getTelefone());
            emailField.setText(funcionario.getEmail());
            cargoBox.setValue(funcionario.getCargo());
            senhaField.getTextField().setPromptText("Deixe em branco para manter a atual");
            salvarButton.setText("Salvar");
        }
        senhaField.setText("");
        cancelarEdicao.setVisible(funcionario != null);
        cancelarEdicao.setManaged(funcionario != null);
        marcarAba(abaNovo);
        area.getChildren().setAll(formulario);
    }

    private void abrirLista() {
        emEdicao = null;
        recarregarLista();
        marcarAba(abaLista);
        area.getChildren().setAll(listaScroll);
    }

    private void marcarAba(Button ativa) {
        abaNovo.getStyleClass().remove("toggle-button-active");
        abaLista.getStyleClass().remove("toggle-button-active");
        ativa.getStyleClass().add("toggle-button-active");
    }

    private void recarregarLista() {
        List<Usuario> funcionarios = controller.listarFuncionarios();
        listaBox.getChildren().clear();

        if (funcionarios.isEmpty()) {
            Label vazio = new Label("Nenhum funcionário cadastrado.");
            vazio.getStyleClass().add("row-sub");
            listaBox.getChildren().add(vazio);
            return;
        }
        for (Usuario f : funcionarios) {
            listaBox.getChildren().add(linhaFuncionario(f));
        }
    }

    private HBox linhaFuncionario(Usuario f) {
        boolean eVoce = f.getIdUsuario() == usuario.getIdUsuario();

        Label nome = new Label(f.getNome() + (eVoce ? "  (você)" : ""));
        nome.getStyleClass().add("row-title");
        Label detalhes = new Label(f.getCargo() + "  •  " + f.getEmail() + "  •  " + f.getTelefone());
        detalhes.getStyleClass().add("row-sub");

        VBox info = new VBox(4, nome, detalhes);
        HBox.setHgrow(info, Priority.ALWAYS);

        Button editar = botao("Editar", "secondary-button");
        editar.setOnAction(e -> abrirFormulario(f));
        Button remover = botao("Remover", "danger-button");
        remover.setDisable(eVoce);
        remover.setOnAction(e -> remover(f));

        HBox linha = new HBox(16, info, editar, remover);
        linha.setAlignment(Pos.CENTER_LEFT);
        linha.getStyleClass().add("list-row");
        linha.setPadding(new Insets(14, 18, 14, 18));
        return linha;
    }

    // ===================== AÇÕES =====================

    private void salvar() {
        Usuario u = new Usuario(nomeField.getValue(), emailField.getValue(), telefoneField.getValue(),
                enderecoField.getValue(), cpfField.getValue(), nascimentoField.getValue(),
                cargoBox.getValue(), null);

        boolean edicao = emEdicao != null;
        int r;
        if (edicao) {
            u.setIdUsuario(emEdicao.getIdUsuario());
            r = controller.editar(usuario, u, senhaField.getValue());
        } else {
            r = controller.cadastrar(u, senhaField.getValue());
        }

        switch (r) {
            case FuncionarioController.SUCESSO:
                if (edicao && u.getIdUsuario() == usuario.getIdUsuario()) {
                    // editou a si mesmo: mantém nome/senha da sessão em dia (usados na liberação da catraca)
                    controller.sincronizar(usuario);
                    sidebar.setUserName(usuario.getNome());
                }
                alerta(Alert.AlertType.INFORMATION, edicao ? "Funcionário atualizado" : "Funcionário cadastrado",
                        "Dados salvos no sistema.");
                abrirLista();
                break;
            case FuncionarioController.CAMPO_VAZIO:
                alerta(Alert.AlertType.ERROR, "Campo obrigatório vazio", "Preencha todos os campos.");
                break;
            case FuncionarioController.EMAIL_INVALIDO:
                alerta(Alert.AlertType.ERROR, "Email inválido", "Insira um email válido.");
                break;
            case FuncionarioController.EMAIL_DUPLICADO:
                alerta(Alert.AlertType.ERROR, "Email já cadastrado",
                        "Esse email já pertence a outro funcionário (ativo ou removido).");
                break;
            case FuncionarioController.CPF_INVALIDO:
                alerta(Alert.AlertType.ERROR, "CPF inválido", "O CPF deve ter 11 dígitos.");
                break;
            case FuncionarioController.CPF_DUPLICADO:
                alerta(Alert.AlertType.ERROR, "CPF já cadastrado",
                        "Esse CPF já pertence a outro funcionário (ativo ou removido).");
                break;
            case FuncionarioController.DATA_INVALIDA:
                alerta(Alert.AlertType.ERROR, "Data de nascimento inválida", "Use o formato dd/mm/aaaa, ex.: 21/07/2008.");
                break;
            case FuncionarioController.CARGO_INVALIDO:
                alerta(Alert.AlertType.ERROR, "Cargo inválido", "Escolha RECEPCIONISTA ou ADMIN.");
                break;
            case FuncionarioController.SENHA_CURTA:
                alerta(Alert.AlertType.ERROR, "Senha muito curta",
                        "A senha deve ter pelo menos " + FuncionarioController.TAMANHO_MIN_SENHA + " caracteres.");
                break;
            case FuncionarioController.ULTIMO_ADMIN:
                alerta(Alert.AlertType.ERROR, "Último administrador",
                        "O sistema precisa de pelo menos um administrador.");
                break;
            case FuncionarioController.PROPRIO_USUARIO:
                alerta(Alert.AlertType.ERROR, "Operação não permitida",
                        "Você não pode retirar o seu próprio cargo de administrador.");
                break;
            case FuncionarioController.NAO_ENCONTRADO:
                alerta(Alert.AlertType.ERROR, "Funcionário não encontrado", "A lista será recarregada.");
                abrirLista();
                break;
            default:
                alerta(Alert.AlertType.ERROR, "Erro ao salvar",
                        "Tente novamente ou contate o administrador do sistema.");
        }
    }

    private void remover(Usuario f) {
        if (!confirmar("Remover " + f.getNome() + "?",
                "O funcionário perde o acesso ao sistema. O histórico de pagamentos e liberações é mantido.")) {
            return;
        }
        switch (controller.remover(usuario, f.getIdUsuario())) {
            case FuncionarioController.SUCESSO:
            case FuncionarioController.NAO_ENCONTRADO:
                recarregarLista();
                break;
            case FuncionarioController.ULTIMO_ADMIN:
                alerta(Alert.AlertType.ERROR, "Último administrador",
                        "O sistema precisa de pelo menos um administrador.");
                break;
            case FuncionarioController.PROPRIO_USUARIO:
                alerta(Alert.AlertType.ERROR, "Operação não permitida", "Você não pode remover a si mesmo.");
                break;
            default:
                alerta(Alert.AlertType.ERROR, "Erro ao remover",
                        "Tente novamente ou contate o administrador do sistema.");
        }
    }
}
