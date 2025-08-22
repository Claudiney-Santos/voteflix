package voteflix;

public class Main {
    static public void main(String[] args) {
        Servidor servidor = new Servidor();

        Cliente cliente = new Cliente(servidor);

        String resposta = cliente.enviarMensagem("oi");
        System.out.println(resposta);
    }
}
