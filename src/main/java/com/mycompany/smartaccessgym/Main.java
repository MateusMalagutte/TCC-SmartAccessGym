package com.mycompany.smartaccessgym;

import com.mycompany.smartaccessgym.Model.Elements.Sidebar;
import com.mycompany.smartaccessgym.Model.Usuario;
import com.mycompany.smartaccessgym.Model.persistence.DatabaseInitializer;
import com.mycompany.smartaccessgym.View.CadastroView;
import com.mycompany.smartaccessgym.View.LoginView;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import com.mycompany.smartaccessgym.View.AlunosView;
import com.mycompany.smartaccessgym.View.DashboardView;
import com.mycompany.smartaccessgym.View.RelatoriosView;
import com.mycompany.smartaccessgym.View.PlanosView;
import com.mycompany.smartaccessgym.View.MatricularView;
import com.mycompany.smartaccessgym.View.PagamentosView;
import com.mycompany.smartaccessgym.View.AcessoView;
import com.mycompany.smartaccessgym.View.FuncionariosView;


public class Main extends Application {

    private static Stage stagePrincipal;
    private static Scene scene;

    @Override
    public void start(Stage primaryStage) {
        DatabaseInitializer.inicializar();
        stagePrincipal = primaryStage;
        scene = new Scene(new LoginView(), 1100, 700);
        scene.getStylesheets().add(
                getClass().getResource("/styles/login.css").toExternalForm()
        );

        stagePrincipal.setTitle("SmartAcessGym - Login");
        stagePrincipal.setScene(scene);
        stagePrincipal.setMinWidth(900);
        stagePrincipal.setMinHeight(600);
        stagePrincipal.show();
    }

    /** Troca o conteúdo da janela mantendo o tamanho atual. */
    private static void trocarTela(Parent raiz, String titulo) {
        scene.setRoot(raiz);
        stagePrincipal.setTitle(titulo);
    }

    public void mostrarTelaCadastro(Usuario usuario) {
        trocarTela(new CadastroView(usuario), "SmartAcessGym - Cadastro");
    }
    public void mostrarTelaAlunos(Usuario usuario) {
        trocarTela(new AlunosView(usuario), "SmartAcessGym - Alunos");
    }
    public void mostrarTelaDashboard(Usuario usuario) {
        trocarTela(new DashboardView(usuario), "SmartAcessGym - Dashboard");
    }
    public void mostrarTelaAcesso(Usuario usuario) {
        trocarTela(new AcessoView(usuario), "SmartAcessGym - Acesso");
    }
    /** Navegação do menu lateral. Telas ainda não criadas avisam o usuário. */
    public static void navegar(String item, Usuario usuario) {
        Main main = new Main();
        switch (item) {
            case Sidebar.FUNCIONARIOS:
                if (exigirAdmin(usuario)) {
                    trocarTela(new FuncionariosView(usuario), "SmartAcessGym - Funcionários");
                }
                break;
            case Sidebar.ACESSO:
                main.mostrarTelaAcesso(usuario);
                break;
            case Sidebar.PAGAMENTOS:
                trocarTela(new PagamentosView(usuario), "SmartAcessGym - Pagamentos");
                break;
            case Sidebar.MATRICULAR:
                trocarTela(new MatricularView(usuario), "SmartAcessGym - Matricular");
                break;
             case Sidebar.PLANOS:
                if (exigirAdmin(usuario)) {
                    trocarTela(new PlanosView(usuario), "SmartAcessGym - Planos");
                }
                break;
            case Sidebar.RELATORIOS:
                if (exigirAdmin(usuario)) {
                    trocarTela(new RelatoriosView(usuario), "SmartAcessGym - Relatórios");
                }
                break;
            case Sidebar.DASHBOARD:
                main.mostrarTelaDashboard(usuario);
                break;
            case Sidebar.ALUNOS:
                main.mostrarTelaAlunos(usuario);
                break;
            case Sidebar.CADASTRAR:
                main.mostrarTelaCadastro(usuario);
                break;
            default:
                Alert alerta = new Alert(Alert.AlertType.INFORMATION);
                alerta.setTitle("Em desenvolvimento");
                alerta.setHeaderText(item);
                alerta.setContentText("Esta tela ainda não foi implementada.");
                alerta.showAndWait();
        }
    }

    /** Telas de gestão só abrem para o administrador. */
    private static boolean exigirAdmin(Usuario usuario) {
        if (usuario != null && usuario.isAdmin()) {
            return true;
        }
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle("Acesso negado");
        alerta.setHeaderText("Somente administradores");
        alerta.setContentText("Você não tem permissão para acessar esta tela.");
        alerta.showAndWait();
        return false;
    }

    public static void main(String[] args) {
        launch(args);
    }
}