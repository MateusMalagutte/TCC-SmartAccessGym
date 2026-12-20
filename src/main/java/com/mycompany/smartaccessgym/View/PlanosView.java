package com.mycompany.smartaccessgym.View;

import com.mycompany.smartaccessgym.Controller.PlanoController;
import com.mycompany.smartaccessgym.Controller.RelatorioController;
import com.mycompany.smartaccessgym.Model.Elements.Icons;
import com.mycompany.smartaccessgym.Model.Elements.LabeledIconField;
import com.mycompany.smartaccessgym.Model.Elements.Sidebar;
import com.mycompany.smartaccessgym.Model.Elements.UiEffects;
import com.mycompany.smartaccessgym.Model.Plano;
import com.mycompany.smartaccessgym.Model.Usuario;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Tela "Planos" (administrador): criar, visualizar, editar e apagar os planos da academia.
 * Duas abas, como no protótipo: "Criar" e "Planos existentes".
 */
public class PlanosView extends PaginaBase {

    private final PlanoController controller = new PlanoController();

    private final Button abaCriar = botao("Criar", "toggle-button");
    private final Button abaLista = botao("Planos existentes", "toggle-button");
    private final StackPane area = new StackPane();

    private final Label tituloForm = new Label("Novo plano");
    private final LabeledIconField nomeField =
            new LabeledIconField("Nome", "Ex.: Plano Aeróbico", Icons.BADGE);
    private final TextArea descricaoArea = new TextArea();
    private final LabeledIconField valorField =
            new LabeledIconField("Valor (R$)", "Ex.: 99,90", Icons.DOLLAR);
    private final LabeledIconField frequenciaField =
            new LabeledIconField("Frequência (dias por semana)", "1 a 7", Icons.CALENDAR);
    private final Button salvarButton = new Button("Criar", Icons.of(Icons.CHECK, 16, "#0a2a0a"));
    private final Button cancelarEdicao = botao("Cancelar edição", "secondary-button");

    private final VBox formulario;
    private final VBox listaBox = new VBox(12);
    private final ScrollPane listaScroll = new ScrollPane(listaBox);

    private Plano emEdicao;

    public PlanosView(Usuario usuario) {
        super(usuario, Sidebar.PLANOS);

        formulario = construirFormulario();
        listaScroll.setFitToWidth(true);
        listaScroll.getStyleClass().add("transparent-scroll");
        listaBox.setPadding(new Insets(4));

        abaCriar.setOnAction(e -> abrirFormulario(null));
        abaLista.setOnAction(e -> abrirLista());

        Label titulo = new Label("Planos");
        titulo.getStyleClass().add("section-title");

        HBox abas = new HBox(10, abaCriar, abaLista);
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

        descricaoArea.setPromptText("Descreva o plano (o que está incluso, horários, etc.)");
        descricaoArea.setWrapText(true);
        descricaoArea.setPrefRowCount(5);
        descricaoArea.getStyleClass().add("field-textarea");
        Label descLabel = new Label("Descrição");
        descLabel.getStyleClass().add("field-label");

        HBox linha = new HBox(40, valorField, frequenciaField);
        HBox.setHgrow(valorField, Priority.ALWAYS);
        HBox.setHgrow(frequenciaField, Priority.ALWAYS);

        salvarButton.getStyleClass().add("confirm-button");
        salvarButton.setContentDisplay(ContentDisplay.LEFT);
        salvarButton.setGraphicTextGap(10);
        salvarButton.setOnAction(e -> salvar());
        UiEffects.bindPressed(salvarButton, "confirm-button-pressed");
        cancelarEdicao.setOnAction(e -> abrirFormulario(null));

        HBox botoes = new HBox(14, cancelarEdicao, salvarButton);
        botoes.setAlignment(Pos.CENTER_RIGHT);

        VBox box = new VBox(18, tituloForm, nomeField, new VBox(8, descLabel, descricaoArea), linha, botoes);
        box.setMaxWidth(760);
        return box;
    }

    // ===================== ABAS =====================

    /** plano == null: modo "criar"; senão, edita o plano informado. */
    private void abrirFormulario(Plano plano) {
        emEdicao = plano;
        if (plano == null) {
            tituloForm.setText("Novo plano");
            nomeField.setText("");
            descricaoArea.setText("");
            valorField.setText("");
            frequenciaField.setText("");
            salvarButton.setText("Criar");
        } else {
            tituloForm.setText("Editar plano");
            nomeField.setText(plano.getNome() == null ? "" : plano.getNome());
            descricaoArea.setText(plano.getDescricao());
            valorField.setText(String.format(new java.util.Locale("pt", "BR"), "%.2f", plano.getValor()));
            frequenciaField.setText(String.valueOf(plano.getFrequencia()));
            salvarButton.setText("Salvar");
        }
        cancelarEdicao.setVisible(plano != null);
        cancelarEdicao.setManaged(plano != null);
        marcarAba(abaCriar);
        area.getChildren().setAll(formulario);
    }

