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

    static public boolean ehValidoTituloFilme(String tituloFilme) {
        return tituloFilme != null && !tituloFilme.isEmpty()
            && tituloFilme.length() >= 3 && tituloFilme.length() <= 30;
    }

    static public boolean ehValidoAnoFilme(String anoFilme) {
        return anoFilme != null && anoFilme.length() >= 3
            && anoFilme.length() <= 4 && anoFilme.matches("^\\d{3,4}$");
    }

    static public boolean ehValidoDiretorFilme(String diretorFilme) {
        return diretorFilme != null && !diretorFilme.isEmpty()
            && diretorFilme.length() >= 3 && diretorFilme.length() <= 30;
    }

    static public boolean ehValidoGeneroFilme(String generoFilme) {
        return Genre.fromDisplayName(generoFilme) != null;
    }

    static public boolean ehValidoSinopseFilme(String sinopseFilme) {
        return sinopseFilme != null && sinopseFilme.length() <= 250;
    }

    static public boolean ehValidoTituloReview(String tituloReview) {
        return tituloReview != null && !tituloReview.isEmpty()
            && tituloReview.length() >= 3 && tituloReview.length() <= 30;
    }

    static public boolean ehValidoNotaReview(String ratingReview) {
        return ratingReview != null && ratingReview.matches("^[1-5]$");
    }

    static public boolean ehValidoDescricaoReview(String descricaoReview) {
        return descricaoReview != null && descricaoReview.length() <= 250;
    }

    static public boolean ehValidoEditadoReview(String editadoReview) {
        return editadoReview != null && (editadoReview.equals("true") || editadoReview.equals("false"));
    }
}
