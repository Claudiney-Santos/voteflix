package org.utfpr.voteflix;

import org.json.*;
import java.util.HashMap;

import javax.annotation.processing.Generated;

import java.util.ArrayList;

public class ProcessamentoServidor {
    protected CallbackOnLogin callbackOnLogin;
    protected CallbackOnLogout callbackOnLogout;
    protected CallbackValidateLogin callbackValidateLogin;
    protected CallbackValidateLogout callbackValidateLogout;
    protected CallbackCriarFilme callbackCriarFilme;
    protected CallbackCriarReview callbackCriarReview;
    protected CallbackCriarUsuario callbackCriarUsuario;
    protected CallbackListarFilmes callbackListarFilmes;
    protected CallbackListarReviewsUsuario callbackListarReviewsUsuario;
    protected CallbackBuscarFilmesPorId callbackBuscarFilmesPorId;
    protected CallbackListarUsuarios callbackListarUsuarios;
    protected CallbackListarUsuarioProprio callbackListarUsuarioProprio;
    protected CallbackAdminEditarFilme callbackAdminEditarFilme;
    protected CallbackEditarReview callbackEditarReview;
    protected CallbackAdminEditarUsuario callbackAdminEditarUsuario;
    protected CallbackEditarProprioUsuario callbackEditarProprioUsuario;
    protected CallbackAdminExcluirFilme callbackAdminExcluirFilme;
    protected CallbackExcluirReview callbackExcluirReview;
    protected CallbackAdminExcluirUsuario callbackAdminExcluirUsuario;
    protected CallbackExcluirProprioUsuario callbackExcluirProprioUsuario;

    public interface CallbackOnLogin {
        String onLogin(User user, String clientIp) throws Exception;
    }

    public interface CallbackOnLogout {
        void onLogout(String token, String clientIp) throws Exception;
    }

    public interface CallbackValidateLogin {
        User validateLogin(String username, String password, String clientIp) throws Exception;
    }

    public interface CallbackValidateLogout {
        void validateLogout(String token, String clientIp) throws Exception;
    }

    public interface CallbackCriarFilme {
        void criarFilme(String token, String titulo, int ano, String diretor, String sinopse, ArrayList<Genre> generos) throws Exception;
    }

    public interface CallbackCriarReview {
        void criarReview(String token, int idFilme, String titulo, String descricao, int nota) throws Exception;
    }

    public interface CallbackCriarUsuario {
        void criarUsuario(String username, String password) throws Exception;
    }

    public interface CallbackListarFilmes {
        ArrayList<Movie> listarFilmes(String token) throws Exception;
    }

    public interface CallbackListarReviewsUsuario {
        ArrayList<Review> listarReviewsUsuario(String token) throws Exception;
    }

    public interface CallbackBuscarFilmesPorId {
        Pair<Movie, ArrayList<Review>> buscarFilmesPorId(String token, int idFilme) throws Exception;
    }

    public interface CallbackListarUsuarios {
        ArrayList<User> listarUsuarios(String token) throws Exception;
    }

    public interface CallbackListarUsuarioProprio {
        String listarUsuarioProprio(String token) throws Exception;
    }

    public interface CallbackAdminEditarFilme {
        void adminEditarFilme(String token, int id, String titulo, int ano, String diretor, String sinopse, ArrayList<Genre> generos) throws Exception;
    }

    public interface CallbackEditarReview {
        void editarReview(String token, int id, String titulo, String descricao, int nota) throws Exception;
    }

    public interface CallbackAdminEditarUsuario {
        void adminEditarUsuario(String token, int id, String newPassword) throws Exception;
    }

    public interface CallbackEditarProprioUsuario {
        void editarProprioUsuario(String token, String newPassword) throws Exception;
    }

    public interface CallbackAdminExcluirFilme {
        void adminExcluirFilme(String token, int id) throws Exception;
    }

    public interface CallbackExcluirReview {
        void excluirReview(String token, int id) throws Exception;
    }

