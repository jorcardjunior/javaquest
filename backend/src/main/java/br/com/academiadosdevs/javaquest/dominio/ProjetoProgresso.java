package br.com.academiadosdevs.javaquest.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;

/**
 * Progresso de um mini-projeto pelo usuário + checklist do recrutador
 * (doc 03, seção 11.3). Chave composta (usuario_id, projeto_codigo).
 *
 * <p>O checklist ("roda? tem teste? README explica?") fica embutido na
 * mesma linha — 1:1 com usuário+projeto (decisão em DECISOES, E3-9).</p>
 */
@Entity
@Table(name = "projeto_progresso")
@IdClass(ProjetoProgressoId.class)
public class ProjetoProgresso {

    @Id
    @Column(name = "usuario_id")
    private Long usuarioId;

    @Id
    @Column(name = "projeto_codigo", length = 16)
    private String projetoCodigo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", insertable = false, updatable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projeto_codigo", insertable = false, updatable = false)
    private Projeto projeto;

    /** Ordens dos passos concluídos (jsonb, array de inteiros). */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "passos", nullable = false)
    private String passos;

    @Column(name = "roda", nullable = false)
    private boolean roda;

    @Column(name = "tem_testes", nullable = false)
    private boolean temTestes;

    @Column(name = "readme_explica", nullable = false)
    private boolean readmeExplica;

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    public ProjetoProgresso() {
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getProjetoCodigo() {
        return projetoCodigo;
    }

    public void setProjetoCodigo(String projetoCodigo) {
        this.projetoCodigo = projetoCodigo;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Projeto getProjeto() {
        return projeto;
    }

    public void setProjeto(Projeto projeto) {
        this.projeto = projeto;
    }

    public String getPassos() {
        return passos;
    }

    public void setPassos(String passos) {
        this.passos = passos;
    }

    public boolean isRoda() {
        return roda;
    }

    public void setRoda(boolean roda) {
        this.roda = roda;
    }

    public boolean isTemTestes() {
        return temTestes;
    }

    public void setTemTestes(boolean temTestes) {
        this.temTestes = temTestes;
    }

    public boolean isReadmeExplica() {
        return readmeExplica;
    }

    public void setReadmeExplica(boolean readmeExplica) {
        this.readmeExplica = readmeExplica;
    }

    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public void setAtualizadoEm(OffsetDateTime atualizadoEm) {
        this.atualizadoEm = atualizadoEm;
    }
}
