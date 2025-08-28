package org.utfpr.voteflix;

import javax.swing.JFrame;

public class GUI extends JFrame {
    protected Cliente cliente;
    protected GUIPanel painelAtual;

    GUI(Cliente cliente) {
        super("VoteFlix");
        this.cliente = cliente;
        this.setSize(700, 600);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.painelAtual = new GUIMenu(cliente);

        this.add(this.painelAtual);
    }
}
