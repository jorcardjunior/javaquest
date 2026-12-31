package br.com.academiadosdevs.javaquest.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;

/**
 * Tentativa de resposta a um exercício. Tabela javaquest.tentativa.
 */
@Entity
@Table(name = "tentativa")
public class Tentativa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exercicio_codigo", nullable = false)
    private Exercicio exercicio;

    @Column(name = "correto", nullable = false)
    private boolean correto;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "resposta", nullable = false)
    private String resposta;

    @Column(name = "dicas_usadas", nullable = false)
    private short dicasUsadas;

    @Column(name = "tempo_ms")
    private Integer tempoMs;

    @Column(name = "primeira_tentativa", nullable = false)
    private boolean primeiraTentativa;

    @Column(name = "xp_ganho", nullable = false)
    private int xpGanho;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    /** Confianca declarada 1..3 antes do "Verificar" (EVOLUCAO-3 E3-2); null = nao declarada. */
    @Column(name = "confianca")
    private Short confianca;

    /** Raciocinio escolhido na autoexplicacao do engano (EVOLUCAO-3 E3-3); null = nao explicou. */
    @Column(name = "autoexplicacao_opcao")
    private String autoexplicacaoOpcao;

    /** Texto livre da autoexplicacao do engano (EVOLUCAO-3 E3-3); null = nao escreveu. */
    @Column(name = "autoexplicacao_texto")
    private String autoexplicacaoTexto;

    public Tentativa() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public boolean isCorreto() {
        return correto;
    }

    public void setCorreto(boolean correto) {
        this.correto = correto;
    }

    public String getResposta() {
        return resposta;
    }

    public void setResposta(String resposta) {
        this.resposta = resposta;
    }

    public short getDicasUsadas() {
        return dicasUsadas;
    }

    public void setDicasUsadas(short dicasUsadas) {
        this.dicasUsadas = dicasUsadas;
    }

    public Integer getTempoMs() {
        return tempoMs;
    }

    public void setTempoMs(Integer tempoMs) {
        this.tempoMs = tempoMs;
    }

    public boolean isPrimeiraTentativa() {
        return primeiraTentativa;
    }

    public void setPrimeiraTentativa(boolean primeiraTentativa) {
        this.primeiraTentativa = primeiraTentativa;
    }

    public int getXpGanho() {
        return xpGanho;
    }

    public void setXpGanho(int xpGanho) {
        this.xpGanho = xpGanho;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(OffsetDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    public Short getConfianca() {
        return confianca;
    }

    public void setConfianca(Short confianca) {
        this.confianca = confianca;
    }

    public String getAutoexplicacaoOpcao() {
        return autoexplicacaoOpcao;
    }

    public void setAutoexplicacaoOpcao(String autoexplicacaoOpcao) {
        this.autoexplicacaoOpcao = autoexplicacaoOpcao;
    }

    public String getAutoexplicacaoTexto() {
        return autoexplicacaoTexto;
    }

    public void setAutoexplicacaoTexto(String autoexplicacaoTexto) {
        this.autoexplicacaoTexto = autoexplicacaoTexto;
    }
}