    private void abrirLista() {
        emEdicao = null;
        recarregarLista();
        marcarAba(abaLista);
        area.getChildren().setAll(listaScroll);
    }

    private void marcarAba(Button ativa) {
        abaCriar.getStyleClass().remove("toggle-button-active");
        abaLista.getStyleClass().remove("toggle-button-active");
        ativa.getStyleClass().add("toggle-button-active");
    }

    private void recarregarLista() {
        List<Plano> planos = controller.listarPlanos();
        listaBox.getChildren().clear();

        if (planos.isEmpty()) {
            Label vazio = new Label("Nenhum plano cadastrado. Use a aba \"Criar\".");
            vazio.getStyleClass().add("row-sub");
            listaBox.getChildren().add(vazio);
            return;
        }
        for (Plano p : planos) {
            listaBox.getChildren().add(linhaPlano(p));
        }
    }

    private HBox linhaPlano(Plano p) {
        Label nome = new Label(p.getNomeExibicao());
        nome.getStyleClass().add("row-title");

        Label detalhes = new Label(RelatorioController.moeda(p.getValor()) + "  •  "
                + p.getFrequencia() + (p.getFrequencia() == 1 ? " dia" : " dias") + " por semana");
        detalhes.getStyleClass().add("row-sub");

        Label descricao = new Label(p.getDescricao());
        descricao.getStyleClass().add("row-sub");
        descricao.setWrapText(true);

        VBox info = new VBox(4, nome, detalhes, descricao);
        HBox.setHgrow(info, Priority.ALWAYS);

        Button editar = botao("Editar", "secondary-button");
        editar.setOnAction(e -> abrirFormulario(p));
        Button excluir = botao("Excluir", "danger-button");
        excluir.setOnAction(e -> excluir(p));

        HBox linha = new HBox(16, info, editar, excluir);
        linha.setAlignment(Pos.CENTER_LEFT);
        linha.getStyleClass().add("list-row");
        linha.setPadding(new Insets(14, 18, 14, 18));
        return linha;
    }

    // ===================== AÇÕES =====================

    private void salvar() {
        int r = (emEdicao == null)
                ? controller.cadastrar(nomeField.getValue(), descricaoArea.getText(),
                        valorField.getValue(), frequenciaField.getValue())
                : controller.editar(emEdicao.getIdPlano(), nomeField.getValue(), descricaoArea.getText(),
                        valorField.getValue(), frequenciaField.getValue());

        switch (r) {
            case PlanoController.SUCESSO:
                boolean editou = emEdicao != null;
                alerta(Alert.AlertType.INFORMATION, editou ? "Plano atualizado" : "Plano criado",
                        "Dados salvos no sistema.");
                abrirLista();
                break;
            case PlanoController.CAMPO_VAZIO:
                alerta(Alert.AlertType.ERROR, "Campo obrigatório vazio", "Preencha todos os campos.");
                break;
            case PlanoController.VALOR_INVALIDO:
                alerta(Alert.AlertType.ERROR, "Valor inválido", "Informe um valor maior que zero, ex.: 99,90.");
                break;
            case PlanoController.FREQUENCIA_INVALIDA:
                alerta(Alert.AlertType.ERROR, "Frequência inválida", "Informe um número de 1 a 7 dias por semana.");
                break;
            case PlanoController.NOME_DUPLICADO:
                alerta(Alert.AlertType.ERROR, "Nome já usado", "Já existe um plano com esse nome.");
                break;
            case PlanoController.NAO_ENCONTRADO:
                alerta(Alert.AlertType.ERROR, "Plano não encontrado", "Ele pode ter sido apagado. A lista será recarregada.");
                abrirLista();
                break;
            default:
                alerta(Alert.AlertType.ERROR, "Erro ao salvar",
                        "Tente novamente ou contate o administrador do sistema.");
        }
    }

    private void excluir(Plano p) {
        if (!confirmar("Apagar \"" + p.getNomeExibicao() + "\"?", "Esta ação não pode ser desfeita.")) {
            return;
        }
        switch (controller.excluir(p.getIdPlano())) {
            case PlanoController.SUCESSO:
                recarregarLista();
                break;
            case PlanoController.EM_USO:
                alerta(Alert.AlertType.ERROR, "Plano em uso",
                        "Há matrículas (ativas ou canceladas) vinculadas a este plano, e o histórico precisa ser mantido.");
                break;
            case PlanoController.NAO_ENCONTRADO:
                recarregarLista();
                break;
            default:
                alerta(Alert.AlertType.ERROR, "Erro ao apagar",
                        "Tente novamente ou contate o administrador do sistema.");
        }
    }
}
