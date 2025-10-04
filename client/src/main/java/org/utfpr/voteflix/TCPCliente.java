package org.utfpr.voteflix;

import javax.swing.SwingWorker;
import java.io.*;
import java.nio.CharBuffer;
import java.net.*;

public class TCPCliente extends SwingWorker<String, Void> {
    protected String mensagem;
    protected PrintWriter out;
    protected BufferedReader in;
    protected GUICliente guiCliente;

    TCPCliente(String mensagem, PrintWriter out, BufferedReader in, GUICliente guiCliente) {
        this.mensagem = mensagem;
        this.out = out;
        this.in = in;
        this.guiCliente = guiCliente;
    }

    @Override
    public String doInBackground() throws IOException {
        if(out == null || in == null) {
            throw new IOException("Cliente não conectado ao servidor.");
        }
        CharBuffer inputBuffer = CharBuffer.allocate(65535);
        out.printf(mensagem);
        inputBuffer.clear();
        if(in.read(inputBuffer) == -1)
            throw new IOException("Conexão fechada pelo servidor.");
        String mensagemRecebida = inputBuffer.flip().toString();
        return mensagemRecebida;
        // System.out.println("Mensagem recebida do servidor: " + mensagemRecebida);
        // guiCliente.mostrarMensagem("Mensagem recebida do servidor: " + mensagemRecebida);
    }

    @Override
    protected void done() {
        String resposta = null;
        try {
            resposta = get();
            System.out.println("Mensagem enviada ao servidor: " + mensagem);
        } catch(Exception e) {
            guiCliente.reportarErro("Erro ao se comunicar com o servidor: " + e.getMessage());
        }
        if(resposta != null) {
            System.out.println("Mensagem recebida do servidor: " + resposta);
            guiCliente.mostrarMensagem("Mensagem recebida do servidor: " + resposta);
        }
    }
}
