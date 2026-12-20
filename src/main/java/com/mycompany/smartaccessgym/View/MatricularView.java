package com.mycompany.smartaccessgym.View;

import com.mycompany.smartaccessgym.Controller.MatriculaController;
import com.mycompany.smartaccessgym.Controller.RelatorioController;
import com.mycompany.smartaccessgym.Model.Aluno;
import com.mycompany.smartaccessgym.Model.Elements.Icons;
import com.mycompany.smartaccessgym.Model.Elements.LabeledIconField;
import com.mycompany.smartaccessgym.Model.Elements.Sidebar;
import com.mycompany.smartaccessgym.Model.Elements.UiEffects;
import com.mycompany.smartaccessgym.Model.Matricula;
import com.mycompany.smartaccessgym.Model.Plano;
import com.mycompany.smartaccessgym.Model.Usuario;
import java.util.List;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Tela "Matricular" (recepcionista e administrador): o funcionário informa o ID do aluno e
 * vê todos os planos da academia, podendo adquirir um plano (gera a matrícula e a primeira
 * cobrança) ou cancelar um plano já adquirido. Filtros: "Tudo" e "Planos não cadastrados".
 */
public class MatricularView extends PaginaBase {

    private final MatriculaController controller = new MatriculaController();

    private final LabeledIconField idField =
            new LabeledIconField("ID do aluno", "Digite o ID do aluno (ou parte do nome)", Icons.ID_CARD);
    private final Button buscarButton = new Button("Buscar", Icons.of(Icons.SEARCH, 16, "#0a2a0a"));
    private final Label alunoLabel = new Label();
    private final Button filtroTudo = botao("Tudo", "toggle-button");
    private final Button filtroNaoCadastrados = botao("Planos não cadastrados", "toggle-button");
    private final VBox listaBox = new VBox(14);
    private final ScrollPane listaScroll = new ScrollPane(listaBox);

    private Aluno aluno;
    private boolean somenteNaoAdquiridos = false;

    public MatricularView(Usuario usuario) {
        super(usuario, Sidebar.MATRICULAR);

        Label titulo = new Label("Matricular");
        titulo.getStyleClass().add("section-title");

        idField.setMaxWidth(420);
        idField.getTextField().setOnAction(e -> buscar());

        buscarButton.getStyleClass().add("confirm-button");
        buscarButton.setContentDisplay(ContentDisplay.LEFT);
        buscarButton.setGraphicTextGap(10);
        buscarButton.setOnAction(e -> buscar());
        UiEffects.bindPressed(buscarButton, "confirm-button-pressed");

        VBox botaoBox = new VBox(buscarButton);
        botaoBox.setAlignment(Pos.BOTTOM_LEFT);
        HBox linhaBusca = new HBox(16, idField, botaoBox);
        linhaBusca.setAlignment(Pos.BOTTOM_LEFT);

        alunoLabel.getStyleClass().add("subsection-title");

        filtroTudo.setOnAction(e -> aplicarFiltro(false));
        filtroNaoCadastrados.setOnAction(e -> aplicarFiltro(true));
        marcarFiltro();

        Label espaco = new Label();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox filtros = new HBox(10, filtroTudo, espaco, filtroNaoCadastrados);
        filtros.setAlignment(Pos.CENTER_LEFT);

        listaScroll.setFitToWidth(true);
        listaScroll.getStyleClass().add("transparent-scroll");
        listaBox.setPadding(new Insets(4));

        VBox card = new VBox(18, titulo, linhaBusca, alunoLabel, filtros, listaScroll);
        card.getStyleClass().add("form-card");
        card.setPadding(new Insets(36, 44, 36, 44));
        VBox.setVgrow(listaScroll, Priority.ALWAYS);

        definirConteudo(card);
        recarregar();
    }

    // ===================== BUSCA DO ALUNO =====================

    private void buscar() {
        String termo = idField.getValue() == null ? "" : idField.getValue().trim();
        if (termo.isEmpty()) {
            alerta(Alert.AlertType.ERROR, "Campo obrigatório vazio", "Informe o ID do aluno.");
            return;
        }

        List<Aluno> achados = controller.localizarAlunos(termo);
        if (achados.isEmpty()) {
            aluno = null;
            alunoLabel.setText("");
            recarregar();
            alerta(Alert.AlertType.ERROR, "Aluno não encontrado",
                    "Nenhum aluno com esse ID/nome. Confira o ID na tela Alunos.");
            return;
        }
        if (achados.size() > 1) {
            alerta(Alert.AlertType.WARNING, "Mais de um aluno encontrado",
                    "Informe o ID do aluno (ele aparece na tela Alunos).");
            return;
        }

        aluno = achados.get(0);
        alunoLabel.setText("Aluno: " + aluno.getNome() + "  (ID " + aluno.getIdAluno() + ")");
        recarregar();
    }

    // ===================== LISTA DE PLANOS =====================

    private void aplicarFiltro(boolean somenteNaoAdq) {
        somenteNaoAdquiridos = somenteNaoAdq;
        marcarFiltro();
        recarregar();
    }

    private void marcarFiltro() {
        filtroTudo.getStyleClass().remove("toggle-button-active");
        filtroNaoCadastrados.getStyleClass().remove("toggle-button-active");
        (somenteNaoAdquiridos ? filtroNaoCadastrados : filtroTudo).getStyleClass().add("toggle-button-active");
    }

