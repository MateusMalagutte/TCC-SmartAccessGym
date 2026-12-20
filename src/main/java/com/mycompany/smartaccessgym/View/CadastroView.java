package com.mycompany.smartaccessgym.View;

import javafx.geometry.Insets;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import com.mycompany.smartaccessgym.Main;
import com.mycompany.smartaccessgym.Model.Elements.Sidebar;
import com.mycompany.smartaccessgym.View.CadastroFormView;
import com.mycompany.smartaccessgym.Model.Usuario;

/**
 * Full "Cadastrar" screen: sidebar on the left + registration form card
 * on the right, laid out on a white background.
 */
public class CadastroView extends HBox {

    private final Sidebar sidebar;
    private final CadastroFormView cadastroForm;

    public CadastroView(Usuario usuario) {
        getStyleClass().add("dashboard-bg");

        sidebar = new Sidebar();
        sidebar.setUserName(usuario.getNome());
        sidebar.setUserRole(usuario.getCargo());
        // TODO: when the database layer is ready, replace the placeholders above with
        // sidebar.setUserName(user.getNome());
        // sidebar.setUserRole(user.getCargo());
        // sidebar.setAvatarImage(user.getFotoPerfil());
        sidebar.setActiveItem(Sidebar.CADASTRAR);
        sidebar.setOnNavigate(item -> Main.navegar(item, usuario));

        cadastroForm = new CadastroFormView();

        BorderPane contentWrapper = new BorderPane(cadastroForm);
        contentWrapper.setPadding(new Insets(40));
        HBox.setHgrow(contentWrapper, Priority.ALWAYS);

        getChildren().addAll(sidebar, contentWrapper);
    }

    public Sidebar getSidebar() {
        return sidebar;
    }

    public CadastroFormView getCadastroForm() {
        return cadastroForm;
    }
}

