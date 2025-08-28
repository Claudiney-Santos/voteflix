package org.utfpr.voteflix;

public class App {
    static public void main(String[] args) {
        Servidor servidor = new Servidor();

        Cliente cliente = new Cliente(servidor);

        GUI gui = new GUI(cliente);

        gui.setVisible(true);
    }
}
