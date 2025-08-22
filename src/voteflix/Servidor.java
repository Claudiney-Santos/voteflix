package voteflix;

import java.util.ArrayList;

public class Servidor {
    protected ArrayList<Cliente> clientes;
    Servidor() {
        this.clientes = new ArrayList<Cliente>();
    }

    public void adicionarCliente(Cliente cliente) {
        this.clientes.add(cliente);
    }

    public void removerCliente(Cliente cliente) {
        this.clientes.remove(cliente);
    }

    String receberMensagem(Cliente cliente, String mensagem) {
        return mensagem.toUpperCase();
    }
}

