package org.utfpr.voteflix;

import javax.swing.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashMap;

public class GUICliente extends JFrame {
    protected OnPressedBotaoConectarServidor callbackConectarServidor;
    protected OnPressedBotaoDesconectarServidor callbackDesconectarServidor;
    protected LogsCallback callbackLogs;

    protected SendLoginCallback sendLoginCallback;
    protected SendLogoutCallback sendLogoutCallback;
    protected SendCriarFilmeCallback sendCriarFilmeCallback;
    protected SendCriarReviewCallback sendCriarReviewCallback;
    protected SendCriarUsuarioCallback sendCriarUsuarioCallback;
    protected SendListarFilmesCallback sendListarFilmesCallback;
    protected SendBuscarFilmeIdCallback sendBuscarFilmeIdCallback;
    protected SendListarUsuariosCallback sendListarUsuariosCallback;
    protected SendListarProprioUsuarioCallback sendListarProprioUsuarioCallback;
    protected SendEditarFilmeCallback sendEditarFilmeCallback;
    protected SendEditarReviewCallback sendEditarReviewCallback;
    protected SendAdminEditarUsuario sendAdminEditarUsuario;
    protected SendEditarProprioUsuarioCallback sendEditarProprioUsuarioCallback;
    protected SendExcluirFilmeCallback sendExcluirFilmeCallback;
    protected SendExcluirReviewCallback sendExcluirReviewCallback;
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

    public interface SendCriarFilmeCallback {
        void sendCriarFilme(String titulo, String diretor, String ano, ArrayList<Genre> generos, String sinopse);
    }

    public interface SendCriarReviewCallback {
        void sendCriarReview(int movieId, int rating, String title, String description);
    }

    public interface SendCriarUsuarioCallback {
        void sendCriarUsuario(String usuario, String senha);
    }

    public interface SendListarFilmesCallback {
        void sendListarFilmes();
    }

    public interface SendBuscarFilmeIdCallback {
        void sendBuscarFilmeId(int movieId);
    }

    public interface SendListarUsuariosCallback {
        void sendListarUsuarios();
    }

    public interface SendListarProprioUsuarioCallback {
        void sendListarProprioUsuario();
    }

    public interface SendEditarFilmeCallback {
        void sendEditarFilme(int movieId, String titulo, String diretor, String ano, ArrayList<Genre> generos, String sinopse);
    }

    public interface SendEditarReviewCallback {
        void sendEditarReview(int reviewId, int rating, String title, String description);
    }

    public interface SendAdminEditarUsuario {
        void sendAdminEditarUsuario(int userId, String novaSenha);
    }

    public interface SendEditarProprioUsuarioCallback {
        void sendEditarProprioUsuario(String novaSenha);
    }

    public interface SendExcluirFilmeCallback {
        void sendExcluirFilme(int movieId);
    }

    public interface SendExcluirReviewCallback {
        void sendExcluirReview(int reviewId);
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

    public void setSendCriarFilmeCallback(SendCriarFilmeCallback callback) {
        this.sendCriarFilmeCallback = callback;
    }

    public void setSendCriarReviewCallback(SendCriarReviewCallback callback) {
        this.sendCriarReviewCallback = callback;
    }

    public void setSendCriarUsuarioCallback(SendCriarUsuarioCallback callback) {
        this.sendCriarUsuarioCallback = callback;
    }

    public void setSendListarFilmesCallback(SendListarFilmesCallback callback) {
        this.sendListarFilmesCallback = callback;
    }

    public void setSendBuscarFilmeIdCallback(SendBuscarFilmeIdCallback callback) {
        this.sendBuscarFilmeIdCallback = callback;
    }

    public void setSendListarUsuariosCallback(SendListarUsuariosCallback callback) {
        this.sendListarUsuariosCallback = callback;
    }

    public void setSendListarProprioUsuarioCallback(SendListarProprioUsuarioCallback callback) {
        this.sendListarProprioUsuarioCallback = callback;
    }

    public void setSendEditarFilmeCallback(SendEditarFilmeCallback callback) {
        this.sendEditarFilmeCallback = callback;
    }

