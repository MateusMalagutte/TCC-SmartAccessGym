package com.mycompany.smartaccessgym.Model.Elements;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * A labeled input field styled as a rounded, bordered box with a small
 * leading icon - matches the "Nome Completo / Data de nascimento / ..."
 * fields in the cadastro screen.
 *
 * The box highlights itself in white while its TextField has keyboard
 * focus, and returns to the normal light-gray look otherwise - only the
 * field currently being edited is highlighted.
 */
public class LabeledIconField extends VBox {

    private final TextField textField;
    private final HBox box = new HBox(12);

    /**
     * @param labelText the field's title, e.g. "Nome Completo"
     * @param placeholder hint text shown when the field is empty (NOT a real value)
     * @param iconPath one of the Icons.* path constants
     */
    public LabeledIconField(String labelText, String placeholder, String iconPath) {
        this(labelText, placeholder, iconPath, false);
    }

    /**
     * @param senha when true the input is a PasswordField (characters are masked)
     */
    public LabeledIconField(String labelText, String placeholder, String iconPath, boolean senha) {
        textField = senha ? new PasswordField() : new TextField();
        setSpacing(8);

        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");

        textField.setPromptText(placeholder);
        textField.getStyleClass().add("field-input");
        HBox.setHgrow(textField, Priority.ALWAYS);

        StackPane iconBox = new StackPane(Icons.of(iconPath, 18, "#6b7280"));
        iconBox.setPrefSize(20, 20);

        box.getChildren().addAll(iconBox, textField);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(10, 14, 10, 14));
        box.getStyleClass().add("field-box");

        // Only the field currently being edited gets the white highlight.
        textField.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
            if (isFocused) {
                box.getStyleClass().remove("field-box");
                if (!box.getStyleClass().contains("field-box-highlighted")) {
                    box.getStyleClass().add("field-box-highlighted");
                }
            } else {
                box.getStyleClass().remove("field-box-highlighted");
                if (!box.getStyleClass().contains("field-box")) {
                    box.getStyleClass().add("field-box");
                }
            }
        });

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
