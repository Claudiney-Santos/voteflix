package voteflix;

public class Cliente {
    protected Servidor servidor;

    Cliente(Servidor servidor) {
        this.servidor = null;
        this.setServidor(servidor);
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
