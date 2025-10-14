package org.utfpr.voteflix;

import java.io.IOException;
import java.net.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import org.json.JSONException;
import org.json.JSONObject;

import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.SQLException;

import org.utfpr.voteflix.Util;

public class AppServidor extends SwingWorker<Void, Void> {
    static protected GUIServidor guiServidor;
    static protected ProcessamentoServidor processamentoServidor;

    static protected List<String> logs;

    protected ServerSocket serverSocket;

    static public void main(String[] args) {
        logs = Collections.synchronizedList(new ArrayList<String>());

        try(Connection connection = DatabaseManager.initializeDatabase()) {
            if (connection != null) {
                System.out.println("Conectado ao banco de dados SQLite.");
                System.out.println("Localização do banco: " + DatabaseManager.getDatabasePath());
            }
        } catch (SQLException e) {
            System.out.println("Erro ao conectar ao banco de dados SQLite: " + e.getMessage());
            return;
        }

        System.out.println("Hello World, Server!");
        guiServidor = new GUIServidor();
        guiServidor.setCallbackIniciarServidor(porta -> {
            try {
                ServerSocket serverSocket = new ServerSocket(porta);
                System.out.println("Servidor iniciado na porta " + porta);
                new AppServidor(serverSocket);
                guiServidor.setPorta(porta);
                guiServidor.telaMenuServidor();
            } catch (Exception e) {
                reportarErro("Erro ao iniciar o servidor: " + e.getMessage());
            }
        });

        processamentoServidor = new ProcessamentoServidor();
        processamentoServidor.setCallbackOnLogin(id ->
            SwingUtilities.invokeLater((() -> {
                adicionarAoLog("Usuário " + id + " logou com sucesso.");
            })
        ));
        processamentoServidor.setCallbackOnValidateLogin((username, password) -> {
            return DatabaseManager.validateUserCredentials(username, password);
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
        // start();
        execute();
    }

    @Override
    public Void doInBackground() {
        try {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                new TCPServidor(clientSocket, message -> {
                    RespostaProcessamento resposta = processamentoServidor.processarMensagem(message);;
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            adicionarAoLog("Recebeu: " + message);
                            if(resposta.getErro() != null)
                                adicionarAoLog("Erro ao processar mensagem: " + resposta.getErro());
                            adicionarAoLog("Enviou: " + resposta.getResposta());
                        }
                    });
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
        return null;
    }
}
