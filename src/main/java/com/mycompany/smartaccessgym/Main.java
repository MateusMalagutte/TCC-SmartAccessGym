package com.mycompany.smartaccessgym;

import com.mycompany.smartaccessgym.View.CadastroView;
import com.mycompany.smartaccessgym.View.LoginView;
import com.mycompany.smartaccessgym.Model.Usuario;
import com.mycompany.smartaccessgym.Model.persistence.DatabaseInitializer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

        private static Stage stagePrincipal;

    @Override
    public void start(Stage primaryStage) {
        DatabaseInitializer.inicializar();
        stagePrincipal = primaryStage;
        LoginView loginView = new LoginView();
        Scene scene = new Scene(loginView, 1100, 700);
        scene.getStylesheets().add(
                getClass().getResource("/styles/login.css").toExternalForm()
        );

        stagePrincipal.setTitle("SmartAcessGym - Login");
        stagePrincipal.setScene(scene);
        stagePrincipal.setMinWidth(900);
        stagePrincipal.setMinHeight(600);
        stagePrincipal.show();
    }

    public void mostrarTelaCadastro(Usuario usuario){
        CadastroView cadatroview  = new CadastroView(usuario);
        Scene scene = new Scene(cadatroview, 1100, 700);
        scene.getStylesheets().add(
                getClass().getResource("/styles/login.css").toExternalForm()
        );
        stagePrincipal.setTitle("SmartAcessGym - Cadastro");
        stagePrincipal.setScene(scene);
        stagePrincipal.setMinWidth(900);
        stagePrincipal.setMinHeight(600);
        stagePrincipal.show();

    }

    public static void main(String[] args) {
        launch(args);
    }
}
