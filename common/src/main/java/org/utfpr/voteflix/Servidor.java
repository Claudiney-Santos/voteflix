package org.utfpr.voteflix;

import java.util.ArrayList;

public class Servidor {
    protected ArrayList<Cliente> clientes;
    Servidor() {
        this.clientes = new ArrayList<Cliente>();
    }

    public void adicionarCliente(Cliente cliente) {
        this.clientes.add(cliente);
        System.out.printf("Foi adicionado o cliente \"%s\"\n", cliente.getNome());
    }

    public void removerCliente(Cliente cliente) {
        this.clientes.remove(cliente);
        System.out.printf("Foi removido o cliente \"%s\"\n", cliente.getNome());
    }

    String receberMensagem(Cliente cliente, String mensagem) {
        String resposta = mensagem.toUpperCase();
        System.out.printf("Cliente: \"%s\"\nMensagem recebida: \"%s\"\nEnviando mensagem: \"%s\"\n", cliente.getNome(), mensagem, resposta);
        return mensagem.toUpperCase();
    }
}

