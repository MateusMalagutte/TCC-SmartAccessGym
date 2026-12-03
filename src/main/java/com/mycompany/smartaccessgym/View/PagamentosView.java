package com.mycompany.smartaccessgym.View;

import com.mycompany.smartaccessgym.Controller.PagamentoController;
import com.mycompany.smartaccessgym.Controller.RelatorioController;
import com.mycompany.smartaccessgym.Model.Aluno;
import com.mycompany.smartaccessgym.Model.Elements.Icons;
import com.mycompany.smartaccessgym.Model.Elements.LabeledIconField;
import com.mycompany.smartaccessgym.Model.Elements.Sidebar;
import com.mycompany.smartaccessgym.Model.Matricula;
import com.mycompany.smartaccessgym.Model.Pagamento;
import com.mycompany.smartaccessgym.Model.Plano;
import com.mycompany.smartaccessgym.Model.Usuario;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 * Tela "Pagamentos" (recepcionista e administrador). Duas etapas:
 * 1) lista de alunos com busca (nome ou ID) e situação financeira;
 * 2) detalhe do aluno (protótipo): escolha do plano e cobranças com "Registrar como pago",
 *    "Cancelar" (pendentes) e "Deletar" (pagas/canceladas).
 */
public class PagamentosView extends PaginaBase {

    /** Plano do aluno = matrícula + dados do plano, para o ComboBox. */
    private static class Vinculo {
        final Matricula matricula;
        final Plano plano;

        Vinculo(Matricula matricula, Plano plano) {
            this.matricula = matricula;
            this.plano = plano;
        }

        @Override
        public String toString() {
            return plano.getNomeExibicao() + (matricula.isAtiva() ? "" : " (cancelada)");
        }
    }

    private final PagamentoController controller = new PagamentoController();

    // ----- etapa 1: lista -----
    private final TextField buscaField = new TextField();
    private final HBox barraBusca;
    private final Label tituloLista = new Label("Pagamentos");
    private final VBox listaBox = new VBox(10);
    private final ScrollPane listaScroll = new ScrollPane(listaBox);

    // ----- etapa 2: detalhe -----
    private final LabeledIconField idField = new LabeledIconField("ID", "", Icons.ID_CARD);
    private final LabeledIconField nomeField = new LabeledIconField("Nome Completo", "", Icons.PERSON);
    private final ComboBox<Vinculo> planosCombo = new ComboBox<>();
    private final Button novaCobrancaButton = botao("Gerar nova cobrança", "secondary-button");
    private final VBox pagamentosBox = new VBox(14);
    private final VBox detalhe;

    private final VBox card = new VBox(20);
    private Aluno alunoAtual;

    public PagamentosView(Usuario usuario) {
        super(usuario, Sidebar.PAGAMENTOS);

        // busca (mesmo padrão da tela Alunos)
        buscaField.setPromptText("Nome ou ID");
        buscaField.getStyleClass().add("field-input");
        HBox.setHgrow(buscaField, Priority.ALWAYS);
        buscaField.textProperty().addListener((obs, antigo, novo) -> recarregarLista());

        barraBusca = new HBox(12, new StackPane(Icons.of(Icons.SEARCH, 22, "#111827")), buscaField);
        barraBusca.setAlignment(Pos.CENTER_LEFT);
        barraBusca.setPadding(new Insets(8, 14, 8, 14));
        barraBusca.getStyleClass().add("field-box");

        tituloLista.getStyleClass().add("section-title");
        listaScroll.setFitToWidth(true);
        listaScroll.getStyleClass().add("transparent-scroll");
        listaBox.setPadding(new Insets(4));

        detalhe = construirDetalhe();

        card.getStyleClass().add("form-card");
        card.setPadding(new Insets(36, 44, 36, 44));

        definirConteudo(card);
        mostrarLista();
    }

