package com.mycompany.smartaccessgym.View;

import com.mycompany.smartaccessgym.Controller.RelatorioController;
import com.mycompany.smartaccessgym.Model.Elements.Sidebar;
import com.mycompany.smartaccessgym.Model.Relatorio;
import com.mycompany.smartaccessgym.Model.Usuario;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.YearMonth;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

/**
 * Tela "Relatórios" (administrador): resumo financeiro, frequência do mês,
 * matrículas por plano e inadimplentes, com exportação para CSV.
 */
public class RelatoriosView extends PaginaBase {

    private final RelatorioController controller = new RelatorioController();

    private final ComboBox<YearMonth> mesBox = new ComboBox<>();
    private final Button exportarButton = botao("Exportar CSV", "secondary-button");
    private final Label status = new Label();

    private final Label recebido = new Label("-");
    private final Label previsto = new Label("-");
    private final Label atraso = new Label("-");
    private final Label ativas = new Label("-");
    private final Label entradas = new Label("-");
    private final Label media = new Label("-");

    private final CategoryAxis eixoDias = new CategoryAxis();
    private final NumberAxis eixoQtd = new NumberAxis();
    private final BarChart<String, Number> grafico = new BarChart<>(eixoDias, eixoQtd);

    private final TableView<Relatorio.LinhaPlano> tabelaPlanos = new TableView<>();
    private final TableView<Relatorio.LinhaInadimplente> tabelaInadimplentes = new TableView<>();

    private Relatorio atual;

    public RelatoriosView(Usuario usuario) {
        super(usuario, Sidebar.RELATORIOS);

        mesBox.getItems().addAll(controller.mesesDisponiveis());
        mesBox.setValue(YearMonth.now());
        mesBox.getStyleClass().add("combo-field");
        mesBox.setConverter(new StringConverter<YearMonth>() {
            @Override
            public String toString(YearMonth m) {
                return m == null ? "" : RelatorioController.mesBr(m);
            }

            @Override
            public YearMonth fromString(String s) {
                return null;
            }
        });
        mesBox.setOnAction(e -> carregar());

        exportarButton.setDisable(true);
        exportarButton.setOnAction(e -> exportar());

        Label titulo = new Label("Relatórios");
        titulo.getStyleClass().add("section-title");
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        Label mesLabel = new Label("Mês:");
        mesLabel.getStyleClass().add("field-label");
        HBox cabecalho = new HBox(12, titulo, espaco, mesLabel, mesBox, exportarButton);
        cabecalho.setAlignment(Pos.CENTER_LEFT);

        status.getStyleClass().add("row-sub");

        FlowPane cartoes = new FlowPane(16, 16,
                cartao("Receita recebida", recebido),
                cartao("Receita prevista", previsto),
                cartao("Em atraso", atraso),
                cartao("Matrículas ativas", ativas),
                cartao("Entradas no mês", entradas),
                cartao("Média por dia", media));

        configurarGrafico();
        configurarTabelas();

        VBox conteudo = new VBox(22,
                status,
                cartoes,
                secao("Entradas por dia", grafico),
                secao("Matrículas por plano", tabelaPlanos),
                secao("Inadimplentes (vencidos e não pagos)", tabelaInadimplentes));
        conteudo.setPadding(new Insets(0, 8, 8, 0));

        ScrollPane rolagem = new ScrollPane(conteudo);
        rolagem.setFitToWidth(true);
        rolagem.getStyleClass().add("transparent-scroll");
        VBox.setVgrow(rolagem, Priority.ALWAYS);

        VBox card = new VBox(18, cabecalho, rolagem);
        card.getStyleClass().add("form-card");
        card.setPadding(new Insets(30, 36, 30, 36));

        definirConteudo(card);
        carregar();
    }

    // ===================== MONTAGEM =====================

    private VBox cartao(String rotulo, Label valor) {
        valor.getStyleClass().add("stat-value");
        Label r = new Label(rotulo);
        r.getStyleClass().add("stat-label");
        VBox box = new VBox(4, r, valor);
        box.getStyleClass().add("stat-card");
        box.setPadding(new Insets(14, 20, 14, 20));
        box.setMinWidth(190);
        return box;
    }

    private VBox secao(String titulo, javafx.scene.Node conteudo) {
        Label t = new Label(titulo);
        t.getStyleClass().add("subsection-title");
        return new VBox(10, t, conteudo);
    }

    private void configurarGrafico() {
        grafico.setLegendVisible(false);
        grafico.setAnimated(false);
        grafico.setCategoryGap(6);
        grafico.setMinHeight(260);
        grafico.setPrefHeight(280);
        eixoDias.setLabel("Dia");
        eixoQtd.setLabel("Entradas");
        eixoQtd.setMinorTickVisible(false);
        eixoQtd.setForceZeroInRange(true);
        grafico.setStyle("-fx-bar-fill: #3b82f6;");
    }

