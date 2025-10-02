package org.utfpr.voteflix;

import javax.swing.*;
import java.awt.event.*;
import java.util.regex.Pattern;

public class GUICliente extends JFrame {
    interface OnPressedBotaoConectarServidor {
        void onPressed(String endereco, int porta);
    }

    GUICliente() {
        super("VoteFlix");
        setSize(700, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    interface OnClosedWindow {
        void onClosed();
    }

    GUICliente(OnClosedWindow callbackClosedWindow) {
        this();
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        JFrame gui = this;
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int option = JOptionPane.showConfirmDialog(
                    gui, 
                    "Tem certeza de que deseja fechar o programa?",
                    "Confirmação",
                    JOptionPane.YES_NO_OPTION, 
                    JOptionPane.QUESTION_MESSAGE);
                if (option == JOptionPane.YES_OPTION) {
                    callbackClosedWindow.onClosed();
                    System.exit(0);
                }
            }
        });
    }

    public void telaConectarServidor(OnPressedBotaoConectarServidor callbackConectarServidor) {
        JPanel painelConectarServidor = new JPanel();

        JLabel labelEndereco = new JLabel("Endereço IP do Servidor: ");
        JTextField campoEndereco = new JTextField(15);

        JLabel labelPorta = new JLabel("Porta do Servidor: ");
        JTextField campoPorta = new JTextField(10);

        JButton botaoConectar = new JButton("Conectar ao Servidor");

        botaoConectar.addActionListener(e -> {
            String endereco = campoEndereco.getText();
            String portaTexto = campoPorta.getText();
            Pattern ipPattern = Pattern.compile("[0-9]{1,3}(\\.[0-9]{1,3}){3}");
            if (!ipPattern.matcher(endereco).matches()) {
                reportarErro("Por favor, insira um endereço IP válido.");
                return;
            }
            int porta;
            try {
                porta = Integer.parseInt(portaTexto);
                callbackConectarServidor.onPressed(endereco, porta);
            } catch (NumberFormatException ex) {
                reportarErro("Por favor, insira um número de porta válido.");
            }
        });

        painelConectarServidor.add(labelEndereco);
        painelConectarServidor.add(campoEndereco);
        painelConectarServidor.add(labelPorta);
        painelConectarServidor.add(campoPorta);
        painelConectarServidor.add(botaoConectar);

        this.setContentPane(painelConectarServidor);
        this.repaint();
        this.revalidate();
    }

    interface OnPressedBotaoEnviarMensagem {
        void onPressed(String mensagem);
    }

    public void telaLogin(OnPressedBotaoEnviarMensagem callbackEnviarMensagem) {
        JPanel painelLogin = new JPanel();

        JLabel labelInfo = new JLabel("Conectado ao servidor. Por favor, faça login.");

        JLabel labelMensagem = new JLabel("Escreva uma mensagem para o servidor:");
        JTextField campoMensagem = new JTextField(20);
        JButton botaoEnviar = new JButton("Enviar");

        botaoEnviar.addActionListener(e -> {
            String mensagem = campoMensagem.getText();
            callbackEnviarMensagem.onPressed(mensagem);
        });

        painelLogin.add(labelInfo);
        painelLogin.add(labelMensagem);
        painelLogin.add(campoMensagem);
        painelLogin.add(botaoEnviar);

        this.setContentPane(painelLogin);
        this.repaint();
        this.revalidate();
    }

    public void mostrarMensagem(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Mensagem", JOptionPane.INFORMATION_MESSAGE);
    }

    public void reportarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