    public interface CallbackAdminExcluirUsuario {
        void adminExcluirUsuario(String token, int id) throws Exception;
    }

    public interface CallbackExcluirProprioUsuario {
        void excluirProprioUsuario(String token) throws Exception;
    }

    public void setCallbackOnLogin(CallbackOnLogin callback) {
        this.callbackOnLogin = callback;
    }

    public void setCallbackOnLogout(CallbackOnLogout callback) {
        this.callbackOnLogout = callback;
    }

    public void setCallbackValidateLogin(CallbackValidateLogin callback) {
        this.callbackValidateLogin = callback;
    }

    public void setCallbackValidateLogout(CallbackValidateLogout callback) {
        this.callbackValidateLogout = callback;
    }

    public void setCallbackCriarFilme(CallbackCriarFilme callback) {
        this.callbackCriarFilme = callback;
    }

    public void setCallbackCriarReview(CallbackCriarReview callback) {
        this.callbackCriarReview = callback;
    }

    public void setCallbackCriarUsuario(CallbackCriarUsuario callback) {
        this.callbackCriarUsuario = callback;
    }

    public void setCallbackListarFilmes(CallbackListarFilmes callback) {
        this.callbackListarFilmes = callback;
    }

    public void setCallbackListarReviewsUsuario(CallbackListarReviewsUsuario callback) {
        this.callbackListarReviewsUsuario = callback;
    }

    public void setCallbackBuscarFilmesPorId(CallbackBuscarFilmesPorId callback) {
        this.callbackBuscarFilmesPorId = callback;
    }

    public void setCallbackListarUsuarios(CallbackListarUsuarios callback) {
        this.callbackListarUsuarios = callback;
    }

    public void setCallbackListarUsuarioProprio(CallbackListarUsuarioProprio callback) {
        this.callbackListarUsuarioProprio = callback;
    }

    public void setCallbackAdminEditarFilme(CallbackAdminEditarFilme callback) {
        this.callbackAdminEditarFilme = callback;
    }

    public void setCallbackAdminEditarUsuario(CallbackAdminEditarUsuario callback) {
        this.callbackAdminEditarUsuario = callback;
    }

    public void setCallbackEditarReview(CallbackEditarReview callback) {
        this.callbackEditarReview = callback;
    }

    public void setCallbackEditarProprioUsuario(CallbackEditarProprioUsuario callback) {
        this.callbackEditarProprioUsuario = callback;
    }

    public void setCallbackAdminExcluirFilme(CallbackAdminExcluirFilme callback) {
        this.callbackAdminExcluirFilme = callback;
    }

    public void setCallbackExcluirReview(CallbackExcluirReview callback) {
        this.callbackExcluirReview = callback;
    }

    public void setCallbackAdminExcluirUsuario(CallbackAdminExcluirUsuario callback) {
        this.callbackAdminExcluirUsuario = callback;
    }

    public void setCallbackExcluirProprioUsuario(CallbackExcluirProprioUsuario callback) {
        this.callbackExcluirProprioUsuario = callback;
    }

