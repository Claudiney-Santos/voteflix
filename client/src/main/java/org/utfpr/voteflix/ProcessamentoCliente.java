package org.utfpr.voteflix;

import org.json.*;
import java.util.ArrayList;

public class ProcessamentoCliente {
    protected OnLoginCallback loginCallback;
    protected OnLogoutCallback logoutCallback;
    protected OnCriarFilmeCallback criarFilmeCallback;
    protected OnCriarReviewCallback criarReviewCallback;
    protected OnCriarUsuarioCallback criarUsuarioCallback;
    protected OnListarFilmesCallback listarFilmesCallback;
    protected OnListarReviewsUsuarioCallback listarReviewsUsuarioCallback;
    protected OnBuscarFilmeIdCallback buscarFilmeIdCallback;
    protected OnListarUsuariosCallback listarUsuariosCallback;
    protected OnListarProprioUsuarioCallback listarProprioUsuarioCallback;
    protected OnEditarFilmeCallback editarFilmeCallback;
    protected OnEditarReviewCallback editarReviewCallback;
    protected OnAdminEditarUsuarioCallback adminEditarUsuarioCallback;
    protected OnEditarProprioUsuarioCallback editarProprioUsuarioCallback;
    protected OnExcluirFilmeCallback excluirFilmeCallback;
    protected OnExcluirReviewCallback excluirReviewCallback;
    protected OnAdminExcluirUsuarioCallback adminExcluirUsuarioCallback;
    protected OnExcluirProprioUsuarioCallback excluirProprioUsuarioCallback;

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

    public interface OnCriarReviewCallback {
        void onSuccess(String mensagem);
        void onError(String status, Exception e);
    }

    public interface OnCriarUsuarioCallback {
        void onSuccess(String mensagem);
        void onError(String status, Exception e);
    }

    public interface OnListarFilmesCallback {
        void onSuccess(String mensagem, ArrayList<Movie> filmes);
        void onError(String status, Exception e);
    }

    public interface OnListarReviewsUsuarioCallback {
        void onSuccess(String mensagem, ArrayList<Review> reviews);
        void onError(String status, Exception e);
    }

    public interface OnBuscarFilmeIdCallback {
        void onSuccess(String mensagem, Movie filme, ArrayList<Review> reviews);
        void onError(String status, Exception e);
    }

    public interface OnListarUsuariosCallback {
        void onSuccess(String mensagem, ArrayList<User> usuarios);
        void onError(String status, Exception e);
    }

    public interface OnListarProprioUsuarioCallback {
        void onSuccess(String mensagem, String usuario);
        void onError(String status, Exception e);
    }

    public interface OnEditarFilmeCallback {
        void onSuccess(String mensagem);
        void onError(String status, Exception e);
    }

    public interface OnEditarReviewCallback {
        void onSuccess(String mensagem);
        void onError(String status, Exception e);
    }

    public interface OnAdminEditarUsuarioCallback {
        void onSuccess(String mensagem);
        void onError(String status, Exception e);
    }

    public interface OnEditarProprioUsuarioCallback {
        void onSuccess(String mensagem);
        void onError(String status, Exception e);
    }

    public interface OnExcluirFilmeCallback {
        void onSuccess(String mensagem);
        void onError(String status, Exception e);
    }

    public interface OnExcluirReviewCallback {
        void onSuccess(String mensagem);
        void onError(String status, Exception e);
    }

    public interface OnAdminExcluirUsuarioCallback {
        void onSuccess(String mensagem);
        void onError(String status, Exception e);
    }

    public interface OnExcluirProprioUsuarioCallback {
        void onSuccess(String mensagem);
        void onError(String status, Exception e);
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

    public void setOnCriarReviewCallback(OnCriarReviewCallback callback) {
        this.criarReviewCallback = callback;
    }

    public void setOnCriarUsuarioCallback(OnCriarUsuarioCallback callback) {
        this.criarUsuarioCallback = callback;
    }

    public void setOnListarFilmesCallback(OnListarFilmesCallback callback) {
        this.listarFilmesCallback = callback;
    }

    public void setOnListarReviewsUsuarioCallback(OnListarReviewsUsuarioCallback callback) {
        this.listarReviewsUsuarioCallback = callback;
    }

    public void setOnBuscarFilmeIdCallback(OnBuscarFilmeIdCallback callback) {
        this.buscarFilmeIdCallback = callback;
    }

    public void setOnListarUsuariosCallback(OnListarUsuariosCallback callback) {
        this.listarUsuariosCallback = callback;
    }

    public void setOnListarProprioUsuarioCallback(OnListarProprioUsuarioCallback callback) {
        this.listarProprioUsuarioCallback = callback;
    }

