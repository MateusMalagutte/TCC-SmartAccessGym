package com.mycompany.smartaccessgym.Model.Elements;

import javafx.scene.control.Button;
import javafx.scene.control.TextInputControl;

/**
 * Applies "pressed" and "focused" visual states from plain Java code
 * (toggling a style class) instead of relying on the CSS ":pressed" /
 * ":focused" pseudo-class selectors.
 */
public final class UiEffects {

    private UiEffects() {
    }

    /** Adds/removes {@code pressedStyleClass} while the button is held down. */
    public static void bindPressed(Button button, String pressedStyleClass) {
        button.setOnMousePressed(e -> {
            if (!button.getStyleClass().contains(pressedStyleClass)) {
                button.getStyleClass().add(pressedStyleClass);
            }
        });
        button.setOnMouseReleased(e -> button.getStyleClass().remove(pressedStyleClass));
        button.setOnMouseExited(e -> button.getStyleClass().remove(pressedStyleClass));
    }

    /** Adds/removes {@code focusedStyleClass} while the field has keyboard focus. */
    public static void bindFocused(TextInputControl field, String focusedStyleClass) {
        field.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
            if (isFocused) {
                if (!field.getStyleClass().contains(focusedStyleClass)) {
                    field.getStyleClass().add(focusedStyleClass);
                }
            } else {
                field.getStyleClass().remove(focusedStyleClass);
            }
        });
    }
}
