package org.utfpr.voteflix;

import java.io.IOException;
import java.net.*;
import java.util.ArrayList;

import org.json.JSONException;
import org.json.JSONObject;

public class AppServidor extends Thread {
    static protected GUIServidor guiServidor;
    static protected ArrayList<String> logs;

    protected ServerSocket serverSocket;

    static public void main(String[] args) {
        logs = new ArrayList<String>();

        System.out.println("Hello World, Server!");
        guiServidor = new GUIServidor();
        guiServidor.setCallbackIniciarServidor(porta -> {
            ServerSocket serverSocket = null;
            try {
                serverSocket = new ServerSocket(porta);
                System.out.println("Servidor iniciado na porta " + porta);
                new AppServidor(serverSocket);
                guiServidor.setPorta(porta);
                guiServidor.telaMenuServidor();
            } catch (Exception e) {
                reportarErro("Erro ao iniciar o servidor: " + e.getMessage());
            }
        });
        irTelaSetup();
    }

    static public void irTelaSetup() {
        guiServidor.telaSetup();
    }

    static public void adicionarAoLog(String log) {
        logs.add(log);
        guiServidor.adicionarAoLog(log);
    }

    static public void reportarErro(String erro) {
        adicionarAoLog(erro);
        guiServidor.reportarErro(erro);
    }

    AppServidor(ServerSocket serverSocket) {
        this.serverSocket = serverSocket;
        start();
    }

    /**
    * Override java.language.Thread
    */
    @Override
    public void run() {
        try {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                new TCPServidor(clientSocket, message -> {
                    adicionarAoLog("Recebeu: " + message);
                    RespostaProcessamento resposta = ProcessamentoServidor.processarMensagem(message);;
                    if(resposta.getErro() != null)
                        adicionarAoLog("Erro ao processar mensagem: " + resposta.getErro());
                    adicionarAoLog("Enviou: " + resposta.getResposta());
                    return resposta.getResposta();
                });
                System.out.println("Novo cliente conectado: " + clientSocket.getRemoteSocketAddress());
            }
        } catch (IOException e) {
            reportarErro("Erro ao aceitar conexões: " + e.getMessage());
            irTelaSetup();
        } finally {
            try {
                serverSocket.close();
            } catch (IOException e) {
                reportarErro("Erro ao fechar o servidor: " + e.getMessage());
            }
        }
    }
}
