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
 * Progresso de um módulo pelo usuário. Chave composta (usuario_id, modulo_codigo).
 */
@Entity
@Table(name = "progresso_modulo")
@IdClass(ProgressoModuloId.class)
public class ProgressoModulo {

    @Id
    @Column(name = "usuario_id")
    private Long usuarioId;

    @Id
    @Column(name = "modulo_codigo", length = 12)
    private String moduloCodigo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", insertable = false, updatable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modulo_codigo", insertable = false, updatable = false)
    private Modulo modulo;

    @Column(name = "boss_aprovado", nullable = false)
    private boolean bossAprovado;

    @Column(name = "concluido_em")
    private OffsetDateTime concluidoEm;

    protected ProgressoModulo() {
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getModuloCodigo() {
        return moduloCodigo;
    }

    public void setModuloCodigo(String moduloCodigo) {
        this.moduloCodigo = moduloCodigo;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Modulo getModulo() {
        return modulo;
    }

    public void setModulo(Modulo modulo) {
        this.modulo = modulo;
    }

    public boolean isBossAprovado() {
        return bossAprovado;
    }

    public void setBossAprovado(boolean bossAprovado) {
        this.bossAprovado = bossAprovado;
    }

    public OffsetDateTime getConcluidoEm() {
        return concluidoEm;
    }

    public void setConcluidoEm(OffsetDateTime concluidoEm) {
        this.concluidoEm = concluidoEm;
    }
}
