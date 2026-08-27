package com.mycompany.smartaccessgym.Controller;

import com.mycompany.smartaccessgym.Model.persistence.UsuarioDAO;

public class LoginController {

    public int realizarLogin(String login, String senha){
        private ConectorDao = new UsuarioDao();
        if (login.contains("@")==false) {
            return 1;
        }
        if (ConectorDAO.autenticar(login,senha)==Null){
            return 2;
        }
        return 0;
    }
}
