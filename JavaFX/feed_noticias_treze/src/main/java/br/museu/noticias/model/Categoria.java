package br.museu.noticias.model;

public class Categoria extends Entidade {

    private String nome;
    private boolean ativa = true;

    public Categoria() {
    }

    public Categoria(String nome) {
        setNome(nome);
    }

    public Categoria(Integer id, String nome, boolean ativa) {
        super(id);
        setNome(nome);
        this.ativa = ativa;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da categoria é obrigatório.");
        }
        if (nome.trim().length() > 60) {
            throw new IllegalArgumentException("O nome da categoria deve ter no máximo 60 caracteres.");
        }
        this.nome = nome.trim();
    }

    public boolean isAtiva() {
        return ativa;
    }

    public void setAtiva(boolean ativa) {
        this.ativa = ativa;
    }

    @Override
    public String toString() {
        return nome;   // para ComboBox<Categoria>
    }
}