    public synchronized RespostaProcessamento processarMensagem(String mensagem, String clienteIp) {
        RespostaProcessamento resposta = new RespostaProcessamento();
        JSONObject respostaJson = new JSONObject();
        ProtocoloRetorno protocoloRetorno = new ProtocoloRetorno(500);
        boolean deveFecharConexao = false;
        try {
            JSONObject json = new JSONObject(mensagem);
            switch(json.getString("operacao")) {
                case "LOGIN":
                    String usuario = json.getString("usuario");
                    String senha = json.getString("senha");
                    try {
                        String token = processarLogin(usuario, senha, clienteIp);
                        respostaJson.put("token", token);
                        protocoloRetorno = new ProtocoloRetorno(200);
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        protocoloRetorno = new ProtocoloRetorno(e);
                    } catch (Exception e) {
                        resposta.setErro(e);
                    }
                    break;
                case "LOGOUT":
                    String token = json.getString("token");
                    try {
                        processarLogout(token, clienteIp);
                        protocoloRetorno = new ProtocoloRetorno(200);
                        deveFecharConexao = true;
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        protocoloRetorno = new ProtocoloRetorno(e);
                    } catch (Exception e) {
                        resposta.setErro(e);
                    }
                    break;
                case "CRIAR_FILME":
                    token = json.getString("token");
                    JSONObject filme = json.getJSONObject("filme");
                    String titulo = filme.getString("titulo");
                    String diretor = filme.getString("diretor");
                    String ano = filme.getString("ano");
                    String sinopse = filme.getString("sinopse");
                    ArrayList<String> generos = new ArrayList<>();
                    JSONArray generosArray = filme.getJSONArray("genero");
                    for(int i = 0; i < generosArray.length(); i++) {
                        generos.add(generosArray.getString(i));
                    }
                    try {
                        processarCriarFilme(token, titulo, ano, diretor, sinopse, generos);
                        protocoloRetorno = new ProtocoloRetorno(201);
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        protocoloRetorno = new ProtocoloRetorno(e);
                    } catch (Exception e) {
                        resposta.setErro(e);
                    }
                    break;
                case "CRIAR_REVIEW":
                    token = json.getString("token");
                    JSONObject review = json.getJSONObject("review");
                    String idFilme = review.getString("id_filme");
                    titulo = review.getString("titulo");
                    String descricao = review.getString("descricao");
                    String nota = review.getString("nota");
                    try {
                        processarCriarReview(token, idFilme, titulo, descricao, nota);
                        protocoloRetorno = new ProtocoloRetorno(201);
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        protocoloRetorno = new ProtocoloRetorno(e);
                    } catch (Exception e) {
                        resposta.setErro(e);
                    }
                    break;
                case "CRIAR_USUARIO":
                    JSONObject novoUsuario = json.getJSONObject("usuario");
                    String nome = novoUsuario.getString("nome");
                    senha = novoUsuario.getString("senha");
                    try {
                        processarCriarUsuario(nome, senha);
                        protocoloRetorno = new ProtocoloRetorno(201);
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        protocoloRetorno = new ProtocoloRetorno(e);
                    } catch (Exception e) {
                        resposta.setErro(e);
                    }
                    break;
                case "LISTAR_FILMES":
                    token = json.getString("token");
                    try {
                        ArrayList<Movie> filmes = processarListarFilmes(token);
                        protocoloRetorno = new ProtocoloRetorno(200);
                        JSONArray filmesArray = new JSONArray();
                        for(Movie filmeObj : filmes) {
                            JSONObject filmeJson = movieToJSON(filmeObj);
                            filmesArray.put(filmeJson);
                        }
                        respostaJson.put("filmes", filmesArray);
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        protocoloRetorno = new ProtocoloRetorno(e);
                    } catch (Exception e) {
                        resposta.setErro(e);
                    }
                    break;
                case "LISTAR_REVIEWS_USUARIO":
                    token = json.getString("token");
                    try {
                        ArrayList<Review> reviews = processarListarReviewsUsuario(token);
                        protocoloRetorno = new ProtocoloRetorno(200);
                        JSONArray reviewsArray = new JSONArray();
                        for(Review reviewObj : reviews) {
                            JSONObject reviewJson = reviewToJSON(reviewObj);
                            reviewsArray.put(reviewJson);
                        }
                        respostaJson.put("reviews", reviewsArray);
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        protocoloRetorno = new ProtocoloRetorno(e);
                    } catch (Exception e) {
                        resposta.setErro(e);
                    }
                    break;
                case "BUSCAR_FILME_ID":
                    token = json.getString("token");
                    idFilme = json.getString("id_filme");
                    try {
                        Pair<Movie, ArrayList<Review>> filmeEReviews = processarBuscarFilmesPorId(token, idFilme);
                        JSONObject filmeJson = movieToJSON(filmeEReviews.getFirst());
                        JSONArray reviewsArray = new JSONArray();
                        for(Review reviewObj : filmeEReviews.getSecond()) {
                            JSONObject reviewJson = reviewToJSON(reviewObj);
                            reviewsArray.put(reviewJson);
                        }
                        respostaJson.put("filme", filmeJson);
                        respostaJson.put("reviews", reviewsArray);
                        protocoloRetorno = new ProtocoloRetorno(200);
                        System.out.println("Reviews array: " + reviewsArray.toString());
                    } catch(ProtocoloException e) {
                        System.out.println("Erro ao buscar filme por ID: " + e.getMessage());
                        resposta.setErro(e);
                        protocoloRetorno = new ProtocoloRetorno(e);
                    } catch (Exception e) {
                        System.out.println("Erro ao buscar filme por ID: " + e.getMessage());
                        resposta.setErro(e);
                    }
                    break;
                case "LISTAR_USUARIOS":
                    token = json.getString("token");
                    try {
                        ArrayList<User> usuarios = processarListarUsuarios(token);
                        JSONArray usuariosArray = new JSONArray();
                        for(User usuarioObj : usuarios) {
                            JSONObject usuarioJson = new JSONObject();
                            usuarioJson.put("id", Integer.toString(usuarioObj.getId()));
                            usuarioJson.put("nome", usuarioObj.getUsername());
                            usuariosArray.put(usuarioJson);
                        }
                        respostaJson.put("usuarios", usuariosArray);
                        protocoloRetorno = new ProtocoloRetorno(200);
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        protocoloRetorno = new ProtocoloRetorno(e);
                    } catch (Exception e) {
                        resposta.setErro(e);
                    }
                    break;
                case "LISTAR_PROPRIO_USUARIO":
                    String tokenListar = json.getString("token");
                    try {
                        String username = processarListarUsuarioProprio(tokenListar);
                        protocoloRetorno = new ProtocoloRetorno(200);
                        respostaJson.put("usuario", username);
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        protocoloRetorno = new ProtocoloRetorno(e);
                    } catch (Exception e) {
                        resposta.setErro(e);
                    }
                    break;
                case "EDITAR_FILME":
                    token = json.getString("token");
                    JSONObject filmeJson = json.getJSONObject("filme");
                    String id = filmeJson.getString("id");
                    titulo = filmeJson.getString("titulo");
                    diretor = filmeJson.getString("diretor");
                    ano = filmeJson.getString("ano");
                    sinopse = filmeJson.getString("sinopse");
                    generos = new ArrayList<>();
                    generosArray = filmeJson.getJSONArray("genero");
                    for(int i = 0; i < generosArray.length(); i++) {
                        generos.add(generosArray.getString(i));
                    }
                    try {
                        // throw ProtocoloException.erroCodigo(500);
                        processarAdminEditarFilme(token, id, titulo, ano, diretor, generos, sinopse);
                        protocoloRetorno = new ProtocoloRetorno(200);
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        protocoloRetorno = new ProtocoloRetorno(e);
                    } catch (Exception e) {
                        resposta.setErro(e);
                    }
                    break;
                case "EDITAR_REVIEW":
                    token = json.getString("token");
                    review = json.getJSONObject("review");
                    String idReview = review.getString("id");
                    titulo = review.getString("titulo");
                    descricao = review.getString("descricao");
                    nota = review.getString("nota");
                    try {
                        processarEditarReview(token, idReview, titulo, descricao, nota);
                        protocoloRetorno = new ProtocoloRetorno(200);
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        protocoloRetorno = new ProtocoloRetorno(e);
                    } catch (Exception e) {
                        resposta.setErro(e);
                    }
                    break;
                case "ADMIN_EDITAR_USUARIO":
                    token = json.getString("token");
                    id = json.getString("id");
                    String senhaNova = json.getJSONObject("usuario").getString("senha");
                    try {
                        processarAdminEditarUsuario(token, id, senhaNova);
                        protocoloRetorno = new ProtocoloRetorno(200);
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        protocoloRetorno = new ProtocoloRetorno(e);
                    } catch (Exception e) {
                        resposta.setErro(e);
                    }
                    break;
                case "EDITAR_PROPRIO_USUARIO":
                    String tokenEditar = json.getString("token");
                    JSONObject usuarioObject = json.getJSONObject("usuario");
                    String novaSenha = usuarioObject.getString("senha");
                    try {
                        processarEditarProprioUsuario(tokenEditar, novaSenha);
                        protocoloRetorno = new ProtocoloRetorno(200);
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        protocoloRetorno = new ProtocoloRetorno(e);
                    } catch (Exception e) {
                        resposta.setErro(e);
                    }
                    break;
                case "EXCLUIR_FILME":
                    token = json.getString("token");
                    id = json.getString("id");
                    try {
                        processarAdminExcluirFilme(token, id);
                        protocoloRetorno = new ProtocoloRetorno(200);
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        protocoloRetorno = new ProtocoloRetorno(e);
                    } catch (Exception e) {
                        resposta.setErro(e);
                    }
                    break;
                case "EXCLUIR_REVIEW":
                    token = json.getString("token");
                    idReview = json.getString("id");
                    try {
                        processarExcluirReview(token, idReview);
                        protocoloRetorno = new ProtocoloRetorno(200);
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        protocoloRetorno = new ProtocoloRetorno(e);
                    } catch (Exception e) {
                        resposta.setErro(e);
                    }
                    break;
                case "ADMIN_EXCLUIR_USUARIO":
                    token = json.getString("token");
                    id = json.getString("id");
                    try {
                        processarAdminExcluirUsuario(token, id);
                        protocoloRetorno = new ProtocoloRetorno(200);
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        protocoloRetorno = new ProtocoloRetorno(e);
                    } catch (Exception e) {
                        resposta.setErro(e);
                    }
                    break;
                case "EXCLUIR_PROPRIO_USUARIO":
                    String tokenExcluir = json.getString("token");
                    try {
                        processarExcluirProprioUsuario(tokenExcluir);
                        protocoloRetorno = new ProtocoloRetorno(200);
                        deveFecharConexao = true;
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        protocoloRetorno = new ProtocoloRetorno(e);
                    } catch (Exception e) {
                        resposta.setErro(e);
                    }
                    break;
                default:
                    resposta.setErro(ProtocoloException.erroCodigo(400));
                    protocoloRetorno = new ProtocoloRetorno(400);
            }
        } catch (JSONException e) {
            resposta.setErro(e);
            protocoloRetorno = new ProtocoloRetorno(422);
        } catch(IllegalArgumentException e) {
            resposta.setErro(e);
            respostaJson.put("status", "500");
            respostaJson.put("mensagem", ProtocoloException.erroCodigo(500).getMessage());
        }
        if(!respostaJson.has("status")) {
            respostaJson.put("status", Integer.toString(protocoloRetorno.getCodigo()));
            respostaJson.put("mensagem", protocoloRetorno.getMensagem());
        }
        resposta.setResposta(respostaJson.toString());
        resposta.setDeveFecharConexao(deveFecharConexao);
        return resposta;
    }

