package org.utfpr.voteflix;

import org.json.JSONObject;
import java.nio.CharBuffer;
import java.io.*;
import java.net.*;

public class AppCliente extends Thread {
    private static GUICliente guiCliente;
    private static Socket echoSocket;
    private static PrintWriter out;
    private static BufferedReader in;
    static private String servidorIp;
    static private int servidorPorta;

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

        irParaTelaConectarServidor();
    }

    static public void irParaTelaConectarServidor() {
        guiCliente.telaConectarServidor((endereco, porta) -> {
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
    }

    static public void irParaTelaLogin() {
        guiCliente.telaLogin(mensagem -> {
            try {
                if(out == null || in == null) {
                    guiCliente.reportarErro("Cliente não conectado ao servidor.");
                    irParaTelaConectarServidor();
                    return;
                }
                CharBuffer inputBuffer = CharBuffer.allocate(65535);
                out.printf(mensagem);
                System.out.println("Mensagem enviada ao servidor: " + mensagem);
                inputBuffer.clear();
                in.read(inputBuffer);
                String mensagemRecebida = inputBuffer.flip().toString();
                System.out.println("Mensagem recebida do servidor: " + mensagemRecebida);
                guiCliente.mostrarMensagem("Mensagem recebida do servidor: " + mensagemRecebida);
                if(mensagem.toUpperCase().equals("BYE")) {
                    fecharConexoes();
                    irParaTelaConectarServidor();
                }
                
            } catch (Exception e) {
                guiCliente.reportarErro("Erro ao enviar mensagem: " + e.getMessage());
            }
        });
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

    // @Override
    // public void run() {
    //     while (true) {
    //         try {
    //             String mensagem = in.readLine();
    //             if (mensagem != null) {
    //                 JSONObject json = new JSONObject(mensagem);
    //                 String tipo = json.getString("tipo");
    //
    //                 switch (tipo) {
    //                     case "mensagem":
    //                         String conteudo = json.getString("conteudo");
    //                         System.out.println("Mensagem do servidor: " + conteudo);
    //                         break;
    //                     case "atualizacao":
    //                         // Processar atualização
    //                         break;
    //                     default:
    //                         System.out.println("Tipo de mensagem desconhecido: " + tipo);
    //                 }
    //             }
    //         } catch (IOException e) {
    //             System.err.println("Erro ao ler do servidor: " + e.getMessage());
    //             break;
    //         }
    //     }
    // }
}
