package org.utfpr.voteflix;

import org.json.JSONObject;

public class Protocolo {
  public String realizarLogin(String usuario, String senha) {
    JSONObject js = new JSONObject("{}");
    js.append("operacao", "LOGIN");
    js.append("usuario", usuario);
    js.append("senha", senha);
    return js.toString();
  }

  public String realizarLogout(String token) {
    JSONObject js = new JSONObject("{}");
    js.append("operacao", "LOGOUT");
    js.append("token", token);
    return js.toString();
  }
}
