package br.museu.noticias.model;

public abstract class Entidade {

    private Integer id;   // null enquanto nao foi salva no banco

    protected Entidade() {
    }

    protected Entidade(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public boolean isNova() {
        return id == null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Entidade outra = (Entidade) o;
        return id != null && id.equals(outra.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : System.identityHashCode(this);
    }
}