    public void setSendEditarReviewCallback(SendEditarReviewCallback callback) {
        this.sendEditarReviewCallback = callback;
    }

    public void setSendAdminEditarUsuario(SendAdminEditarUsuario callback) {
        this.sendAdminEditarUsuario = callback;
    }

    public void setSendEditarProprioUsuarioCallback(SendEditarProprioUsuarioCallback callback) {
        this.sendEditarProprioUsuarioCallback = callback;
    }

    public void setSendExcluirFilmeCallback(SendExcluirFilmeCallback callback) {
        this.sendExcluirFilmeCallback = callback;
    }

    public void setSendExcluirReviewCallback(SendExcluirReviewCallback callback) {
        this.sendExcluirReviewCallback = callback;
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
            irParaTelaFilmes();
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

    public void irParaTelaUsuarios() {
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

        JPanel listaUsuariosPanel = new JPanel();
        listaUsuariosPanel.setLayout(new BoxLayout(listaUsuariosPanel, BoxLayout.Y_AXIS));

        JScrollPane scrollPane = new JScrollPane(listaUsuariosPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        for(int i = 0; i < usuarios.size(); i++) {
            User usuario = usuarios.get(i);
            JRadioButton botaoUsuario = new JRadioButton("ID: " + usuario.getId() + " | Usuário: " + usuario.getUsername());
            botaoUsuario.setActionCommand(String.valueOf(i));
            botaoUsuario.addActionListener(listenerSelecaoUsuario);
            grupoUsuarios.add(botaoUsuario);
            listaUsuariosPanel.add(botaoUsuario);
            System.out.println("Adicionado botão para usuário: " + usuario.getUsername());
        }
        System.out.println("Quantidade de usuários adicionados: " + usuarios.size());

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

        JSplitPane gui = new JSplitPane(JSplitPane.VERTICAL_SPLIT, painelUsuarios, scrollPane);

        this.setContentPane(gui);
        this.repaint();
        this.revalidate();
    }

    void irParaTelaFilmes() {
        if(sendListarFilmesCallback == null) {
            reportarErro("Callback de listar filmes não está definido.");
            return;
        }
        sendListarFilmesCallback.sendListarFilmes();
    }

    void telaFilmes(ArrayList<Movie> filmes, ArrayList<Review> reviewsUsuario) {
        JSplitPane painelFilmes = new JSplitPane(JSplitPane.VERTICAL_SPLIT);

        JPanel painelBotoes = new JPanel();

        JButton botaoAdicionarFilme = new JButton("Adicionar Filme");
        botaoAdicionarFilme.addActionListener(e -> {
            telaAdicionarFilme();
        });

        HashMap<Integer, Review> mapaReviewsUsuario = new HashMap<>();

        if(reviewsUsuario != null)
            for(Review review : reviewsUsuario)
                mapaReviewsUsuario.put(review.getMovieId(), review);

        HashMap<Integer, Movie> mapaFilmes = new HashMap<>();

        for(Movie filme : filmes)
            mapaFilmes.put(filme.getId(), filme);

        ArrayList<Pair<Movie, Review>> paresFilmeReview = new ArrayList<Pair<Movie, Review>>();
        for(int key : mapaReviewsUsuario.keySet()) {
            Review review = mapaReviewsUsuario.get(key);
            Movie filme = mapaFilmes.get(key);
            if(filme != null) {
                paresFilmeReview.add(new Pair<Movie, Review>(filme, review));
            }
        }

        JButton botaoVerReviewsUsuario = new JButton("Ver Minhas Reviews");
        botaoVerReviewsUsuario.addActionListener(e -> {
            telaReviewsUsuario(paresFilmeReview);
        });

        painelBotoes.add(botaoVoltarTelaPrincipal);

        if(isAdmin)
            painelBotoes.add(botaoAdicionarFilme);
        else
            painelBotoes.add(botaoVerReviewsUsuario);

        JScrollPane scrollPaneFilmes = new JScrollPane();
        JPanel listaFilmesPanel = new JPanel();
        listaFilmesPanel.setLayout(new BoxLayout(listaFilmesPanel, BoxLayout.Y_AXIS));
        listaFilmesPanel.setMaximumSize(new java.awt.Dimension(600, Integer.MAX_VALUE));
        scrollPaneFilmes.setViewportView(listaFilmesPanel);
        scrollPaneFilmes.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPaneFilmes.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        for(Movie filme : filmes) {
            String ano = Integer.toString(filme.getYear());
            while(ano.length() < 3) {
                ano = "0" + ano;
            }
            JButton filmeBotao = new JButton(filme.getTitle() + " (" + ano + ") - Diretor: " + filme.getDirector());
            filmeBotao.setHorizontalAlignment(SwingConstants.LEFT);
            ArrayList<Genre> generos = filme.getGenres();
            String generosStr = "";
            for(int i = 0; i < generos.size(); i++) {
                generosStr += generos.get(i).getDisplayName();
                if(i < generos.size() - 1) {
                    generosStr += ", ";
                }
            }
            Review review = mapaReviewsUsuario.get(filme.getId());
            filmeBotao.setToolTipText("<html><b>Gêneros:</b> " + generosStr + "<br><b>Sinopse:</b> " + filme.getSynopsis() + "</html>");
            filmeBotao.addActionListener(e -> {
                telaFilmeEscolhido(filme, review);
            });
            filmeBotao.setPreferredSize(new java.awt.Dimension(600, 40));
            listaFilmesPanel.add(filmeBotao);
        }

        painelFilmes.setTopComponent(painelBotoes);
        painelFilmes.setBottomComponent(scrollPaneFilmes);

        this.setContentPane(painelFilmes);
        this.repaint();
        this.revalidate();
    }

    void telaReviewsUsuario(ArrayList<Pair<Movie, Review>> paresFilmeReview) {
        JPanel painelReviewsUsuario = new JPanel();

        JButton botaoVoltar = new JButton("Voltar");
        botaoVoltar.addActionListener(e -> {
            irParaTelaFilmes();
        });

        JScrollPane scrollPaneReviews = new JScrollPane();
        JPanel listaReviewsPanel = new JPanel();
        listaReviewsPanel.setLayout(new BoxLayout(listaReviewsPanel, BoxLayout.Y_AXIS));
        listaReviewsPanel.setMaximumSize(new java.awt.Dimension(600, Integer.MAX_VALUE));
        scrollPaneReviews.setViewportView(listaReviewsPanel);
        scrollPaneReviews.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPaneReviews.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        for(Pair<Movie, Review> par : paresFilmeReview) {
            Movie filme = par.first;
            Review review = par.second;

            String ano = Integer.toString(filme.getYear());
            while(ano.length() < 3) {
                ano = "0" + ano;
            }

            JButton reviewBotao = new JButton("Filme: " + filme.getTitle() + " (" + ano + ") | Minha Review: " + review.getTitle() + " | Nota: " + (int)review.getRating());
            reviewBotao.setHorizontalAlignment(SwingConstants.LEFT);
            reviewBotao.setToolTipText("<html><b>Descrição da Review:</b> " + review.getDescription() + "<br><b>Data:</b> " + review.getDate() + (review.wasEdited ? " (Editada)" : "") + "</html>");
            reviewBotao.addActionListener(e -> {
                telaFilmeEscolhido(filme, review);
            });
            reviewBotao.setPreferredSize(new java.awt.Dimension(600, 40));
            listaReviewsPanel.add(reviewBotao);
            System.out.println("Adicionada review para o filme: " + filme.getTitle());
        }

        painelReviewsUsuario.add(botaoVoltar);
        painelReviewsUsuario.add(scrollPaneReviews);

        this.setContentPane(painelReviewsUsuario);
        this.repaint();
        this.revalidate();
    }

    void telaAdicionarFilme() {
        JPanel painelAdicionarFilme = new JPanel();
        painelAdicionarFilme.setLayout(new BoxLayout(painelAdicionarFilme, BoxLayout.Y_AXIS));

        JButton botaoVoltar = new JButton("Voltar");
        botaoVoltar.addActionListener(e -> {
            sendListarFilmesCallback.sendListarFilmes();
        });

        JLabel labelTitulo = new JLabel("Título: ");
        JTextField campoTitulo = new JTextField(20);
        JLabel labelDiretor = new JLabel("Diretor: ");
        JTextField campoDiretor = new JTextField(20);
        JLabel labelAno = new JLabel("Ano: ");
        JTextField campoAno = new JTextField(10);
        JLabel labelGeneros = new JLabel("Gêneros:");

        ArrayList<JCheckBox> campoGeneros = new ArrayList<>();

        for(Genre genero : Genre.values()) {
            JCheckBox checkBoxGenero = new JCheckBox(genero.getDisplayName());
            campoGeneros.add(checkBoxGenero);
        }

        JLabel labelSinopse = new JLabel("Sinopse: ");
        JTextArea campoSinopse = new JTextArea(5, 20);
        JScrollPane scrollSinopse = new JScrollPane(campoSinopse);
        campoSinopse.setLineWrap(true);
        campoSinopse.setWrapStyleWord(true);
        campoSinopse.setPreferredSize(new java.awt.Dimension(400, 100));

        JButton botaoEnviar = new JButton("Adicionar Filme");

        botaoEnviar.addActionListener(e -> {
            if(!Validacao.ehValidoTituloFilme(campoTitulo.getText())) {
                reportarErro("Título do filme deve ter entre 3 e 30 caracteres.");
                return;
            } else if(!Validacao.ehValidoDiretorFilme(campoDiretor.getText())) {
                reportarErro("Nome do diretor deve ter entre 3 e 30 caracteres.");
                return;
            } else if(!Validacao.ehValidoAnoFilme(campoAno.getText())) {
                reportarErro("Ano do filme deve ter entre 3 e 4 digitos.");
                return;
            } else if(!Validacao.ehValidoSinopseFilme(campoSinopse.getText())) {
                reportarErro("Sinopse do filme deve ter entre 0 e 250 caracteres.");
                return;
            }
            String titulo = campoTitulo.getText();
            String diretor = campoDiretor.getText();
            String ano = campoAno.getText();
            ArrayList<Genre> generosSelecionados = new ArrayList<>();
            for(JCheckBox checkBoxGenero : campoGeneros) {
                if(checkBoxGenero.isSelected()) {
                    generosSelecionados.add(Genre.fromDisplayName(checkBoxGenero.getText()));
                }
            }
            String sinopse = campoSinopse.getText();

            sendCriarFilmeCallback.sendCriarFilme(titulo, diretor, ano, generosSelecionados, sinopse);
        });

        painelAdicionarFilme.add(botaoVoltar);
        painelAdicionarFilme.add(labelTitulo);
        painelAdicionarFilme.add(campoTitulo);
        painelAdicionarFilme.add(labelDiretor);
        painelAdicionarFilme.add(campoDiretor);
        painelAdicionarFilme.add(labelAno);
        painelAdicionarFilme.add(campoAno);
        painelAdicionarFilme.add(labelGeneros);
        for(JCheckBox checkBoxGenero : campoGeneros) {
            painelAdicionarFilme.add(checkBoxGenero);
        }
        painelAdicionarFilme.add(labelSinopse);
        painelAdicionarFilme.add(scrollSinopse);
        painelAdicionarFilme.add(botaoEnviar);

        this.setContentPane(painelAdicionarFilme);
        this.repaint();
        this.revalidate();
    }

    void telaFilmeEscolhido(Movie filme, Review review) {
        JPanel painelFilmeEscolhido = new JPanel();
        painelFilmeEscolhido.setLayout(new BoxLayout(painelFilmeEscolhido, BoxLayout.Y_AXIS));

        JButton botaoVoltar = new JButton("Voltar");
        botaoVoltar.addActionListener(e -> {
            irParaTelaFilmes();
        });

        JButton botaoEditarFilme = new JButton("Editar Filme");
        botaoEditarFilme.addActionListener(e -> {
            telaEditarFilme(filme, review);
        });

        JButton botaoExcluirFilme = new JButton("Excluir Filme");
        botaoExcluirFilme.addActionListener(e -> {
            int option = JOptionPane.showConfirmDialog(
                this,
                "Tem certeza de que deseja excluir o filme \"" + filme.getTitle() + "\"? Esta ação é irreversível.",
                "Confirmação",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            if (option == JOptionPane.YES_OPTION)
                sendExcluirFilmeCallback.sendExcluirFilme(filme.getId());
        });

        String generosStr = "";
        ArrayList<Genre> generos = filme.getGenres();
        for(int i = 0; i < generos.size(); i++) {
            generosStr += generos.get(i).getDisplayName();
            if(i < generos.size() - 1) {
                generosStr += ", ";
            }
        }

        String ano = Integer.toString(filme.getYear());
        while(ano.length() < 3) {
            ano = "0" + ano;
        }

        JLabel labelTitulo = new JLabel("Título: " + filme.getTitle());
        JLabel labelDiretor = new JLabel("Diretor: " + filme.getDirector());
        JLabel labelAno = new JLabel("Ano: " + ano);
        JLabel labelGeneros = new JLabel("Gêneros: " + generosStr);
        JLabel labelNotaMedia = new JLabel("Nota Média: " + filme.getAverageRating());
        JLabel labelQntReviews = new JLabel("Quantidade de Reviews: " + filme.getVoteCount());
        JLabel labelSinopse = new JLabel("Sinopse:");
        JTextArea areaSinopse = new JTextArea(filme.getSynopsis());
        areaSinopse.setEditable(false);
        areaSinopse.setLineWrap(true);
        areaSinopse.setWrapStyleWord(true);
        areaSinopse.setPreferredSize(new java.awt.Dimension(400, 50));
        JScrollPane scrollSinopse = new JScrollPane(areaSinopse);

        JButton botaoAdicionarReview = new JButton("Adicionar Review");
        botaoAdicionarReview.addActionListener(e -> {
            telaAdicionarReview(filme);
        });

        JButton botaoEditarReview = new JButton("Editar Minha Review");
        botaoEditarReview.addActionListener(e -> {
            telaEditarReview(filme, review);
        });

        JButton botaoVerReviews = new JButton("Ver Reviews");
        botaoVerReviews.addActionListener(e -> {
            sendBuscarFilmeIdCallback.sendBuscarFilmeId(filme.getId());
        });

        painelFilmeEscolhido.add(botaoVoltar);
        if(isAdmin) {
            painelFilmeEscolhido.add(botaoEditarFilme);
            painelFilmeEscolhido.add(botaoExcluirFilme);
        }
        painelFilmeEscolhido.add(labelTitulo);
        painelFilmeEscolhido.add(labelDiretor);
        painelFilmeEscolhido.add(labelAno);
        painelFilmeEscolhido.add(labelGeneros);
        painelFilmeEscolhido.add(labelNotaMedia);
        painelFilmeEscolhido.add(labelQntReviews);
        if(!isAdmin) {
            if(review == null)
                painelFilmeEscolhido.add(botaoAdicionarReview);
            else
                painelFilmeEscolhido.add(botaoEditarReview);
        }
        painelFilmeEscolhido.add(botaoVerReviews);
        painelFilmeEscolhido.add(labelSinopse);
        painelFilmeEscolhido.add(scrollSinopse);

        this.setContentPane(painelFilmeEscolhido);
        this.repaint();
        this.revalidate();
    }

    void telaEditarFilme(Movie filme, Review review) {
        JPanel painelEditarFilme = new JPanel();
        painelEditarFilme.setLayout(new BoxLayout(painelEditarFilme, BoxLayout.Y_AXIS));

        JButton botaoVoltar = new JButton("Voltar");
        botaoVoltar.addActionListener(e -> {
            telaFilmeEscolhido(filme, review);
        });

        String anoStr = Integer.toString(filme.getYear());
        while(anoStr.length() < 3) {
            anoStr = "0" + anoStr;
        }

        JLabel labelTitulo = new JLabel("Título: ");
        JTextField campoTitulo = new JTextField(filme.getTitle(), 20);
        JLabel labelDiretor = new JLabel("Diretor: ");
        JTextField campoDiretor = new JTextField(filme.getDirector(), 20);
        JLabel labelAno = new JLabel("Ano: ");
        JTextField campoAno = new JTextField(anoStr, 10);
        JLabel labelGeneros = new JLabel("Gêneros:");
        ArrayList<JCheckBox> campoGeneros = new ArrayList<>();

        for(Genre genero : Genre.values()) {
            JCheckBox checkBoxGenero = new JCheckBox(genero.getDisplayName());
            if(filme.getGenres().contains(genero)) {
                checkBoxGenero.setSelected(true);
            }
            campoGeneros.add(checkBoxGenero);
        }

        JLabel labelSinopse = new JLabel("Sinopse: ");
        JTextArea campoSinopse = new JTextArea(filme.getSynopsis(), 5, 20);
        campoSinopse.setLineWrap(true);
        campoSinopse.setWrapStyleWord(true);
        campoSinopse.setPreferredSize(new java.awt.Dimension(400, 100));
        JScrollPane scrollSinopse = new JScrollPane(campoSinopse);

        JButton botaoEnviar = new JButton("Salvar Alterações");
        botaoEnviar.addActionListener(e -> {
            if(!Validacao.ehValidoTituloFilme(campoTitulo.getText())) {
                reportarErro("Título do filme deve ter entre 3 e 30 caracteres.");
                return;
            } else if(!Validacao.ehValidoDiretorFilme(campoDiretor.getText())) {
                reportarErro("Nome do diretor deve ter entre 3 e 30 caracteres.");
                return;
            } else if(!Validacao.ehValidoAnoFilme(campoAno.getText())) {
                reportarErro("Ano do filme deve ser um número entre 100 e o 9999.");
                return;
            } else if(!Validacao.ehValidoSinopseFilme(campoSinopse.getText())) {
                reportarErro("Sinopse do filme deve ter entre 0 e 250 caracteres.");
                return;
            }
            String titulo = campoTitulo.getText();
            String diretor = campoDiretor.getText();
            String ano = campoAno.getText();
            ArrayList<Genre> generosSelecionados = new ArrayList<>();
            for(JCheckBox checkBoxGenero : campoGeneros) {
                if(checkBoxGenero.isSelected()) {
                    generosSelecionados.add(Genre.fromDisplayName(checkBoxGenero.getText()));
                }
            }
            String sinopse = campoSinopse.getText();

            sendEditarFilmeCallback.sendEditarFilme(filme.getId(), titulo, diretor, ano, generosSelecionados, sinopse);
        });


        painelEditarFilme.add(botaoVoltar);
        painelEditarFilme.add(labelTitulo);
        painelEditarFilme.add(campoTitulo);
        painelEditarFilme.add(labelDiretor);
        painelEditarFilme.add(campoDiretor);
        painelEditarFilme.add(labelAno);
        painelEditarFilme.add(campoAno);
        painelEditarFilme.add(labelGeneros);
        for(JCheckBox checkBoxGenero : campoGeneros) {
            painelEditarFilme.add(checkBoxGenero);
        }
        painelEditarFilme.add(labelSinopse);
        painelEditarFilme.add(scrollSinopse);
        painelEditarFilme.add(botaoEnviar);


        this.setContentPane(painelEditarFilme);
        this.repaint();
        this.revalidate();
    }

    void telaAdicionarReview(Movie filme) {
        JPanel painelAdicionarReview = new JPanel();
        painelAdicionarReview.setLayout(new BoxLayout(painelAdicionarReview, BoxLayout.Y_AXIS));

        JButton botaoVoltar = new JButton("Voltar");
        botaoVoltar.addActionListener(e -> {
            telaFilmeEscolhido(filme, null);
        });

        JLabel labelTitulo = new JLabel("Título da Review: ");
        JTextField campoTitulo = new JTextField(20);
        JLabel labelDescricao = new JLabel("Descrição da Review: ");
        JTextArea campoDescricao = new JTextArea(5, 20);
        campoDescricao.setLineWrap(true);
        campoDescricao.setWrapStyleWord(true);
        JScrollPane scrollDescricao = new JScrollPane(campoDescricao);
        JLabel labelNota = new JLabel("Nota (1 a 5): ");
        JTextField campoNota = new JTextField(5);
        JButton botaoEnviar = new JButton("Adicionar Review");
        botaoEnviar.addActionListener(e -> {
            if(!Validacao.ehValidoTituloReview(campoTitulo.getText())) {
                reportarErro("Título da review deve ter entre 3 e 30 caracteres.");
                return;
            } else if(!Validacao.ehValidoDescricaoReview(campoDescricao.getText())) {
                reportarErro("Descrição da review deve ter no máximo 250 caracteres.");
                return;
            } else if(!Validacao.ehValidoNotaReview(campoNota.getText())) {
                reportarErro("Nota da review deve ser um número inteiro entre 1 e 5.");
                return;
            }
            String titulo = campoTitulo.getText();
            String descricao = campoDescricao.getText();
            int nota = Integer.parseInt(campoNota.getText());

            sendCriarReviewCallback.sendCriarReview(filme.getId(), nota, titulo, descricao);
        });

        painelAdicionarReview.add(botaoVoltar);
        painelAdicionarReview.add(labelTitulo);
        painelAdicionarReview.add(campoTitulo);
        painelAdicionarReview.add(labelDescricao);
        painelAdicionarReview.add(scrollDescricao);
        painelAdicionarReview.add(labelNota);
        painelAdicionarReview.add(campoNota);
        painelAdicionarReview.add(botaoEnviar);

        this.setContentPane(painelAdicionarReview);
        this.repaint();
        this.revalidate();
    }

    void telaReviewsFilme(Movie filme, ArrayList<Review> reviews) {
        JPanel painelReviewsFilme = new JPanel();
        painelReviewsFilme.setLayout(new BoxLayout(painelReviewsFilme, BoxLayout.Y_AXIS));

        JButton botaoVoltar = new JButton("Voltar");
        botaoVoltar.addActionListener(e -> {
            irParaTelaFilmes();
        });

        JLabel labelTitulo = new JLabel("Reviews do Filme: " + filme.getTitle());

        JScrollPane scrollPaneReviews = new JScrollPane();
        JPanel listaReviewsPanel = new JPanel();
        listaReviewsPanel.setLayout(new BoxLayout(listaReviewsPanel, BoxLayout.Y_AXIS));
        listaReviewsPanel.setMaximumSize(new java.awt.Dimension(600, Integer.MAX_VALUE));
        scrollPaneReviews.setViewportView(listaReviewsPanel);
        scrollPaneReviews.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPaneReviews.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        for(Review review : reviews) {
            JButton reviewBotao = new JButton("Filme: "+ filme.getTitle() + " | Título: " + review.getTitle() + " | Nota: " + (int)review.getRating() + " | Data: " + review.getDate() + (review.wasEdited ? " (Editada)" : ""));
            reviewBotao.setHorizontalAlignment(SwingConstants.LEFT);
            reviewBotao.setToolTipText("<html><b>Descrição da Review:</b> " + review.getDescription() + "</html>");
            reviewBotao.setPreferredSize(new java.awt.Dimension(600, 40));
            reviewBotao.addActionListener(e -> {
                if(isAdmin) {
                    int option = JOptionPane.showConfirmDialog(
                        this,
                        "Tem certeza de que deseja excluir a review abaixo do usuário " + review.getUsername() + "? Esta ação é irreversível" +
                        ":\n\nFilme: "+ filme.getTitle() + "\nTítulo: " + review.getTitle() + "\nNota: " + (int)review.getRating() + "\nData: " + review.getDate() + (review.wasEdited ? " (Editada)" : "") + "\n\nDescrição:\n" + review.getDescription(),
                        "Confirmação",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                    if (option == JOptionPane.YES_OPTION) {
                        sendExcluirReviewCallback.sendExcluirReview(review.getId());
                    }
                } else
                    mostrarMensagem("Review de " + review.getUsername() + ":\n\nFilme: "+ filme.getTitle() + "\nTítulo: " + review.getTitle() + "\nNota: " + (int)review.getRating() + "\nData: " + review.getDate() + (review.wasEdited ? " (Editada)" : "") + "\n\nDescrição:\n" + review.getDescription());
            });
            listaReviewsPanel.add(reviewBotao);
            System.out.println("Adicionado botão para review: " + review.getTitle());
        }

        painelReviewsFilme.add(botaoVoltar);
        painelReviewsFilme.add(labelTitulo);
        painelReviewsFilme.add(scrollPaneReviews);

        this.setContentPane(painelReviewsFilme);
        this.repaint();
        this.revalidate();
    }

    void telaEditarReview(Movie filme, Review review) {
        JPanel painelEditarReview = new JPanel();
        painelEditarReview.setLayout(new BoxLayout(painelEditarReview, BoxLayout.Y_AXIS));

        JButton botaoVoltar = new JButton("Voltar");
        botaoVoltar.addActionListener(e -> {
            telaFilmeEscolhido(filme, review);
        });

        JButton botaoExcluirReview = new JButton("Excluir Review");
        botaoExcluirReview.addActionListener(e -> {
            int option = JOptionPane.showConfirmDialog(
                this,
                "Tem certeza de que deseja excluir sua review \"" + review.getTitle() + "\"? Esta ação é irreversível.",
                "Confirmação",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            if (option == JOptionPane.YES_OPTION) {
                sendExcluirReviewCallback.sendExcluirReview(review.getId());
            }
        });

        JLabel labelTitulo = new JLabel("Título da Review: ");
        JTextField campoTitulo = new JTextField(review.getTitle(), 20);
        JLabel labelDescricao = new JLabel("Descrição da Review: ");
        JTextArea campoDescricao = new JTextArea(review.getDescription(), 5, 20);
        campoDescricao.setLineWrap(true);
        campoDescricao.setWrapStyleWord(true);
        JScrollPane scrollDescricao = new JScrollPane(campoDescricao);
        JLabel labelNota = new JLabel("Nota (1 a 5): ");
        JTextField campoNota = new JTextField(String.valueOf((int)review.getRating()), 5);
        JButton botaoEnviar = new JButton("Salvar Alterações");
        botaoEnviar.addActionListener(e -> {
            if(!Validacao.ehValidoTituloReview(campoTitulo.getText())) {
                reportarErro("Título da review deve ter entre 3 e 30 caracteres.");
                return;
            } else if(!Validacao.ehValidoDescricaoReview(campoDescricao.getText())) {
                reportarErro("Descrição da review deve ter no máximo 250 caracteres.");
                return;
            } else if(!Validacao.ehValidoNotaReview(campoNota.getText())) {
                reportarErro("Nota da review deve ser um número inteiro entre 1 e 5.");
                return;
            }
            String titulo = campoTitulo.getText();
            String descricao = campoDescricao.getText();
            int nota = Integer.parseInt(campoNota.getText());

            sendEditarReviewCallback.sendEditarReview(review.getId(), nota, titulo, descricao);
        });

        campoTitulo.setText(review.getTitle());
        campoDescricao.setText(review.getDescription());
        campoNota.setText(String.valueOf((int)review.getRating()));

        painelEditarReview.add(botaoVoltar);
        painelEditarReview.add(botaoExcluirReview);
        painelEditarReview.add(labelTitulo);
        painelEditarReview.add(campoTitulo);
        painelEditarReview.add(labelDescricao);
        painelEditarReview.add(scrollDescricao);
        painelEditarReview.add(labelNota);
        painelEditarReview.add(campoNota);
        painelEditarReview.add(botaoEnviar);

        this.setContentPane(painelEditarReview);
        this.repaint();
        this.revalidate();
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
        areaLogs.setLineWrap(true);
        areaLogs.setWrapStyleWord(true);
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
