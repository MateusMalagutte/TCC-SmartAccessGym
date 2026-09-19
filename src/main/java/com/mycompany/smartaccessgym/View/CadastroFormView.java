package com.mycompany.smartaccessgym.View;

import com.mycompany.smartaccessgym.Controller.AlunoController;
import com.mycompany.smartaccessgym.Model.Elements.LabeledIconField;
import com.mycompany.smartaccessgym.Model.Elements.Icons;
import com.mycompany.smartaccessgym.Model.Elements.UiEffects;
import com.mycompany.smartaccessgym.Model.persistence.AlunoDAO;
import com.mycompany.smartaccessgym.Model.Aluno;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * The "Cadastrar" form card: Nome Completo, Data de nascimento,
 * Endereço, CPF, Telefone, Email and a Confirmar button.
 * The Confirmar button has no action wired up yet.
 */
public class CadastroFormView extends BorderPane {

    private final LabeledIconField nomeField;
    private final LabeledIconField dataNascimentoField;
    private final LabeledIconField enderecoField;
    private final LabeledIconField cpfField;
    private final LabeledIconField telefoneField;
    private final LabeledIconField emailField;
    private final Button confirmarButton;

    public CadastroFormView() {
        getStyleClass().add("form-card");
        setPadding(new Insets(44));

        nomeField = new LabeledIconField("Nome Completo", "Jeferson Juliano dos Santos", Icons.PERSON);
        dataNascimentoField = new LabeledIconField("Data de nascimento", "21/07/2008", Icons.CALENDAR);
        enderecoField = new LabeledIconField("Endereço", "Florestal, CEDAF", Icons.PIN, true);
        cpfField = new LabeledIconField("CPF", "111.222.333.45", Icons.ID_CARD);
        telefoneField = new LabeledIconField("Telefone", "(31)4002.8922", Icons.PHONE);
        emailField = new LabeledIconField("Email", "Jeferson.juliano@ufv.br", Icons.EMAIL);

        GridPane grid = new GridPane();
        grid.setHgap(60);
        grid.setVgap(30);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(col1, col2);

        grid.add(nomeField, 0, 0);
        grid.add(dataNascimentoField, 1, 0);
        grid.add(enderecoField, 0, 1);
        grid.add(cpfField, 1, 1);
        grid.add(telefoneField, 0, 2);
        grid.add(emailField, 1, 2);

        setTop(grid);

        confirmarButton = new Button("Confirmar", Icons.of(Icons.CHECK, 16, "#0a2a0a"));
        confirmarButton.getStyleClass().add("confirm-button");
        confirmarButton.setContentDisplay(javafx.scene.control.ContentDisplay.LEFT);
        confirmarButton.setGraphicTextGap(10);
        confirmarButton.setOnAction(e ->{
            AlunoController controladorCadastro = new AlunoController();
            Aluno aluno = new Aluno(nomeField.getValue(), telefoneField.getValue(), emailField.getValue(), enderecoField.getValue(), cpfField.getValue(), dataNascimentoField.getValue(), "pacoca");
            int sucesso = controladorCadastro.cadastrarAluno(aluno);

            if(sucesso == 0){
                nomeField.setText("");
                telefoneField.setText("");
                emailField.setText("");
                enderecoField.setText("");
                cpfField.setText("");
                dataNascimentoField.setText("");
                Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
                alerta.setTitle("Sucesso!");
                alerta.setHeaderText("Aluno Cadastrado com sucesso");
                alerta.setContentText("Dados Salvos no sistema");
                alerta.showAndWait();
            }

            if(sucesso == 1){
                Alert alerta = new Alert(Alert.AlertType.ERROR);
                alerta.setTitle("ERRO");
                alerta.setHeaderText("Campo obrigatorio vazio");
                alerta.setContentText("Preencha todos os campos");
                alerta.showAndWait();
            }

            if(sucesso == 2){
                Alert alerta = new Alert(Alert.AlertType.ERROR);
                alerta.setTitle("ERRO");
                alerta.setHeaderText("Email Inválido");
                alerta.setContentText("Insira um Email válido");
                alerta.showAndWait();
            }

            if(sucesso == 3){
                Alert alerta = new Alert(Alert.AlertType.ERROR);
                alerta.setTitle("ERRO");
                alerta.setHeaderText("Email já cadastrado");
                alerta.setContentText("Email já cadastrado no sistema - Insira um Email diferente");
                alerta.showAndWait();
            }

            if(sucesso == 4){
                Alert alerta = new Alert(Alert.AlertType.ERROR);
                alerta.setTitle("ERRO");
                alerta.setHeaderText("CPF já cadastrado");
                alerta.setContentText("");
                alerta.showAndWait();
            }

            if(sucesso == 5){
                Alert alerta = new Alert(Alert.AlertType.ERROR);
                alerta.setTitle("ERRO");
                alerta.setHeaderText("Erro ao salvar");
                alerta.setContentText("Tente novamente ou contate o administrador do sistema");
                alerta.showAndWait();
            }



        });
        UiEffects.bindPressed(confirmarButton, "confirm-button-pressed");

        HBox bottomBar = new HBox(confirmarButton);
        bottomBar.setAlignment(Pos.BOTTOM_RIGHT);
        BorderPane.setMargin(bottomBar, new Insets(30, 0, 0, 0));
        setBottom(bottomBar);

        Region spacer = new Region();
        setCenter(spacer);
        BorderPane.setMargin(grid, new Insets(0, 0, 0, 0));
    }

    public LabeledIconField getNomeField() {
        return nomeField;
    }

    public LabeledIconField getDataNascimentoField() {
        return dataNascimentoField;
    }

    public LabeledIconField getEnderecoField() {
        return enderecoField;
    }

    public LabeledIconField getCpfField() {
        return cpfField;
    }

    public LabeledIconField getTelefoneField() {
        return telefoneField;
    }

    public LabeledIconField getEmailField() {
        return emailField;
    }

    public Button getConfirmarButton() {
        return confirmarButton;
    }
}
