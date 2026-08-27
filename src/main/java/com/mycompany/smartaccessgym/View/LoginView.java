package com.mycompany.smartaccessgym.View;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import com.mycompany.smartaccessgym.Controller.LoginController;


public class LoginView extends HBox {

    private TextField emailField;
    private PasswordField passwordField;
    private Button entrarButton;
    public LoginController controller;

    public LoginView() {
        setFillHeight(true);
        controller = new LoginController();
        StackPane leftPane = buildLeftPane();
        VBox rightPane = buildRightPane();

        // Proportions matched to the reference image (~48% / 52%)
        leftPane.prefWidthProperty().bind(this.widthProperty().multiply(0.48));
        rightPane.prefWidthProperty().bind(this.widthProperty().multiply(0.52));

        HBox.setHgrow(leftPane, Priority.ALWAYS);
        HBox.setHgrow(rightPane, Priority.ALWAYS);

        getChildren().addAll(leftPane, rightPane);
    }

    // ===================== LEFT PANEL =====================
    private StackPane buildLeftPane() {
        StackPane stack = new StackPane();
        stack.getStyleClass().add("left-bg");

        // Title block: "BEM" / "VINDO!"
        VBox titleBox = new VBox(0);
        Label bem = new Label("BEM");
        bem.getStyleClass().add("title-bem");
        Label vindo = new Label("VINDO!");
        vindo.getStyleClass().add("title-bem");
        titleBox.getChildren().addAll(bem, vindo);
        StackPane.setAlignment(titleBox, Pos.TOP_LEFT);
        StackPane.setMargin(titleBox, new Insets(190, 0, 0, 60));

        // Paragraph block
        Label paragraph = new Label(
                "O sistema foi feito por alunos do\n" +
                        "ensino médio em um trabalho de\n" +
                        "tcc do curso tecnico em informática"
        );
        paragraph.getStyleClass().add("paragraph-text");
        paragraph.setWrapText(true);
        paragraph.setMaxWidth(420);
        StackPane.setAlignment(paragraph, Pos.BOTTOM_LEFT);
        StackPane.setMargin(paragraph, new Insets(0, 40, 95, 60));

        // Copyright
        Label copyright = new Label("©SmartAcessGym. All rights reserved.");
        copyright.getStyleClass().add("copyright-text");
        StackPane.setAlignment(copyright, Pos.BOTTOM_LEFT);
        StackPane.setMargin(copyright, new Insets(0, 0, 28, 60));

        stack.getChildren().addAll(titleBox, paragraph, copyright);
        return stack;
    }

    // ===================== RIGHT PANEL =====================
    private VBox buildRightPane() {
        VBox root = new VBox();
        root.getStyleClass().add("right-panel");
        root.setAlignment(Pos.CENTER_LEFT);
        root.setPadding(new Insets(0, 100, 0, 90));
        root.setSpacing(0);

        // Heading
        Label facaSeu = new Label("Faça seu");
        facaSeu.getStyleClass().add("faca-seu-text");

        Label loginTitle = new Label("LOGIN");
        loginTitle.getStyleClass().add("login-title");

        VBox headingBox = new VBox(0, facaSeu, loginTitle);

        // Email field
        emailField = new TextField("");
        emailField.getStyleClass().add("input-field");
        emailField.setPromptText("Login");
        emailField.setPrefHeight(40);

        Region emailShadow = new Region();
        emailShadow.getStyleClass().add("field-shadow");

        VBox emailBox = new VBox(0, emailField, emailShadow);
        VBox.setMargin(emailBox, new Insets(70, 0, 0, 0));

        // Password field
        passwordField = new PasswordField();
        passwordField.setPromptText("Senha");
        passwordField.getStyleClass().add("input-field");
        passwordField.setPrefHeight(40);
        VBox.setMargin(passwordField, new Insets(45, 0, 0, 0));

        // Entrar button
        entrarButton = new Button("Entrar");
        entrarButton.getStyleClass().add("entrar-button");
        entrarButton.setMaxWidth(Double.MAX_VALUE);
        entrarButton.setOnAction(event -> {
           int sucesso = controller.realizarLogin(emailField.getText(),passwordField.getText());
            if (sucesso == 1){
                Alert alerta = new Alert(Alert.AlertType.ERROR);
                alerta.setTitle("Erro");
                alerta.setHeaderText("Login inválido");
                alerta.setContentText("Erro na autenticação. Tente novamente");
                alerta.showAndWait();
            }
           if (sucesso == 1){
                Alert alerta = new Alert(Alert.AlertType.ERROR);
                alerta.setTitle("Erro");
                alerta.setHeaderText("Login inválido");
                alerta.setContentText("Email precisa conter @.");
                alerta.showAndWait();
            }
            if (sucesso == 0){
                Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
                alerta.setTitle("Sucesso!");
                alerta.setHeaderText("Logado com sucesso");
                alerta.setContentText("Por enquanto é só isso :p");
                alerta.showAndWait();
            }
        });
        VBox.setMargin(entrarButton, new Insets(60, 0, 0, 0));

        root.getChildren().addAll(headingBox, emailBox, passwordField, entrarButton);
        return root;
    }

    public TextField getEmailField() {
        return emailField;
    }

    public PasswordField getPasswordField() {
        return passwordField;
    }

    public Button getEntrarButton() {
        return entrarButton;
    }
}