    private VBox construirDetalhe() {
        idField.getTextField().setEditable(false);
        idField.setPrefWidth(260);
        idField.setMinWidth(200);
        nomeField.getTextField().setEditable(false);
        nomeField.setPrefWidth(460);

        Button voltar = new Button("Voltar", Icons.of(Icons.ARROW_BACK, 18, "#1e3a8a"));
        voltar.getStyleClass().add("secondary-button");
        voltar.setContentDisplay(ContentDisplay.LEFT);
        voltar.setGraphicTextGap(8);
        voltar.setOnAction(e -> mostrarLista());
        VBox voltarBox = new VBox(voltar);
        voltarBox.setAlignment(Pos.BOTTOM_LEFT);

        planosCombo.getStyleClass().add("combo-field");
        planosCombo.setPrefWidth(280);
        planosCombo.setOnAction(e -> recarregarPagamentos());
        Label planosLabel = new Label("Planos do Aluno");
        planosLabel.getStyleClass().add("field-label");
        VBox planosBox = new VBox(8, planosLabel, planosCombo);

        Label espaco = new Label();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox linha1 = new HBox(20, voltarBox, idField, espaco, planosBox);
        linha1.setAlignment(Pos.BOTTOM_LEFT);

        novaCobrancaButton.setOnAction(e -> gerarCobranca());
        Label espaco2 = new Label();
        HBox.setHgrow(espaco2, Priority.ALWAYS);
        HBox linha2 = new HBox(20, nomeField, espaco2, novaCobrancaButton);
        linha2.setAlignment(Pos.BOTTOM_LEFT);

        pagamentosBox.setPadding(new Insets(4));
        ScrollPane rolagem = new ScrollPane(pagamentosBox);
        rolagem.setFitToWidth(true);
        rolagem.getStyleClass().add("transparent-scroll");
        VBox.setVgrow(rolagem, Priority.ALWAYS);

        VBox painel = new VBox(18, linha1, linha2, rolagem);
        painel.getStyleClass().add("detail-panel");
        painel.setPadding(new Insets(24, 28, 24, 28));
        VBox.setVgrow(painel, Priority.ALWAYS);
        return painel;
    }

    // ===================== ETAPA 1: LISTA DE ALUNOS =====================

    private void mostrarLista() {
        alunoAtual = null;
        card.getChildren().setAll(tituloLista, barraBusca, listaScroll);
        VBox.setVgrow(listaScroll, Priority.ALWAYS);
        recarregarLista();
    }

    private void recarregarLista() {
        if (alunoAtual != null) {
            return;
        }
        List<Aluno> alunos = controller.pesquisarAlunos(buscaField.getText());
        Map<Integer, int[]> resumo = controller.resumoPorAluno();
        listaBox.getChildren().clear();

        if (alunos.isEmpty()) {
            boolean buscando = buscaField.getText() != null && !buscaField.getText().trim().isEmpty();
            Label vazio = new Label(buscando
                    ? "Nenhum aluno encontrado para essa busca."
                    : "Nenhum aluno cadastrado.");
            vazio.getStyleClass().add("row-sub");
            listaBox.getChildren().add(vazio);
            return;
        }
        for (Aluno a : alunos) {
            listaBox.getChildren().add(linhaAluno(a, resumo.get(a.getIdAluno())));
        }
    }

    private HBox linhaAluno(Aluno a, int[] resumo) {
        Label nome = new Label(a.getNome());
        nome.getStyleClass().add("row-title");
        Label detalhes = new Label("ID " + a.getIdAluno() + "  •  " + a.getEmail());
        detalhes.getStyleClass().add("row-sub");
        VBox info = new VBox(4, nome, detalhes);
        HBox.setHgrow(info, Priority.ALWAYS);

        Label situacao = new Label(descreverSituacao(resumo));
        situacao.getStyleClass().add("row-sub");

        Button ver = botao("Ver pagamentos", "secondary-button");
        ver.setOnAction(e -> abrirDetalhe(a));

        HBox linha = new HBox(16, info, situacao, ver);
        linha.setAlignment(Pos.CENTER_LEFT);
        linha.getStyleClass().add("list-row");
        linha.setPadding(new Insets(14, 18, 14, 18));
        return linha;
    }

    private String descreverSituacao(int[] resumo) {
        if (resumo == null || resumo[2] == 0) {
            return "Sem pagamentos";
        }
        if (resumo[1] > 0) {
            return resumo[1] + " em atraso";
        }
        if (resumo[0] > 0) {
            return resumo[0] + (resumo[0] == 1 ? " pendente" : " pendentes");
        }
        return "Em dia";
    }

    // ===================== ETAPA 2: DETALHE DO ALUNO =====================

    private void abrirDetalhe(Aluno aluno) {
        alunoAtual = aluno;
        idField.setText(String.valueOf(aluno.getIdAluno()));
        nomeField.setText(aluno.getNome());

        Map<Integer, Plano> planos = controller.planosPorId();
        planosCombo.getItems().clear();
        for (Matricula m : controller.matriculasDoAluno(aluno.getIdAluno())) {
            Plano p = planos.get(m.getIdPlano());
            if (p != null) {
                planosCombo.getItems().add(new Vinculo(m, p));
            }
        }

        card.getChildren().setAll(detalhe);
        VBox.setVgrow(detalhe, Priority.ALWAYS);

        if (planosCombo.getItems().isEmpty()) {
            planosCombo.setDisable(true);
            novaCobrancaButton.setVisible(false);
            novaCobrancaButton.setManaged(false);
            pagamentosBox.getChildren().setAll(dica(
                    "Este aluno não possui planos. Matricule-o na tela Matricular."));
            return;
        }
        planosCombo.setDisable(false);
        planosCombo.getSelectionModel().selectFirst();
        recarregarPagamentos();
    }

