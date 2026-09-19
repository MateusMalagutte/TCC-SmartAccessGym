package com.mycompany.smartaccessgym.Model.Elements;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * A labeled input field styled as a rounded, bordered box with a small
 * leading icon - matches the "Nome Completo / Data de nascimento / ..."
 * fields in the cadastro screen.
 */
public class LabeledIconField extends VBox {

    private final TextField textField = new TextField();

    public LabeledIconField(String labelText, String value, String iconPath) {
        this(labelText, value, iconPath, false);
    }

    public LabeledIconField(String labelText, String value, String iconPath, boolean highlighted) {
        setSpacing(8);

        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");

        textField.setText(value);
        textField.getStyleClass().add("field-input");
        HBox.setHgrow(textField, Priority.ALWAYS);

        StackPane iconBox = new StackPane(Icons.of(iconPath, 18, "#6b7280"));
        iconBox.setPrefSize(20, 20);

        HBox box = new HBox(12, iconBox, textField);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(10, 14, 10, 14));
        box.getStyleClass().add(highlighted ? "field-box-highlighted" : "field-box");

        getChildren().addAll(label, box);
    }

    public TextField getTextField() {
        return textField;
    }

    public String getValue() {
        return textField.getText();
    }
    public void setText(String text){
        textField.setText(text);
    }
}
