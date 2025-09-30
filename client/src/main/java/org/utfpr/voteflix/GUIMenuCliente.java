package org.utfpr.voteflix;

import java.awt.event.ActionListener;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JTextField;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;

public class GUIMenuCliente extends GUIPanelCliente implements ActionListener {
    protected JLabel responseLabel;
    protected JTextField inputTextField;

    GUIMenuCliente(Cliente cliente) {
        super(cliente);
        this.setLayout(new GridBagLayout());

        GridBagConstraints c = new GridBagConstraints();

        JLabel label = new JLabel("Digite uma mensagem no campo de texto e aperta \"Enviar\" para enviar ao servidor");

        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.gridy = 0;
        this.add(label, c);

        this.inputTextField = new JTextField();
        this.inputTextField.setColumns(20);

        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.gridy = 1;
        this.add(this.inputTextField, c);

        JButton button = new JButton("Enviar");

        button.setActionCommand("enviar");
        button.addActionListener(this);

        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 1;
        c.gridy = 1;
        this.add(button, c);

        this.responseLabel = new JLabel("Resposta: ");

        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.gridy = 2;
        this.add(this.responseLabel, c);
    }

    public void actionPerformed(ActionEvent e) {
        switch(e.getActionCommand()) {
            case "enviar":
                this.responseLabel.setText("Resposta: " + this.cliente.enviarMensagem(this.inputTextField.getText()));
                break;
            default:
                System.out.println("Comando desconhecido: \"" + e.getActionCommand() + "\"");
        }
    }
}
