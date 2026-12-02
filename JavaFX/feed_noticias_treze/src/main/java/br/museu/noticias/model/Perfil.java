package br.museu.noticias.model;

public enum Perfil {

    ADMINISTRADOR("Administrador") {
        @Override public boolean podePublicar() { return true; }
        @Override public boolean podeGerenciarUsuarios() { return true; }
        @Override public boolean podeGerenciarCategorias() { return true; }
    },
    EDITOR("Editor") {
        @Override public boolean podePublicar() { return true; }
        @Override public boolean podeGerenciarUsuarios() { return false; }
        @Override public boolean podeGerenciarCategorias() { return false; }
    },
    LEITOR("Leitor") {
        @Override public boolean podePublicar() { return false; }
        @Override public boolean podeGerenciarUsuarios() { return false; }
        @Override public boolean podeGerenciarCategorias() { return false; }
    };

    private final String descricao;

    Perfil(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public abstract boolean podePublicar();
    public abstract boolean podeGerenciarUsuarios();
    public abstract boolean podeGerenciarCategorias();

    @Override
    public String toString() {
        return descricao;
    }
}