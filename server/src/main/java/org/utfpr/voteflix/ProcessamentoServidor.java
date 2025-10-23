package org.utfpr.voteflix;

import org.json.*;

public class ProcessamentoServidor {
    protected CallbackOnLogin callbackOnLogin;
    protected CallbackOnLogout callbackOnLogout;
    protected CallbackValidateLogin callbackValidateLogin;
    protected CallbackValidateLogout callbackValidateLogout;
    protected CallbackCriarUsuario callbackCriarUsuario;
    protected CallbackListarUsuarioProprio callbackListarUsuarioProprio;
    protected CallbackEditarProprioUsuario callbackEditarProprioUsuario;
    protected CallbackExcluirProprioUsuario callbackExcluirProprioUsuario;

    public interface CallbackOnLogin {
        String onLogin(String usuario, int id);
    }

    public interface CallbackOnLogout {
        void onLogout(String token);
    }

    public interface CallbackValidateLogin {
        int validateLogin(String username, String password);
    }

    public interface CallbackValidateLogout {
        void validateLogout(String token) throws Exception;
    }

    public interface CallbackCriarUsuario {
        void criarUsuario(String username, String password) throws Exception;
    }

    public interface CallbackListarUsuarioProprio {
        String listarUsuarioProprio(String token) throws Exception;
    }

    public interface CallbackEditarProprioUsuario {
        void editarProprioUsuario(String token, String newPassword) throws Exception;
    }

    public interface CallbackExcluirProprioUsuario {
        void excluirProprioUsuario(String token) throws Exception;
    }

