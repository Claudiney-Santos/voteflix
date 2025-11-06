package org.utfpr.voteflix;

import org.json.*;
import java.util.ArrayList;

public class ProcessamentoCliente {
    protected OnLoginCallback loginCallback;
    protected OnLogoutCallback logoutCallback;
    protected OnCriarFilmeCallback criarFilmeCallback;
    protected OnCriarContaCallback criarContaCallback;
    protected OnListarFilmesCallback listarFilmesCallback;
    protected OnListarUsuariosCallback listarUsuariosCallback;
    protected OnPegarDadosContaCallback pegarDadosContaCallback;
    protected OnAdminEditarFilmeCallback adminEditarFilmeCallback;
    protected OnAdminEditarSenhaCallback adminEditarSenhaCallback;
    protected OnEditarSenhaCallback editarSenhaCallback;
    protected OnAdminExcluirFilmeCallback adminExcluirFilmeCallback;
    protected OnAdminExcluirUsuarioCallback adminExcluirUsuarioCallback;
    protected OnExcluirContaCallback excluirContaCallback;

    public interface OnLoginCallback {
        void onSuccess(String mensagem, String token);
        void onError(String status, Exception e);
    }

    public interface OnLogoutCallback {
        void onSuccess(String mensagem);
        void onError(String status, Exception e);
    }

    public interface OnCriarFilmeCallback {
        void onSuccess(String mensagem);
        void onError(String status, Exception e);
    }

    public interface OnCriarContaCallback {
        void onSuccess(String mensagem);
        void onError(String status, Exception e);
    }

    public interface OnListarFilmesCallback {
        void onSuccess(String mensagem, ArrayList<Movie> filmes);
        void onError(String status, Exception e);
    }

    public interface OnListarUsuariosCallback {
        void onSuccess(String mensagem, ArrayList<User> usuarios);
        void onError(String status, Exception e);
    }

    public interface OnPegarDadosContaCallback {
        void onSuccess(String mensagem, String usuario);
        void onError(String status, Exception e);
    }

    public interface OnAdminEditarFilmeCallback {
        void onSuccess(String mensagem);
        void onError(String status, Exception e);
    }

    public interface OnAdminEditarSenhaCallback {
        void onSuccess(String mensagem);
        void onError(String status, Exception e);
    }

    public interface OnEditarSenhaCallback {
        void onSuccess(String mensagem);
        void onError(String status, Exception e);
    }

    public interface OnAdminExcluirFilmeCallback {
        void onSuccess(String mensagem);
        void onError(String status, Exception e);
    }

    public interface OnAdminExcluirUsuarioCallback {
        void onSuccess(String mensagem);
        void onError(String status, Exception e);
    }

    public interface OnExcluirContaCallback {
        void onSuccess(String mensagem);
        void onError(String status, Exception e);
    }

    public ProcessamentoCliente() {
        this.loginCallback = null;
        this.criarContaCallback = null;
    }

    public void setOnLoginCallback(OnLoginCallback callback) {
        this.loginCallback = callback;
    }

    public void setOnLogoutCallback(OnLogoutCallback callback) {
        this.logoutCallback = callback;
    }

    public void setOnCriarFilmeCallback(OnCriarFilmeCallback callback) {
        this.criarFilmeCallback = callback;
    }

    public void setOnCriarContaCallback(OnCriarContaCallback callback) {
        this.criarContaCallback = callback;
    }

    public void setOnListarFilmesCallback(OnListarFilmesCallback callback) {
        this.listarFilmesCallback = callback;
    }

    public void setOnListarUsuariosCallback(OnListarUsuariosCallback callback) {
        this.listarUsuariosCallback = callback;
    }

    public void setOnPegarDadosContaCallback(OnPegarDadosContaCallback callback) {
        this.pegarDadosContaCallback = callback;
    }

    public void setOnAdminEditarFilmeCallback(OnAdminEditarFilmeCallback callback) {
        this.adminEditarFilmeCallback = callback;
    }

    public void setOnAdminEditarSenhaCallback(OnAdminEditarSenhaCallback callback) {
        this.adminEditarSenhaCallback = callback;
    }