    protected String processarLogin(String usuario, String senha, String clienteIp) throws Exception {
        if (callbackValidateLogin == null)
            throw new Exception("Callback de validação de login não foi definido.");
        if (callbackOnLogin == null)
            throw new Exception("Callback de login não foi definido.");
        if(!Validacao.ehValidoNomeUsuario(usuario))
            throw ProtocoloException.erroCodigo(405);
        else if(!Validacao.ehValidoSenhaUsuario(senha))
            throw ProtocoloException.erroCodigo(405);
        User user = callbackValidateLogin.validateLogin(usuario, senha, clienteIp);
        if(user == null)
            throw ProtocoloException.erroCodigo(403);
        String token = callbackOnLogin.onLogin(user, clienteIp);
        return token;
    }

    protected void processarLogout(String token, String clienteIp) throws Exception {
        if (callbackValidateLogout == null)
            throw new Exception("Callback de validação de logout não foi definido.");
        if (callbackOnLogout == null)
            throw new Exception("Callback de logout não foi definido.");
        callbackValidateLogout.validateLogout(token, clienteIp);
        callbackOnLogout.onLogout(token, clienteIp);
    }

    protected void processarCriarFilme(String token, String titulo, String ano, String diretor, String sinopse, ArrayList<String> generos) throws Exception {
        if(callbackCriarFilme == null)
            throw new Exception("Callback de criação de filme não foi definido.");
        if(!Validacao.ehValidoTituloFilme(titulo))
            throw ProtocoloException.erroCodigo(405);
        else if(!Validacao.ehValidoDiretorFilme(diretor))
            throw ProtocoloException.erroCodigo(405);
        else if(!Validacao.ehValidoAnoFilme(ano))
            throw ProtocoloException.erroCodigo(405);
        else if(!Validacao.ehValidoSinopseFilme(sinopse))
            throw ProtocoloException.erroCodigo(405);
        ArrayList<Genre> generosValidos = new ArrayList<>();
        for(String generoStr : generos) {
            if(!Validacao.ehValidoGeneroFilme(generoStr))
                throw ProtocoloException.erroCodigo(405);
            Genre genero = Genre.fromDisplayName(generoStr);
            generosValidos.add(genero);
        }
        int anoFilme = Integer.parseInt(ano);
        callbackCriarFilme.criarFilme(token, titulo, anoFilme, diretor, sinopse, generosValidos);
    }