    private void recarregarPagamentos() {
        Vinculo v = planosCombo.getValue();
        pagamentosBox.getChildren().clear();
        if (v == null) {
            return;
        }

        List<Pagamento> lista = controller.listarPagamentos(v.matricula.getIdMatricula());
        boolean temPendente = false;
        int seq = 1;
        for (Pagamento pg : lista) {
            temPendente |= pg.isPendente();
            pagamentosBox.getChildren().add(linhaPagamento(pg, v, seq++));
        }
        if (lista.isEmpty()) {
            pagamentosBox.getChildren().add(dica("Nenhum pagamento registrado para este plano."));
        }

        boolean podeGerar = v.matricula.isAtiva() && !temPendente;
        novaCobrancaButton.setVisible(podeGerar);
        novaCobrancaButton.setManaged(podeGerar);
    }

    private Label dica(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("hint-text");
        l.setWrapText(true);
        return l;
    }

    private VBox linhaPagamento(Pagamento pg, Vinculo v, int seq) {
        String codigo = "Pagamento " + prefixo(v.plano) + " " + String.format("%03d", seq);
        String situacao = pg.getStatusExibicao();
        boolean pendente = pg.isPendente();

        Label titulo = new Label(codigo);
        titulo.getStyleClass().add("pay-title");
        titulo.setMaxWidth(Double.MAX_VALUE);
        titulo.setAlignment(Pos.CENTER);

        Label data = new Label("Vencimento: " + RelatorioController.dataBr(pg.getDataVencimento()));
        data.getStyleClass().add("pay-text");
        Label valor = new Label("Valor: " + RelatorioController.moeda(pg.getValor()));
        valor.getStyleClass().add("pay-text");
        VBox esquerda = new VBox(8, data, valor);
        if (Pagamento.PAGO.equals(pg.getStatus()) && pg.getDataPagamento() != null) {
            Label pagoEm = new Label("Pago em " + RelatorioController.dataBr(pg.getDataPagamento()));
            pagoEm.getStyleClass().add("pay-text-sub");
            esquerda.getChildren().add(pagoEm);
        }

        Label status = new Label("Status: " + situacao);
        status.getStyleClass().add("pay-text");
        HBox statusBox = new HBox(10, status, bolinha(situacao));
        statusBox.setAlignment(Pos.CENTER);

        Button registrar = botao("Registrar como pago", pendente ? "pill-green" : "pill-grey");
        registrar.setDisable(!pendente);
        registrar.setOnAction(e -> registrarPago(pg, codigo));

        Button segundo;
        if (pendente) {
            segundo = botao("Cancelar", "pill-red");
            segundo.setOnAction(e -> cancelar(pg, codigo));
        } else {
            segundo = botao("Deletar", "pill-red");
            segundo.setOnAction(e -> excluir(pg, codigo));
        }
        VBox botoes = new VBox(8, registrar, segundo);
        botoes.setAlignment(Pos.CENTER_RIGHT);

        Label e1 = new Label();
        HBox.setHgrow(e1, Priority.ALWAYS);
        Label e2 = new Label();
        HBox.setHgrow(e2, Priority.ALWAYS);
        HBox corpo = new HBox(16, esquerda, e1, statusBox, e2, botoes);
        corpo.setAlignment(Pos.CENTER_LEFT);

        VBox linha = new VBox(10, titulo, corpo);
        linha.getStyleClass().add("pay-row");
        linha.setPadding(new Insets(12, 18, 14, 18));
        return linha;
    }

    /** Bolinha de status: verde = pago, amarelo = pendente, vermelho = atrasado, cinza = cancelado. */
    private StackPane bolinha(String situacao) {
        Color cor;
        Color anel;
        switch (situacao) {
            case Pagamento.PAGO:
                cor = Color.web("#22c55e");
                anel = Color.web("#14532d");
                break;
            case Pagamento.ATRASADO:
                cor = Color.web("#ef4444");
                anel = Color.web("#7f1d1d");
                break;
            case Pagamento.CANCELADO:
                cor = Color.web("#9ca3af");
                anel = Color.web("#4b5563");
                break;
            default:
                cor = Color.web("#facc15");
                anel = Color.web("#713f12");
        }
        Circle externo = new Circle(12, anel);
        Circle interno = new Circle(7, cor);
        return new StackPane(externo, interno);
    }