    public void setOnEditarSenhaCallback(OnEditarSenhaCallback callback) {
        this.editarSenhaCallback = callback;
    }

    public void setOnAdminExcluirFilmeCallback(OnAdminExcluirFilmeCallback callback) {
        this.adminExcluirFilmeCallback = callback;
    }

    public void setOnExcluirContaCallback(OnExcluirContaCallback callback) {
        this.excluirContaCallback = callback;
    }

    public void setOnAdminExcluirUsuarioCallback(OnAdminExcluirUsuarioCallback callback) {
        this.adminExcluirUsuarioCallback = callback;
    }

    public void processar(String mensagem, String resposta) throws JSONException {
        JSONObject respostaJson = new JSONObject(resposta);
        String operacao = extrairOperacao(mensagem);

        if(operacao == null)
            throw new JSONException("Erro: Servidor retornou resposta inválida.");

        String status = respostaJson.getString("status");
        String statusMensagem = respostaJson.getString("mensagem");

        final String statusDesconhecido = "600";
        final String statusRespostaInvalida = "622";

        Exception erroStatusDesconhecido = new Exception("Erro: Servidor retornou status inesperado " + status + "\nMensagem: " + statusMensagem);

        switch(operacao) {
            case "LOGIN":
                try {
                    switch(status) {
                        case "200":
                            try {
                                String token = respostaJson.getString("token");
                                loginCallback.onSuccess(statusMensagem, token);
                            } catch(JSONException e) {
                                status = statusRespostaInvalida;
                                throw new Exception("Resposta do servidor inválida: token não encontrado.");
                            }
                            break;
                        case "400":
                        case "403":
                        case "422":
                        case "500":
                            throw new Exception(statusMensagem);
                        default:
                            status = statusDesconhecido;
                            throw erroStatusDesconhecido;
                    }
                } catch(Exception e) {
                    loginCallback.onError(status, e);
                }
                break;
            case "LOGOUT":
                try {
                    switch(status) {
                        case "200":
                            logoutCallback.onSuccess(statusMensagem);
                            break;
                        case "400":
                        case "401":
                        case "404":
                        case "422":
                        case "500":
                            throw new Exception(statusMensagem);
                        default:
                            status = statusDesconhecido;
                            throw erroStatusDesconhecido;
                    }
                } catch(Exception e) {
                    logoutCallback.onError(status, e);
                }
                break;
            case "CRIAR_FILME":
                try {
                    switch(status) {
                        case "201":
                            criarFilmeCallback.onSuccess(statusMensagem);
                            break;
                        case "400":
                        case "401":
                        case "403":
                        case "405":
                        case "409":
                        case "422":
                        case "500":
                            throw new Exception(statusMensagem);
                        default:
                            status = statusDesconhecido;
                            throw erroStatusDesconhecido;
                    }
                } catch(Exception e) {
                    criarFilmeCallback.onError(status, e);
                }
                break;
            case "CRIAR_USUARIO":
                try {
                    switch(status) {
                        case "201":
                            criarContaCallback.onSuccess(statusMensagem);
                            break;
                        case "400":
                        case "401":
                        case "405":
                        case "409":
                        case "422":
                        case "500":
                            throw new Exception(statusMensagem);
                        default:
                            status = statusDesconhecido;
                            throw erroStatusDesconhecido;
                    }
                } catch(Exception e) {
                    criarContaCallback.onError(status, e);
                }
                break;
            case "LISTAR_FILMES":
                try {
                    switch(status) {
                        case "200":
                            try {
                                JSONArray filmesArray = respostaJson.getJSONArray("filmes");
                                ArrayList<Movie> filmes = new ArrayList<Movie>();
                                for(int i = 0; i < filmesArray.length(); i++) {
                                    JSONObject filmeJson = filmesArray.getJSONObject(i);
                                    int id = Integer.parseInt(filmeJson.getString("id"));
                                    String titulo = filmeJson.getString("titulo");
                                    String diretor = filmeJson.getString("diretor");
                                    int ano = Integer.parseInt(filmeJson.getString("ano"));
                                    ArrayList<Genre> generos = new ArrayList<Genre>();
                                    JSONArray generosArray = filmeJson.getJSONArray("genero");
                                    for(int j = 0; j < generosArray.length(); j++) {
                                        String generoNome = generosArray.getString(j);
                                        generos.add(Genre.fromDisplayName(generoNome));
                                    }
                                    Double nota = Double.valueOf(filmeJson.getString("nota"));
                                    int qntAvaliacoes = Integer.parseInt(filmeJson.getString("qnt_avaliacoes"));
                                    String sinopse = filmeJson.getString("sinopse");
                                    filmes.add(new Movie(id, titulo, diretor, ano, generos, sinopse, qntAvaliacoes, nota));
                                }
                                listarFilmesCallback.onSuccess(statusMensagem, filmes);
                            } catch(Exception e) {
                                status = statusRespostaInvalida;
                                throw new Exception("Erro ao processar resposta do servidor: " + e.getMessage());
                            }
                            break;
                        case "400":
                        case "401":
                        case "409":
                        case "422":
                        case "500":
                            throw new Exception(statusMensagem);
                        default:
                            status = statusDesconhecido;
                            throw erroStatusDesconhecido;
                    }
                } catch(Exception e) {
                    listarFilmesCallback.onError(status, e);
                }
                break;
            case "LISTAR_USUARIOS":
                try {
                    switch(status) {
                        case "200":
                            try {
                                JSONArray usuariosArray = respostaJson.getJSONArray("usuarios");
                                ArrayList<User> usuarios = new ArrayList<User>();
                                for(int i = 0; i < usuariosArray.length(); i++) {
                                    JSONObject usuarioJson = usuariosArray.getJSONObject(i);
                                    String nome = usuarioJson.getString("nome");
                                    int id = Integer.parseInt(usuarioJson.getString("id"));
                                    String funcao = nome.equals("admin") ? "admin" : "user";
                                    usuarios.add(new User(id, nome, funcao));
                                }
                                listarUsuariosCallback.onSuccess(statusMensagem, usuarios);
                            } catch(Exception e) {
                                status = statusRespostaInvalida;
                                throw new Exception("Erro ao processar dados dos usuários: " + e.getMessage());
                            }
                            break;
                        case "400":
                        case "401":
                        case "403":
                        case "422":
                        case "500":
                            throw new Exception(statusMensagem);
                        default:
                            status = statusDesconhecido;
                            throw erroStatusDesconhecido;
                    }
                } catch(Exception e) {
                    listarUsuariosCallback.onError(status, e);
                }
                break;
            case "LISTAR_PROPRIO_USUARIO":
                try {
                    switch(status) {
                        case "200":
                            try {
                                String usuario = respostaJson.getString("usuario");
                                pegarDadosContaCallback.onSuccess(statusMensagem, usuario);
                            } catch(JSONException e) {
                                status = statusRespostaInvalida;
                                throw new Exception("Resposta do servidor inválida: dados do usuário não encontrados.");
                            }
                            break;
                        case "400":
                        case "401":
                        case "403":
                        case "404":
                        case "422":
                        case "500":
                            throw new Exception(statusMensagem);
                        default:
                            status = statusDesconhecido;
                            throw erroStatusDesconhecido;
                    }
                } catch(Exception e) {
                    pegarDadosContaCallback.onError(status, e);
                }
                break;
            case "EDITAR_FILME":
                try {
                    switch(status) {
                        case "200":
                            adminEditarSenhaCallback.onSuccess(statusMensagem);
                            break;
                        case "400":
                        case "401":
                        case "403":
                        case "404":
                        case "405":
                        case "409":
                        case "422":
                        case "500":
                            throw new Exception(statusMensagem);
                        default:
                            status = statusDesconhecido;
                            throw erroStatusDesconhecido;
                    }
                } catch(Exception e) {
                    adminEditarSenhaCallback.onError(status, e);
                }
                break;
            case "ADMIN_EDITAR_USUARIO":
                try {
                    switch(status) {
                        case "200":
                            adminEditarSenhaCallback.onSuccess(statusMensagem);
                            break;
                        case "400":
                        case "401":
                        case "403":
                        case "404":
                        case "405":
                        case "422":
                        case "500":
                            throw new Exception(statusMensagem);
                        default:
                            status = statusDesconhecido;
                            throw erroStatusDesconhecido;
                    }
                } catch(Exception e) {
                    adminEditarSenhaCallback.onError(status, e);
                }
                break;
            case "EDITAR_PROPRIO_USUARIO":
                try {
                    switch(status) {
                        case "200":
                            editarSenhaCallback.onSuccess(statusMensagem);
                            break;
                        case "400":
                        case "401":
                        case "403":
                        case "404":
                        case "405":
                        case "422":
                        case "500":
                            throw new Exception(statusMensagem);
                        default:
                            status = statusDesconhecido;
                            throw erroStatusDesconhecido;
                    }
                } catch(Exception e) {
                    editarSenhaCallback.onError(status, e);
                }
                break;
            case "EXCLUIR_FILME":
                try {
                    switch(status) {
                        case "200":
                            adminExcluirFilmeCallback.onSuccess(statusMensagem);
                            break;
                        case "400":
                        case "401":
                        case "403":
                        case "404":
                        case "422":
                        case "500":
                            throw new Exception(statusMensagem);
                        default:
                            status = statusDesconhecido;
                            throw erroStatusDesconhecido;
                    }
                } catch(Exception e) {
                    adminExcluirFilmeCallback.onError(status, e);
                }
                break;
            case "ADMIN_EXCLUIR_USUARIO":
                try {
                    switch(status) {
                        case "200":
                            adminExcluirUsuarioCallback.onSuccess(statusMensagem);
                            break;
                        case "400":
                        case "401":
                        case "403":
                        case "404":
                        case "422":
                        case "500":
                            throw new Exception(statusMensagem);
                        default:
                            status = statusDesconhecido;
                            throw erroStatusDesconhecido;
                    }
                } catch(Exception e) {
                    adminExcluirUsuarioCallback.onError(status, e);
                }
                break;
            case "EXCLUIR_PROPRIO_USUARIO":
                try {
                    switch(status) {
                        case "200":
                            excluirContaCallback.onSuccess(statusMensagem);
                            break;
                        case "400":
                        case "401":
                        case "403":
                        case "404":
                        case "422":
                        case "500":
                            throw new Exception(statusMensagem);
                        default:
                            status = statusDesconhecido;
                            throw erroStatusDesconhecido;
                    }
                } catch(Exception e) {
                    excluirContaCallback.onError(status, e);
                }
                break;
            default:
                break;
        }
    }

