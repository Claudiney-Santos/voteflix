package org.utfpr.voteflix;

public class ProtocoloRetorno {
    protected int codigo;
    protected String mensagem;

    ProtocoloRetorno(int codigo, String mensagem) {
        this.codigo = codigo;
        this.mensagem = mensagem;
    }

    ProtocoloRetorno(ProtocoloException e) {
        this.codigo = e.getCodigo();
        this.mensagem = e.getMessage();
    }

    ProtocoloRetorno(int codigo) throws IllegalArgumentException {
        this.codigo = codigo;
        switch(codigo) {
            case 200:
                this.mensagem = "Sucesso: operação realizada com sucesso";
                break;
            case 201:
                this.mensagem = "Sucesso: Recurso cadastrado";
                break;
            default:
                ProtocoloException pe = ProtocoloException.erroCodigo(codigo);
                this.mensagem = pe.getMessage();
                break;
        }
    }

    public int getCodigo() {
        return codigo;
    }

    public String getMensagem() {
        return mensagem;
    }
}
