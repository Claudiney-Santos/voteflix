package org.utfpr.voteflix;

import java.net.*;
import java.nio.CharBuffer;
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
        String messageReceived(String message);
    }

    interface OnSocketClosed {
        void socketClosed();
    }

    // Constructor
    public TCPServidor(Socket clientSocket, OnMessageReceived onMessageReceived, OnSocketClosed onSocketClosed) {
        this.clientSocket = clientSocket;
        this.onMessageReceived = onMessageReceived;
        this.onSocketClosed = onSocketClosed;
        start();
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

            while((input = in.readLine()) != null) {
                System.out.println("Aguardando dados do cliente...");
                String resposta = onMessageReceived.messageReceived(input);

                out.println(resposta);

                if(resposta == null)
                    break;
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
            try {
                if(onSocketClosed != null)
                    onSocketClosed.socketClosed();
                clientSocket.close();
            } catch (IOException e) {
                System.err.println("Problema ao fechar socket: " + e.getMessage());
            }
        }
    }
}
