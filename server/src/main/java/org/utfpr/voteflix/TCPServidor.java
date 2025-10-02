package org.utfpr.voteflix;

import java.net.*;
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

            String inputLine;

            while ((inputLine = in.readLine()) != null) {
                System.out.println("Servidor recebeu: " + inputLine);
                System.out.println("Servidor enviou: " + inputLine.toUpperCase());
                out.println(inputLine.toUpperCase());

                if (inputLine.toUpperCase().equals("BYE"))
                    break;
            }

            out.close();
            in.close();
            clientSocket.close();
            System.out.println("Thread de comunicacao encerrada.\n");
        } catch (IOException e) {
            System.err.println("Problema com Servidor de Communicacao: " + e.getMessage());
            System.exit(1);
        }
    }
}
