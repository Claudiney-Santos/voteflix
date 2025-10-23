package org.utfpr.voteflix;

import org.json.*;

public class ProcessamentoCliente {
    protected OnLoginCallback loginCallback;
    protected OnLogoutCallback logoutCallback;
    protected OnCriarContaCallback criarContaCallback;
    protected OnPegarDadosContaCallback pegarDadosContaCallback;
    protected OnEditarSenhaCallback editarSenhaCallback;
    protected OnExcluirContaCallback excluirContaCallback;

    public interface OnLoginCallback {
        void onSuccess(String token);
        void onError(Exception e);
    }

    public interface OnLogoutCallback {
        void onSuccess();
        void onError(Exception e);
    }

    public interface OnCriarContaCallback {
        void onSuccess();
        void onError(Exception e);
    }

    public interface OnPegarDadosContaCallback {
        void onSuccess(String usuario);
        void onError(ProtocoloException e);
    }

    public interface OnEditarSenhaCallback {
        void onSuccess();
        void onError(ProtocoloException e);
    }

    public interface OnExcluirContaCallback {
        void onSuccess();
        void onError(ProtocoloException e);
    }

    public ProcessamentoCliente() {
        this.loginCallback = null;
        this.criarContaCallback = null;
    }

    public void setOnLoginCallback(OnLoginCallback callback) {
        this.loginCallback = callback;
    }

    public void setOnLogoutCallback(OnLogoutCallback callback) {
        this.logoutCallback = callback;
    }

    public void setOnCriarContaCallback(OnCriarContaCallback callback) {
        this.criarContaCallback = callback;
    }

    public void setOnPegarDadosContaCallback(OnPegarDadosContaCallback callback) {
        this.pegarDadosContaCallback = callback;
    }

    public void setOnEditarSenhaCallback(OnEditarSenhaCallback callback) {
        this.editarSenhaCallback = callback;
    }

    public void setOnExcluirContaCallback(OnExcluirContaCallback callback) {
        this.excluirContaCallback = callback;
    }

    public void processar(String mensagem, String resposta) throws Exception {
        JSONObject respostaJson = new JSONObject(resposta);
        String operacao = extrairOperacao(mensagem);

        if(operacao == null)
            throw new Exception("Mensagem inválida.");

        String status = respostaJson.getString("status");

        switch(operacao) {
            case "LOGIN":
                try {
                    if(status.equals("200")) {
                        String token = respostaJson.getString("token");
                        loginCallback.onSuccess(token);
                    } else
                        throw ProtocoloException.erroCodigo(Integer.parseInt(status));
                } catch(ProtocoloException e) {
                    loginCallback.onError(e);
                } catch(Exception e) {
                    loginCallback.onError(ProtocoloException.erroCodigo(422));
                }
                break;
            case "LOGOUT":
                try {
                    if(status.equals("200")) {
                        logoutCallback.onSuccess();
                    } else
                        throw ProtocoloException.erroCodigo(Integer.parseInt(status));
                } catch(ProtocoloException e) {
                    logoutCallback.onError(e);
                } catch(Exception e) {
                    logoutCallback.onError(ProtocoloException.erroCodigo(422));
                }
                break;
            case "CRIAR_USUARIO":
                try {
                    if(status.equals("201")) {
                        criarContaCallback.onSuccess();
                    } else
                        throw ProtocoloException.erroCodigo(Integer.parseInt(status));
                } catch(ProtocoloException e) {
                    criarContaCallback.onError(e);
                } catch(Exception e) {
                    criarContaCallback.onError(ProtocoloException.erroCodigo(422));
                }
                break;
            case "LISTAR_PROPRIO_USUARIO":
                try {
                    if(status.equals("200")) {
                        String usuario = respostaJson.getString("usuario");
                        pegarDadosContaCallback.onSuccess(usuario);
                    } else
                        throw ProtocoloException.erroCodigo(Integer.parseInt(status));
                } catch(ProtocoloException e) {
                    pegarDadosContaCallback.onError(e);
                } catch(Exception e) {
                    pegarDadosContaCallback.onError(ProtocoloException.erroCodigo(422));
                }
                break;
            case "EDITAR_PROPRIO_USUARIO":
                try {
                    if(status.equals("200")) {
                        editarSenhaCallback.onSuccess();
                    } else
                        throw ProtocoloException.erroCodigo(Integer.parseInt(status));
                } catch(ProtocoloException e) {
                    editarSenhaCallback.onError(e);
                } catch(Exception e) {
                    editarSenhaCallback.onError(ProtocoloException.erroCodigo(422));
                }
                break;
            case "EXCLUIR_PROPRIO_USUARIO":
                try {
                    if(status.equals("200")) {
                        excluirContaCallback.onSuccess();
                    } else
                        throw ProtocoloException.erroCodigo(Integer.parseInt(status));
                } catch(ProtocoloException e) {
                    excluirContaCallback.onError(e);
                } catch(Exception e) {
                    excluirContaCallback.onError(ProtocoloException.erroCodigo(422));
                }
                break;
            default:
                break;
        }
    }

