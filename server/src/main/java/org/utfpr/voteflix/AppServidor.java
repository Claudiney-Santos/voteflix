package org.utfpr.voteflix;

import java.io.IOException;
import java.net.*;
import java.util.ArrayList;

public class AppServidor extends Thread {
    static private GUIServidor guiServidor;
    static private ArrayList<Socket> clientesConectados;

    private ServerSocket serverSocket;

    public static void main(String[] args) {
        clientesConectados = new ArrayList<Socket>();

        System.out.println("Hello World, Server!");
        guiServidor = new GUIServidor();
        irTelaSetup();
    }

    static public void irTelaSetup() {
        guiServidor.telaSetup(porta -> {
            ServerSocket serverSocket = null;
            try {
                serverSocket = new ServerSocket(porta);
                System.out.println("Servidor iniciado na porta " + porta);
                new AppServidor(serverSocket);
                guiServidor.telaMenuServidor(serverSocket);
            } catch (Exception e) {
                guiServidor.reportarErro("Erro ao iniciar o servidor: " + e.getMessage());
            }
        });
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
                    String resposta = message.toUpperCase();
                    guiServidor.adicionarAoLog("Servidor recebeu: " + message);
                    if(message.toUpperCase().equals("BYE"))
                        return null;
                    guiServidor.adicionarAoLog("Servidor enviou: " + resposta);
                    return resposta;
                });
                System.out.println("Novo cliente conectado: " + clientSocket.getRemoteSocketAddress());
            }
        } catch (IOException e) {
            guiServidor.reportarErro("Erro ao aceitar conexões: " + e.getMessage());
            irTelaSetup();
        } finally {
            try {
                serverSocket.close();
            } catch (IOException e) {
                guiServidor.reportarErro("Erro ao fechar o servidor: " + e.getMessage());
            }
        }
    }
}
