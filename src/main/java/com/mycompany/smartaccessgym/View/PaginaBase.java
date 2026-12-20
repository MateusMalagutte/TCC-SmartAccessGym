package com.mycompany.smartaccessgym.View;

import com.mycompany.smartaccessgym.Main;
import com.mycompany.smartaccessgym.Model.Elements.Sidebar;
import com.mycompany.smartaccessgym.Model.Usuario;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/** Estrutura comum das telas: sidebar à esquerda + conteúdo à direita. */
abstract class PaginaBase extends HBox {

    protected final Sidebar sidebar = new Sidebar();
    protected final Usuario usuario;

    protected PaginaBase(Usuario usuario, String itemAtivo) {
        this.usuario = usuario;
        getStyleClass().add("dashboard-bg");

        sidebar.setUserName(usuario.getNome());
        sidebar.setUserRole(usuario.getCargo());
        sidebar.setActiveItem(itemAtivo);
        sidebar.setOnNavigate(item -> Main.navegar(item, usuario));
    }

    protected void definirConteudo(Node conteudo) {
        BorderPane wrapper = new BorderPane(conteudo);
        wrapper.setPadding(new Insets(40));
        HBox.setHgrow(wrapper, Priority.ALWAYS);
        getChildren().setAll(sidebar, wrapper);
    }

    protected void alerta(Alert.AlertType tipo, String cabecalho, String texto) {
        Alert a = new Alert(tipo);
        a.setTitle(tipo == Alert.AlertType.ERROR ? "ERRO" : tipo == Alert.AlertType.INFORMATION ? "Sucesso!" : "Atenção");
        a.setHeaderText(cabecalho);
        a.setContentText(texto);
        a.showAndWait();
    }

    protected boolean confirmar(String cabecalho, String texto) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, texto, ButtonType.YES, ButtonType.NO);
        a.setTitle("Confirmação");
        a.setHeaderText(cabecalho);
        return a.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    protected Button botao(String texto, String styleClass) {
        Button b = new Button(texto);
        b.getStyleClass().add(styleClass);
        return b;
    }

    public Sidebar getSidebar() {
        return sidebar;
    }
}
