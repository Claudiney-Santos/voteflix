package org.utfpr.voteflix;

import javax.swing.*;
import java.net.*;
import java.util.Enumeration;
import java.util.HashMap;

import org.utfpr.voteflix.Util;

public class GUIServidor extends JFrame {
    interface OnPressedBotaoIniciarServidor {
        void onPressed(int porta);
    }

    GUIServidor() {
        super("VoteFlix - Servidor");
        this.setSize(700, 600);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setVisible(true);
    }

    public void telaSetup(OnPressedBotaoIniciarServidor callbackIniciarServidor) {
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

    public void telaMenuServidor(ServerSocket serverSocket) {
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
                interfacesInfo.append("<br>Porta: ").append(serverSocket.getLocalPort()).append("<br>");
                
                // Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
                // while (interfaces.hasMoreElements()) {
                //     NetworkInterface ni = interfaces.nextElement();
                //     interfacesInfo.append(ni.getName()).append("<br>");
                //     Enumeration<InetAddress> addresses = ni.getInetAddresses();
                //     while (addresses.hasMoreElements()) {
                //         InetAddress addr = addresses.nextElement();
                //         interfacesInfo.append(addr.getHostAddress()).append("<br>");
                //     }
                //     interfacesInfo.append("<br><br>");
                // }
                // interfacesInfo.append("Porta: " + serverSocket.getLocalPort());
            } catch (SocketException ex) {
                interfacesInfo.append("Erro ao obter interfaces de rede: ").append(ex.getMessage());
            }
            interfacesInfo.append("</html>");
            JOptionPane.showMessageDialog(this, interfacesInfo.toString(), "Interfaces de Rede", JOptionPane.INFORMATION_MESSAGE);
        });

        painelMenu.add(labelInfo);
        painelMenu.add(botaoInterfaces);

        this.setContentPane(painelMenu);
        this.repaint();
        this.revalidate();
    }

    public void reportarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
