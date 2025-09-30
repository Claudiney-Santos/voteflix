package org.utfpr.voteflix;

import javax.swing.JFrame;

public class GUICliente extends JFrame {
    protected Cliente cliente;
    protected GUIPanelCliente painelAtual;

    GUICliente(Cliente cliente) {
        super("VoteFlix");
        this.cliente = cliente;
        this.setSize(700, 600);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.painelAtual = new GUIMenuCliente(cliente);

        this.add(this.painelAtual);
    }
}
