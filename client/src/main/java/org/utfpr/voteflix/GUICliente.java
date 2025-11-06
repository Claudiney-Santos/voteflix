package org.utfpr.voteflix;

import javax.swing.*;
import java.awt.event.*;
import java.util.ArrayList;

public class GUICliente extends JFrame {
    protected OnPressedBotaoConectarServidor callbackConectarServidor;
    protected OnPressedBotaoDesconectarServidor callbackDesconectarServidor;
    protected LogsCallback callbackLogs;

    protected SendLoginCallback sendLoginCallback;
    protected SendLogoutCallback sendLogoutCallback;
    protected SendCriarUsuarioCallback sendCriarUsuarioCallback;
    protected SendListarFilmesCallback sendListarFilmesCallback;
    protected SendListarUsuariosCallback sendListarUsuariosCallback;
    protected SendListarProprioUsuarioCallback sendListarProprioUsuarioCallback;
    protected SendAdminEditarUsuario sendAdminEditarUsuario;
    protected SendEditarProprioUsuarioCallback sendEditarProprioUsuarioCallback;
    protected SendAdminExcluirUsuarioCallback sendAdminExcluirUsuarioCallback;
    protected SendExcluirProprioUsuarioCallback sendExcluirProprioUsuarioCallback;

    protected JButton botaoLogout;
    protected JButton botaoDesconectar;
    protected JButton botaoVoltarTelaPrincipal;

    protected boolean isAdmin;

    interface OnClosedWindow {
        void onClosed();
    }

    interface OnPressedBotaoConectarServidor {
        void onPressed(String endereco, int porta);
    }

    interface OnPressedBotaoDesconectarServidor {
        void onPressed();
    }

    public interface LogsCallback {
        ArrayList<String> getLogs();
    }


    public interface SendLoginCallback {
        void sendLogin(String usuario, String senha);
    }

    public interface SendLogoutCallback {
        void sendLogout();
    }

    public interface SendCriarUsuarioCallback {
        void sendCriarUsuario(String usuario, String senha);
    }

    public interface SendListarFilmesCallback {
        void sendListarFilmes();
    }

    public interface SendListarUsuariosCallback {
        void sendListarUsuarios();
    }

    public interface SendListarProprioUsuarioCallback {
        void sendListarProprioUsuario();
    }

    public interface SendAdminEditarUsuario {
        void sendAdminEditarUsuario(int userId, String novaSenha);
    }

    public interface SendEditarProprioUsuarioCallback {
        void sendEditarProprioUsuario(String novaSenha);
    }

    public interface SendAdminExcluirUsuarioCallback {
        void sendAdminExcluir(int userId);
    }

    public interface SendExcluirProprioUsuarioCallback {
        void sendExcluirProprioUsuario();
    }

    GUICliente() {
        super("VoteFlix");
        setSize(700, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);

        botaoLogout = new JButton("Logout");

        botaoLogout.addActionListener(e -> {
            int option = JOptionPane.showConfirmDialog(
                this,
                "Tem certeza de que deseja fazer logout?",
                "Confirmação",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            if (option == JOptionPane.YES_OPTION) {
                sendLogoutCallback.sendLogout();
            }
        });

        botaoDesconectar = new JButton("Conectar a outro servidor");

        botaoDesconectar.addActionListener(e -> {
            int option = JOptionPane.showConfirmDialog(
                this,
                "Tem certeza de que deseja conectar a outro servidor?",
                "Confirmação",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            if (option == JOptionPane.YES_OPTION) {
                callbackDesconectarServidor.onPressed();
            }
        });

        botaoVoltarTelaPrincipal = new JButton("Voltar");
        botaoVoltarTelaPrincipal.addActionListener(e -> {
            telaPrincipal();
        });

        isAdmin = false;
    }

    GUICliente(OnClosedWindow callbackClosedWindow) {
        this();
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        JFrame gui = this;
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int option = JOptionPane.showConfirmDialog(
                    gui,
                    "Tem certeza de que deseja fechar o programa?",
                    "Confirmação",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
                if (option == JOptionPane.YES_OPTION) {
                    callbackClosedWindow.onClosed();
                    System.exit(0);
                }
            }
        });
    }