    protected void processarCriarReview(String token, String idFilme, String titulo, String descricao, String nota) throws Exception {
        if(callbackCriarReview == null)
            throw new Exception("Callback de criação de review não foi definido.");
        try {
            if(!Validacao.ehValidoTituloReview(titulo))
                throw ProtocoloException.erroCodigo(405);
            else if(!Validacao.ehValidoDescricaoReview(descricao))
                throw ProtocoloException.erroCodigo(405);
            else if(!Validacao.ehValidoNotaReview(nota))
                throw ProtocoloException.erroCodigo(405);
            int notaInt = Integer.parseInt(nota);
            int idFilmeInt = Integer.parseInt(idFilme);
            callbackCriarReview.criarReview(token, idFilmeInt, titulo, descricao, notaInt);
        } catch(NumberFormatException e) {
            throw ProtocoloException.erroCodigo(405);
        } catch(Exception e) {
            throw e;
        }

    }

    protected void processarCriarUsuario(String usuario, String senha) throws Exception {
        if (callbackCriarUsuario == null)
            throw new Exception("Callback de criação de usuário não foi definido.");
        if(!Validacao.ehValidoNomeUsuario(usuario))
            throw ProtocoloException.erroCodigo(405);
        else if(!Validacao.ehValidoSenhaUsuario(senha))
            throw ProtocoloException.erroCodigo(405);
        callbackCriarUsuario.criarUsuario(usuario, senha);
    }

