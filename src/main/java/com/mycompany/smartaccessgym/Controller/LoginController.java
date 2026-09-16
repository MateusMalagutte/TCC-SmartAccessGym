package com.mycompany.smartaccessgym.Controller;

import com.mycompany.smartaccessgym.Model.persistence.UsuarioDAO;

public class LoginController {

    public int realizarLogin(String login, String senha){
        UsuarioDAO ConectorDAO = new UsuarioDAO();
        if (login.contains("@")==false) {
            return 1;
        }
        if (ConectorDAO.autenticar(login,senha)!=null){
            return 2;
        }
        return 0;
    }
}
