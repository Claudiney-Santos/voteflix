package org.utfpr.voteflix;

import java.io.IOException;
import java.net.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import java.sql.Connection;
import java.sql.SQLException;

import io.jsonwebtoken.Claims;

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
        guiServidor.setCallbackMostrarUsuarios(() -> {
            StringBuilder usuarios = new StringBuilder();
            if(usuariosConectados.isEmpty()) {
                usuarios.append("Nenhum usuário conectado.");
            } else {
                for(String token : usuariosConectados) {
                    try {
                        Claims claims = validarToken(token);
                        String username = (String) claims.get("username");
                        int id = claims.get("id", Integer.class);
                        String funcao = (String) claims.get("funcao");
                        usuarios.append("Usuário: " + username + " (id: " + id + ", funcao: " + funcao + ")\n");
                    } catch (Exception e) { }
                }
            }
            return usuarios;
        });

        processamentoServidor = new ProcessamentoServidor();
        processamentoServidor.setCallbackValidateLogin((username, password) -> {
            return DatabaseManager.validateUserCredentials(username, password);
        });
        processamentoServidor.setCallbackOnLogin(user -> {
            String token = pegarToken(user);
            if(token == null)
                token = JWTUtil.generateToken(user);
            try {
                Claims claims = validarToken(token);
                int id = (int) claims.get("id");
                String usuario = (String) claims.get("username");
                String funcao = (String) claims.get("funcao");
                String mensagem;
                if(usuariosConectados.contains(token))
                    mensagem = usuario + " (id: " + id + ", funcao: " + funcao + ") tentou logar, mas já estava logado.";
                else {
                    mensagem = "Usuário " + usuario + " (id: " + id + ", funcao: " + funcao + ") logou com sucesso.";
                    usuariosConectados.add(token);
                }
                SwingUtilities.invokeLater(() -> {
                    adicionarAoLog(mensagem);
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    reportarErro("Erro ao realizar login: " + e.getMessage());
                });
            }
            return token;
        });
        processamentoServidor.setCallbackValidateLogout(token -> {
            try {
                validarToken(token);
                if(!usuariosConectados.contains(token))
                    throw ProtocoloException.erroCodigo(404);
            } catch (ProtocoloException e) {
                throw e;
            } catch (Exception e) {
                throw ProtocoloException.erroCodigo(500);
            }

        });
        processamentoServidor.setCallbackOnLogout(token -> {
            try {
                Claims claims = validarToken(token);
                if(claims == null)
                    throw ProtocoloException.erroCodigo(404);
                String username = (String) claims.get("username");
                String id = claims.get("id").toString();
                String funcao = (String) claims.get("funcao");
                SwingUtilities.invokeLater(() -> {
                    adicionarAoLog("Usuário " + username + " (id: " + id + ", funcao: " + funcao + ") deslogou com sucesso.");
                });
                usuariosConectados.remove(token);
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    reportarErro("Erro ao realizar logout: " + e.getMessage());
                });
            };
        });

        processamentoServidor.setCallbackCriarFilme((token, titulo, ano, diretor, sinopse, generos) -> {
            try {
                Claims claims = validarToken(token);
                String funcao = (String) claims.get("funcao");
                if(!funcao.equals("admin"))
                    throw ProtocoloException.erroCodigo(403);
                if(DatabaseManager.isMovieRegistered(titulo, ano, diretor))
                    throw ProtocoloException.erroCodigo(409);
                DatabaseManager.addMovie(titulo, ano, diretor, sinopse, generos);
                SwingUtilities.invokeLater(() -> {
                    adicionarAoLog("Filme " + titulo + " criado com sucesso pelo admin.");
                });
            } catch (ProtocoloException e) {
                throw e;
            } catch (Exception e) {
                System.out.println(e.getMessage());
                throw ProtocoloException.erroCodigo(500);
            }
        });

        processamentoServidor.setCallbackCriarUsuario((username, password) -> {
            if(DatabaseManager.isUserRegistered(username))
                throw ProtocoloException.erroCodigo(409);
            DatabaseManager.registerUser(username, password);
            SwingUtilities.invokeLater(() -> {
                adicionarAoLog("Usuário " + username + " criado com sucesso.");
            });
        });

        processamentoServidor.setCallbackListarFilmes((String token) -> {
            try {
                validarToken(token);
                return DatabaseManager.getAllMovies();
            } catch (ProtocoloException e) {
                throw e;
            } catch (Exception e) {
                System.out.println(e.getMessage());
                throw ProtocoloException.erroCodigo(500);
            }
        });

        processamentoServidor.setCallbackListarUsuarios((String token) -> {
            try {
                Claims claims = validarToken(token);
                String funcao = (String) claims.get("funcao");
                if(!funcao.equals("admin"))
                    throw ProtocoloException.erroCodigo(403);
                return DatabaseManager.getAllUsers();
            } catch (ProtocoloException e) {
                throw e;
            } catch (Exception e) {
                System.out.println(e.getMessage());
                throw ProtocoloException.erroCodigo(500);
            }
        });

        processamentoServidor.setCallbackListarUsuarioProprio((token) -> {
            try {
                Claims claims = validarToken(token);
                String username = (String) claims.get("username");
                int id = (int) claims.get("id");
                if(id != DatabaseManager.getUserId(username))
                    throw ProtocoloException.erroCodigo(404);
                return username;
            } catch (ProtocoloException e) {
                throw e;
            } catch (Exception e) {
                throw ProtocoloException.erroCodigo(500);
            }
        });

        processamentoServidor.setCallbackAdminEditarFilme((token, idFilme, novoTitulo, novoAno, novoDiretor, novaSinopse, novosGeneros) -> {
            try {
                Claims claims = validarToken(token);
                String funcao = (String) claims.get("funcao");
                if(!funcao.equals("admin"))
                    throw ProtocoloException.erroCodigo(403);
                if(!DatabaseManager.isMovieIdRegistered(idFilme))
                    throw ProtocoloException.erroCodigo(404);
                if(DatabaseManager.isMovieRegistered(novoTitulo, novoAno, novoDiretor))
                    throw ProtocoloException.erroCodigo(409);
                DatabaseManager.updateMovie(idFilme, novoTitulo, novoDiretor, novoAno, novosGeneros, novaSinopse);
                SwingUtilities.invokeLater(() -> {
                    adicionarAoLog("Filme com id " + idFilme + " editado com sucesso pelo admin.");
                });
            } catch (ProtocoloException e) {
                throw e;
            } catch (Exception e) {
                System.out.println(e.getMessage());
                throw ProtocoloException.erroCodigo(500);
            }
        });

        processamentoServidor.setCallbackAdminEditarUsuario((token, idUsuario, novaSenha) -> {
            try {
                Claims claims = validarToken(token);
                String funcao = (String) claims.get("funcao");
                if(!funcao.equals("admin"))
                    throw ProtocoloException.erroCodigo(403);
                if(!DatabaseManager.isUserIdRegistered(idUsuario))
                    throw ProtocoloException.erroCodigo(404);
                DatabaseManager.updateUserPasswordById(idUsuario, novaSenha);
                SwingUtilities.invokeLater(() -> {
                    adicionarAoLog("Usuário com id " + idUsuario + " teve sua senha alterada com sucesso pelo admin.");
                });
            } catch (ProtocoloException e) {
                throw e;
            } catch (Exception e) {
                throw ProtocoloException.erroCodigo(500);
            }
        });

        processamentoServidor.setCallbackEditarProprioUsuario((token, novaSenha) -> {
            try {
                Claims claims = validarToken(token);
                String username = (String) claims.get("username");
                int id = (int) claims.get("id");
                if(id != DatabaseManager.getUserId(username))
                    throw ProtocoloException.erroCodigo(404);
                DatabaseManager.updateUserPassword(username, novaSenha);
                SwingUtilities.invokeLater(() -> {
                    adicionarAoLog("Usuário " + username + " alterou sua senha com sucesso.");
                });
            } catch (ProtocoloException e) {
                throw e;
            } catch (Exception e) {
                throw ProtocoloException.erroCodigo(500);
            }
        });

        processamentoServidor.setCallbackAdminExcluirFilme((token, idFilme) -> {
            try {
                Claims claims = validarToken(token);
                String funcao = (String) claims.get("funcao");
                if(!funcao.equals("admin"))
                    throw ProtocoloException.erroCodigo(403);
                if(!DatabaseManager.isMovieIdRegistered(idFilme))
                    throw ProtocoloException.erroCodigo(404);
                DatabaseManager.removeMovie(idFilme);
                SwingUtilities.invokeLater(() -> {
                    adicionarAoLog("Filme com id " + idFilme + " excluído com sucesso pelo admin.");
                });
            } catch (ProtocoloException e) {
                throw e;
            } catch (Exception e) {
                System.out.println(e.getMessage());
                throw ProtocoloException.erroCodigo(500);
            }
        });

        processamentoServidor.setCallbackAdminExcluirUsuario((token, idUsuario) -> {
            try {
                Claims claims = validarToken(token);
                String funcao = (String) claims.get("funcao");
                int id = (int) claims.get("id");
                if(!funcao.equals("admin") || id == idUsuario)
                    throw ProtocoloException.erroCodigo(403);
                if(!DatabaseManager.isUserIdRegistered(idUsuario))
                    throw ProtocoloException.erroCodigo(404);
                DatabaseManager.removeUser(idUsuario);
                String tokenUsuario = pegarToken(idUsuario);
                if(tokenUsuario != null)
                    usuariosConectados.remove(tokenUsuario);
                SwingUtilities.invokeLater(() -> {
                    adicionarAoLog("Usuário com id " + idUsuario + " excluído com sucesso pelo admin.");
                });
            } catch (ProtocoloException e) {
                throw e;
            } catch (Exception e) {
                System.out.println(e.getMessage());
                throw ProtocoloException.erroCodigo(500);
            }
        });

        processamentoServidor.setCallbackExcluirProprioUsuario(token -> {
            try {
                Claims claims = validarToken(token);
                String username = (String) claims.get("username");
                int id = (int) claims.get("id");
                String funcao = (String) claims.get("funcao");
                if(funcao.equals("admin"))
                    throw ProtocoloException.erroCodigo(403);
                DatabaseManager.removeUser(id);
                usuariosConectados.remove(token);
                SwingUtilities.invokeLater(() -> {
                    adicionarAoLog("Usuário " + username + " excluiu sua conta com sucesso.");
                });
            } catch (ProtocoloException e) {
                throw e;
            } catch (Exception e) {
                System.out.println(e.getMessage());
                throw ProtocoloException.erroCodigo(500);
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

    static public String pegarToken(User user) {
        String username = user.getUsername();
        int id = user.getId();
        for(String token : usuariosConectados) {
            try {
                Claims claims = validarToken(token);
                if(claims == null)
                    continue;
                String username_ = (String) claims.get("username");
                int id_ = (int) claims.get("id");
                if(username.equals(username_) && id == id_)
                    return token;
            } catch (Exception e) {
                usuariosConectados.remove(token);
            }
        }
        return null;
    }

    static public String pegarToken(int idUsuario) {
        for(String token : usuariosConectados) {
            try {
                Claims claims = validarToken(token);
                if(claims == null)
                    continue;
                int id_ = (int) claims.get("id");
                if(idUsuario == id_)
                    return token;
            } catch (Exception e) {
                usuariosConectados.remove(token);
            }
        }
        return null;
    }

    static public Claims validarToken(String token) throws ProtocoloException {
        try {
            Claims claims = JWTUtil.validateToken(token);
            String username = (String) claims.get("username");
            if(!DatabaseManager.isUserRegistered(username))
                throw ProtocoloException.erroCodigo(401);
            return claims;
        } catch (Exception e) {
            throw ProtocoloException.erroCodigo(401);
        }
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
                TCPServidor socket = new TCPServidor(clientSocket);
                socket.setOnMessageReceived(message -> {
                    RespostaProcessamento resposta = processamentoServidor.processarMensagem(message);
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            adicionarAoLog("Recebeu: " + message);
                            if(resposta.getErro() != null)
                                adicionarAoLog("Erro ao processar mensagem: " + resposta.getErro());
                            adicionarAoLog("Enviou: " + resposta.getResposta());
                        }
                    });
                    return resposta;
                });
                socket.start();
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
