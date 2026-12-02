package br.museu.noticias.model;

public class Midia extends Entidade {

    private Integer idNoticia;
    private TipoMidia tipo;
    private String caminho;   // caminho relativo da imagem ou URL do video
    private String legenda;
    private int ordem;

    public Midia() {
    }

    public Midia(TipoMidia tipo, String caminho, String legenda, int ordem) {
        setTipo(tipo);
        setCaminho(caminho);
        setLegenda(legenda);
        setOrdem(ordem);
    }

    public Integer getIdNoticia() {
        return idNoticia;
    }

    public void setIdNoticia(Integer idNoticia) {
        this.idNoticia = idNoticia;
    }

    public TipoMidia getTipo() {
        return tipo;
    }

    public void setTipo(TipoMidia tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("O tipo da mídia é obrigatório.");
        }
        this.tipo = tipo;
    }

    public String getCaminho() {
        return caminho;
    }

    public void setCaminho(String caminho) {
        if (caminho == null || caminho.isBlank()) {
            throw new IllegalArgumentException("O caminho/URL da mídia é obrigatório.");
        }
        this.caminho = caminho.trim();
    }

    public String getLegenda() {
        return legenda;
    }

    public void setLegenda(String legenda) {
        this.legenda = (legenda == null || legenda.isBlank()) ? null : legenda.trim();
    }

    public int getOrdem() {
        return ordem;
    }

    public void setOrdem(int ordem) {
        if (ordem < 1) {
            throw new IllegalArgumentException("A ordem deve ser maior ou igual a 1.");
        }
        this.ordem = ordem;
    }

    /** Marcador usado no texto da noticia, ex.: {{imagem:1}} */
    public String getMarcador() {
        return "{{" + tipo.name().toLowerCase() + ":" + ordem + "}}";
    }

    @Override
    public String toString() {
        return tipo + " #" + ordem;
    }
}