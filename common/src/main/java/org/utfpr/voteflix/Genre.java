package org.utfpr.voteflix;

public enum Genre {
    ACAO("Ação"),
    AVENTURA("Aventura"),
    COMEDIA("Comédia"),
    DRAMA("Drama"),
    FANTASIA("Fantasia"),
    FICCAO_CIENTIFICA("Ficção Científica"),
    TERROR("Terror"),
    ROMANCE("Romance"),
    DOCUMENTARIO("Documentário"),
    MUSICAL("Musical"),
    ANIMACAO("Animação");

    private final String displayName;

    Genre(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    static public Genre fromDisplayName(String genre) {
        if(genre == null)
            return null;
        for (Genre g : Genre.values())
            if (g.getDisplayName().equalsIgnoreCase(genre))
                return g;
        return null;
    }
}
