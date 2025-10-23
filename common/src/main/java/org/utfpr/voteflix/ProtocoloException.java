package org.utfpr.voteflix;

public class ProtocoloException extends Exception {
    protected int codigo;

    ProtocoloException(String message, int codigo) {
        super(message);
        this.codigo = codigo;
    }

    static public ProtocoloException erroCodigo(int codigo) {
        String mensagem = "Erro desconhecido";
        switch(codigo) {
            case 400:
                mensagem = "O id fornecido não é válido (ex: está vazio ou no formato incorreto).";
                break;
            case 401:
                mensagem = "Credenciais inválidas.";
                break;
            case 403:
                mensagem = "Tentou acessar/excluir um recurso que não lhe pertence ou para o qual não tem privilégios de administrador.";
                break;
            case 404:
                mensagem = "O id do filme/review/usuário não existe.";
                break;
            case 409:
                mensagem = "Instância já existe.";
                break;
            case 410:
                mensagem = "Este erro é mais forte que um 404 (Not Found). Ele indica que o recurso que você está tentando acessar existiu no passado, mas foi intencionalmente removido e não voltará.";
                break;
            case 411:
                mensagem = "O servidor se recusa a aceitar a requisição porque ela não especifica o tamanho do seu conteúdo no cabeçalho Content-Length. O servidor precisa saber o quão grande é o pacote de dados que está chegando.";
                break;
            case 413:
                mensagem = "A requisição que o cliente está enviando é maior do que o servidor está disposto ou configurado para processar.";
                break;
            case 418:
                mensagem = "Ele indica que o servidor se recusa a preparar café porque ele é, permanentemente, uma chaleira.";
                break;
            case 422:
                mensagem = "Dados faltantes ou fora do padrão.";
                break;
            case 500:
                mensagem = "Uma falha inesperada no servidor ou no banco de dados impede que a lista seja retornada.";
                break;
        }
        return new ProtocoloException(mensagem, codigo);
    }

    public int getCodigo() {
        return codigo;
    }
}
