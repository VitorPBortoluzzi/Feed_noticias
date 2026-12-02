package br.museu.noticias.model;

import java.time.LocalDateTime;

public class Usuario extends Entidade {

    private String nome;
    private String email;
    private String senhaHash;
    private Perfil perfil = Perfil.LEITOR;
    private boolean ativo = true;
    private LocalDateTime dataCadastro;

    public Usuario() {
    }

    public Usuario(String nome, String email, String senhaHash, Perfil perfil) {
        setNome(nome);
        setEmail(email);
        this.senhaHash = senhaHash;
        setPerfil(perfil);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.trim().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new IllegalArgumentException("E-mail inválido.");
        }
        this.email = email.trim().toLowerCase();
    }

    /** Hash BCrypt. A senha em texto puro nunca entra neste objeto. */
    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public void setPerfil(Perfil perfil) {
        this.perfil = (perfil != null) ? perfil : Perfil.LEITOR;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDateTime dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    // Atalhos de permissao: delegam ao enum
    public boolean podePublicar() {
        return perfil.podePublicar();
    }

    public boolean podeGerenciarUsuarios() {
        return perfil.podeGerenciarUsuarios();
    }

    public boolean podeGerenciarCategorias() {
        return perfil.podeGerenciarCategorias();
    }

    @Override
    public String toString() {
        return nome + " (" + perfil + ")";
    }
}