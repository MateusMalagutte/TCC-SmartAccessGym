package com.mycompany.smartaccessgym.Controller;

import com.mycompany.smartaccessgym.Model.persistence.UsuarioDAO;

public class LoginController {

    public int realizarLogin(String login, String senha){
        UsuarioDAO conectorDAO = new UsuarioDAO();
        if (login.contains("@")==false) {
            return 1;
        }
        if (conectorDAO.autenticar(login,senha)==null){
            return 2;
        }
        return 0;
    }
}
