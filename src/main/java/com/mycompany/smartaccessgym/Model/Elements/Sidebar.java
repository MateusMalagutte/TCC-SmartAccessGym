package com.mycompany.smartaccessgym.Model.Elements;

import com.mycompany.smartaccessgym.Model.Usuario;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;

/**
 * Left navigation sidebar: avatar + name + role at the top (populated
 * from the database later via {@link #setUserName}, {@link #setUserRole}
 * and {@link #setAvatarImage}), followed by the app's menu items.
 *
 * The menu buttons are visual only for now (no navigation wired up),
 * except that one item can be marked as the "active" page via
 * {@link #setActiveItem(String)}.
 */
public class Sidebar extends VBox {

    public static final String DASHBOARD = "DASHBOARD";
    public static final String ALUNOS = "ALUNOS";
    public static final String ACESSO = "ACESSO";
    public static final String CADASTRAR = "CADASTRAR";
    public static final String MATRICULAR = "MATRICULAR";
    public static final String PAGAMENTOS = "PAGAMENTOS";
    // Itens exclusivos do administrador
    public static final String PLANOS = "PLANOS";
    public static final String FUNCIONARIOS = "FUNCIONARIOS";
    public static final String RELATORIOS = "RELATORIOS";

    private final StackPane avatarHolder = new StackPane();
    private final Label nameLabel = new Label("Nome");
    private final Label roleLabel = new Label("Cargo");
    private final VBox menuBox = new VBox(6);
    private Consumer<String> onNavigate;
    private boolean itensAdminAdicionados = false;

    public Sidebar() {
        getStyleClass().add("sidebar");
        setPrefWidth(290);
        setMinWidth(230);
        setSpacing(0);

        getChildren().addAll(buildProfileHeader(), buildMenu());
    }

    // ===================== PROFILE HEADER =====================
    private HBox buildProfileHeader() {
        avatarHolder.getChildren().add(buildPlaceholderAvatar());
        avatarHolder.getStyleClass().add("avatar-holder");

        VBox textBox = new VBox(2);
        nameLabel.getStyleClass().add("sidebar-name");
        roleLabel.getStyleClass().add("sidebar-role");
        textBox.getChildren().addAll(nameLabel, roleLabel);

        HBox header = new HBox(16, avatarHolder, textBox);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("sidebar-header");
        header.setPadding(new Insets(34, 24, 34, 24));
        return header;
    }

    /** Simple generic silhouette shown until a real photo comes from the database. */
    private StackPane buildPlaceholderAvatar() {
        StackPane circle = new StackPane();
        circle.getStyleClass().add("avatar-placeholder");

        Circle head = new Circle(9);
        head.setFill(Color.web("#c7d2e8"));

        Ellipse body = new Ellipse(15, 10);
        body.setFill(Color.web("#c7d2e8"));
        body.setTranslateY(20);

        StackPane clipHolder = new StackPane(body, head);
        clipHolder.setTranslateY(-4);
        Circle clip = new Circle(35, 35, 35);
        StackPane outer = new StackPane(clipHolder);
        outer.setPrefSize(70, 70);
        outer.setMaxSize(70, 70);
        outer.setClip(clip);

        circle.getChildren().add(outer);
        return circle;
    }

    /** Replace the placeholder with a real photo once it is loaded from the database. */
    public void setAvatarImage(Image image) {
        ImageView view = new ImageView(image);
        view.setFitWidth(70);
        view.setFitHeight(70);
        view.setPreserveRatio(false);
        Circle clip = new Circle(35, 35, 35);
        view.setClip(clip);
        avatarHolder.getChildren().setAll(view);
    }

    public void setUserName(String name) {
        nameLabel.setText(name);
    }

    public void setUserRole(String role) {
        roleLabel.setText(role);
        // Administrador ganha Planos, Funcionários e Relatórios no menu
        if (Usuario.CARGO_ADMIN.equalsIgnoreCase(role) && !itensAdminAdicionados) {
            itensAdminAdicionados = true;
            menuBox.getChildren().addAll(
                    navItem(PLANOS, "PLANOS", Icons.of(Icons.BADGE, 22, "#ffffff")),
                    navItem(FUNCIONARIOS, "FUNCIONÁRIOS", Icons.of(Icons.GROUP, 22, "#ffffff")),
                    navItem(RELATORIOS, "RELATÓRIOS", Icons.of(Icons.BAR_CHART, 22, "#ffffff"))
            );
        }
    }

    // ===================== MENU =====================
    private VBox buildMenu() {
        menuBox.setPadding(new Insets(10, 14, 20, 14));

        menuBox.getChildren().addAll(
                navItem(DASHBOARD, "/Icons/dashboard.png"),
                navItem(ALUNOS, "/Icons/alunos.png"),
                navItem(ACESSO, "/Icons/acesso.png"),
                navItem(CADASTRAR, "/Icons/cadastrar.png"),
                navItem(MATRICULAR, "/Icons/matricular.png"),
                navItem(PAGAMENTOS, "/Icons/pagamentos.png")
        );

        VBox wrapper = new VBox(menuBox);
        VBox.setVgrow(wrapper, Priority.ALWAYS);
        return wrapper;
    }

    private HBox navItem(String label, String iconResourcePath) {
        ImageView icon = new ImageView(new Image(getClass().getResourceAsStream(iconResourcePath)));
        icon.setFitWidth(22);
        icon.setFitHeight(22);
        icon.setPreserveRatio(true);
        icon.setSmooth(true);
        return navItem(label, label, icon);
    }

    /** @param id identificador (constantes acima); @param texto o que aparece no menu */
    private HBox navItem(String id, String texto, javafx.scene.Node icon) {
        HBox item = new HBox(16);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(14, 20, 14, 20));
        item.getStyleClass().add("nav-item");
        item.setId("nav-" + id);
        item.setOnMouseClicked(e -> {
            if (onNavigate != null) {
                onNavigate.accept(id);
            }
        });

        Label text = new Label(texto);
        text.getStyleClass().add("nav-item-text");

        StackPane iconBox = new StackPane(icon);
        iconBox.setPrefSize(22, 22);

        item.getChildren().addAll(iconBox, text);
        return item;
    }

    /** Called with one of the constants above (DASHBOARD, ACESSO, ...) when a menu item is clicked. */
    public void setOnNavigate(Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;
    }

    /** Highlights the given item (one of the constants above) as the active page. */
    public void setActiveItem(String itemName) {
        for (javafx.scene.Node node : menuBox.getChildren()) {
            node.getStyleClass().remove("nav-item-active");
        }
        Region target = (Region) lookup("#nav-" + itemName);
        if (target != null) {
            target.getStyleClass().add("nav-item-active");
        }
    }
}