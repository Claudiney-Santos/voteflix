package org.utfpr.voteflix;

import javax.swing.*;
import java.awt.event.*;

public class GUICliente extends JFrame {
    protected OnPressedBotaoConectarServidor callbackConectarServidor;
    protected OnPressedBotaoEnviarMensagem callbackEnviarMensagem;

    protected OnPressedBotaoDesconectarServidor callbackDesconectarServidor;
    protected JButton botaoDesconectar;

    interface OnPressedBotaoConectarServidor {
        void onPressed(String endereco, int porta);
    }

    interface OnClosedWindow {
        void onClosed();
    }

    interface OnPressedBotaoDesconectarServidor {
        void onPressed();
    }

    GUICliente() {
        super("VoteFlix");
        setSize(700, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);

        this.botaoDesconectar = new JButton("Desconectar");
        this.botaoDesconectar.addActionListener(e -> {
            int option = JOptionPane.showConfirmDialog(
                this, 
                "Tem certeza de que deseja desconectar do servidor?",
                "Confirmação",
                JOptionPane.YES_NO_OPTION, 
                JOptionPane.QUESTION_MESSAGE);
            if (option == JOptionPane.YES_OPTION) {
                callbackDesconectarServidor.onPressed();
            }
        });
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

    public void setCallbackConectarServidor(OnPressedBotaoConectarServidor callback) {
        this.callbackConectarServidor = callback;
    }

    public OnPressedBotaoConectarServidor getCallbackConectarServidor() {
        return this.callbackConectarServidor;
    }

    public void setCallbackEnviarMensagem(OnPressedBotaoEnviarMensagem callback) {
        this.callbackEnviarMensagem = callback;
    }

    public OnPressedBotaoEnviarMensagem getCallbackEnviarMensagem() {
        return this.callbackEnviarMensagem;
    }

    public void setCallbackDesconectarServidor(OnPressedBotaoDesconectarServidor callback) {
        this.callbackDesconectarServidor = callback;
    }

    public void telaConectarServidor() {
        JPanel painelConectarServidor = new JPanel();

        JLabel labelEndereco = new JLabel("Endereço IP do Servidor: ");
        JTextField campoEndereco = new JTextField(15);

        JLabel labelPorta = new JLabel("Porta do Servidor: ");
        JTextField campoPorta = new JTextField(10);

        JButton botaoConectar = new JButton("Conectar ao Servidor");

        botaoConectar.addActionListener(e -> {
            String endereco = campoEndereco.getText();
            String portaTexto = campoPorta.getText();
    
            if (!Util.isIpv4Address(endereco)) {
                reportarErro("Por favor, insira um endereço IP válido.");
                return;
            }
            int porta;
            try {
                porta = Integer.parseInt(portaTexto);
                if(porta < 1 || porta > 65535) {
                    reportarErro("Por favor, insira um número de porta entre 1 e 65535.");
                    return;
                }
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

    public void telaLogin() {
        JPanel painelLogin = new JPanel();

        JLabel labelUsuario = new JLabel("Usuário: ");
        JTextField campoUsuario = new JTextField(20);
        JLabel labelSenha = new JLabel("Senha: ");
        JPasswordField campoSenha = new JPasswordField(20);

        JButton botaoEnviar = new JButton("Enviar");

        botaoEnviar.addActionListener(e -> {
            String usuario = campoUsuario.getText();
            String senha = new String(campoSenha.getPassword());
            if(usuario.length() < 3 || usuario.length() > 20) {
                reportarErro("Usuário deve ter entre 3 e 20 caracteres.");
                return;
            } else if(senha.length() < 3 || senha.length() > 20) {
                reportarErro("Senha deve ter entre 3 e 20 caracteres.");
                return;
            }
            RespostaProcessamento resposta = ProcessamentoCliente.logar(usuario, senha);
            if(resposta.getErro() != null) {
                reportarErro("Erro ao processar login: " + resposta.getErro().getMessage());
                return;
            }
            callbackEnviarMensagem.onPressed(resposta.getResposta());
        });

        painelLogin.add(botaoDesconectar);

        painelLogin.add(labelUsuario);
        painelLogin.add(campoUsuario);
        painelLogin.add(labelSenha);
        painelLogin.add(campoSenha);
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