    private void configurarTabelas() {
        tabelaPlanos.setPlaceholder(new Label("Nenhum plano cadastrado."));
        tabelaPlanos.getColumns().add(coluna("Plano", 220, p -> p.plano));
        tabelaPlanos.getColumns().add(coluna("Matrículas ativas", 150, p -> String.valueOf(p.matriculasAtivas)));
        tabelaPlanos.getColumns().add(coluna("Valor do plano", 150, p -> RelatorioController.moeda(p.valorMensal)));
        tabelaPlanos.getColumns().add(coluna("Receita mensal estimada", 200,
                p -> RelatorioController.moeda(p.getReceitaMensal())));
        fixarAltura(tabelaPlanos);

        tabelaInadimplentes.setPlaceholder(new Label("Nenhum pagamento em atraso."));
        tabelaInadimplentes.getColumns().add(coluna("Aluno", 220, i -> i.aluno));
        tabelaInadimplentes.getColumns().add(coluna("Plano", 160, i -> i.plano));
        tabelaInadimplentes.getColumns().add(coluna("Vencimento", 120, i -> RelatorioController.dataBr(i.vencimento)));
        tabelaInadimplentes.getColumns().add(coluna("Valor", 120, i -> RelatorioController.moeda(i.valor)));
        tabelaInadimplentes.getColumns().add(coluna("Dias em atraso", 130, i -> String.valueOf(i.diasAtraso)));
        fixarAltura(tabelaInadimplentes);
    }

    /** Colunas com lambda (PropertyValueFactory exigiria "opens" no module-info). */
    private <T> TableColumn<T, String> coluna(String titulo, double largura,
            java.util.function.Function<T, String> extrator) {
        TableColumn<T, String> c = new TableColumn<>(titulo);
        c.setPrefWidth(largura);
        c.setSortable(false);
        c.setCellValueFactory(dados -> new SimpleStringProperty(extrator.apply(dados.getValue())));
        return c;
    }

    private void fixarAltura(TableView<?> tabela) {
        tabela.setPrefHeight(220);
        tabela.setMinHeight(160);
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    // ===================== DADOS =====================

    private void carregar() {
        YearMonth mes = mesBox.getValue();
        if (mes == null) {
            return;
        }
        status.setText("Carregando...");
        exportarButton.setDisable(true);

        Task<Relatorio> tarefa = new Task<Relatorio>() {
            @Override
            protected Relatorio call() throws Exception {
                return controller.gerar(mes);
            }
        };
        tarefa.setOnSucceeded(e -> {
            // ignora resposta de um mês que não é mais o selecionado
            if (mes.equals(mesBox.getValue())) {
                mostrar(tarefa.getValue());
            }
        });
        tarefa.setOnFailed(e -> {
            tarefa.getException().printStackTrace();
            status.setText("Não foi possível carregar o relatório. Tente novamente.");
        });

        Thread t = new Thread(tarefa, "relatorio");
        t.setDaemon(true);
        t.start();
    }

    private void mostrar(Relatorio r) {
        atual = r;
        status.setText("Referência: " + RelatorioController.mesBr(r.mes)
                + "  •  Alunos cadastrados: " + r.totalAlunos
                + "  •  Alunos que frequentaram no mês: " + r.alunosDistintos);

        recebido.setText(RelatorioController.moeda(r.receitaRecebida));
        previsto.setText(RelatorioController.moeda(r.receitaPrevista));
        atraso.setText(RelatorioController.moeda(r.valorEmAtraso) + " (" + r.pagamentosEmAtraso + ")");
        ativas.setText(String.valueOf(r.matriculasAtivas));
        entradas.setText(String.valueOf(r.totalEntradas));
        media.setText(String.format(new java.util.Locale("pt", "BR"), "%.1f", r.getMediaEntradasPorDia()));

        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        for (Relatorio.EntradaDia d : r.entradasPorDia) {
            serie.getData().add(new XYChart.Data<>(d.data.substring(8), d.entradas));
        }
        grafico.getData().clear();
        grafico.getData().add(serie);

        tabelaPlanos.getItems().setAll(r.planos);
        tabelaInadimplentes.getItems().setAll(r.inadimplentes);
        exportarButton.setDisable(false);
    }

    // ===================== EXPORTAÇÃO =====================

    private void exportar() {
        if (atual == null) {
            return;
        }
        FileChooser escolha = new FileChooser();
        escolha.setTitle("Exportar relatório");
        escolha.setInitialFileName(String.format("relatorio-sag-%d-%02d.csv",
                atual.mes.getYear(), atual.mes.getMonthValue()));
        escolha.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV (*.csv)", "*.csv"));

        File destino = escolha.showSaveDialog(getScene().getWindow());
        if (destino == null) {
            return;
        }
        try {
            // BOM no início para o Excel reconhecer os acentos (UTF-8)
            String conteudo = "\uFEFF" + controller.paraCsv(atual);
            Files.write(destino.toPath(), conteudo.getBytes(StandardCharsets.UTF_8));
            alerta(Alert.AlertType.INFORMATION, "Relatório exportado", destino.getAbsolutePath());
        } catch (IOException ex) {
            ex.printStackTrace();
            alerta(Alert.AlertType.ERROR, "Erro ao exportar", "Não foi possível gravar o arquivo.");
        }
    }
}