    ProcessamentoServidor() {
        this.callbackOnLogin = null;
        this.callbackValidateLogin = null;
        this.callbackOnLogout = null;
        this.callbackValidateLogout = null;
        this.callbackCriarUsuario = null;
        this.callbackListarUsuarioProprio = null;
        this.callbackEditarProprioUsuario = null;
        this.callbackExcluirProprioUsuario = null;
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

    public void setCallbackCriarUsuario(CallbackCriarUsuario callback) {
        this.callbackCriarUsuario = callback;
    }

    public void setCallbackListarUsuarioProprio(CallbackListarUsuarioProprio callback) {
        this.callbackListarUsuarioProprio = callback;
    }

    public void setCallbackEditarProprioUsuario(CallbackEditarProprioUsuario callback) {
        this.callbackEditarProprioUsuario = callback;
    }

    public void setCallbackExcluirProprioUsuario(CallbackExcluirProprioUsuario callback) {
        this.callbackExcluirProprioUsuario = callback;
    }

    public synchronized RespostaProcessamento processarMensagem(String mensagem) {
        RespostaProcessamento resposta = new RespostaProcessamento();
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("status", "500");
        try {
            JSONObject json = new JSONObject(mensagem);
            switch(json.getString("operacao")) {
                case "LOGIN":
                    String usuario = json.getString("usuario");
                    String senha = json.getString("senha");
                    try {
                        String token = processarLogin(usuario, senha);
                        respostaJson.put("status", "200");
                        respostaJson.put("token", token);
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        respostaJson.put("status", Integer.toString(e.getCodigo()));
                    } catch (Exception e) {
                        resposta.setErro(e);
                        respostaJson.put("status", "500");
                    }
                    break;
                case "LOGOUT":
                    String token = json.getString("token");
                    try {
                        processarLogout(token);
                        respostaJson.put("status", "200");
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        respostaJson.put("status", Integer.toString(e.getCodigo()));
                    } catch (Exception e) {
                        resposta.setErro(e);
                        respostaJson.put("status", "500");
                    }
                    break;
                case "CRIAR_FILME":
                    respostaJson.put("status", "500");
                    break;
                case "CRIAR_REVIEW":
                    respostaJson.put("status", "500");
                    break;
                case "CRIAR_USUARIO":
                    JSONObject novoUsuario = json.getJSONObject("usuario");
                    String nome = novoUsuario.getString("nome");
                    senha = novoUsuario.getString("senha");
                    try {
                        processarCriarUsuario(nome, senha);
                        respostaJson.put("status", "201");
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        respostaJson.put("status", Integer.toString(e.getCodigo()));
                    } catch (Exception e) {
                        resposta.setErro(e);
                        respostaJson.put("status", "500");
                    }
                    break;
                case "LISTAR_FILMES":
                    respostaJson.put("status", "500");
                    break;
                case "LISTAR_REVIEWS_USUARIO":
                    respostaJson.put("status", "500");
                    break;
                case "BUSCAR_FILMES_ID":
                    respostaJson.put("status", "500");
                    break;
                case "LISTAR_USUARIOS":
                    respostaJson.put("status", "500");
                    break;
                case "LISTAR_PROPRIO_USUARIO":
                    String tokenListar = json.getString("token");
                    try {
                        String username = processarListarUsuarioProprio(tokenListar);
                        respostaJson.put("status", "200");
                        respostaJson.put("usuario", username);
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        respostaJson.put("status", Integer.toString(e.getCodigo()));
                    } catch (Exception e) {
                        resposta.setErro(e);
                        respostaJson.put("status", "500");
                    }
                    break;
                case "EDITAR_FILME":
                    respostaJson.put("status", "500");
                    break;
                case "EDITAR_REVIEW":
                    respostaJson.put("status", "500");
                    break;
                case "ADMIN_EDITAR_USUARIO":
                    respostaJson.put("status", "500");
                    break;
                case "EDITAR_PROPRIO_USUARIO":
                    String tokenEditar = json.getString("token");
                    JSONObject usuarioObject = json.getJSONObject("usuario");
                    String novaSenha = usuarioObject.getString("senha");
                    try {
                        processarEditarProprioUsuario(tokenEditar, novaSenha);
                        respostaJson.put("status", "200");
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        respostaJson.put("status", Integer.toString(e.getCodigo()));
                    } catch (Exception e) {
                        resposta.setErro(e);
                        respostaJson.put("status", "500");
                    }
                    break;
                case "EXCLUIR_FILME":
                    respostaJson.put("status", "500");
                    break;
                case "EXCLUIR_REVIEW":
                    respostaJson.put("status", "500");
                    break;
                case "ADMIN_EXCLUIR_USUARIO":
                    respostaJson.put("status", "500");
                    break;
                case "EXCLUIR_PROPRIO_USUARIO":
                    String tokenExcluir = json.getString("token");
                    try {
                        processarExcluirProprioUsuario(tokenExcluir);
                        respostaJson.put("status", "200");
                    } catch(ProtocoloException e) {
                        resposta.setErro(e);
                        respostaJson.put("status", Integer.toString(e.getCodigo()));
                    } catch (Exception e) {
                        resposta.setErro(e);
                        respostaJson.put("status", "500");
                    }
                    break;
                default:
                    throw new JSONException("Operação desconhecida: " + json.getString("operacao"));
            }
        } catch (JSONException e) {
            resposta.setErro(e);
            respostaJson.put("status", "422");
        }
        resposta.setResposta(respostaJson.toString());
        return resposta;
    }

    protected String processarLogin(String usuario, String senha) throws Exception {
        if (callbackValidateLogin == null)
            throw new Exception("Callback de validação de login não foi definido.");
        if (callbackOnLogin == null)
            throw new Exception("Callback de login não foi definido.");
        int id = callbackValidateLogin.validateLogin(usuario, senha);
        if(id < 0)
            throw ProtocoloException.erroCodigo(401);
        String token = callbackOnLogin.onLogin(usuario, id);
        return token;
    }

    protected void processarLogout(String token) throws Exception {
        if (callbackValidateLogout == null)
            throw new Exception("Callback de validação de logout não foi definido.");
        if (callbackOnLogout == null)
            throw new Exception("Callback de logout não foi definido.");
        callbackValidateLogout.validateLogout(token);
        callbackOnLogout.onLogout(token);
    }

    protected void processarCriarUsuario(String usuario, String senha) throws Exception {
        if (callbackCriarUsuario == null)
            throw new Exception("Callback de criação de usuário não foi definido.");
        if(!Validacao.ehValidoNomeUsuario(usuario))
            throw ProtocoloException.erroCodigo(400);
        else if(!Validacao.ehValidoSenhaUsuario(senha))
            throw ProtocoloException.erroCodigo(400);
        callbackCriarUsuario.criarUsuario(usuario, senha);
    }

    protected String processarListarUsuarioProprio(String token) throws Exception {
        if (callbackListarUsuarioProprio == null)
            throw new Exception("Callback de listagem de usuário próprio não foi definido.");
        String username = callbackListarUsuarioProprio.listarUsuarioProprio(token);
        return username;
    }

    protected void processarEditarProprioUsuario(String token, String newPassword) throws Exception {
        if (callbackEditarProprioUsuario == null)
            throw new Exception("Callback de edição de usuário próprio não foi definido.");
        if(!Validacao.ehValidoSenhaUsuario(newPassword))
            throw ProtocoloException.erroCodigo(400);
        callbackEditarProprioUsuario.editarProprioUsuario(token, newPassword);
    }

    protected void processarExcluirProprioUsuario(String token) throws Exception {
        if (callbackExcluirProprioUsuario == null)
            throw new Exception("Callback de exclusão de usuário próprio não foi definido.");
        callbackExcluirProprioUsuario.excluirProprioUsuario(token);
    }
}