    public boolean getIsAdmin() {
        return isAdmin;
    }

    public void setIsAdmin(boolean isAdmin) {
        this.isAdmin = isAdmin;
    }


    public void setCallbackConectarServidor(OnPressedBotaoConectarServidor callback) {
        this.callbackConectarServidor = callback;
    }

    public void setCallbackDesconectarServidor(OnPressedBotaoDesconectarServidor callback) {
        this.callbackDesconectarServidor = callback;
    }

    public void setCallbackLogs(LogsCallback callback) {
        this.callbackLogs = callback;
    }


    public void setSendLoginCallback(SendLoginCallback callback) {
        this.sendLoginCallback = callback;
    }

    public void setSendLogoutCallback(SendLogoutCallback callback) {
        this.sendLogoutCallback = callback;
    }

    public void setSendCriarUsuarioCallback(SendCriarUsuarioCallback callback) {
        this.sendCriarUsuarioCallback = callback;
    }

    public void setSendListarFilmesCallback(SendListarFilmesCallback callback) {
        this.sendListarFilmesCallback = callback;
    }

    public void setSendListarUsuariosCallback(SendListarUsuariosCallback callback) {
        this.sendListarUsuariosCallback = callback;
    }

    public void setSendListarProprioUsuarioCallback(SendListarProprioUsuarioCallback callback) {
        this.sendListarProprioUsuarioCallback = callback;
    }

    public void setSendAdminEditarUsuario(SendAdminEditarUsuario callback) {
        this.sendAdminEditarUsuario = callback;
    }

    public void setSendEditarProprioUsuarioCallback(SendEditarProprioUsuarioCallback callback) {
        this.sendEditarProprioUsuarioCallback = callback;
    }

    public void setSendAdminExcluirUsuarioCallback(SendAdminExcluirUsuarioCallback callback) {
        this.sendAdminExcluirUsuarioCallback = callback;
    }

    public void setSendExcluirProprioUsuarioCallback(SendExcluirProprioUsuarioCallback callback) {
        this.sendExcluirProprioUsuarioCallback = callback;
    }


    public void telaConectarServidor() {
        JPanel painelConectarServidor = new JPanel();

        JLabel labelEndereco = new JLabel("Endereço IP do Servidor: ");
        JTextField campoEndereco = new JTextField(15);

        JLabel labelPorta = new JLabel("Porta do Servidor: ");
        JTextField campoPorta = new JTextField(10);

        JButton botaoConectar = new JButton("Conectar ao Servidor");

        botaoConectar.addActionListener(e -> {
            String endereco = campoEndereco.getText();
            String portaTexto = campoPorta.getText();

            if (!Validacao.ehValidoIpv4(endereco)) {
                reportarErro("Por favor, insira um endereço IP válido.");
                return;
            }
            int porta;
            try {
                porta = Integer.parseInt(portaTexto);
                if(porta < 1 || porta > 65535) {
                    reportarErro("Por favor, insira um número de porta entre 1 e 65535.");
                    return;
                }
                callbackConectarServidor.onPressed(endereco, porta);
            } catch (NumberFormatException ex) {
                reportarErro("Por favor, insira um número de porta válido.");
            }
        });

        painelConectarServidor.add(labelEndereco);
        painelConectarServidor.add(campoEndereco);
        painelConectarServidor.add(labelPorta);
        painelConectarServidor.add(campoPorta);
        painelConectarServidor.add(botaoConectar);

        this.setContentPane(painelConectarServidor);
        this.repaint();
        this.revalidate();
    }

    public void telaInicial() {
        JPanel painelInicial = new JPanel();

        JButton botaoLogin = new JButton("Login");
        botaoLogin.addActionListener(e -> {
            telaLogin();
        });

        JButton botaoCriarConta = new JButton("Criar Conta");
        botaoCriarConta.addActionListener(e -> {
            telaCriarConta();
        });

        JButton botaoLogs = new JButton("Logs");
        botaoLogs.addActionListener(e -> {
            telaLogs(callbackLogs.getLogs(), false);
        });

        painelInicial.add(botaoLogs);
        painelInicial.add(botaoDesconectar);
        painelInicial.add(botaoCriarConta);
        painelInicial.add(botaoLogin);

        this.setContentPane(painelInicial);
        this.repaint();
        this.revalidate();
    }

