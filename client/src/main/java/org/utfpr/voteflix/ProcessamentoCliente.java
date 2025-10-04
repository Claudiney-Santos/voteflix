package org.utfpr.voteflix;

import org.json.*;

public class ProcessamentoCliente {
    static public RespostaProcessamento logar(String usuario, String senha) {
        if(usuario.length() < 3 || usuario.length() > 20)
            return new RespostaProcessamento(new Exception("Usuário deve ter entre 3 e 20 caracteres."));
        else if(senha.length() < 3 || senha.length() > 20)
            return new RespostaProcessamento(new Exception("Senha deve ter entre 3 e 20 caracteres."));
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "LOGIN");
        respostaJson.put("usuario", usuario);
        respostaJson.put("senha", senha);
        return new RespostaProcessamento(respostaJson.toString());
    }
}
