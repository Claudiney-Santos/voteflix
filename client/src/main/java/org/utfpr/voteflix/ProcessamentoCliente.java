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
        void onError(String status, Exception e);
    }

    public interface OnLogoutCallback {
        void onSuccess();
        void onError(String status, Exception e);
    }

    public interface OnCriarContaCallback {
        void onSuccess();
        void onError(String status, Exception e);
    }

    public interface OnPegarDadosContaCallback {
        void onSuccess(String usuario);
        void onError(String status, Exception e);
    }

    public interface OnEditarSenhaCallback {
        void onSuccess();
        void onError(String status, Exception e);
    }

    public interface OnExcluirContaCallback {
        void onSuccess();
        void onError(String status, Exception e);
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

    public void processar(String mensagem, String resposta) throws JSONException {
        JSONObject respostaJson = new JSONObject(resposta);
        String operacao = extrairOperacao(mensagem);

        if(operacao == null)
            throw new JSONException("Erro: Servidor retornou resposta inválida.");

        String status = respostaJson.getString("status");
        String statusMensagem = respostaJson.getString("mensagem");

        final String statusDesconhecido = "600";
        final String statusRespostaInvalida = "622";

        Exception erroStatusDesconhecido = new Exception("Erro: Servidor retornou status inesperado " + status + "\nMensagem: " + statusMensagem);

        switch(operacao) {
            case "LOGIN":
                try {
                    switch(status) {
                        case "200":
                            try {
                                String token = respostaJson.getString("token");
                                loginCallback.onSuccess(token);
                            } catch(JSONException e) {
                                status = statusRespostaInvalida;
                                throw new Exception("Resposta do servidor inválida: token não encontrado.");
                            }
                            break;
                        case "400":
                        case "403":
                        case "422":
                        case "500":
                            throw new Exception(statusMensagem);
                        default:
                            status = statusDesconhecido;
                            throw erroStatusDesconhecido;
                    }
                } catch(Exception e) {
                    loginCallback.onError(status, e);
                }
                break;
            case "LOGOUT":
                try {
                    switch(status) {
                        case "200":
                            logoutCallback.onSuccess();
                            break;
                        case "400":
                        case "401":
                        case "404":
                        case "422":
                        case "500":
                            throw new Exception(statusMensagem);
                        default:
                            status = statusDesconhecido;
                            throw erroStatusDesconhecido;
                    }
                } catch(Exception e) {
                    logoutCallback.onError(status, e);
                }
                break;
            case "CRIAR_USUARIO":
                try {
                    switch(status) {
                        case "201":
                            criarContaCallback.onSuccess();
                            break;
                        case "400":
                        case "401":
                        case "405":
                        case "409":
                        case "422":
                        case "500":
                            throw new Exception(statusMensagem);
                        default:
                            status = statusDesconhecido;
                            throw erroStatusDesconhecido;
                    }
                } catch(Exception e) {
                    criarContaCallback.onError(status, e);
                }
                break;
            case "LISTAR_PROPRIO_USUARIO":
                try {
                    if(status.equals("200")) {
                        String usuario = respostaJson.getString("usuario");
                        pegarDadosContaCallback.onSuccess(usuario);
                    } else
                        throw ProtocoloException.erroCodigo(Integer.parseInt(status));
                    switch(status) {
                        case "200":
                            try {
                                String usuario = respostaJson.getString("usuario");
                                pegarDadosContaCallback.onSuccess(usuario);
                            } catch(JSONException e) {
                                status = statusRespostaInvalida;
                                throw new Exception("Resposta do servidor inválida: dados do usuário não encontrados.");
                            }
                            break;
                        case "400":
                        case "401":
                        case "403":
                        case "404":
                        case "422":
                        case "500":
                            throw new Exception(statusMensagem);
                        default:
                            status = statusDesconhecido;
                            throw erroStatusDesconhecido;
                    }
                } catch(Exception e) {
                    pegarDadosContaCallback.onError(status, e);
                }
                break;
            case "EDITAR_PROPRIO_USUARIO":
                try {
                    switch(status) {
                        case "200":
                            editarSenhaCallback.onSuccess();
                            break;
                        case "400":
                        case "401":
                        case "403":
                        case "404":
                        case "405":
                        case "422":
                        case "500":
                            throw new Exception(statusMensagem);
                        default:
                            status = statusDesconhecido;
                            throw erroStatusDesconhecido;
                    }
                } catch(Exception e) {
                    editarSenhaCallback.onError(status, e);
                }
                break;
            case "EXCLUIR_PROPRIO_USUARIO":
                try {
                    switch(status) {
                        case "200":
                            excluirContaCallback.onSuccess();
                            break;
                        case "400":
                        case "401":
                        case "403":
                        case "404":
                        case "422":
                        case "500":
                            throw new Exception(statusMensagem);
                        default:
                            status = statusDesconhecido;
                            throw erroStatusDesconhecido;
                    }
                } catch(Exception e) {
                    excluirContaCallback.onError(status, e);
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
