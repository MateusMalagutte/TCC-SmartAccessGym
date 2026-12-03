package com.mycompany.smartaccessgym.View;

import com.mycompany.smartaccessgym.Controller.CatracaController;
import com.mycompany.smartaccessgym.Main;
import com.mycompany.smartaccessgym.Model.Elements.Icons;
import com.mycompany.smartaccessgym.Model.Elements.LabeledIconField;
import com.mycompany.smartaccessgym.Model.Elements.Sidebar;
import com.mycompany.smartaccessgym.Model.Elements.UiEffects;
import com.mycompany.smartaccessgym.Model.Usuario;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Tela "Acesso" (Liberar Catraca): o funcionário confirma a própria senha
 * para liberar a catraca manualmente.
 */
public class AcessoView extends HBox {

    private final Sidebar sidebar;
    private final Usuario usuario;
    private final CatracaController controller = new CatracaController();
    private final LabeledIconField senhaField;
    private final Button confirmarButton;

    public AcessoView(Usuario usuario) {
        this.usuario = usuario;
        getStyleClass().add("dashboard-bg");

        sidebar = new Sidebar();
        sidebar.setUserName(usuario.getNome());
        sidebar.setUserRole(usuario.getCargo());
        sidebar.setActiveItem(Sidebar.ACESSO);
        sidebar.setOnNavigate(item -> Main.navegar(item, usuario));

        Label titulo = new Label("Liberar Catraca");
        titulo.getStyleClass().add("page-title");

        senhaField = new LabeledIconField("Senha", "Digite sua senha", Icons.LOCK, true);
        senhaField.setMaxWidth(360);
        senhaField.getTextField().setOnAction(e -> liberar());

        confirmarButton = new Button("Confirmar", Icons.of(Icons.CHECK, 16, "#0a2a0a"));
        confirmarButton.getStyleClass().add("confirm-button");
        confirmarButton.setContentDisplay(ContentDisplay.LEFT);
        confirmarButton.setGraphicTextGap(10);
        confirmarButton.setOnAction(e -> liberar());
        UiEffects.bindPressed(confirmarButton, "confirm-button-pressed");

        VBox conteudo = new VBox(30, titulo, senhaField, confirmarButton);
        conteudo.setAlignment(Pos.TOP_LEFT);

        BorderPane card = new BorderPane();
        card.getStyleClass().add("form-card");
        card.setPadding(new Insets(44));
        card.setTop(conteudo);

        BorderPane contentWrapper = new BorderPane(card);
        contentWrapper.setPadding(new Insets(40));
        HBox.setHgrow(contentWrapper, Priority.ALWAYS);

        getChildren().addAll(sidebar, contentWrapper);
    }

    private void liberar() {
        int resultado = controller.liberarCatraca(usuario, senhaField.getValue());
        senhaField.setText("");

        switch (resultado) {
            case CatracaController.SUCESSO:
                mostrar(Alert.AlertType.INFORMATION, "Sucesso!", "Catraca liberada",
                        "A catraca foi liberada.");
                break;
            case CatracaController.SENHA_VAZIA:
                mostrar(Alert.AlertType.ERROR, "ERRO", "Campo obrigatório vazio",
                        "Digite a sua senha.");
                break;
            case CatracaController.SENHA_INCORRETA:
                mostrar(Alert.AlertType.ERROR, "ERRO", "Senha incorreta",
                        "A senha informada não confere. Tente novamente.");
                break;
            case CatracaController.BLOQUEADO:
                mostrar(Alert.AlertType.ERROR, "ERRO", "Muitas tentativas",
                        "Aguarde 30 segundos para tentar novamente.");
                break;
            default:
                mostrar(Alert.AlertType.ERROR, "ERRO", "Erro ao liberar",
                        "Não foi possível liberar a catraca. Tente novamente ou contate o administrador do sistema.");
        }
    }

    private void mostrar(Alert.AlertType tipo, String titulo, String cabecalho, String texto) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(cabecalho);
        alerta.setContentText(texto);
        alerta.showAndWait();
    }

    public Sidebar getSidebar() {
        return sidebar;
    }

    public LabeledIconField getSenhaField() {
        return senhaField;
    }

    public Button getConfirmarButton() {
        return confirmarButton;
    }
}
