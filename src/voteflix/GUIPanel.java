package voteflix;

import javax.swing.JPanel;

public abstract class GUIPanel extends JPanel {
    protected Cliente cliente;

    GUIPanel(Cliente cliente) {
        super();
        this.cliente = cliente;
    }
}