    protected ArrayList<Movie> processarListarFilmes(String token) throws Exception {
        if(callbackListarFilmes == null)
            throw new Exception("Callback de listagem de filmes não foi definido.");
        return callbackListarFilmes.listarFilmes(token);
    }

    protected ArrayList<Review> processarListarReviewsUsuario(String token) throws Exception {
        if(callbackListarReviewsUsuario == null)
            throw new Exception("Callback de listagem de reviews de usuário não foi definido.");
        return callbackListarReviewsUsuario.listarReviewsUsuario(token);
    }

    protected Pair<Movie, ArrayList<Review>> processarBuscarFilmesPorId(String token, String idFilme) throws Exception {
        if(callbackBuscarFilmesPorId == null)
            throw new Exception("Callback de busca de filmes por ID não foi definido.");
        try {
            int idFilmeInt = Integer.parseInt(idFilme);
            return callbackBuscarFilmesPorId.buscarFilmesPorId(token, idFilmeInt);
        } catch(NumberFormatException e) {
            throw ProtocoloException.erroCodigo(405);
        } catch(Exception e) {
            throw e;
        }
    }

    protected ArrayList<User> processarListarUsuarios(String token) throws Exception {
        if(callbackListarUsuarios == null)
            throw new Exception("Callback de listagem de usuários não foi definido.");
        return callbackListarUsuarios.listarUsuarios(token);
    }

