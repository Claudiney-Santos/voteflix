package org.utfpr.voteflix;

import org.json.JSONObject;

public class App {
    static public void main(String[] args) {
        Servidor servidor = new Servidor();

        Cliente cliente = new Cliente(servidor);

        GUI gui = new GUI(cliente);

        gui.setVisible(true);

        JSONObject jo = new JSONObject("{ \"abc\" : \"def\" }");

        System.out.println(jo);
    }
}
