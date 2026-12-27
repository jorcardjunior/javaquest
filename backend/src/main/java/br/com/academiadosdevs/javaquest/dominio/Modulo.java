package br.com.academiadosdevs.javaquest.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Módulo da trilha. Tabela javaquest.modulo.
 */
@Entity
@Table(name = "modulo", uniqueConstraints = {
        @UniqueConstraint(name = "modulo_nivel_ordem_key", columnNames = {"nivel_codigo", "ordem"})
})
public class Modulo {

    @Id
    @Column(name = "codigo", length = 12, nullable = false)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nivel_codigo", nullable = false)
    private Nivel nivel;

    @Column(name = "ordem", nullable = false)
    private int ordem;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", length = 8, nullable = false)
    private TipoModulo tipo;

    @Column(name = "titulo", length = 120, nullable = false)
    private String titulo;

    @Column(name = "descricao")
    private String descricao;

    /** Onde o conteúdo do módulo aparece em vaga (doc 03, seção 9.3). Opcional. */
    @Column(name = "contexto_mercado")
    private String contextoMercado;

    public Modulo() {
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Nivel getNivel() {
        return nivel;
    }

    public void setNivel(Nivel nivel) {
        this.nivel = nivel;
    }

    public int getOrdem() {
        return ordem;
    }

    public void setOrdem(int ordem) {
        this.ordem = ordem;
    }

    public TipoModulo getTipo() {
        return tipo;
    }

    public void setTipo(TipoModulo tipo) {
        this.tipo = tipo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getContextoMercado() {
        return contextoMercado;
    }

    public void setContextoMercado(String contextoMercado) {
        this.contextoMercado = contextoMercado;
    }
}