    protected String processarListarUsuarioProprio(String token) throws Exception {
        if (callbackListarUsuarioProprio == null)
            throw new Exception("Callback de listagem de usuário próprio não foi definido.");
        String username = callbackListarUsuarioProprio.listarUsuarioProprio(token);
        return username;
    }

    protected void processarAdminEditarFilme(String token, String id, String titulo, String ano, String diretor, ArrayList<String> generos, String sinopse) throws Exception {
        if(callbackAdminEditarFilme == null)
            throw new Exception("Callback de edição de filme por admin não foi definido.");
        if(!Validacao.ehValidoTituloFilme(titulo))
            throw ProtocoloException.erroCodigo(405);
        else if(!Validacao.ehValidoDiretorFilme(diretor))
            throw ProtocoloException.erroCodigo(405);
        else if(!Validacao.ehValidoAnoFilme(ano))
            throw ProtocoloException.erroCodigo(405);
        else if(!Validacao.ehValidoSinopseFilme(sinopse))
            throw ProtocoloException.erroCodigo(405);
        ArrayList<Genre> generosValidos = new ArrayList<>();
        for(String generoStr : generos) {
            if(!Validacao.ehValidoGeneroFilme(generoStr))
                throw ProtocoloException.erroCodigo(405);
            Genre genero = Genre.fromDisplayName(generoStr);
            generosValidos.add(genero);
        }
        try {
            int idInt = Integer.parseInt(id);
            int anoInt = Integer.parseInt(ano);
            callbackAdminEditarFilme.adminEditarFilme(token, idInt, titulo, anoInt, diretor, sinopse, generosValidos);
        } catch(NumberFormatException e) {
            throw ProtocoloException.erroCodigo(405);
        } catch(Exception e) {
            throw e;
        }
    }

    protected void processarEditarReview(String token, String idReview, String titulo, String descricao, String nota) throws Exception {
        if(callbackEditarReview == null)
            throw new Exception("Callback de edição de review não foi definido.");
        try {
            if(!Validacao.ehValidoTituloReview(titulo))
                throw ProtocoloException.erroCodigo(405);
            else if(!Validacao.ehValidoDescricaoReview(descricao))
                throw ProtocoloException.erroCodigo(405);
            else if(!Validacao.ehValidoNotaReview(nota))
                throw ProtocoloException.erroCodigo(405);
            int notaInt = Integer.parseInt(nota);
            int idReviewInt = Integer.parseInt(idReview);
            callbackEditarReview.editarReview(token, idReviewInt, titulo, descricao, notaInt);
        } catch(NumberFormatException e) {
            throw ProtocoloException.erroCodigo(405);
        } catch(Exception e) {
            throw e;
        }
    }

    protected void processarAdminEditarUsuario(String token, String id, String senhaNova) throws Exception {
        if(callbackAdminEditarUsuario == null)
            throw new Exception("Callback de edição de usuário por admin não foi definido.");
        if(!Validacao.ehValidoSenhaUsuario(senhaNova))
            throw ProtocoloException.erroCodigo(405);
        try {
            int idInt = Integer.parseInt(id);
            callbackAdminEditarUsuario.adminEditarUsuario(token, idInt, senhaNova);
        } catch(NumberFormatException e) {
            throw ProtocoloException.erroCodigo(405);
        } catch(Exception e) {
            throw e;
        }
    }

    protected void processarEditarProprioUsuario(String token, String newPassword) throws Exception {
        if (callbackEditarProprioUsuario == null)
            throw new Exception("Callback de edição de usuário próprio não foi definido.");
        if(!Validacao.ehValidoSenhaUsuario(newPassword))
            throw ProtocoloException.erroCodigo(405);
        callbackEditarProprioUsuario.editarProprioUsuario(token, newPassword);
    }