    public void telaCriarConta() {
        JPanel painelCriarConta = new JPanel();

        JButton botaoVoltar = new JButton("Voltar");
        botaoVoltar.addActionListener(e -> {
            telaInicial();
        });

        JLabel labelUsuario = new JLabel("Usuário: ");
        JTextField campoUsuario = new JTextField(20);
        JLabel labelSenha = new JLabel("Senha: ");
        JPasswordField campoSenha = new JPasswordField(20);

        JButton botaoEnviar = new JButton("Criar Conta");

        botaoEnviar.addActionListener(e -> {
            String usuario = campoUsuario.getText();
            String senha = new String(campoSenha.getPassword());
            if(!Validacao.ehValidoNomeUsuario(usuario)) {
                reportarErro("Usuário deve ter entre 3 e 20 caracteres e deve conter somente letras e números.");
                return;
            } else if(!Validacao.ehValidoSenhaUsuario(senha)) {
                reportarErro("Senha deve ter entre 3 e 20 caracteres e deve conter somente letras e números.");
                return;
            }
            sendCriarUsuarioCallback.sendCriarUsuario(usuario, senha);
        });

        painelCriarConta.add(botaoVoltar);
        painelCriarConta.add(labelUsuario);
        painelCriarConta.add(campoUsuario);
        painelCriarConta.add(labelSenha);
        painelCriarConta.add(campoSenha);
        painelCriarConta.add(botaoEnviar);

        this.setContentPane(painelCriarConta);
        this.repaint();
        this.revalidate();
    }

    public void telaLogin() {
        JPanel painelLogin = new JPanel();

        JButton botaoVoltar = new JButton("Voltar");
        botaoVoltar.addActionListener(e -> {
            telaInicial();
        });

        JLabel labelUsuario = new JLabel("Usuário: ");
        JTextField campoUsuario = new JTextField(20);
        JLabel labelSenha = new JLabel("Senha: ");
        JPasswordField campoSenha = new JPasswordField(20);

        JButton botaoEnviar = new JButton("Logar");

        botaoEnviar.addActionListener(e -> {
            String usuario = campoUsuario.getText();
            String senha = new String(campoSenha.getPassword());
            if(!Validacao.ehValidoNomeUsuario(usuario)) {
                reportarErro("Usuário deve ter entre 3 e 20 caracteres e deve conter somente letras e números.");
                return;
            } else if(!Validacao.ehValidoSenhaUsuario(senha)) {
                reportarErro("Senha deve ter entre 3 e 20 caracteres e deve conter somente letras e números.");
                return;
            }
            sendLoginCallback.sendLogin(usuario, senha);
        });

        painelLogin.add(botaoVoltar);
        painelLogin.add(labelUsuario);
        painelLogin.add(campoUsuario);
        painelLogin.add(labelSenha);
        painelLogin.add(campoSenha);
        painelLogin.add(botaoEnviar);

        this.setContentPane(painelLogin);
        this.repaint();
        this.revalidate();
    }

    void telaPrincipal() {
        JPanel painelPrincipal = new JPanel();

        JButton botaoTelaLogs = new JButton("Logs");
        botaoTelaLogs.addActionListener(e -> {
            telaLogs(callbackLogs.getLogs(), true);
        });

        JButton botaoConta = new JButton("Conta");
        botaoConta.addActionListener(e -> {
            sendListarProprioUsuarioCallback.sendListarProprioUsuario();
        });

        JButton botaoFilmes = new JButton("Filmes");
        botaoFilmes.addActionListener(e -> {
            this.sendListarFilmesCallback.sendListarFilmes();
        });

        JButton botaoUsuarios = new JButton("Usuários");
        botaoUsuarios.addActionListener(e -> {
            irParaTelaUsuarios();
        });

        painelPrincipal.add(botaoTelaLogs);
        painelPrincipal.add(botaoLogout);
        painelPrincipal.add(botaoConta);
        painelPrincipal.add(botaoFilmes);

        if(isAdmin)
            painelPrincipal.add(botaoUsuarios);

        this.setContentPane(painelPrincipal);
        this.repaint();
        this.revalidate();
    }

