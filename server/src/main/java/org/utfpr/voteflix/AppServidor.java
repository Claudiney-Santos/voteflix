package org.utfpr.voteflix;

import java.io.IOException;
import java.net.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import java.sql.Connection;
import java.sql.SQLException;

import io.jsonwebtoken.Claims;

public class AppServidor extends SwingWorker<Void, Void> {
    static protected GUIServidor guiServidor;
    static protected ProcessamentoServidor processamentoServidor;

    static protected List<String> logs;
    static protected Map<String, Set<String>> tokenIps;

    protected ServerSocket serverSocket;

    static public void main(String[] args) {
        logs = Collections.synchronizedList(new ArrayList<String>());
        tokenIps = Collections.synchronizedMap(new HashMap<String, Set<String>>());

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
            if(tokenIps.isEmpty()) {
                usuarios.append("Nenhum usuário conectado.");
            } else {
                for(String token : tokenIps.keySet()) {
                    try {
                        Claims claims = validarToken(token);
                        String username = (String) claims.get("username");
                        int id = claims.get("id", Integer.class);
                        String funcao = (String) claims.get("funcao");
                        Set<String> ips = tokenIps.get(token);
                        usuarios.append("Usuário: " + username + " (id: " + id + ", funcao: " + funcao + ", ips: " + ips + ")\n");
                    } catch (Exception e) { }
                }
            }
            return usuarios;
        });

        processamentoServidor = new ProcessamentoServidor();
        processamentoServidor.setCallbackValidateLogin((username, password, clientIp) -> {
            return DatabaseManager.validateUserCredentials(username, password);
        });
        processamentoServidor.setCallbackOnLogin((user, clientIp) -> {
            String token = pegarToken(user);
            if(token == null)
                token = JWTUtil.generateToken(user);
            try {
                Claims claims = validarToken(token);
                int id = (int) claims.get("id");
                String usuario = (String) claims.get("username");
                String funcao = (String) claims.get("funcao");
                String mensagem;

                if(tokenIps.containsKey(token)) {
                    Set<String> ips = tokenIps.get(token);
                    ips.add(clientIp);
                    mensagem = usuario + " (id: " + id + ", funcao: " + funcao + ") relogou a partir do ip " + clientIp;
                } else {
                    Set<String> ips = Collections.synchronizedSet(new HashSet<String>());
                    ips.add(clientIp);
                    tokenIps.put(token, ips);
                    mensagem = "Usuário " + usuario + " (id: " + id + ", funcao: " + funcao + ") logou com sucesso a partir de " + clientIp;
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
        processamentoServidor.setCallbackValidateLogout((token, clientIp) -> {
            try {
                validarToken(token);
                if(!tokenIps.containsKey(token))
                    throw ProtocoloException.erroCodigo(404);
            } catch (ProtocoloException e) {
                throw e;
            } catch (Exception e) {
                throw ProtocoloException.erroCodigo(500);
            }

        });
        processamentoServidor.setCallbackOnLogout((token, clientIp) -> {
            try {
                Claims claims = validarToken(token);
                if(claims == null)
                    throw ProtocoloException.erroCodigo(404);
                String username = (String) claims.get("username");
                String id = claims.get("id").toString();
                String funcao = (String) claims.get("funcao");
                SwingUtilities.invokeLater(() -> {
                    adicionarAoLog("Usuário " + username + " (id: " + id + ", funcao: " + funcao + ", ip: " + clientIp + ") deslogou com sucesso.");
                });
                if(tokenIps.containsKey(token)) {
                    Set<String> ips = tokenIps.get(token);
                    ips.remove(clientIp);
                    if(ips.isEmpty())
                        tokenIps.remove(token);
                }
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

        processamentoServidor.setCallbackCriarReview((token, idFilme, tituloReview, descricaoReview, ratingReview) -> {
            try {
                Claims claims = validarToken(token);
                String username = (String) claims.get("username");
                String funcao = (String) claims.get("funcao");
                int idUsuario = (int) claims.get("id");
                if(funcao.equals("admin"))
                    throw ProtocoloException.erroCodigo(403);
                if(!DatabaseManager.isMovieIdRegistered(idFilme))
                    throw ProtocoloException.erroCodigo(404);
                if(DatabaseManager.getReview(idFilme, idUsuario) != null)
                    throw ProtocoloException.erroCodigo(409);
                double ratingReviewDouble = (double) ratingReview;
                DatabaseManager.addReview(idFilme, idUsuario, ratingReviewDouble, tituloReview, descricaoReview);
                SwingUtilities.invokeLater(() -> {
                    adicionarAoLog("Usuário " + username + " criou review para o filme de id " + idFilme + " com sucesso.");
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

        processamentoServidor.setCallbackListarReviewsUsuario(token -> {
            try {
                Claims claims = validarToken(token);
                String funcao = (String) claims.get("funcao");
                int id = (int) claims.get("id");
                if(funcao.equals("admin"))
                    throw ProtocoloException.erroCodigo(403);
                return DatabaseManager.getUserReviews(id);
            } catch (ProtocoloException e) {
                throw e;
            } catch (Exception e) {
                System.out.println(e.getMessage());
                throw ProtocoloException.erroCodigo(500);
            }
        });
        processamentoServidor.setCallbackBuscarFilmesPorId((token, idFilme) -> {
            try {
                validarToken(token);
                Movie movie = DatabaseManager.getMovieById(idFilme);
                if(movie == null)
                    throw ProtocoloException.erroCodigo(404);
                ArrayList<Review> reviews = DatabaseManager.getMovieReviews(idFilme);
                return new Pair<Movie, ArrayList<Review>>(movie, reviews);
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

        processamentoServidor.setCallbackEditarReview((token, idReview, novoTituloReview, novaDescricaoReview, novoRatingReview) -> {
            try {
                Claims claims = validarToken(token);
                String username = (String) claims.get("username");
                String funcao = (String) claims.get("funcao");
                int idUsuario = (int) claims.get("id");
                if(funcao.equals("admin"))
                    throw ProtocoloException.erroCodigo(403);
                Review review = DatabaseManager.getReview(idReview);
                if(review == null || !review.getUsername().equals(username))
                    throw ProtocoloException.erroCodigo(404);
                double novoRatingReviewDouble = (double) novoRatingReview;
                DatabaseManager.updateReview(idReview, novoRatingReviewDouble, novoTituloReview, novaDescricaoReview);
                SwingUtilities.invokeLater(() -> {
                    adicionarAoLog("Usuário " + username + " editou sua review com id " + idReview + " com sucesso.");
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

        processamentoServidor.setCallbackExcluirReview((token, idReview) -> {
            try {
                Claims claims = validarToken(token);
                String username = (String) claims.get("username");
                String funcao = (String) claims.get("funcao");
                int idUsuario = (int) claims.get("id");
                Review review = DatabaseManager.getReview(idReview);
                if(review == null)
                    throw ProtocoloException.erroCodigo(404);
                else if(!review.getUsername().equals(username) && !funcao.equals("admin"))
                    throw ProtocoloException.erroCodigo(403);
                DatabaseManager.removeReview(idReview);
                SwingUtilities.invokeLater(() -> {
                    if(funcao.equals("admin"))
                        adicionarAoLog("Admin excluiu a review com id " + idReview + " do usuário " + review.getUsername() + " com sucesso.");
                    else
                        adicionarAoLog("Usuário " + username + " excluiu sua review com id " + idReview + " com sucesso.");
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
                if(tokenUsuario != null) {
                    tokenIps.remove(tokenUsuario);
                }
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
                tokenIps.remove(token);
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
        for(String token : tokenIps.keySet()) {
            try {
                Claims claims = validarToken(token);
                if(claims == null)
                    continue;
                String username_ = (String) claims.get("username");
                int id_ = (int) claims.get("id");
                if(username.equals(username_) && id == id_)
                    return token;
            } catch (Exception e) {
                tokenIps.remove(token);
            }
        }
        return null;
    }

    static public String pegarToken(int idUsuario) {
        for(String token : tokenIps.keySet()) {
            try {
                Claims claims = validarToken(token);
                if(claims == null)
                    continue;
                int id_ = (int) claims.get("id");
                if(idUsuario == id_)
                    return token;
            } catch (Exception e) {
                tokenIps.remove(token);
            }
        }
        return null;
    }

    static public String pegarToken(String clienteIp) {
        for(String token : tokenIps.keySet()) {
            Set<String> ips = tokenIps.get(token);
            if(ips.contains(clienteIp))
                return token;
        }
        return null;
    }

    static public void desvincularIp(String ip) {
        for(String token : tokenIps.keySet()) {
            Set<String> ips = tokenIps.get(token);
            if(!ips.contains(ip))
                continue;
            ips.remove(ip);
            if(ips.isEmpty())
                tokenIps.remove(token);
        }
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
                String ip = clientSocket.getRemoteSocketAddress().toString();
                socket.setOnMessageReceived(message -> {
                    RespostaProcessamento resposta = processamentoServidor.processarMensagem(message, ip);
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
                socket.setOnSocketClosed(() -> {
                    desvincularIp(ip);
                    System.out.println("Cliente desconectado: " + clientSocket.getRemoteSocketAddress());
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
