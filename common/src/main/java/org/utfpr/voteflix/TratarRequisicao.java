package org.utfpr.voteflix;

import org.json.JSONObject;

public class TratarRequisicao {
    protected String requisicao;

    TratarRequisicao(String requisicao) {
        this.requisicao = requisicao;
    }

    public void setRequisicao(String requisicao) {
        this.requisicao = requisicao;
    }

    public String getRequisicao() {
        return this.requisicao;
    }

    static public int getEmissor(String mensagem) {
        JSONObject json = new JSONObject(mensagem);
        if(json.has("status"))
            return 1;
        else if(json.has("operacao"))
            return -1;
        else
            return 0;
    }

    static public String getOperacao(String mensagem) {
        try {
            JSONObject json = new JSONObject(mensagem);
            return json.getString("operacao");
        } catch (Exception e) {
            return null;
        }
    }

    static public String getStatus(String mensagem) {
        try {
            JSONObject json = new JSONObject(mensagem);
            return json.getString("status");
        } catch (Exception e) {
            return null;
        }
    }
}