    protected void processarAdminExcluirFilme(String token, String id) throws Exception {
        if(callbackAdminExcluirFilme == null)
            throw new Exception("Callback de exclusão de filme por admin não foi definido.");
        try {
            int idInt = Integer.parseInt(id);
            callbackAdminExcluirFilme.adminExcluirFilme(token, idInt);
        } catch(NumberFormatException e) {
            throw ProtocoloException.erroCodigo(405);
        } catch(Exception e) {
            throw e;
        }
    }

    protected void processarExcluirReview(String token, String id) throws Exception {
        if(callbackExcluirReview == null)
            throw new Exception("Callback de exclusão de review não foi definido.");
        try {
            int idInt = Integer.parseInt(id);
            callbackExcluirReview.excluirReview(token, idInt);
        } catch(NumberFormatException e) {
            throw ProtocoloException.erroCodigo(405);
        } catch(Exception e) {
            throw e;
        }
    }

    protected void processarAdminExcluirUsuario(String token, String id) throws Exception {
        if(callbackAdminExcluirUsuario == null)
            throw new Exception("Callback de exclusão de usuário por admin não foi definido.");
        try {
            int idInt = Integer.parseInt(id);
            callbackAdminExcluirUsuario.adminExcluirUsuario(token, idInt);
        } catch(NumberFormatException e) {
            throw ProtocoloException.erroCodigo(405);
        } catch(Exception e) {
            throw e;
        }
    }

    protected void processarExcluirProprioUsuario(String token) throws Exception {
        if (callbackExcluirProprioUsuario == null)
            throw new Exception("Callback de exclusão de usuário próprio não foi definido.");
        callbackExcluirProprioUsuario.excluirProprioUsuario(token);
    }

    protected JSONObject movieToJSON(Movie filmeObj) throws Exception {
        JSONObject filmeJson = new JSONObject();
        String idFilme = Integer.toString(filmeObj.getId());
        String tituloFilme = filmeObj.getTitle();
        String anoFilme = Integer.toString(filmeObj.getYear());
        while(anoFilme.length() < 3) {
            anoFilme = "0" + anoFilme;
        }
        String diretorFilme = filmeObj.getDirector();
        String sinopseFilme = filmeObj.getSynopsis();
        String notaFilme = Double.toString(filmeObj.getAverageRating());
        String qntAvaliacoesFilme = Integer.toString(filmeObj.getVoteCount());
        filmeJson.put("id", idFilme);
        filmeJson.put("titulo", tituloFilme);
        filmeJson.put("ano", anoFilme);
        filmeJson.put("diretor", diretorFilme);
        filmeJson.put("sinopse", sinopseFilme);
        JSONArray generosJson = new JSONArray();
        for(Genre genero : filmeObj.getGenres()) {
            String generoFilme = genero.getDisplayName();
            generosJson.put(generoFilme);
        }
        filmeJson.put("genero", generosJson);
        filmeJson.put("nota", notaFilme);
        filmeJson.put("qtd_avaliacoes", qntAvaliacoesFilme);
        return filmeJson;
    }

    protected JSONObject reviewToJSON(Review reviewObj) throws Exception {
        JSONObject reviewJson = new JSONObject();
        String idReview = Integer.toString(reviewObj.getId());
        String idFilmeReview = Integer.toString(reviewObj.getMovieId());
        String nomeUsuario = reviewObj.getUsername();
        String notaReview = Integer.toString((int)reviewObj.getRating());
        String tituloReview = reviewObj.getTitle();
        String descricaoReview = reviewObj.getDescription();
        String dateReview = reviewObj.getDate();
        String editadoReview = reviewObj.getWasEdited() ? "true" : "false";
        reviewJson.put("id", idReview);
        reviewJson.put("id_filme", idFilmeReview);
        reviewJson.put("nome_usuario", nomeUsuario);
        reviewJson.put("nota", notaReview);
        reviewJson.put("titulo", tituloReview);
        reviewJson.put("descricao", descricaoReview);
        reviewJson.put("data", dateReview);
        reviewJson.put("editado", editadoReview);
        return reviewJson;
    }
}
