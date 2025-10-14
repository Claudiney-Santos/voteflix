package org.utfpr.voteflix;

import org.json.*;

public class ProcessamentoServidor {
    protected CallbackOnLogin callbackOnLogin;
    protected CallbackOnValidateLogin callbackOnValidateLogin;

    public interface CallbackOnLogin {
        void onLogin(String id);
    }

    public interface CallbackOnValidateLogin {
        int validateLogin(String username, String password);
    }

    ProcessamentoServidor() {
        this.callbackOnLogin = null;
        this.callbackOnValidateLogin = null;
    }

    public void setCallbackOnLogin(CallbackOnLogin callback) {
        this.callbackOnLogin = callback;
    }

    public void setCallbackOnValidateLogin(CallbackOnValidateLogin callback) {
        this.callbackOnValidateLogin = callback;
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
                        int id = processarLogin(usuario, senha);
                        respostaJson.put("status", "200");
                    } catch (Exception e) {
                        resposta.setErro(e);
                        respostaJson.put("status", "401");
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

    protected int processarLogin(String usuario, String senha) throws Exception {
        if (callbackOnValidateLogin == null)
            throw new Exception("Callback de validação de login não foi definido.");
        if (callbackOnLogin == null)
            throw new Exception("Callback de login não foi definido.");
        int id = callbackOnValidateLogin.validateLogin(usuario, senha);
        if(id < 0)
            throw new Exception("Usuário ou senha inválidos.");
        callbackOnLogin.onLogin(usuario);
        return id;
    }
}