    static public String extrairOperacao(String mensagem) {
        try {
            JSONObject mensagemJson = new JSONObject(mensagem);
            String operacao = mensagemJson.getString("operacao");
            return operacao;
        } catch(Exception e) {
            return null;
        }
    }

    public RespostaProcessamento criarConta(String usuario, String senha) {
        if(!Validacao.ehValidoNomeUsuario(usuario))
            return new RespostaProcessamento(new Exception("Nome de usuário inválido (deve ter entre 3 e 20 caracteres e somente pode conter letras e números)."));
        else if(!Validacao.ehValidoSenhaUsuario(senha))
            return new RespostaProcessamento(new Exception("Senha de usuário inválida (deve ter entre 3 e 20 caracteres e somente pode conter letras e números)."));
        JSONObject respostaJson = new JSONObject();
        JSONObject usuarioJson = new JSONObject();
        usuarioJson.put("nome", usuario);
        usuarioJson.put("senha", senha);
        respostaJson.put("operacao", "CRIAR_USUARIO");
        respostaJson.put("usuario", usuarioJson);
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento logar(String usuario, String senha) {
        if(!Validacao.ehValidoNomeUsuario(usuario))
            return new RespostaProcessamento(new Exception("Nome de usuário inválido (deve ter entre 3 e 20 caracteres e somente pode conter letras e números)."));
        else if(!Validacao.ehValidoSenhaUsuario(senha))
            return new RespostaProcessamento(new Exception("Senha de usuário inválida (deve ter entre 3 e 20 caracteres e somente pode conter letras e números)."));
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "LOGIN");
        respostaJson.put("usuario", usuario);
        respostaJson.put("senha", senha);
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento logout(String token) {
        if(token == null || token.length() == 0)
            return new RespostaProcessamento(new Exception("Token inválido."));
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "LOGOUT");
        respostaJson.put("token", token);
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento pegarDadosConta(String token) {
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "LISTAR_PROPRIO_USUARIO");
        respostaJson.put("token", token);
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento editarSenhar(String token, String novaSenha) {
        if(!Validacao.ehValidoSenhaUsuario(novaSenha))
            return new RespostaProcessamento(new Exception("Senha de usuário inválida (deve ter entre 3 e 20 caracteres e somente pode conter letras e números)."));
        JSONObject respostaJson = new JSONObject();
        JSONObject usuarioJson = new JSONObject();
        usuarioJson.put("senha", novaSenha);
        respostaJson.put("operacao", "EDITAR_PROPRIO_USUARIO");
        respostaJson.put("token", token);
        respostaJson.put("usuario", usuarioJson);
        return new RespostaProcessamento(respostaJson.toString());
    }

    public RespostaProcessamento excluirConta(String token) {
        JSONObject respostaJson = new JSONObject();
        respostaJson.put("operacao", "EXCLUIR_PROPRIO_USUARIO");
        respostaJson.put("token", token);
        return new RespostaProcessamento(respostaJson.toString());
    }
}