    private void recarregar() {
        listaBox.getChildren().clear();

        if (aluno == null) {
            listaBox.getChildren().add(dica("Informe o ID de um aluno e clique em \"Buscar\" para ver os planos."));
            return;
        }

        List<Plano> planos = controller.listarPlanos();
        if (planos.isEmpty()) {
            listaBox.getChildren().add(dica("Nenhum plano cadastrado. O administrador pode criá-los na tela Planos."));
            return;
        }

        Map<Integer, Matricula> ativas = controller.matriculasAtivasPorPlano(aluno.getIdAluno());
        int exibidos = 0;
        for (Plano p : planos) {
            Matricula ativa = ativas.get(p.getIdPlano());
            if (somenteNaoAdquiridos && ativa != null) {
                continue;
            }
            listaBox.getChildren().add(cartaoPlano(p, ativa));
            exibidos++;
        }
        if (exibidos == 0) {
            listaBox.getChildren().add(dica("Este aluno já possui todos os planos disponíveis."));
        }
    }

    private Label dica(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("hint-text");
        l.setWrapText(true);
        return l;
    }

    private VBox cartaoPlano(Plano p, Matricula ativa) {
        Label nome = new Label(p.getNomeExibicao());
        nome.getStyleClass().add("row-title");
        HBox titulo = new HBox(10, nome);
        titulo.setAlignment(Pos.BASELINE_LEFT);
        if (ativa != null) {
            Label tag = new Label("Plano já adquirido");
            tag.getStyleClass().add("plan-tag");
            titulo.getChildren().add(tag);
        }

        Label descricao = new Label(p.getDescricao());
        descricao.getStyleClass().add("row-sub");
        descricao.setMinWidth(0);
        descricao.setMaxWidth(Double.MAX_VALUE);

        Label detalhes = new Label(RelatorioController.moeda(p.getValor()) + "  •  "
                + p.getFrequencia() + (p.getFrequencia() == 1 ? " dia" : " dias") + " por semana");
        detalhes.getStyleClass().add("row-sub");
        detalhes.setVisible(false);
        detalhes.setManaged(false);

        Button seta = new Button();
        seta.getStyleClass().add("icon-button");
        seta.setGraphic(icone(Icons.CHEVRON_DOWN));
        seta.setOnAction(e -> {
            boolean abrir = !detalhes.isVisible();
            detalhes.setVisible(abrir);
            detalhes.setManaged(abrir);
            descricao.setWrapText(abrir);
            seta.setGraphic(icone(abrir ? Icons.CHEVRON_UP : Icons.CHEVRON_DOWN));
        });

        Button acao;
        if (ativa == null) {
            acao = botao("Adquirir plano", "pill-green");
            acao.setOnAction(e -> adquirir(p));
        } else {
            acao = botao("Cancelar", "pill-red");
            acao.setOnAction(e -> cancelar(p, ativa));
        }

        Label espaco = new Label();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox rodape = new HBox(seta, espaco, acao);
        rodape.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(8, titulo, descricao, detalhes, rodape);
        card.getStyleClass().add("plan-card");
        card.setPadding(new Insets(12, 18, 12, 18));
        return card;
    }

    private StackPane icone(String path) {
        StackPane box = new StackPane(Icons.of(path, 22, "#111827"));
        box.setPrefSize(22, 22);
        box.setMinSize(22, 22);
        return box;
    }

    // ===================== AÇÕES =====================

    private void adquirir(Plano p) {
        if (!confirmar("Matricular " + aluno.getNome() + "?",
                p.getNomeExibicao() + " - " + RelatorioController.moeda(p.getValor())
                + "\nSerá gerada a primeira cobrança, com vencimento hoje.")) {
            return;
        }

        switch (controller.adquirir(aluno.getIdAluno(), p.getIdPlano(), usuario)) {
            case MatriculaController.SUCESSO:
                alerta(Alert.AlertType.INFORMATION, "Aluno matriculado",
                        "A cobrança foi gerada e pode ser acompanhada na tela Pagamentos.");
                break;
            case MatriculaController.JA_ADQUIRIDO:
                alerta(Alert.AlertType.WARNING, "Plano já adquirido",
                        "Este aluno já possui matrícula ativa neste plano.");
                break;
            case MatriculaController.ALUNO_NAO_ENCONTRADO:
                alerta(Alert.AlertType.ERROR, "Aluno não encontrado", "Ele pode ter sido removido.");
                aluno = null;
                alunoLabel.setText("");
                break;
            case MatriculaController.PLANO_NAO_ENCONTRADO:
                alerta(Alert.AlertType.ERROR, "Plano não encontrado",
                        "Ele pode ter sido apagado. A lista será recarregada.");
                break;
            default:
                alerta(Alert.AlertType.ERROR, "Erro ao matricular",
                        "Tente novamente ou contate o administrador do sistema.");
        }
        recarregar();
    }

    private void cancelar(Plano p, Matricula ativa) {
        int pendentes = controller.pendentesDaMatricula(ativa.getIdMatricula());
        String texto = pendentes > 0
                ? pendentes + " cobrança(s) pendente(s) deste plano serão canceladas. "
                + "Pagamentos já realizados continuam registrados."
                : "Pagamentos já realizados continuam registrados.";
        if (!confirmar("Cancelar \"" + p.getNomeExibicao() + "\" de " + aluno.getNome() + "?", texto)) {
            return;
        }

        switch (controller.cancelar(ativa.getIdMatricula())) {
            case MatriculaController.SUCESSO:
            case MatriculaController.JA_CANCELADA:
            case MatriculaController.MATRICULA_NAO_ENCONTRADA:
                break;
            default:
                alerta(Alert.AlertType.ERROR, "Erro ao cancelar",
                        "Tente novamente ou contate o administrador do sistema.");
        }
        recarregar();
    }
}
