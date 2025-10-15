package org.utfpr.voteflix;

import org.json.*;

public class ProcessamentoServidor {
    protected CallbackOnLogin callbackOnLogin;
    protected CallbackOnLogout callbackOnLogout;
    protected CallbackValidateLogin callbackValidateLogin;
    protected CallbackValidateLogout callbackValidateLogout;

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

    ProcessamentoServidor() {
        this.callbackOnLogin = null;
        this.callbackValidateLogin = null;
        this.callbackOnLogout = null;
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
}
