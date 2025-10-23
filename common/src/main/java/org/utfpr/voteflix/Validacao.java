package org.utfpr.voteflix;

public class Validacao {
    static public boolean ehValidoIpv4(String ip) {
        String ipv4Pattern = "^(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)(\\.(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)){3}$";
        return ip.matches(ipv4Pattern);
    }

    static public boolean ehValidoNomeUsuario(String nomeUsuario) {
        return nomeUsuario != null && !nomeUsuario.isEmpty()
            && nomeUsuario.length() >= 3 && nomeUsuario.length() <= 20
            && nomeUsuario.matches("^[a-zA-Z0-9]+$");
    }

    static public boolean ehValidoSenhaUsuario(String senhaUsuario) {
        return senhaUsuario != null && !senhaUsuario.isEmpty()
            && senhaUsuario.length() >= 3 && senhaUsuario.length() <= 20
            && senhaUsuario.matches("^[a-zA-Z0-9]+$");
    }
}
