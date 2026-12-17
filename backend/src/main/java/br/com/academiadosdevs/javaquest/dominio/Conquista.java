package br.com.academiadosdevs.javaquest.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Conquista disponível (catálogo). Tabela javaquest.conquista.
 */
@Entity
@Table(name = "conquista")
public class Conquista {

    @Id
    @Column(name = "codigo", length = 24, nullable = false)
    private String codigo;

    @Column(name = "titulo", length = 80, nullable = false)
    private String titulo;

    @Column(name = "descricao", length = 200, nullable = false)
    private String descricao;

    @Column(name = "icone", length = 40, nullable = false)
    private String icone;

    protected Conquista() {
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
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

    public String getIcone() {
        return icone;
    }

    public void setIcone(String icone) {
        this.icone = icone;
    }
}
