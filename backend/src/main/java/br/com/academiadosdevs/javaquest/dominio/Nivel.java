package br.com.academiadosdevs.javaquest.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Nível (mundo) da trilha. Tabela javaquest.nivel.
 */
@Entity
@Table(name = "nivel")
public class Nivel {

    @Id
    @Column(name = "codigo", length = 4, nullable = false)
    private String codigo;

    @Column(name = "ordem", nullable = false, unique = true)
    private int ordem;

    @Column(name = "titulo", length = 80, nullable = false)
    private String titulo;

    @Column(name = "subtitulo", length = 160)
    private String subtitulo;

    @Column(name = "cor", length = 9, nullable = false)
    private String cor;

    @Column(name = "faixa", length = 40)
    private String faixa;

    protected Nivel() {
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public int getOrdem() {
        return ordem;
    }

    public void setOrdem(int ordem) {
        this.ordem = ordem;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getSubtitulo() {
        return subtitulo;
    }

    public void setSubtitulo(String subtitulo) {
        this.subtitulo = subtitulo;
    }

    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public String getFaixa() {
        return faixa;
    }

    public void setFaixa(String faixa) {
        this.faixa = faixa;
    }
}
