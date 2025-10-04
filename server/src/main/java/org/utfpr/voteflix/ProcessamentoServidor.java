package org.utfpr.voteflix;

import org.json.*;

public class ProcessamentoServidor {
    static public RespostaProcessamento processarMensagem(String mensagem) {
        RespostaProcessamento resposta = new RespostaProcessamento();
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("status", "500");
        try {
            JSONObject json = new JSONObject(mensagem);
            switch(json.getString("operacao")) {
                case "LOGIN":
                    String usuario = json.getString("usuario");
                    String senha = json.getString("senha");
                    if (usuario.equals("admin") && senha.equals("admin")) {
                        respostaJson.put("status", "200");
                    } else {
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
}
