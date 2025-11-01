package org.utfpr.voteflix;

public class RespostaProcessamento {
    protected Exception erro;
    protected String resposta;
    protected boolean deveFecharConexao;

    RespostaProcessamento(Exception erro, String resposta) {
        this.erro = erro;
        this.resposta = resposta;
        this.deveFecharConexao = false;
    }

    RespostaProcessamento(Exception erro) {
        this(erro, null);
    }

    RespostaProcessamento(String resposta) {
        this(null, resposta);
    }

    RespostaProcessamento() {
        this(null, null);
    }

    public void setErro(Exception erro) {
        this.erro = erro;
    }

    public Exception getErro() {
        return this.erro;
    }

    public void setResposta(String resposta) {
        this.resposta = resposta;
    }

    public String getResposta() {
        return this.resposta;
    }

    public void setDeveFecharConexao(boolean deveFecharConexao) {
        this.deveFecharConexao = deveFecharConexao;
    }

    public boolean getDeveFecharConexao() {
        return this.deveFecharConexao;
    }
}
