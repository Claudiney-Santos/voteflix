package voteflix;

import java.awt.event.ActionListener;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JTextField;

import java.awt.event.ActionEvent;

public class GUIMenu extends GUIPanel implements ActionListener {
    protected JLabel responseLabel;
    protected JTextField inputTextField;

    GUIMenu(Cliente cliente) {
        super(cliente);

        JLabel label = new JLabel("Digite uma mensagem no campo de texto e aperta \"Enviar\" para enviar ao servidor");
        this.inputTextField = new JTextField();
        JButton button = new JButton("Enviar");
        this.responseLabel = new JLabel("Resposta: ");

        this.inputTextField.setColumns(20);

        button.setActionCommand("enviar");
        button.addActionListener(this);

        this.add(label);
        this.add(this.inputTextField);
        this.add(button);
        this.add(this.responseLabel);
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