    public void setOnEditarFilmeCallback(OnEditarFilmeCallback callback) {
        this.editarFilmeCallback = callback;
    }

    public void setOnEditarReviewCallback(OnEditarReviewCallback callback) {
        this.editarReviewCallback = callback;
    }

    public void setOnAdminEditarUsuarioCallback(OnAdminEditarUsuarioCallback callback) {
        this.adminEditarUsuarioCallback = callback;
    }

    public void setOnEditarProprioUsuarioCallback(OnEditarProprioUsuarioCallback callback) {
        this.editarProprioUsuarioCallback = callback;
    }

    public void setOnExcluirFilmeCallback(OnExcluirFilmeCallback callback) {
        this.excluirFilmeCallback = callback;
    }

    public void setOnExcluirReviewCallback(OnExcluirReviewCallback callback) {
        this.excluirReviewCallback = callback;
    }

    public void setOnExcluirProprioUsuarioCallback(OnExcluirProprioUsuarioCallback callback) {
        this.excluirProprioUsuarioCallback = callback;
    }

    public void setOnAdminExcluirUsuarioCallback(OnAdminExcluirUsuarioCallback callback) {
        this.adminExcluirUsuarioCallback = callback;
    }

    public void processar(String mensagem, String resposta) throws JSONException {
        JSONObject respostaJson = new JSONObject(resposta);
        String operacao = TratarRequisicao.getOperacao(mensagem);

        if(operacao == null)
            throw new JSONException("Erro: Servidor retornou resposta inválida.");

        String status = respostaJson.getString("status");
        String statusMensagem = respostaJson.getString("mensagem");

        final String statusDesconhecido = "600";
        final String statusRespostaInvalida = "622";

        Exception erroStatusDesconhecido = new Exception("Erro: Servidor retornou status inesperado " + status + "\nMensagem: " + statusMensagem);
        System.out.println("Processando resposta para operação: " + operacao + " com status: " + status);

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
            case "CRIAR_REVIEW":
                try {
                    switch(status) {
                        case "201":
                            criarReviewCallback.onSuccess(statusMensagem);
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
                    criarReviewCallback.onError(status, e);
                }
                break;
            case "CRIAR_USUARIO":
                try {
                    switch(status) {
                        case "201":
                            criarUsuarioCallback.onSuccess(statusMensagem);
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
                    criarUsuarioCallback.onError(status, e);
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
                                    String ano = filmeJson.getString("ano");
                                    if(!Validacao.ehValidoAnoFilme(ano))
                                        throw new Exception("Ano do filme \"" + titulo + "\" recebido do servidor é inválido: " + ano);
                                    ArrayList<Genre> generos = new ArrayList<Genre>();
                                    JSONArray generosArray = filmeJson.getJSONArray("genero");
                                    for(int j = 0; j < generosArray.length(); j++) {
                                        String generoNome = generosArray.getString(j);
                                        if(!Validacao.ehValidoGeneroFilme(generoNome))
                                            throw new Exception("Gênero de filme inválido recebido do servidor: " + generoNome);
                                        Genre genero = Genre.fromDisplayName(generoNome);
                                        generos.add(genero);
                                    }
                                    Double nota = Double.valueOf(filmeJson.getString("nota"));
                                    int qtdAvaliacoes = Integer.parseInt(filmeJson.getString("qtd_avaliacoes"));
                                    String sinopse = filmeJson.getString("sinopse");
                                    filmes.add(new Movie(id, titulo, diretor, Integer.parseInt(ano), generos, sinopse, qtdAvaliacoes, nota));
                                }
                                listarFilmesCallback.onSuccess(statusMensagem, filmes);
                            } catch(Exception e) {
                                status = statusRespostaInvalida;
                                throw new Exception("Erro ao processar resposta do servidor: " + e.getMessage());
                            }
                            break;
                        case "400":
                        case "401":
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
            case "LISTAR_REVIEWS_USUARIO":
                try {
                    switch(status) {
                        case "200":
                            try {
                                JSONArray reviewsArray = respostaJson.getJSONArray("reviews");
                                ArrayList<Review> reviews = new ArrayList<Review>();
                                for(int i = 0; i < reviewsArray.length(); i++) {
                                    JSONObject reviewJson = reviewsArray.getJSONObject(i);
                                    int id = Integer.parseInt(reviewJson.getString("id"));
                                    int idFilme = Integer.parseInt(reviewJson.getString("id_filme"));
                                    String nomeUsuario = reviewJson.getString("nome_usuario");
                                    String titulo = reviewJson.getString("titulo");
                                    String descricao = reviewJson.getString("descricao");
                                    String data = reviewJson.getString("data");
                                    String foiEditadoStr = reviewJson.getString("editado");
                                    if(!Validacao.ehValidoEditadoReview(foiEditadoStr))
                                        throw new Exception("Valor inválido para campo 'editado' da review id " + id + ": \"" + foiEditadoStr + "\"");
                                    boolean foiEditado = foiEditadoStr.equals("true");
                                    double nota = Double.valueOf(reviewJson.getString("nota"));
                                    reviews.add(new Review(id, idFilme, nomeUsuario, nota, titulo, descricao, data, foiEditado));
                                }
                                listarReviewsUsuarioCallback.onSuccess(statusMensagem, reviews);
                            } catch(Exception e) {
                                status = statusRespostaInvalida;
                                throw new Exception("Erro ao processar dados das reviews: " + e.getMessage());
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
                    listarReviewsUsuarioCallback.onError(status, e);
                }
                break;
            case "BUSCAR_FILME_ID":
                try {
                    switch(status) {
                        case "200":
                            try {
                                JSONObject filmeJson = respostaJson.getJSONObject("filme");
                                int idFilme = Integer.parseInt(filmeJson.getString("id"));
                                String titulo = filmeJson.getString("titulo");
                                String diretor = filmeJson.getString("diretor");
                                String ano = filmeJson.getString("ano");
                                if(!Validacao.ehValidoAnoFilme(ano))
                                    throw new Exception("Ano do filme \"" + titulo + "\" recebido do servidor é inválido: " + ano);
                                ArrayList<Genre> generos = new ArrayList<Genre>();
                                JSONArray generosArray = filmeJson.getJSONArray("genero");
                                for(int j = 0; j < generosArray.length(); j++) {
                                    String generoNome = generosArray.getString(j);
                                    if(!Validacao.ehValidoGeneroFilme(generoNome))
                                        throw new Exception("Gênero de filme inválido recebido do servidor: " + generoNome);
                                    Genre genero = Genre.fromDisplayName(generoNome);
                                    generos.add(genero);
                                }
                                Double nota = Double.valueOf(filmeJson.getString("nota"));
                                int qtdAvaliacoes = Integer.parseInt(filmeJson.getString("qtd_avaliacoes"));
                                String sinopse = filmeJson.getString("sinopse");
                                Movie filme = new Movie(idFilme, titulo, diretor, Integer.parseInt(ano), generos, sinopse, qtdAvaliacoes, nota);

                                JSONArray reviewsArray = respostaJson.getJSONArray("reviews");
                                ArrayList<Review> reviews = new ArrayList<Review>();
                                for(int i = 0; i < reviewsArray.length(); i++) {
                                    JSONObject reviewJson = reviewsArray.getJSONObject(i);
                                    int idReview = Integer.parseInt(reviewJson.getString("id"));
                                    int idFilmeReview = Integer.parseInt(reviewJson.getString("id_filme"));
                                    String nomeUsuario = reviewJson.getString("nome_usuario");
                                    String tituloReview = reviewJson.getString("titulo");
                                    String descricao = reviewJson.getString("descricao");
                                    String data = reviewJson.getString("data");
                                    String foiEditadoStr = reviewJson.getString("editado");
                                    if(!Validacao.ehValidoEditadoReview(foiEditadoStr))
                                        throw new Exception("Valor inválido para campo 'editado' da review id " + idReview + ": \"" + foiEditadoStr + "\"");
                                    boolean foiEditado = foiEditadoStr.equals("true");
                                    double notaReview = Double.valueOf(reviewJson.getString("nota"));
                                    reviews.add(new Review(idReview, idFilmeReview, nomeUsuario, notaReview, tituloReview, descricao, data, foiEditado));
                                }
                                buscarFilmeIdCallback.onSuccess(statusMensagem, filme, reviews);
                            } catch(Exception e) {
                                status = statusRespostaInvalida;
                                throw new Exception("Erro ao processar dados do filme e reviews: " + e.getMessage());
                            }
                            break;
                        case "400":
                        case "401":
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
                    buscarFilmeIdCallback.onError(status, e);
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
                                listarProprioUsuarioCallback.onSuccess(statusMensagem, usuario);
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
                    listarProprioUsuarioCallback.onError(status, e);
                }
                break;
            case "EDITAR_FILME":
                try {
                    switch(status) {
                        case "200":
                            editarFilmeCallback.onSuccess(statusMensagem);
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
                    editarFilmeCallback.onError(status, e);
                }
                break;
            case "EDITAR_REVIEW":
                try {
                    switch(status) {
                        case "200":
                            editarReviewCallback.onSuccess(statusMensagem);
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
                    editarReviewCallback.onError(status, e);
                }
                break;
            case "ADMIN_EDITAR_USUARIO":
                try {
                    switch(status) {
                        case "200":
                            adminEditarUsuarioCallback.onSuccess(statusMensagem);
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
                    adminEditarUsuarioCallback.onError(status, e);
                }
                break;
            case "EDITAR_PROPRIO_USUARIO":
                try {
                    switch(status) {
                        case "200":
                            editarProprioUsuarioCallback.onSuccess(statusMensagem);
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
                    editarProprioUsuarioCallback.onError(status, e);
                }
                break;
            case "EXCLUIR_FILME":
                try {
                    switch(status) {
                        case "200":
                            excluirFilmeCallback.onSuccess(statusMensagem);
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
                    excluirFilmeCallback.onError(status, e);
                }
                break;
            case "EXCLUIR_REVIEW":
                try {
                    switch(status) {
                        case "200":
                            excluirReviewCallback.onSuccess(statusMensagem);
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
                    excluirReviewCallback.onError(status, e);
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
                            excluirProprioUsuarioCallback.onSuccess(statusMensagem);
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
                    excluirProprioUsuarioCallback.onError(status, e);
                }
                break;
            default:
                break;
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

    public RespostaProcessamento criarFilme(String token, String titulo, String diretor, String ano, ArrayList<Genre> generos, String sinopse) {
        JSONObject respostaJson = new JSONObject();
        JSONObject filmeJson = new JSONObject();
        filmeJson.put("titulo", titulo);
        filmeJson.put("diretor", diretor);
        filmeJson.put("ano", ano);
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

    public RespostaProcessamento criarReview(String token, int idFilme, String titulo, String descricao, int nota) {
        JSONObject respostaJson = new JSONObject();
        JSONObject reviewJson = new JSONObject();
        reviewJson.put("id_filme", Integer.toString(idFilme));
        reviewJson.put("titulo", titulo);
        reviewJson.put("descricao", descricao);
        reviewJson.put("nota", Integer.toString(nota));
        respostaJson.put("operacao", "CRIAR_REVIEW");
        respostaJson.put("review", reviewJson);
        respostaJson.put("token", token);
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento criarUsuario(String usuario, String senha) {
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

    public RespostaProcessamento listarReviewsUsuario(String token) {
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "LISTAR_REVIEWS_USUARIO");
        respostaJson.put("token", token);
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento buscarFilmeId(String token, int idFilme) {
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "BUSCAR_FILME_ID");
        respostaJson.put("token", token);
        respostaJson.put("id_filme", Integer.toString(idFilme));
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento listarUsuarios(String token) {
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "LISTAR_USUARIOS");
        respostaJson.put("token", token);
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento listarProprioUsuario(String token) {
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "LISTAR_PROPRIO_USUARIO");
        respostaJson.put("token", token);
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento editarFilme(String token, int id, String titulo, String diretor, String ano, ArrayList<Genre> generos, String sinopse) {
        JSONObject respostaJson = new JSONObject();
        JSONObject filmeJson = new JSONObject();
        filmeJson.put("id", Integer.toString(id));
        filmeJson.put("titulo", titulo);
        filmeJson.put("diretor", diretor);
        filmeJson.put("ano", ano);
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

    public RespostaProcessamento editarReview(String token, int idReview, String titulo, String descricao, int nota) {
        JSONObject respostaJson = new JSONObject();
        JSONObject reviewJson = new JSONObject();
        reviewJson.put("id", Integer.toString(idReview));
        reviewJson.put("titulo", titulo);
        reviewJson.put("descricao", descricao);
        reviewJson.put("nota", Integer.toString(nota));
        respostaJson.put("operacao", "EDITAR_REVIEW");
        respostaJson.put("token", token);
        respostaJson.put("review", reviewJson);
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento adminEditarUsuario(String token, int id, String novaSenha) {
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

    public RespostaProcessamento editarProprioUsuario(String token, String novaSenha) {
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

    public RespostaProcessamento excluirFilme(String token, int id) {
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "EXCLUIR_FILME");
        respostaJson.put("token", token);
        respostaJson.put("id", Integer.toString(id));
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento excluirReview(String token, int idReview) {
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "EXCLUIR_REVIEW");
        respostaJson.put("token", token);
        respostaJson.put("id", Integer.toString(idReview));
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento adminExcluirUsuario(String token, int id) {
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "ADMIN_EXCLUIR_USUARIO");
        respostaJson.put("token", token);
        respostaJson.put("id", Integer.toString(id));
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento excluirProprioUsuario(String token) {
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "EXCLUIR_PROPRIO_USUARIO");
        respostaJson.put("token", token);
        return new RespostaProcessamento(respostaJson.toString());
    }
}
