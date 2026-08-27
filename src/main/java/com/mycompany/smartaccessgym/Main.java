package com.mycompany.smartaccessgym;

import com.mycompany.smartaccessgym.View.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        LoginView loginView = new LoginView();
        Scene scene = new Scene(loginView, 1100, 700);
        scene.getStylesheets().add(
                getClass().getResource("/styles/login.css").toExternalForm()
        );

        primaryStage.setTitle("SmartAcessGym - Login");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
