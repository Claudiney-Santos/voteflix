package org.utfpr.voteflix;

public class ProtocoloException extends Exception {
    protected int codigo;

    ProtocoloException(String message, int codigo) {
        super(message);
        this.codigo = codigo;
    }

    static public ProtocoloException erroCodigo(int codigo) throws IllegalArgumentException {
        String mensagem = "Erro desconhecido";
        switch(codigo) {
            case 400:
                mensagem = "Erro: Operação não encontrada ou inválida";
                break;
            case 401:
                mensagem = "Erro: Token inválido";
                break;
            case 403:
                mensagem = "Erro: sem permissão";
                break;
            case 404:
                mensagem = "Erro: Recurso inexistente";
                break;
            case 405:
                mensagem = "Erro: Campos inválidos, verifique o tipo e quantidade de caracteres";
                break;
            case 409:
                mensagem = "Erro: Recurso ja existe";
                break;
            case 422:
                mensagem = "Erro: Chaves faltantes ou invalidas";
                break;
            case 500:
                mensagem = "Erro: Falha interna do servidor";
                break;
            default:
                throw new IllegalArgumentException("Código de erro desconhecido: " + codigo);
        }
        return new ProtocoloException(mensagem, codigo);
    }

    public int getCodigo() {
        return codigo;
    }
}
