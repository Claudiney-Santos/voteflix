package org.utfpr.voteflix;

public class Cliente {
    protected Servidor servidor;
    protected String nome;

    Cliente(Servidor servidor, String nome) {
        this.nome = nome;
        this.servidor = null;
        this.setServidor(servidor);
    }

    Cliente(Servidor servidor) {
        this(servidor, "cliente");
    }

    public String getNome() {
        return this.nome;
    }

    public void setServidor(Servidor servidor) {
        if(this.servidor != null) {
            this.servidor.removerCliente(this);
        }
        this.servidor = servidor;
        servidor.adicionarCliente(this);
    }

    public Servidor getServidor() {
        return this.servidor;
    }

    public String enviarMensagem(String mensagem) {
        return this.servidor.receberMensagem(this, mensagem);
    }
}
