package org.utfpr.voteflix;

import org.json.JSONObject;

public class AppCliente {
    static public void main(String[] args) {
        Servidor servidor = new Servidor();

        Cliente cliente = new Cliente(servidor);

        GUICliente gui = new GUICliente(cliente);

        gui.setVisible(true);

        JSONObject jo = new JSONObject("{ \"abc\" : \"def\" }");

        System.out.println(jo);
    }
}
