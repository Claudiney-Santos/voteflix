package org.utfpr.voteflix;

import org.json.*;
import java.io.*;
import java.net.*;

public class AppCliente {
    static protected GUICliente guiCliente;
    static protected Socket echoSocket;
    static protected PrintWriter out;
    static protected BufferedReader in;
    static protected String servidorIp;
    static protected int servidorPorta;

    static public void main(String[] args) {
        echoSocket = null;
        out = null;
        in = null;
        servidorIp = null;
        servidorPorta = -1;

        guiCliente = new GUICliente(() -> {
            // if(out != null)
            //     out.println("BYE");
            fecharConexoes();
        });

        guiCliente.setCallbackConectarServidor((endereco, porta) -> {
            System.out.println("Tentando conectar ao servidor em " + endereco + ":" + porta);

            try {
                echoSocket = new Socket(endereco, porta);
                out = new PrintWriter(echoSocket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(echoSocket.getInputStream()));
                servidorIp = endereco;
                servidorPorta = porta;
                irParaTelaLogin();
            } catch (UnknownHostException e) {
                guiCliente.reportarErro("Host " + endereco + " nao encontrado!");
                // System.exit(1);
            } catch (IOException e) {
                guiCliente.reportarErro("Não foi possivel reservar I/O para conectar com " + endereco);
                // System.exit(1);
            }
        });

        guiCliente.setCallbackDesconectarServidor(() -> {
            fecharConexoes();
            irParaTelaConectarServidor();
        });

        guiCliente.setCallbackEnviarMensagem(mensagem -> {
            try {
                if(out == null || in == null) {
                    guiCliente.reportarErro("Cliente não conectado ao servidor.");
                    irParaTelaConectarServidor();
                    return;
                }
                new TCPCliente(mensagem, out, in, guiCliente).execute();
                if(mensagem.toUpperCase().equals("BYE")) {
                    fecharConexoes();
                    irParaTelaConectarServidor();
                }
                
            } catch (Exception e) {
                guiCliente.reportarErro("Erro ao enviar mensagem: " + e.getMessage());
            }
        });

        irParaTelaConectarServidor();
    }

    static public void irParaTelaConectarServidor() {
        guiCliente.telaConectarServidor();
    }

    static public void irParaTelaLogin() {
        guiCliente.telaLogin();
    }

    static public void fecharConexoes() {
        try {
            if(out != null)
                out.close();
            if(out != null)
                in.close();
            // stdIn.close();
            if(echoSocket != null)
                echoSocket.close();
        } catch(Exception e) {
            guiCliente.reportarErro("Erro ao fechar conexões: " + e.getMessage());
        }
    }
}
