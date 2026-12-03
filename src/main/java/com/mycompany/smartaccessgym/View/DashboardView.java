package com.mycompany.smartaccessgym.View;

import com.mycompany.smartaccessgym.Controller.DashboardController;
import com.mycompany.smartaccessgym.Main;
import com.mycompany.smartaccessgym.Model.Elements.Sidebar;
import com.mycompany.smartaccessgym.Model.ResumoPresenca;
import com.mycompany.smartaccessgym.Model.Usuario;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Tela "Dashboard": sidebar + card com o gráfico de pizza de presença do dia
 * (alunos presentes x faltosos). Atualiza sozinha a cada 5 segundos enquanto
 * estiver visível.
 */
public class DashboardView extends HBox {

    private static final String COR_PRESENTES = "#3b82f6";
    private static final String COR_FALTOSOS = "#0f172a";
    private static final String COR_SEM_DADOS = "#cbd5e1";

    private final Sidebar sidebar;
    private final DashboardController controller = new DashboardController();
    private final PieChart grafico = new PieChart();
    private final Label presentesNumero = new Label("0");
    private final Label faltososNumero = new Label("0");
    private final Timeline atualizador;
    private boolean atualizando = false;

    public DashboardView(Usuario usuario) {
        getStyleClass().add("dashboard-bg");

        sidebar = new Sidebar();
        sidebar.setUserName(usuario.getNome());
        sidebar.setUserRole(usuario.getCargo());
        sidebar.setActiveItem(Sidebar.DASHBOARD);
        sidebar.setOnNavigate(item -> Main.navegar(item, usuario));

        BorderPane contentWrapper = new BorderPane(construirCard());
        contentWrapper.setPadding(new Insets(40));
        HBox.setHgrow(contentWrapper, Priority.ALWAYS);

        getChildren().addAll(sidebar, contentWrapper);

        atualizador = new Timeline(new KeyFrame(Duration.seconds(5), e -> atualizar()));
        atualizador.setCycleCount(Timeline.INDEFINITE);

        // Só atualiza enquanto a tela estiver na janela
        sceneProperty().addListener((obs, antiga, nova) -> {
            if (nova == null) {
                atualizador.stop();
            } else {
                atualizar();
                atualizador.play();
            }
        });
    }

    private VBox construirCard() {
        grafico.setLegendVisible(false);
        grafico.setLabelsVisible(false);
        grafico.setAnimated(false);
        grafico.setClockwise(true);
        grafico.setStartAngle(90);
        grafico.getStyleClass().add("dashboard-pie");
        grafico.setMinSize(280, 280);
        grafico.setPrefSize(420, 420);

        StackPane graficoBox = new StackPane(grafico);
        VBox.setVgrow(graficoBox, Priority.ALWAYS);

        VBox legenda = new VBox(26,
                linhaLegenda(presentesNumero, "dash-number-presentes", "Alun. Presentes"),
                linhaLegenda(faltososNumero, "dash-number-faltosos", "Alun. Faltosos"));
        legenda.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(24, graficoBox, legenda);
        card.getStyleClass().add("form-card");
        card.setPadding(new Insets(30, 44, 36, 44));
        return card;
    }

    private HBox linhaLegenda(Label numero, String styleClass, String texto) {
        numero.getStyleClass().addAll("dash-number", styleClass);
        numero.setAlignment(Pos.CENTER);
        numero.setMinSize(70, 72);

        Label descricao = new Label(texto);
        descricao.getStyleClass().add("dash-legend-text");

        HBox linha = new HBox(38, numero, descricao);
        linha.setAlignment(Pos.CENTER_LEFT);
        return linha;
    }

    /** Busca os números no banco fora da thread da interface e atualiza o gráfico. */
    private void atualizar() {
        if (atualizando) {
            return;
        }
        atualizando = true;

        Task<ResumoPresenca> tarefa = new Task<ResumoPresenca>() {
            @Override
            protected ResumoPresenca call() throws Exception {
                return controller.obterResumoDoDia();
            }
        };
        tarefa.setOnSucceeded(e -> {
            atualizando = false;
            mostrar(tarefa.getValue());
        });
        tarefa.setOnFailed(e -> {
            atualizando = false;
            tarefa.getException().printStackTrace();
        });

        Thread t = new Thread(tarefa, "dashboard-resumo");
        t.setDaemon(true);
        t.start();
    }

    private void mostrar(ResumoPresenca resumo) {
        presentesNumero.setText(String.valueOf(resumo.getPresentes()));
        faltososNumero.setText(String.valueOf(resumo.getFaltosos()));

        if (resumo.getTotal() == 0) {
            // Sem matrículas ativas: círculo cinza em vez de um gráfico vazio
            PieChart.Data vazio = new PieChart.Data("Sem dados", 1);
            grafico.getData().setAll(vazio);
            colorir(vazio, COR_SEM_DADOS);
            return;
        }

        PieChart.Data presentes = new PieChart.Data("Presentes", resumo.getPresentes());
        PieChart.Data faltosos = new PieChart.Data("Faltosos", resumo.getFaltosos());
        grafico.getData().setAll(presentes, faltosos);
        colorir(presentes, COR_PRESENTES);
        colorir(faltosos, COR_FALTOSOS);
    }

    private void colorir(PieChart.Data fatia, String cor) {
        String estilo = "-fx-pie-color: " + cor + ";";
        if (fatia.getNode() != null) {
            fatia.getNode().setStyle(estilo);
        } else {
            fatia.nodeProperty().addListener((obs, antigo, no) -> {
                if (no != null) {
                    no.setStyle(estilo);
                }
            });
        }
    }

    public Sidebar getSidebar() {
        return sidebar;
    }
}
