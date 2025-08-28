package org.utfpr.voteflix;

import java.awt.LayoutManager;

import javax.swing.JPanel;

public abstract class GUIPanel extends JPanel {
    protected Cliente cliente;

    GUIPanel(Cliente cliente, LayoutManager lm) {
        super(lm);
        this.cliente = cliente;
    }

    GUIPanel(Cliente cliente) {
        super();
        this.cliente = cliente;
    }
}
