package com.mycompany.smartaccessgym.Model.hardware;

/**
 * Ponto único de comunicação com a catraca física.
 *
 * Ainda não há hardware conectado ao projeto, então a liberação é apenas
 * simulada (mensagem no console) e sempre retorna true. Quando a catraca
 * (Arduino/ESP32, porta serial, TCP, etc.) estiver pronta, basta enviar o
 * comando de abertura dentro de {@link #liberar()} e retornar false em caso
 * de falha - o restante do sistema não precisa mudar.
 */
public class CatracaDriver {

    public boolean liberar() {
        System.out.println("[CATRACA] Liberação manual enviada.");
        return true;
    }
}