    void telaConta(String usuario) {
        JPanel painelConta = new JPanel();
        painelConta.setLayout(new BoxLayout(painelConta, BoxLayout.Y_AXIS));

        JLabel labelUsuario = new JLabel("Usuário: " + usuario);

        JButton botaoMudarSenha = new JButton("Mudar Senha");
        botaoMudarSenha.addActionListener(e -> {
            String novaSenha = JOptionPane.showInputDialog(this, "Digite a nova senha:", "Mudar Senha", JOptionPane.PLAIN_MESSAGE);
            if(novaSenha != null) {
                if(!Validacao.ehValidoSenhaUsuario(novaSenha)) {
                    reportarErro("Senha deve ter entre 3 e 20 caracteres e deve conter somente letras e números.");
                    return;
                }

                sendEditarProprioUsuarioCallback.sendEditarProprioUsuario(novaSenha);
            }
        });

        JButton botaoExcluirConta = new JButton("Excluir Conta");
        botaoExcluirConta.addActionListener(e -> {
            int option = JOptionPane.showConfirmDialog(
                this,
                "Tem certeza de que deseja excluir sua conta? Esta ação é irreversível.",
                "Confirmação",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            if (option == JOptionPane.YES_OPTION) {
                sendExcluirProprioUsuarioCallback.sendExcluirProprioUsuario();
            }
        });

        painelConta.add(botaoVoltarTelaPrincipal);
        painelConta.add(labelUsuario);
        painelConta.add(botaoMudarSenha);
        if(!isAdmin)
            painelConta.add(botaoExcluirConta);

        this.setContentPane(painelConta);
        this.repaint();
        this.revalidate();
    }

    void irParaTelaUsuarios() {
        if(sendListarUsuariosCallback == null) {
            reportarErro("Callback de listar usuários não está definido.");
            return;
        }
        sendListarUsuariosCallback.sendListarUsuarios();
    }

    void telaUsuarios(ArrayList<User> usuarios) {
        JPanel painelUsuarios = new JPanel();

        if(!isAdmin) {
            reportarErro("Acesso negado. Apenas administradores podem acessar a tela de usuários.");
            return;
        }

        JButton botaoMudarSenhaUsuario = new JButton("Mudar Senha");
        botaoMudarSenhaUsuario.setEnabled(false);

        JButton botaoExcluirUsuario = new JButton("Excluir Usuário");
        botaoExcluirUsuario.setEnabled(false);

        ButtonGroup grupoUsuarios = new ButtonGroup();

        painelUsuarios.add(botaoVoltarTelaPrincipal);
        painelUsuarios.add(botaoMudarSenhaUsuario);
        painelUsuarios.add(botaoExcluirUsuario);

        ActionListener listenerSelecaoUsuario = e -> {
            User usuario = usuarios.get(Integer.parseInt(e.getActionCommand()));
            if(usuario.funcao.equals("admin")) {
                botaoMudarSenhaUsuario.setEnabled(true);
                botaoExcluirUsuario.setEnabled(false);
            } else {
                botaoMudarSenhaUsuario.setEnabled(true);
                botaoExcluirUsuario.setEnabled(true);
            }
        };

        for(int i = 0; i < usuarios.size(); i++) {
            User usuario = usuarios.get(i);
            JRadioButton botaoUsuario = new JRadioButton("ID: " + usuario.getId() + " | Usuário: " + usuario.getUsername() + " | Função: " + usuario.getFuncao());
            botaoUsuario.setActionCommand(String.valueOf(i));
            botaoUsuario.addActionListener(listenerSelecaoUsuario);
            grupoUsuarios.add(botaoUsuario);
            painelUsuarios.add(botaoUsuario);
        }

        botaoMudarSenhaUsuario.addActionListener(e -> {
            ButtonModel usuarioSelecionadoBtn = grupoUsuarios.getSelection();
            User usuarioSelecionado = usuarios.get(Integer.parseInt(usuarioSelecionadoBtn.getActionCommand()));

            String novaSenha = JOptionPane.showInputDialog(this, "Digite a nova senha para o usuário " + usuarioSelecionado.getUsername() + ":", "Mudar Senha do Usuário", JOptionPane.PLAIN_MESSAGE);  

            if(!Validacao.ehValidoSenhaUsuario(novaSenha)) {
                reportarErro("Senha deve ter entre 3 e 20 caracteres e deve conter somente letras e números.");
                return;
            }

            sendAdminEditarUsuario.sendAdminEditarUsuario(usuarioSelecionado.getId(), novaSenha);
        });

        botaoExcluirUsuario.addActionListener(e -> {
            ButtonModel usuarioSelecionadoBtn = grupoUsuarios.getSelection();
            User usuarioSelecionado = usuarios.get(Integer.parseInt(usuarioSelecionadoBtn.getActionCommand()));

            int option = JOptionPane.showConfirmDialog(
                this,
                "Tem certeza de que deseja excluir o usuário " + usuarioSelecionado.getUsername() + "? Esta ação é irreversível.",
                "Confirmação",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            if (option == JOptionPane.YES_OPTION) {
                sendAdminExcluirUsuarioCallback.sendAdminExcluir(usuarioSelecionado.getId());
            }
        });

        this.setContentPane(painelUsuarios);
        this.repaint();
        this.revalidate();
    }

    void telaFilmes(ArrayList<Movie> filmes) {
        JPanel painelFilmes = new JPanel();

        JButton botaoAdicionarFilme = new JButton("Adicionar Filme");
        botaoAdicionarFilme.addActionListener(e -> {
            telaAdicionarFilme();
        });

        painelFilmes.add(botaoVoltarTelaPrincipal);

        if(isAdmin)
            painelFilmes.add(botaoAdicionarFilme);

        for(Movie filme : filmes) {
            String infoFilme = "ID: " + filme.getId() + " | Título: " + filme.getTitle() + " | Diretor: " + filme.getDirector() + " | Ano: " + filme.getYear() +
                " | Gêneros: " + filme.getGenres().toString() + " | Votos: " + filme.getVoteCount() + " | Avaliação Média: " + String.format("%.2f", filme.getAverageRating());
            JTextArea areaFilme = new JTextArea(infoFilme);
            areaFilme.setEditable(false);
            painelFilmes.add(areaFilme);
        }

        this.setContentPane(painelFilmes);
        this.repaint();
        this.revalidate();
    }

    void telaAdicionarFilme() {
        mostrarMensagem("Funcionalidade de adicionar filme ainda não implementada.");
    }

    void telaLogs(ArrayList<String> logs, boolean estaLogado) {
        JPanel painelLogs = new JPanel();
        painelLogs.setLayout(new BoxLayout(painelLogs, BoxLayout.Y_AXIS));

        JButton botaoVoltar= new JButton("Voltar");
        botaoVoltar.addActionListener(e -> {
            if(estaLogado) {
                telaPrincipal();
            } else {
                telaInicial();
            }
        });

        JTextArea areaLogs = new JTextArea(20, 50);
        areaLogs.setEditable(false);
        StringBuilder conteudoLogs = new StringBuilder();
        for(String log : logs) {
            conteudoLogs.append(log).append("\n");
        }
        areaLogs.setText(conteudoLogs.toString());
        JScrollPane scrollPane = new JScrollPane(areaLogs);

        painelLogs.add(botaoVoltar);
        painelLogs.add(scrollPane);

        this.setContentPane(painelLogs);
        this.repaint();
        this.revalidate();

    }

    public void mostrarMensagem(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Mensagem", JOptionPane.INFORMATION_MESSAGE);
    }

    public void reportarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
