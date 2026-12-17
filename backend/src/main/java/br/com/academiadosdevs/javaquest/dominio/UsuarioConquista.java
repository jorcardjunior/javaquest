package br.com.academiadosdevs.javaquest.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

/**
 * Conquista obtida por um usuário. Chave composta (usuario_id, conquista_codigo).
 */
@Entity
@Table(name = "usuario_conquista")
@IdClass(UsuarioConquistaId.class)
public class UsuarioConquista {

    @Id
    @Column(name = "usuario_id")
    private Long usuarioId;

    @Id
    @Column(name = "conquista_codigo", length = 24)
    private String conquistaCodigo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", insertable = false, updatable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conquista_codigo", insertable = false, updatable = false)
    private Conquista conquista;

    @Column(name = "obtida_em", nullable = false)
    private OffsetDateTime obtidaEm;

    protected UsuarioConquista() {
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getConquistaCodigo() {
        return conquistaCodigo;
    }

    public void setConquistaCodigo(String conquistaCodigo) {
        this.conquistaCodigo = conquistaCodigo;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Conquista getConquista() {
        return conquista;
    }

    public void setConquista(Conquista conquista) {
        this.conquista = conquista;
    }

    public OffsetDateTime getObtidaEm() {
        return obtidaEm;
    }

    public void setObtidaEm(OffsetDateTime obtidaEm) {
        this.obtidaEm = obtidaEm;
    }
}
