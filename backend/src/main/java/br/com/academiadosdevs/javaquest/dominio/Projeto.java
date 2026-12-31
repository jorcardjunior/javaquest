package br.com.academiadosdevs.javaquest.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Mini-projeto guiado (um por mundo; doc 03, seção 11). Os passos ficam em
 * {@code passos} (jsonb) — orientação pura, sem gabarito (R9 não se aplica).
 */
@Entity
@Table(name = "projeto", uniqueConstraints = {
        @UniqueConstraint(name = "projeto_nivel_ordem_key", columnNames = {"nivel_codigo", "ordem"})
})
public class Projeto {

    @Id
    @Column(name = "codigo", length = 16, nullable = false)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nivel_codigo", nullable = false)
    private Nivel nivel;

    @Column(name = "ordem", nullable = false)
    private int ordem;

    @Column(name = "titulo", length = 120, nullable = false)
    private String titulo;

    @Column(name = "resumo", nullable = false)
    private String resumo;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "passos", nullable = false)
    private String passos;

    @Column(name = "ativo", nullable = false)
    private boolean ativo;

    public Projeto() {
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

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getResumo() {
        return resumo;
    }

    public void setResumo(String resumo) {
        this.resumo = resumo;
    }

    public String getPassos() {
        return passos;
    }

    public void setPassos(String passos) {
        this.passos = passos;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}
