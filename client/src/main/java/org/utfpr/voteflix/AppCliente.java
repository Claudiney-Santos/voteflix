package org.utfpr.voteflix;

import org.json.*;
import java.io.*;
import java.net.*;
import javax.swing.*;
import java.util.ArrayList;

public class AppCliente {
    static protected GUICliente guiCliente;
    static protected Socket echoSocket;
    static protected PrintWriter out;
    static protected BufferedReader in;
    static protected String servidorIp;
    static protected int servidorPorta;

    static protected boolean ehAdmin;

    static protected ProcessamentoCliente processamentoCliente;

    static protected String tokenAcesso;
    static protected ArrayList<Movie> filmesCarregados;

    static protected ArrayList<String> logs;

    static public void main(String[] args) {
        echoSocket = null;
        out = null;
        in = null;
        servidorIp = null;
        servidorPorta = -1;
        ehAdmin = false;

        logs = new ArrayList<String>();

        processamentoCliente = new ProcessamentoCliente();
        processamentoCliente.setOnLoginCallback(new ProcessamentoCliente.OnLoginCallback() {
            @Override
            public void onSuccess(String mensagem, String token) {
                tokenAcesso = token;
                SwingUtilities.invokeLater(() -> {
                    // guiCliente.mostrarMensagem("Login efetuado com sucesso!\nMensagem recebida:\n" + mensagem);
                    guiCliente.telaPrincipal();
                });
            }

            @Override
            public void onError(String status, Exception e) {
                SwingUtilities.invokeLater(() -> {
                    ehAdmin = false;
                    guiCliente.setIsAdmin(ehAdmin);
                    guiCliente.reportarErro(e.getMessage());
                    guiCliente.telaLogin();
                    switch(status) {
                        case "401":
                            tokenAcesso = null;
                            fecharConexoes();
                            guiCliente.telaInicial();
                            break;
                        default:
                            break;
                    }
                });
            }
        });
        processamentoCliente.setOnLogoutCallback(new ProcessamentoCliente.OnLogoutCallback() {
            @Override
            public void onSuccess(String mensagem) {
                SwingUtilities.invokeLater(() -> {
                    ehAdmin = false;
                    guiCliente.setIsAdmin(ehAdmin);
                    // guiCliente.mostrarMensagem("Logout efetuado com sucesso.\nMensagem recebida:\n" + mensagem);
                    fecharConexoes();
                    guiCliente.telaInicial();
                });
                tokenAcesso = null;
            }

            @Override
            public void onError(String status, Exception e) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro(e.getMessage());
                    switch(status) {
                        case "401":
                            tokenAcesso = null;
                            fecharConexoes();
                            guiCliente.telaInicial();
                            break;
                        default:
                            break;
                    }
                });
            }
        });

        processamentoCliente.setOnCriarFilmeCallback(new ProcessamentoCliente.OnCriarFilmeCallback() {
            @Override
            public void onSuccess(String mensagem) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.mostrarMensagem("Filme criado com sucesso!\nMensagem recebida:\n" + mensagem);
                    guiCliente.irParaTelaFilmes();
                });
            }

            @Override
            public void onError(String status, Exception e) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro(e.getMessage());
                    switch(status) {
                        case "401":
                            tokenAcesso = null;
                            fecharConexoes();
                            guiCliente.telaInicial();
                            break;
                        case "403":
                            ehAdmin = false;
                            guiCliente.setIsAdmin(ehAdmin);
                            guiCliente.telaPrincipal();
                            break;
                        default:
                            break;
                    }
                });
            }
        });

        processamentoCliente.setOnCriarReviewCallback(new ProcessamentoCliente.OnCriarReviewCallback() {
            @Override
            public void onSuccess(String mensagem) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.mostrarMensagem("Review criada com sucesso!\nMensagem recebida:\n" + mensagem);
                    guiCliente.irParaTelaFilmes();
                });
            }

            @Override
            public void onError(String status, Exception e) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro(e.getMessage());
                    switch(status) {
                        case "401":
                            tokenAcesso = null;
                            fecharConexoes();
                            guiCliente.telaInicial();
                            break;
                        default:
                            break;
                    }
                });
            }
        });

        processamentoCliente.setOnCriarUsuarioCallback(new ProcessamentoCliente.OnCriarUsuarioCallback() {
            @Override
            public void onSuccess(String mensagem) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.mostrarMensagem("Conta criada com sucesso! Agora você pode fazer login.\nMensagem recebida:\n" + mensagem);
                    guiCliente.telaLogin();
                });
            }

            @Override
            public void onError(String status, Exception e) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro(e.getMessage());
                    guiCliente.telaCriarConta();
                    switch(status) {
                        case "401":
                            tokenAcesso = null;
                            fecharConexoes();
                            guiCliente.telaInicial();
                            break;
                        default:
                            break;
                    }
                });
            }
        });

        processamentoCliente.setOnListarFilmesCallback(new ProcessamentoCliente.OnListarFilmesCallback() {
            @Override
            public void onSuccess(String mensagem, ArrayList<Movie> filmes) {
                SwingUtilities.invokeLater(() -> {
                    if(tokenAcesso == null) {
                        SwingUtilities.invokeLater(() -> {
                            guiCliente.reportarErro("Você não está logado.");
                            guiCliente.telaLogin();
                        });
                        return;
                    }
                    filmesCarregados = filmes;
                    if(ehAdmin) {
                        System.out.println("Cliente é admin tentando ver filme...");
                        SwingUtilities.invokeLater(() -> {
                            // guiCliente.mostrarMensagem("Lista de filmes obtida com sucesso.\nMensagem recebida:\n" + mensagem);
                            guiCliente.telaFilmes(filmesCarregados, null);
                        });
                        return;
                    }
                    RespostaProcessamento resposta = processamentoCliente.listarReviewsUsuario(tokenAcesso);
                    if(resposta.getErro() != null) {
                        SwingUtilities.invokeLater(() ->
                            guiCliente.reportarErro("Erro ao processar listar reviews do usuário: " + resposta.getErro().getMessage())
                        );
                        return;
                    }
                    enviarMensagem(resposta.getResposta());
                });
            }

            @Override
            public void onError(String status, Exception e) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro(e.getMessage());
                    switch(status) {
                        case "401":
                            tokenAcesso = null;
                            fecharConexoes();
                            guiCliente.telaInicial();
                            break;
                        default:
                            guiCliente.telaPrincipal();
                            break;
                    }
                });
            }
        });

        processamentoCliente.setOnListarReviewsUsuarioCallback(new ProcessamentoCliente.OnListarReviewsUsuarioCallback() {
            @Override
            public void onSuccess(String mensagem, ArrayList<Review> reviews) {
                SwingUtilities.invokeLater(() -> {
                    // guiCliente.mostrarMensagem("Lista de filmes obtida com sucesso.\nMensagem recebida:\n" + mensagem);
                    // guiCliente.mostrarMensagem("Lista de reviews do usuário obtida com sucesso.\nMensagem recebida:\n" + mensagem);
                    guiCliente.telaFilmes(filmesCarregados, reviews);
                });
            }

            @Override
            public void onError(String status, Exception e) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro(e.getMessage());
                    switch(status) {
                        case "401":
                            tokenAcesso = null;
                            fecharConexoes();
                            guiCliente.telaInicial();
                            break;
                        default:
                            guiCliente.telaPrincipal();
                            break;
                    }
                });
            }
        });

        processamentoCliente.setOnBuscarFilmeIdCallback(new ProcessamentoCliente.OnBuscarFilmeIdCallback() {
            @Override
            public void onSuccess(String mensagem, Movie filme, ArrayList<Review> reviews) {
                SwingUtilities.invokeLater(() -> {
                    // guiCliente.mostrarMensagem("Filme obtido com sucesso.\nMensagem recebida:\n" + mensagem);
                    guiCliente.telaReviewsFilme(filme, reviews);
                });
            }

            @Override
            public void onError(String status, Exception e) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro(e.getMessage());
                    switch(status) {
                        case "401":
                            tokenAcesso = null;
                            fecharConexoes();
                            guiCliente.telaInicial();
                            break;
                        default:
                            guiCliente.telaPrincipal();
                            break;
                    }
                });
            }
        });

        processamentoCliente.setOnListarUsuariosCallback(new ProcessamentoCliente.OnListarUsuariosCallback() {
            @Override
            public void onSuccess(String mensagem, ArrayList<User> usuarios) {
                SwingUtilities.invokeLater(() -> {
                    // guiCliente.mostrarMensagem("Lista de usuários obtida com sucesso.\nMensagem recebida:\n" + mensagem);
                    guiCliente.telaUsuarios(usuarios);
                });
            }

            @Override
            public void onError(String status, Exception e) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro(e.getMessage());
                    switch(status) {
                        case "401":
                            tokenAcesso = null;
                            fecharConexoes();
                            guiCliente.telaInicial();
                            break;
                        case "403":
                            ehAdmin = false;
                            guiCliente.setIsAdmin(ehAdmin);
                            guiCliente.telaPrincipal();
                            break;
                        default:
                            guiCliente.telaPrincipal();
                            break;
                    }
                });
            }
        });

        processamentoCliente.setOnListarProprioUsuarioCallback(new ProcessamentoCliente.OnListarProprioUsuarioCallback() {
            @Override
            public void onSuccess(String mensagem, String usuario) {
                SwingUtilities.invokeLater(() -> {
                    // guiCliente.mostrarMensagem("Dados da conta obtidos com sucesso.\nMensagem recebida:\n" + mensagem);
                    guiCliente.telaConta(usuario);
                });
            }

            @Override
            public void onError(String status, Exception e) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro(e.getMessage());
                    switch(status) {
                        case "401":
                            tokenAcesso = null;
                            fecharConexoes();
                            guiCliente.telaInicial();
                            break;
                        default:
                            break;
                    }
                });
            }
        });

        processamentoCliente.setOnEditarFilmeCallback(new ProcessamentoCliente.OnEditarFilmeCallback() {
            @Override
            public void onSuccess(String mensagem) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.mostrarMensagem("Filme editado com sucesso.\nMensagem recebida:\n" + mensagem);
                    guiCliente.irParaTelaFilmes();
                });
            }

            @Override
            public void onError(String status, Exception e) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro(e.getMessage());
                    switch(status) {
                        case "401":
                            tokenAcesso = null;
                            fecharConexoes();
                            guiCliente.telaInicial();
                            break;
                        case "403":
                            ehAdmin = false;
                            guiCliente.setIsAdmin(ehAdmin);
                            guiCliente.telaPrincipal();
                            break;
                        default:
                            break;
                    }
                });
            }
        });

        processamentoCliente.setOnEditarReviewCallback(new ProcessamentoCliente.OnEditarReviewCallback() {
            @Override
            public void onSuccess(String mensagem) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.mostrarMensagem("Review editada com sucesso.\nMensagem recebida:\n" + mensagem);
                    guiCliente.irParaTelaFilmes();
                });
            }

            @Override
            public void onError(String status, Exception e) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro(e.getMessage());
                    switch(status) {
                        case "401":
                            tokenAcesso = null;
                            fecharConexoes();
                            guiCliente.telaInicial();
                            break;
                        default:
                            break;
                    }
                });
            }
        });

        processamentoCliente.setOnAdminEditarUsuarioCallback(new ProcessamentoCliente.OnAdminEditarUsuarioCallback() {
            @Override
            public void onSuccess(String mensagem) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.mostrarMensagem("Senha do usuário alterada com sucesso.\nMensagem recebida:\n" + mensagem);
                    guiCliente.irParaTelaUsuarios();
                });
            }

            @Override
            public void onError(String status, Exception e) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro(e.getMessage());
                    switch(status) {
                        case "401":
                            tokenAcesso = null;
                            fecharConexoes();
                            guiCliente.telaInicial();
                            break;
                        case "403":
                            ehAdmin = false;
                            guiCliente.setIsAdmin(ehAdmin);
                            guiCliente.telaPrincipal();
                            break;
                        default:
                            guiCliente.irParaTelaUsuarios();
                            break;
                    }
                });
            }
        });

        processamentoCliente.setOnEditarProprioUsuarioCallback(new ProcessamentoCliente.OnEditarProprioUsuarioCallback() {
            @Override
            public void onSuccess(String mensagem) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.mostrarMensagem("Senha alterada com sucesso.\nMensagem recebida:\n" + mensagem);
                    guiCliente.telaPrincipal();
                });
            }

            @Override
            public void onError(String status, Exception e) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro(e.getMessage());
                    switch(status) {
                        case "401":
                            tokenAcesso = null;
                            fecharConexoes();
                            guiCliente.telaInicial();
                            break;
                        default:
                            break;
                    }
                });
            }
        });

        processamentoCliente.setOnExcluirFilmeCallback(new ProcessamentoCliente.OnExcluirFilmeCallback() {
            @Override
            public void onSuccess(String mensagem) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.mostrarMensagem("Filme excluído com sucesso.\nMensagem recebida:\n" + mensagem);
                    guiCliente.irParaTelaFilmes();
                });
            }

            @Override
            public void onError(String status, Exception e) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro(e.getMessage());
                    switch(status) {
                        case "401":
                            tokenAcesso = null;
                            fecharConexoes();
                            guiCliente.telaInicial();
                            break;
                        case "403":
                            ehAdmin = false;
                            guiCliente.setIsAdmin(ehAdmin);
                            guiCliente.telaPrincipal();
                            break;
                        default:
                            break;
                    }
                });
            }
        });

        processamentoCliente.setOnExcluirReviewCallback(new ProcessamentoCliente.OnExcluirReviewCallback() {
            @Override
            public void onSuccess(String mensagem) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.mostrarMensagem("Review excluída com sucesso.\nMensagem recebida:\n" + mensagem);
                    guiCliente.irParaTelaFilmes();
                });
            }

            @Override
            public void onError(String status, Exception e) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro(e.getMessage());
                    switch(status) {
                        case "401":
                            tokenAcesso = null;
                            fecharConexoes();
                            guiCliente.telaInicial();
                            break;
                        default:
                            break;
                    }
                });
            }
        });

        processamentoCliente.setOnExcluirProprioUsuarioCallback(new ProcessamentoCliente.OnExcluirProprioUsuarioCallback() {
            @Override
            public void onSuccess(String mensagem) {
                tokenAcesso = null;
                fecharConexoes();
                SwingUtilities.invokeLater(() -> {
                    guiCliente.mostrarMensagem("Conta excluída com sucesso.\nMensagem recebida:\n" + mensagem);
                    guiCliente.telaInicial();
                });
            }

            @Override
            public void onError(String status, Exception e) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro(e.getMessage());
                    switch(status) {
                        case "401":
                            tokenAcesso = null;
                            fecharConexoes();
                            guiCliente.telaInicial();
                            break;
                        case "403":
                            ehAdmin = true;
                            guiCliente.setIsAdmin(ehAdmin);
                            guiCliente.telaPrincipal();
                            break;
                        default:
                            break;
                    }
                });
            }
        });

        processamentoCliente.setOnAdminExcluirUsuarioCallback(new ProcessamentoCliente.OnAdminExcluirUsuarioCallback() {
            @Override
            public void onSuccess(String mensagem) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.mostrarMensagem("Usuário excluído com sucesso.\nMensagem recebida:\n" + mensagem);
                    guiCliente.irParaTelaUsuarios();
                });
            }

            @Override
            public void onError(String status, Exception e) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro(e.getMessage());
                    switch(status) {
                        case "401":
                            tokenAcesso = null;
                            fecharConexoes();
                            guiCliente.telaInicial();
                            break;
                        case "403":
                            ehAdmin = false;
                            guiCliente.setIsAdmin(ehAdmin);
                            guiCliente.telaPrincipal();
                            break;
                        default:
                            guiCliente.irParaTelaUsuarios();
                            break;
                    }
                });
            }
        });

        guiCliente = new GUICliente(() -> {
            desconectarDoServidor();
        });

        guiCliente.setCallbackConectarServidor((endereco, porta) -> {
            System.out.println("Tentando conectar ao servidor em " + endereco + ":" + porta);

            try {
                servidorIp = endereco;
                servidorPorta = porta;
                conectarAoServidor();
                guiCliente.telaInicial();
            } catch (UnknownHostException e) {
                guiCliente.reportarErro("Host " + endereco + " nao encontrado!");
            } catch (IOException e) {
                guiCliente.reportarErro("Não foi possivel reservar I/O para conectar com " + endereco);
            }
        });

        guiCliente.setCallbackDesconectarServidor(() -> {
            desconectarDoServidor();
            guiCliente.telaConectarServidor();
        });

        guiCliente.setCallbackLogs(() -> {
            return logs;
        });


        guiCliente.setSendLoginCallback((usuario, senha) -> {
            RespostaProcessamento resposta = processamentoCliente.logar(usuario, senha);
            if(resposta.getErro() != null) {
                SwingUtilities.invokeLater(() ->
                    guiCliente.reportarErro("Erro ao processar login: " + resposta.getErro().getMessage())
                );
                return;
            }
            ehAdmin = usuario.equals("admin");
            guiCliente.setIsAdmin(ehAdmin);
            enviarMensagem(resposta.getResposta());
        });

        guiCliente.setSendLogoutCallback(() -> {
            if(tokenAcesso == null) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro("Você não está logado.");
                    guiCliente.telaInicial();
                });
                return;
            }
            RespostaProcessamento respostaProcessamento = processamentoCliente.logout(tokenAcesso);
            if(respostaProcessamento.getErro() != null) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro("Erro ao efetuar logout: " + respostaProcessamento.getErro().getMessage());
                });
            } else {
                enviarMensagem(respostaProcessamento.getResposta());
            }
        });

        guiCliente.setSendCriarFilmeCallback((titulo, diretor, ano, generosSelecionados, sinopse) -> {
            if(tokenAcesso == null) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro("Você não está logado.");
                    guiCliente.telaLogin();
                });
                return;
            }
            RespostaProcessamento resposta = processamentoCliente.criarFilme(tokenAcesso, titulo, diretor, ano, generosSelecionados, sinopse);
            if(resposta.getErro() != null) {
                SwingUtilities.invokeLater(() ->
                    guiCliente.reportarErro("Erro ao processar criar filme: " + resposta.getErro().getMessage())
                );
                return;
            }
            enviarMensagem(resposta.getResposta());
        });

        guiCliente.setSendCriarReviewCallback((int idFilme, int nota, String titulo, String descricao) -> {
            if(tokenAcesso == null) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro("Você não está logado.");
                    guiCliente.telaLogin();
                });
                return;
            }
            RespostaProcessamento resposta = processamentoCliente.criarReview(tokenAcesso, idFilme, titulo, descricao, nota);
            if(resposta.getErro() != null) {
                SwingUtilities.invokeLater(() ->
                    guiCliente.reportarErro("Erro ao processar criar review: " + resposta.getErro().getMessage())
                );
                return;
            }
            enviarMensagem(resposta.getResposta());
        });

        guiCliente.setSendCriarUsuarioCallback((usuario, senha) -> {
            RespostaProcessamento resposta = processamentoCliente.criarUsuario(usuario, senha);
            if(resposta.getErro() != null) {
                SwingUtilities.invokeLater(() ->
                    guiCliente.reportarErro("Erro ao processar login: " + resposta.getErro().getMessage())
                );
                return;
            }
            enviarMensagem(resposta.getResposta());
        });

        guiCliente.setSendListarFilmesCallback(() -> {
            if(tokenAcesso == null) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro("Você não está logado.");
                    guiCliente.telaLogin();
                });
                return;
            }
            RespostaProcessamento resposta = processamentoCliente.listarFilmes(tokenAcesso);
            if(resposta.getErro() != null) {
                SwingUtilities.invokeLater(() ->
                    guiCliente.reportarErro("Erro ao processar listar filmes: " + resposta.getErro().getMessage())
                );
                return;
            }
            enviarMensagem(resposta.getResposta());
        });

        guiCliente.setSendBuscarFilmeIdCallback(id -> {
            if(tokenAcesso == null) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro("Você não está logado.");
                    guiCliente.telaLogin();
                });
                return;
            }
            RespostaProcessamento resposta = processamentoCliente.buscarFilmeId(tokenAcesso, id);
            if(resposta.getErro() != null) {
                SwingUtilities.invokeLater(() ->
                    guiCliente.reportarErro("Erro ao processar buscar filme por ID: " + resposta.getErro().getMessage())
                );
                return;
            }
            enviarMensagem(resposta.getResposta());
        });

        guiCliente.setSendListarUsuariosCallback(() -> {
            if(tokenAcesso == null) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro("Você não está logado.");
                    guiCliente.telaLogin();
                });
                return;
            }
            RespostaProcessamento resposta = processamentoCliente.listarUsuarios(tokenAcesso);
            if(resposta.getErro() != null) {
                SwingUtilities.invokeLater(() ->
                    guiCliente.reportarErro("Erro ao processar listar usuários: " + resposta.getErro().getMessage())
                );
                return;
            }
            enviarMensagem(resposta.getResposta());
        });

        guiCliente.setSendListarProprioUsuarioCallback(() -> {
            if(tokenAcesso == null) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro("Você não está logado.");
                    guiCliente.telaLogin();
                });
                return;
            }
            RespostaProcessamento resposta = processamentoCliente.listarProprioUsuario(tokenAcesso);
            if(resposta.getErro() != null) {
                SwingUtilities.invokeLater(() ->
                    guiCliente.reportarErro("Erro ao processar pegar dados da conta: " + resposta.getErro().getMessage())
                );
                adicionarLog(resposta.getErro().getMessage());
                return;
            }
            enviarMensagem(resposta.getResposta());
        });

        guiCliente.setSendEditarFilmeCallback((int id, String titulo, String diretor, String ano, ArrayList<Genre> generosSelecionados, String sinopse) -> {
            if(tokenAcesso == null) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro("Você não está logado.");
                    guiCliente.telaLogin();
                });
                return;
            }
            RespostaProcessamento resposta = processamentoCliente.editarFilme(tokenAcesso, id, titulo, diretor, ano, generosSelecionados, sinopse);
            if(resposta.getErro() != null) {
                SwingUtilities.invokeLater(() ->
                    guiCliente.reportarErro("Erro ao processar editar filme: " + resposta.getErro().getMessage())
                );
                return;
            }
            enviarMensagem(resposta.getResposta());
        });

        guiCliente.setSendEditarReviewCallback((int idReview, int nota, String titulo, String descricao) -> {
            if(tokenAcesso == null) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro("Você não está logado.");
                    guiCliente.telaLogin();
                });
                return;
            }
            RespostaProcessamento resposta = processamentoCliente.editarReview(tokenAcesso, idReview, titulo, descricao, nota);
            if(resposta.getErro() != null) {
                SwingUtilities.invokeLater(() ->
                    guiCliente.reportarErro("Erro ao processar editar review: " + resposta.getErro().getMessage())
                );
                return;
            }
            enviarMensagem(resposta.getResposta());
        });

        guiCliente.setSendAdminEditarUsuario((int id, String novaSenha) -> {
            if(tokenAcesso == null) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro("Você não está logado.");
                    guiCliente.telaLogin();
                });
                return;
            }
            RespostaProcessamento resposta = processamentoCliente.adminEditarUsuario(tokenAcesso, id, novaSenha);
            if(resposta.getErro() != null) {
                SwingUtilities.invokeLater(() ->
                    guiCliente.reportarErro("Erro ao processar mudar senha do usuário: " + resposta.getErro().getMessage())
                );
                return;
            }
            enviarMensagem(resposta.getResposta());
        });

        guiCliente.setSendEditarProprioUsuarioCallback((novaSenha) -> {
            if(tokenAcesso == null) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro("Você não está logado.");
                    guiCliente.telaLogin();
                });
                return;
            }
            RespostaProcessamento resposta = processamentoCliente.editarProprioUsuario(tokenAcesso, novaSenha);
            if(resposta.getErro() != null) {
                SwingUtilities.invokeLater(() ->
                    guiCliente.reportarErro("Erro ao processar editar senha: " + resposta.getErro().getMessage())
                );
                return;
            }
            enviarMensagem(resposta.getResposta());
        });

        guiCliente.setSendExcluirFilmeCallback((int id) -> {
            if(tokenAcesso == null) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro("Você não está logado.");
                    guiCliente.telaLogin();
                });
                return;
            }
            RespostaProcessamento resposta = processamentoCliente.excluirFilme(tokenAcesso, id);
            if(resposta.getErro() != null) {
                SwingUtilities.invokeLater(() ->
                    guiCliente.reportarErro("Erro ao processar excluir filme: " + resposta.getErro().getMessage())
                );
                return;
            }
            enviarMensagem(resposta.getResposta());
        });

        guiCliente.setSendExcluirReviewCallback((int idReview) -> {
            if(tokenAcesso == null) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro("Você não está logado.");
                    guiCliente.telaLogin();
                });
                return;
            }
            RespostaProcessamento resposta = processamentoCliente.excluirReview(tokenAcesso, idReview);
            if(resposta.getErro() != null) {
                SwingUtilities.invokeLater(() ->
                    guiCliente.reportarErro("Erro ao processar excluir review: " + resposta.getErro().getMessage())
                );
                return;
            }
            enviarMensagem(resposta.getResposta());
        });

        guiCliente.setSendAdminExcluirUsuarioCallback((int id) -> {
            if(tokenAcesso == null) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro("Você não está logado.");
                    guiCliente.telaLogin();
                });
                return;
            }
            RespostaProcessamento resposta = processamentoCliente.adminExcluirUsuario(tokenAcesso, id);
            if(resposta.getErro() != null) {
                SwingUtilities.invokeLater(() ->
                    guiCliente.reportarErro("Erro ao processar excluir usuário: " + resposta.getErro().getMessage())
                );
                return;
            }
            enviarMensagem(resposta.getResposta());
        });

        guiCliente.setSendExcluirProprioUsuarioCallback(() -> {
            if(tokenAcesso == null) {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro("Você não está logado.");
                    guiCliente.telaLogin();
                });
                return;
            }
            RespostaProcessamento resposta = processamentoCliente.excluirProprioUsuario(tokenAcesso);
            if(resposta.getErro() != null) {
                SwingUtilities.invokeLater(() ->
                    guiCliente.reportarErro("Erro ao processar excluir conta: " + resposta.getErro().getMessage())
                );
                return;
            }
            enviarMensagem(resposta.getResposta());
        });

        guiCliente.telaConectarServidor();
    }

    static public void conectarAoServidor() throws IOException {
        if(echoSocket == null) {
            echoSocket = new Socket(servidorIp, servidorPorta);
            if(out != null) {
                out.close();
                out = null;
            }
            if(in != null) {
                in.close();
                in = null;
            }
        }
        if(out == null)
            out = new PrintWriter(echoSocket.getOutputStream(), true);
        if(in == null)
            in = new BufferedReader(new InputStreamReader(echoSocket.getInputStream()));
    }

    static public void desconectarDoServidor() {
        if(tokenAcesso == null || echoSocket == null || echoSocket.isClosed() || !echoSocket.isConnected()) {
            fecharConexoes();
            guiCliente.telaConectarServidor();
            return;
        }
        RespostaProcessamento respostaProcessamento = processamentoCliente.logout(tokenAcesso);
        if(respostaProcessamento.getErro() != null) {
            SwingUtilities.invokeLater(() -> {
                guiCliente.reportarErro("Erro ao efetuar logout: " + respostaProcessamento.getErro().getMessage());
            });
        } else {
            enviarMensagem(respostaProcessamento.getResposta());
            SwingUtilities.invokeLater(() -> {
                guiCliente.mostrarMensagem("Logout efetuado com sucesso.");
                guiCliente.telaConectarServidor();
            });
            tokenAcesso = null;
            fecharConexoes();
        }
    }

    static public void fecharConexoes() {
        try {
            if(out != null) {
                out.close();
                out = null;
            }
            if(in != null) {
                in.close();
                in = null;
            }
            if(echoSocket != null) {
                echoSocket.close();
                echoSocket = null;
            }
        } catch(Exception e) {
            guiCliente.reportarErro("Erro ao fechar conexões: " + e.getMessage());
        }
    }

    static public void adicionarLog(String log) {
        logs.add(log);
    }

    static public void enviarMensagem(String mensagem) {
        try {
            System.out.println("Enviando mensagem ao servidor: " + mensagem);
            if(echoSocket != null && (echoSocket.isClosed() || !echoSocket.isConnected()))
                echoSocket = null;
            if(echoSocket == null || out == null || in == null) {
                try {
                    System.out.println("Tentando reconectar ao servidor...");
                    conectarAoServidor();
                } catch(Exception e) {
                    SwingUtilities.invokeLater(() -> {
                        guiCliente.reportarErro("Cliente não conectado ao servidor.");
                        guiCliente.telaConectarServidor();
                    });
                    return;
                }
            }
            TCPCliente tcp = new TCPCliente(mensagem, out, in, guiCliente);
            tcp.setCallbackMensagemEnviada(msg -> {
                adicionarLog("Mensagem enviada ao servidor: " + msg);
            });
            tcp.setCallbackMensagemRecebida(resposta -> {
                try {
                    processamentoCliente.processar(mensagem, resposta);
                    adicionarLog("Mensagem recebida do servidor: " + resposta);
                } catch(Exception e) {
                    SwingUtilities.invokeLater(() -> {
                        guiCliente.reportarErro("Erro ao processar resposta do servidor: " + e.getMessage());
                    });
                }
                // fecharConexoes();
            });
            tcp.setCallbackSocketFechado(() -> {
                SwingUtilities.invokeLater(() -> {
                    guiCliente.reportarErro("Conexão fechada pelo servidor.");
                    guiCliente.telaConectarServidor();
                });
                fecharConexoes();
            });
            tcp.execute();
        } catch (Exception e) {
            guiCliente.reportarErro("Erro ao enviar mensagem: " + e.getMessage());
        }
    }
}
