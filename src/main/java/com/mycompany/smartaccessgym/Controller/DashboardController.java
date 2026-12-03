package com.mycompany.smartaccessgym.Controller;

import com.mycompany.smartaccessgym.Model.ResumoPresenca;
import com.mycompany.smartaccessgym.Model.persistence.FrequenciaDAO;
import java.sql.SQLException;
import java.time.LocalDate;

public class DashboardController {

    private final FrequenciaDAO frequenciaDAO = new FrequenciaDAO();

    // Presentes = matrículas ativas com entrada registrada hoje
    // Faltosos  = matrículas ativas sem entrada hoje
    public ResumoPresenca obterResumoDoDia() throws SQLException {
        int ativos = frequenciaDAO.contarMatriculasAtivas();
        int presentes = frequenciaDAO.contarPresentesNaData(LocalDate.now().toString());
        presentes = Math.min(presentes, ativos);
        return new ResumoPresenca(presentes, ativos - presentes);
    }
}
