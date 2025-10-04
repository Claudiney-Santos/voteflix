package org.utfpr.voteflix;

import org.json.*;

public class ProcessamentoServidor {
    protected CallbackOnLogin callbackOnLogin;

    public interface CallbackOnLogin {
        void onLogin(String id);
    }

    ProcessamentoServidor() {
        this.callbackOnLogin = null;
    }

    public void setCallbackOnLogin(CallbackOnLogin callback) {
        this.callbackOnLogin = callback;
    }

    public RespostaProcessamento processarMensagem(String mensagem) {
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
                        processarLogin(usuario, senha);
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

    protected void processarLogin(String usuario, String senha) throws Exception {
        boolean ehValido = false;
        if (usuario.equals("admin") && senha.equals("admin")) {
            ehValido = true;
        }
        if(ehValido && callbackOnLogin != null)
            callbackOnLogin.onLogin(usuario);
        else if(!ehValido)
            throw new Exception("Usuário ou senha inválidos.");
    }
}
