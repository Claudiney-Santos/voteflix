package org.utfpr.voteflix;

public class User {
    protected int id;
    protected String username;
    protected String funcao;

    public User(int id, String username, String funcao) {
        this.id = id;
        this.username = username;
        this.funcao = funcao;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getFuncao() {
        return funcao;
    }
}
