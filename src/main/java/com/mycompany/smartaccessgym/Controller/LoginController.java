package com.mycompany.smartaccessgym.Controller;

import com.mycompany.smartaccessgym.Model.persistence.UsuarioDAO;
import com.mycompany.smartaccessgym.Model.Usuario;

public class LoginController {

    public Usuario realizarLogin(String login, String senha){
        UsuarioDAO ConectorDAO = new UsuarioDAO();
        return ConectorDAO.autenticar(login,senha);
    }
}
