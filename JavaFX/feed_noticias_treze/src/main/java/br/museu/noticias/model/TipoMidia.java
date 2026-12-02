package br.museu.noticias.model;

public enum TipoMidia {
    IMAGEM("Imagem"),
    VIDEO("Vídeo");

    private final String descricao;

    TipoMidia(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}