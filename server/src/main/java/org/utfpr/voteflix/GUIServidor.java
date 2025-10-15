package org.utfpr.voteflix;

import javax.swing.*;
import java.net.SocketException;
import java.util.HashMap;

public class GUIServidor extends JFrame {
    protected Box logsBox;
    protected int porta;
    protected OnPressedBotaoIniciarServidor callbackIniciarServidor;
    protected OnPressedBotaoMostrarUsuarios callbackMostrarUsuarios;

    interface OnPressedBotaoIniciarServidor {
        void onPressed(int porta);
    }

    interface OnPressedBotaoMostrarUsuarios {
        StringBuilder onPressed();
    }

    GUIServidor(OnPressedBotaoIniciarServidor callbackIniciarServidor) {
        super("VoteFlix - Servidor");
        this.setSize(700, 600);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setVisible(true);
        logsBox = null;
        porta = -1;
        this.callbackIniciarServidor = callbackIniciarServidor;
    }

    GUIServidor() {
        this(null);
    }

    public void setPorta(int porta) {
        this.porta = porta;
    }

    public int getPorta() {
        return this.porta;
    }

    public void setCallbackIniciarServidor(OnPressedBotaoIniciarServidor callback) {
        this.callbackIniciarServidor = callback;
    }

    public void setCallbackMostrarUsuarios(OnPressedBotaoMostrarUsuarios callback) {
        this.callbackMostrarUsuarios = callback;
    }

    public void telaSetup() {
        logsBox = null;
        JPanel painelSetup = new JPanel();

        JLabel labelPorta = new JLabel("Porta do Servidor: ");
        JTextField campoPorta = new JTextField(10);

        JButton botaoIniciar = new JButton("Iniciar Servidor");

        painelSetup.add(labelPorta);
        painelSetup.add(campoPorta);
        painelSetup.add(botaoIniciar);

        botaoIniciar.addActionListener(e -> {
            String portaTexto = campoPorta.getText();
            int porta;
            try {
                porta = Integer.parseInt(portaTexto);
                callbackIniciarServidor.onPressed(porta);
            } catch (NumberFormatException ex) {
                reportarErro("Por favor, insira um número de porta válido.");
            }
        });

        this.setContentPane(painelSetup);
        this.repaint();
        this.revalidate();
    }

    public void telaMenuServidor() {
        JPanel painelMenu = new JPanel();

        JLabel labelInfo = new JLabel("Servidor em execução. Aguardando conexões...");

        // add buton that opens a panel with all network interfaces and their IPs
        JButton botaoInterfaces = new JButton("Ver Interfaces de Rede");
        botaoInterfaces.addActionListener(e -> {
            StringBuilder interfacesInfo = new StringBuilder("<html>Interfaces de Rede:<br>");
            try {
                HashMap<String, String> ips = Util.getIpv4Addresses();
                for (String iface : ips.keySet()) {
                    interfacesInfo.append(iface).append(": ").append(ips.get(iface)).append("<br>");
                }
                interfacesInfo.append("<br>Porta: ").append(porta).append("<br>");
            } catch (SocketException ex) {
                interfacesInfo.append("Erro ao obter interfaces de rede: ").append(ex.getMessage());
            }
            interfacesInfo.append("</html>");
            JOptionPane.showMessageDialog(this, interfacesInfo.toString(), "Interfaces de Rede", JOptionPane.INFORMATION_MESSAGE);
        });

        JButton botaoMostrarUsuarios = new JButton("Mostrar Usuários Conectados");
        botaoMostrarUsuarios.addActionListener(e -> {
            if (callbackMostrarUsuarios != null) {
                StringBuilder usuarios = callbackMostrarUsuarios.onPressed();
                JOptionPane.showMessageDialog(this, usuarios.toString(), "Usuários Conectados", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        painelMenu.add(labelInfo);
        painelMenu.add(botaoInterfaces);
        painelMenu.add(botaoMostrarUsuarios);

        logsBox = Box.createVerticalBox();
        JScrollPane scrollPane = new JScrollPane(logsBox);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setPreferredSize(new java.awt.Dimension(650, 400));
        painelMenu.add(scrollPane);

        this.setContentPane(painelMenu);
        this.repaint();
        this.revalidate();
    }

    public void adicionarAoLog(String mensagem) {
        if (logsBox != null) {
            JLabel novaLinha = new JLabel(mensagem);
            logsBox.add(novaLinha);
            logsBox.revalidate();
            JScrollBar vertical = ((JScrollPane) logsBox.getParent().getParent()).getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        }
    }

    public void reportarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