    static public String extrairOperacao(String mensagem) {
        try {
            JSONObject mensagemJson = new JSONObject(mensagem);
            String operacao = mensagemJson.getString("operacao");
            return operacao;
        } catch(Exception e) {
            return null;
        }
    }

    public RespostaProcessamento logar(String usuario, String senha) {
        if(!Validacao.ehValidoNomeUsuario(usuario))
            return new RespostaProcessamento(new Exception("Nome de usuário inválido (deve ter entre 3 e 20 caracteres e somente pode conter letras e números)."));
        else if(!Validacao.ehValidoSenhaUsuario(senha))
            return new RespostaProcessamento(new Exception("Senha de usuário inválida (deve ter entre 3 e 20 caracteres e somente pode conter letras e números)."));
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "LOGIN");
        respostaJson.put("usuario", usuario);
        respostaJson.put("senha", senha);
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento logout(String token) {
        if(token == null || token.length() == 0)
            return new RespostaProcessamento(new Exception("Token inválido."));
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "LOGOUT");
        respostaJson.put("token", token);
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento criarFilme(String token, String titulo, String diretor, int ano, ArrayList<Genre> generos, String sinopse) {
        JSONObject respostaJson = new JSONObject();
        JSONObject filmeJson = new JSONObject();
        filmeJson.put("titulo", titulo);
        filmeJson.put("diretor", diretor);
        filmeJson.put("ano", Integer.toString(ano));
        JSONArray generosArray = new JSONArray();
        for(Genre genero : generos)
            generosArray.put(genero.getDisplayName());
        filmeJson.put("genero", generosArray);
        filmeJson.put("sinopse", sinopse);
        respostaJson.put("operacao", "CRIAR_FILME");
        respostaJson.put("token", token);
        respostaJson.put("filme", filmeJson);
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento criarConta(String usuario, String senha) {
        if(!Validacao.ehValidoNomeUsuario(usuario))
            return new RespostaProcessamento(new Exception("Nome de usuário inválido (deve ter entre 3 e 20 caracteres e somente pode conter letras e números)."));
        else if(!Validacao.ehValidoSenhaUsuario(senha))
            return new RespostaProcessamento(new Exception("Senha de usuário inválida (deve ter entre 3 e 20 caracteres e somente pode conter letras e números)."));
        JSONObject respostaJson = new JSONObject();
        JSONObject usuarioJson = new JSONObject();
        usuarioJson.put("nome", usuario);
        usuarioJson.put("senha", senha);
        respostaJson.put("operacao", "CRIAR_USUARIO");
        respostaJson.put("usuario", usuarioJson);
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento listarFilmes(String token) {
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "LISTAR_FILMES");
        respostaJson.put("token", token);
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento listarUsuarios(String token) {
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "LISTAR_USUARIOS");
        respostaJson.put("token", token);
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento pegarDadosConta(String token) {
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "LISTAR_PROPRIO_USUARIO");
        respostaJson.put("token", token);
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento adminEditarFilme(String token, int id, String titulo, String diretor, int ano, ArrayList<Genre> generos, String sinopse) {
        JSONObject respostaJson = new JSONObject();
        JSONObject filmeJson = new JSONObject();
        filmeJson.put("id", Integer.toString(id));
        filmeJson.put("titulo", titulo);
        filmeJson.put("diretor", diretor);
        filmeJson.put("ano", Integer.toString(ano));
        JSONArray generosArray = new JSONArray();
        for(Genre genero : generos)
            generosArray.put(genero.getDisplayName());
        filmeJson.put("genero", generosArray);
        filmeJson.put("sinopse", sinopse);
        respostaJson.put("operacao", "EDITAR_FILME");
        respostaJson.put("token", token);
        respostaJson.put("filme", filmeJson);
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento adminEditarSenha(String token, int id, String novaSenha) {
        if(!Validacao.ehValidoSenhaUsuario(novaSenha))
            return new RespostaProcessamento(new Exception("Senha de usuário inválida (deve ter entre 3 e 20 caracteres e somente pode conter letras e números)."));
        JSONObject respostaJson = new JSONObject();
        JSONObject usuarioJson = new JSONObject();
        usuarioJson.put("senha", novaSenha);
        respostaJson.put("operacao", "ADMIN_EDITAR_USUARIO");
        respostaJson.put("usuario", usuarioJson);
        respostaJson.put("token", token);
        respostaJson.put("id", Integer.toString(id));
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento editarSenhar(String token, String novaSenha) {
        if(!Validacao.ehValidoSenhaUsuario(novaSenha))
            return new RespostaProcessamento(new Exception("Senha de usuário inválida (deve ter entre 3 e 20 caracteres e somente pode conter letras e números)."));
        JSONObject respostaJson = new JSONObject();
        JSONObject usuarioJson = new JSONObject();
        usuarioJson.put("senha", novaSenha);
        respostaJson.put("operacao", "EDITAR_PROPRIO_USUARIO");
        respostaJson.put("token", token);
        respostaJson.put("usuario", usuarioJson);
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento adminExcluirFilme(String token, int id) {
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "EXCLUIR_FILME");
        respostaJson.put("token", token);
        respostaJson.put("id", Integer.toString(id));
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento adminExcluirUsuario(String token, int id) {
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "ADMIN_EXCLUIR_USUARIO");
        respostaJson.put("token", token);
        respostaJson.put("id", Integer.toString(id));
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento excluirConta(String token) {
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "EXCLUIR_PROPRIO_USUARIO");
        respostaJson.put("token", token);
        return new RespostaProcessamento(respostaJson.toString());
    }
}
