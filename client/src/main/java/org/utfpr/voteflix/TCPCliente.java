package org.utfpr.voteflix;

import javax.swing.SwingWorker;
import java.io.*;
import java.nio.CharBuffer;
import java.net.*;

public class TCPCliente extends SwingWorker<Void, Void> {
    protected String mensagem;
    protected PrintWriter out;
    protected BufferedReader in;
    protected GUICliente guiCliente;

    protected OnMensagemRecebida callbackMensagemRecebida;
    protected CallbackMensagemEnviada callbackMensagemEnviada;
    protected CallbackSocketFechado callbackSocketFechado;

    public interface OnMensagemRecebida {
        void onMensagemRecebida(String mensagem);
    }

    public interface CallbackMensagemEnviada {
        void onMensagemEnviada(String mensagem);
    }

    public interface CallbackSocketFechado {
        void onSocketFechado();
    }

    TCPCliente(String mensagem, PrintWriter out, BufferedReader in, GUICliente guiCliente) {
        this.mensagem = mensagem;
        this.out = out;
        this.in = in;
        this.guiCliente = guiCliente;
        this.callbackMensagemRecebida = null;
        this.callbackMensagemEnviada = null;
        this.callbackSocketFechado = null;
    }

    public void setCallbackMensagemRecebida(OnMensagemRecebida callback) {
        this.callbackMensagemRecebida = callback;
    }

    public void setCallbackMensagemEnviada(CallbackMensagemEnviada callback) {
        this.callbackMensagemEnviada = callback;
    }

    public void setCallbackSocketFechado(CallbackSocketFechado callback) {
        this.callbackSocketFechado = callback;
    }

    @Override
    public Void doInBackground() throws IOException {
        if(out == null || in == null) {
            throw new IOException("Cliente não conectado ao servidor.");
        }
        out.println(mensagem);
        callbackMensagemEnviada.onMensagemEnviada(mensagem);
        String mensagemRecebida;
        if((mensagemRecebida = in.readLine()) == null) {
            if(callbackSocketFechado != null) {
                callbackSocketFechado.onSocketFechado();
            }
            throw new IOException("Conexão fechada pelo servidor.");
        }
        callbackMensagemRecebida.onMensagemRecebida(mensagemRecebida);
        // System.out.println("Mensagem recebida do servidor: " + mensagemRecebida);
        // guiCliente.mostrarMensagem("Mensagem recebida do servidor: " + mensagemRecebida);
        return null;
    }

    // @Override
    // protected void done() {
    //     String resposta = null;
    //     try {
    //         resposta = get();
    //         System.out.println("Mensagem enviada ao servidor: " + mensagem);
    //     } catch(Exception e) {
    //         guiCliente.reportarErro("Erro ao se comunicar com o servidor: " + e.getMessage());
    //     }
    //     if(resposta != null) {
    //         System.out.println("Mensagem recebida do servidor: " + resposta);
    //         guiCliente.mostrarMensagem("Mensagem recebida do servidor: " + resposta);
    //     }
    // }
}
