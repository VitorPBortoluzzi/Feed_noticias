package br.museu.noticias.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Noticia extends Entidade {

    private String titulo;
    private String resumo;
    private String texto;
    private String imagemCapa;          // caminho relativo (pode ser null)
    private Categoria categoria;
    private Usuario autor;
    private Situacao situacao = Situacao.RASCUNHO;
    private boolean destaque;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataPublicacao;
    private final List<Midia> midias = new ArrayList<>();

    public Noticia() {
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("O título é obrigatório.");
        }
        if (titulo.trim().length() > 200) {
            throw new IllegalArgumentException("O título deve ter no máximo 200 caracteres.");
        }
        this.titulo = titulo.trim();
    }

    public String getResumo() {
        return resumo;
    }

    public void setResumo(String resumo) {
        if (resumo == null || resumo.isBlank()) {
            throw new IllegalArgumentException("O resumo é obrigatório.");
        }
        if (resumo.trim().length() > 500) {
            throw new IllegalArgumentException("O resumo deve ter no máximo 500 caracteres.");
        }
        this.resumo = resumo.trim();
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("O texto é obrigatório.");
        }
        this.texto = texto;   // sem trim: preserva a formatacao do editor
    }

    public String getImagemCapa() {
        return imagemCapa;
    }

    public void setImagemCapa(String imagemCapa) {
        this.imagemCapa = (imagemCapa == null || imagemCapa.isBlank()) ? null : imagemCapa;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("A categoria é obrigatória.");
        }
        this.categoria = categoria;
    }

    public Usuario getAutor() {
        return autor;
    }

    public void setAutor(Usuario autor) {
        if (autor == null) {
            throw new IllegalArgumentException("O autor é obrigatório.");
        }
        this.autor = autor;
    }

    public Situacao getSituacao() {
        return situacao;
    }

    public void setSituacao(Situacao situacao) {
        this.situacao = (situacao != null) ? situacao : Situacao.RASCUNHO;
    }

    public boolean isDestaque() {
        return destaque;
    }

    public void setDestaque(boolean destaque) {
        this.destaque = destaque;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public LocalDateTime getDataPublicacao() {
        return dataPublicacao;
    }

    public void setDataPublicacao(LocalDateTime dataPublicacao) {
        this.dataPublicacao = dataPublicacao;
    }

    /** Lista somente leitura: use adicionarMidia/removerMidia para alterar. */
    public List<Midia> getMidias() {
        return Collections.unmodifiableList(midias);
    }

    public void adicionarMidia(Midia midia) {
        if (midia == null) {
            throw new IllegalArgumentException("Mídia inválida.");
        }
        midias.add(midia);
    }

    public void removerMidia(Midia midia) {
        midias.remove(midia);
    }

    public void limparMidias() {
        midias.clear();
    }

    // ---- Regras de dominio simples ----

    public boolean isPublicada() {
        return situacao == Situacao.PUBLICADA;
    }

    /** Publica a noticia e registra a data na primeira publicacao. */
    public void publicar() {
        this.situacao = Situacao.PUBLICADA;
        if (this.dataPublicacao == null) {
            this.dataPublicacao = LocalDateTime.now();
        }
    }

    public void arquivar() {
        this.situacao = Situacao.ARQUIVADA;
        this.destaque = false;   // arquivada nao fica em destaque
    }

    public void voltarParaRascunho() {
        this.situacao = Situacao.RASCUNHO;
    }

    @Override
    public String toString() {
        return titulo;
    }
}