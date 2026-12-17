package br.com.academiadosdevs.javaquest.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Item em revisão espaçada (caixas de Leitner). Chave composta (usuario_id, exercicio_codigo).
 */
@Entity
@Table(name = "revisao_item")
@IdClass(RevisaoItemId.class)
public class RevisaoItem {

    @Id
    @Column(name = "usuario_id")
    private Long usuarioId;

    @Id
    @Column(name = "exercicio_codigo", length = 16)
    private String exercicioCodigo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", insertable = false, updatable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exercicio_codigo", insertable = false, updatable = false)
    private Exercicio exercicio;

    @Column(name = "caixa", nullable = false)
    private short caixa;

    @Column(name = "proxima_revisao", nullable = false)
    private LocalDate proximaRevisao;

    protected RevisaoItem() {
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getExercicioCodigo() {
        return exercicioCodigo;
    }

    public void setExercicioCodigo(String exercicioCodigo) {
        this.exercicioCodigo = exercicioCodigo;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Exercicio getExercicio() {
        return exercicio;
    }

    public void setExercicio(Exercicio exercicio) {
        this.exercicio = exercicio;
    }

    public short getCaixa() {
        return caixa;
    }

    public void setCaixa(short caixa) {
        this.caixa = caixa;
    }

    public LocalDate getProximaRevisao() {
        return proximaRevisao;
    }

    public void setProximaRevisao(LocalDate proximaRevisao) {
        this.proximaRevisao = proximaRevisao;
    }
}
