package org.utfpr.voteflix;

import java.net.*;
import java.io.*;

/**
*
* @author richard
*/
public class TCPServidor extends Thread {
    protected Socket clientSocket;
    protected OnMessageReceived onMessageReceived;
    protected OnSocketClosed onSocketClosed;

    interface OnMessageReceived {
        RespostaProcessamento messageReceived(String message);
    }

    interface OnSocketClosed {
        void socketClosed();
    }

    // Constructor
    public TCPServidor(Socket clientSocket, OnMessageReceived onMessageReceived, OnSocketClosed onSocketClosed) {
        this.clientSocket = clientSocket;
        this.onMessageReceived = onMessageReceived;
        this.onSocketClosed = onSocketClosed;
    }

    public TCPServidor(Socket clientSocket) {
        this(clientSocket, null, null);
    }

    public void setOnMessageReceived(OnMessageReceived onMessageReceived) {
        this.onMessageReceived = onMessageReceived;
    }

    public void setOnSocketClosed(OnSocketClosed onSocketClosed) {
        this.onSocketClosed = onSocketClosed;
    }

    /**
    * Override java.language.Thread
    */
    @Override
    public void run() {
        System.out.println("Nova thread de comunicacao iniciada.\n");

        try {
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

            String input;

            if(onMessageReceived == null)
                throw new IOException("OnMessageReceived nao foi definido.");

            while((input = in.readLine()) != null) {
                System.out.println("Aguardando dados do cliente...");
                RespostaProcessamento resposta = onMessageReceived.messageReceived(input);

                String mensagem = resposta.getResposta();

                out.println(mensagem);

                if(resposta.getDeveFecharConexao()) {
                   fecharSocket();
                   break;
                }
            }

            if(out != null) {
                out.close();
                out = null;
            }
            if(in != null) {
                in.close();
                in = null;
            }
            System.out.println("Thread de comunicacao encerrada.\n");
        } catch (IOException e) {
            System.err.println("Problema com Servidor de Communicacao: " + e.getMessage());
        } finally {
            fecharSocket();
        }
    }

    public void fecharSocket() {
        try {
            if(clientSocket != null) {
                if(onSocketClosed != null)
                    onSocketClosed.socketClosed();
                clientSocket.close();
                clientSocket = null;
            }
        } catch (IOException e) {
            System.err.println("Problema ao fechar socket: " + e.getMessage());
        }
    }
}
