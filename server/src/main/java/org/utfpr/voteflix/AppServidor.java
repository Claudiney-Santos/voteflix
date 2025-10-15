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
    static protected List<String> usuariosConectados;

    protected ServerSocket serverSocket;

    static public void main(String[] args) {
        logs = Collections.synchronizedList(new ArrayList<String>());
        usuariosConectados = Collections.synchronizedList(new ArrayList<String>());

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
        processamentoServidor.setCallbackValidateLogin((username, password) -> {
            return DatabaseManager.validateUserCredentials(username, password);
        });
        processamentoServidor.setCallbackOnLogin((usuario, id) -> {
            String token = pegarToken(usuario, id);
            if(token == null)
                token = JWTUtil.generateToken(usuario, id);
            try {
                var claims = JWTUtil.validateToken(token);
                String funcao = (String) claims.get("funcao");
                String mensagem;
                if(usuariosConectados.contains(token))
                    mensagem = usuario + " (ID: " + id + ", Função: " + funcao + ") tentou logar, mas já estava logado.";
                else {
                    mensagem = "Usuário " + usuario + " (ID: " + id + ", Função: " + funcao + ") logou com sucesso.";
                    usuariosConectados.add(token);
                }
                SwingUtilities.invokeLater(() -> {
                    adicionarAoLog(mensagem);
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    reportarErro("Erro ao validar token de login: " + e.getMessage());
                });
            }
            return token;
        });
        processamentoServidor.setCallbackValidateLogout(token -> {
            if(!usuariosConectados.contains(token))
                throw ProtocoloException.erroCodigo(404);

        });
        processamentoServidor.setCallbackOnLogout(token -> {
            try {
                var claims = JWTUtil.validateToken(token);
                String username = (String) claims.get("username");
                String id = claims.get("id").toString();
                String funcao = (String) claims.get("funcao");
                SwingUtilities.invokeLater(() -> {
                    adicionarAoLog("Usuário " + username + " (ID: " + id + ", Função: " + funcao + ") deslogou com sucesso.");
                });
                usuariosConectados.remove(token);
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    reportarErro("Erro ao validar token de logout: " + e.getMessage());
                });
            };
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

    static public String pegarToken(String username, int id) {
        for(String token : usuariosConectados) {
            try {
                var claims = JWTUtil.validateToken(token);
                String user = (String) claims.get("username");
                int userId = (int) claims.get("id");
                if(user.equals(username) && userId == id)
                    return token;
            } catch (Exception e) {}
        }
        return null;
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
