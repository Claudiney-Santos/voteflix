package org.utfpr.voteflix;

import java.awt.LayoutManager;

import javax.swing.JPanel;

public abstract class GUIPanelCliente extends JPanel {
    protected Cliente cliente;

    GUIPanelCliente(Cliente cliente, LayoutManager lm) {
        super(lm);
        this.cliente = cliente;
    }

    GUIPanelCliente(Cliente cliente) {
        super();
        this.cliente = cliente;
    }
}
