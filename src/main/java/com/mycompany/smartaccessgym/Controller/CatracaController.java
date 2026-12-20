package com.mycompany.smartaccessgym.Controller;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.mycompany.smartaccessgym.Model.Usuario;
import com.mycompany.smartaccessgym.Model.hardware.CatracaDriver;
import com.mycompany.smartaccessgym.Model.persistence.LiberacaoCatracaDAO;

public class CatracaController {

    public static final int SUCESSO = 0;
    public static final int SENHA_VAZIA = 1;
    public static final int SENHA_INCORRETA = 2;
    public static final int ERRO_LIBERACAO = 3;
    public static final int BLOQUEADO = 4;

    private static final int MAX_TENTATIVAS = 5;
    private static final long BLOQUEIO_MS = 30_000;

    private static int tentativasFalhas = 0;
    private static long bloqueadoAte = 0;

    private final CatracaDriver driver = new CatracaDriver();
    private final LiberacaoCatracaDAO liberacaoDAO = new LiberacaoCatracaDAO();

    // Libera a catraca manualmente, exigindo a senha do usuário logado.
    // Retorno: 0 = sucesso | 1 = senha vazia | 2 = senha incorreta
    //          3 = falha ao liberar | 4 = bloqueado por muitas tentativas erradas
    public synchronized int liberarCatraca(Usuario usuario, String senha) {
        if (System.currentTimeMillis() < bloqueadoAte) {
            return BLOQUEADO;
        }

        if (senha == null || senha.isEmpty()) {
            return SENHA_VAZIA;
        }

        if (usuario == null || usuario.getSenha() == null) {
            return ERRO_LIBERACAO;
        }

        BCrypt.Result resultado = BCrypt.verifyer().verify(senha.toCharArray(), usuario.getSenha());

        if (!resultado.verified) {
            tentativasFalhas++;
            if (tentativasFalhas >= MAX_TENTATIVAS) {
                tentativasFalhas = 0;
                bloqueadoAte = System.currentTimeMillis() + BLOQUEIO_MS;
                return BLOQUEADO;
            }
            return SENHA_INCORRETA;
        }

        tentativasFalhas = 0;

        if (!driver.liberar()) {
            return ERRO_LIBERACAO;
        }

        liberacaoDAO.registrar(usuario.getIdUsuario());
        return SUCESSO;
    }
}