    /** "Plano A1" -> "PA1"; "Plano Aeróbico" -> "PAEROBI". */
    private String prefixo(Plano p) {
        String nome = p.getNome() == null ? "" : p.getNome();
        String n = Normalizer.normalize(nome, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toUpperCase(Locale.ROOT);
        n = n.replaceFirst("^PLANO\\s+", "").replaceAll("[^A-Z0-9]", "");
        if (n.isEmpty()) {
            n = String.valueOf(p.getIdPlano());
        }
        if (n.length() > 6) {
            n = n.substring(0, 6);
        }
        return "P" + n;
    }

    // ===================== AÇÕES =====================

    private void registrarPago(Pagamento pg, String codigo) {
        if (!confirmar("Registrar como pago?", codigo + " - " + RelatorioController.moeda(pg.getValor())
                + "\nVencimento: " + RelatorioController.dataBr(pg.getDataVencimento()))) {
            return;
        }
        switch (controller.registrarPago(pg.getIdPagamento(), usuario)) {
            case PagamentoController.SUCESSO:
                alerta(Alert.AlertType.INFORMATION, "Pagamento registrado",
                        "O status foi atualizado para PAGO.");
                break;
            case PagamentoController.JA_PAGO:
                alerta(Alert.AlertType.WARNING, "Já pago", "Este pagamento já está registrado como pago.");
                break;
            case PagamentoController.CANCELADO:
                alerta(Alert.AlertType.WARNING, "Pagamento cancelado",
                        "Pagamentos cancelados não podem ser registrados como pagos.");
                break;
            case PagamentoController.NAO_ENCONTRADO:
                alerta(Alert.AlertType.ERROR, "Pagamento não encontrado", "A lista será recarregada.");
                break;
            default:
                alerta(Alert.AlertType.ERROR, "Erro ao registrar",
                        "Tente novamente ou contate o administrador do sistema.");
        }
        recarregarPagamentos();
    }

    private void cancelar(Pagamento pg, String codigo) {
        if (!confirmar("Cancelar cobrança?", codigo + " - " + RelatorioController.moeda(pg.getValor()))) {
            return;
        }
        switch (controller.cancelar(pg.getIdPagamento())) {
            case PagamentoController.SUCESSO:
            case PagamentoController.NAO_ENCONTRADO:
                break;
            case PagamentoController.NAO_PENDENTE:
                alerta(Alert.AlertType.WARNING, "Não é possível cancelar",
                        "Somente cobranças pendentes podem ser canceladas.");
                break;
            default:
                alerta(Alert.AlertType.ERROR, "Erro ao cancelar",
                        "Tente novamente ou contate o administrador do sistema.");
        }
        recarregarPagamentos();
    }

    private void excluir(Pagamento pg, String codigo) {
        if (!confirmar("Deletar " + codigo + "?",
                "O registro será removido do histórico financeiro. Esta ação não pode ser desfeita.")) {
            return;
        }
        switch (controller.excluir(pg.getIdPagamento())) {
            case PagamentoController.SUCESSO:
            case PagamentoController.NAO_ENCONTRADO:
                break;
            case PagamentoController.PENDENTE:
                alerta(Alert.AlertType.WARNING, "Cobrança pendente",
                        "Cancele a cobrança pendente antes de deletá-la.");
                break;
            default:
                alerta(Alert.AlertType.ERROR, "Erro ao deletar",
                        "Tente novamente ou contate o administrador do sistema.");
        }
        recarregarPagamentos();
    }

    private void gerarCobranca() {
        Vinculo v = planosCombo.getValue();
        if (v == null) {
            return;
        }
        switch (controller.gerarCobranca(v.matricula.getIdMatricula(), usuario)) {
            case PagamentoController.SUCESSO:
                break;
            case PagamentoController.MATRICULA_INATIVA:
                alerta(Alert.AlertType.WARNING, "Matrícula cancelada",
                        "Não é possível gerar cobranças para uma matrícula cancelada.");
                break;
            case PagamentoController.JA_EXISTE_PENDENTE:
                alerta(Alert.AlertType.WARNING, "Já existe cobrança pendente",
                        "Registre ou cancele a cobrança pendente antes de gerar outra.");
                break;
            default:
                alerta(Alert.AlertType.ERROR, "Erro ao gerar cobrança",
                        "Tente novamente ou contate o administrador do sistema.");
        }
        recarregarPagamentos();
    }
}
