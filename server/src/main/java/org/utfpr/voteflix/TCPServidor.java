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

    // Constructor
    public TCPServidor(Socket clientSocket) {
        this.clientSocket = clientSocket;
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

            CharBuffer inputBuffer = CharBuffer.allocate(65535);
            String input;

            while(in != null && out != null) {
                System.out.println("Aguardando dados do cliente...");
                inputBuffer.clear();
                if(in.read(inputBuffer) == -1)
                    break;
                System.out.println("Buffer recebido com " + inputBuffer.position() + " caracteres.");
                input = inputBuffer.flip().toString();
                String resposta = input.toUpperCase();
                System.out.println("Servidor recebeu: " + input);
                System.out.println("Servidor enviou: " + resposta);
                out.printf(resposta);

                if (resposta.equals("BYE"))
                    break;
            }

            if(out != null)
                out.close();
            if(in != null)
                in.close();
            if(clientSocket != null)
                clientSocket.close();
            System.out.println("Thread de comunicacao encerrada.\n");
        } catch (IOException e) {
            System.err.println("Problema com Servidor de Communicacao: " + e.getMessage());
            System.exit(1);
        }
    }
}
