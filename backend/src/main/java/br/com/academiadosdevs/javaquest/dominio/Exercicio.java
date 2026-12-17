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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Exercício. O enunciado fica em {@code publico} (jsonb) e a resposta em
 * {@code gabarito} (jsonb), que nunca é servida antes da resposta do usuário.
 */
@Entity
@Table(name = "exercicio", uniqueConstraints = {
        @UniqueConstraint(name = "exercicio_modulo_ordem_key", columnNames = {"modulo_codigo", "ordem"})
})
public class Exercicio {

    @Id
    @Column(name = "codigo", length = 16, nullable = false)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "modulo_codigo", nullable = false)
    private Modulo modulo;

    @Column(name = "ordem", nullable = false)
    private int ordem;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", length = 24, nullable = false)
    private TipoExercicio tipo;

    @Column(name = "dificuldade", nullable = false)
    private short dificuldade;

    @Column(name = "boss", nullable = false)
    private boolean boss;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "publico", nullable = false)
    private String publico;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "gabarito", nullable = false)
    private String gabarito;

    @Column(name = "ativo", nullable = false)
    private boolean ativo;

    protected Exercicio() {
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Modulo getModulo() {
        return modulo;
    }

    public void setModulo(Modulo modulo) {
        this.modulo = modulo;
    }

    public int getOrdem() {
        return ordem;
    }

    public void setOrdem(int ordem) {
        this.ordem = ordem;
    }

    public TipoExercicio getTipo() {
        return tipo;
    }

    public void setTipo(TipoExercicio tipo) {
        this.tipo = tipo;
    }

    public short getDificuldade() {
        return dificuldade;
    }

    public void setDificuldade(short dificuldade) {
        this.dificuldade = dificuldade;
    }

    public boolean isBoss() {
        return boss;
    }

    public void setBoss(boolean boss) {
        this.boss = boss;
    }

    public String getPublico() {
        return publico;
    }

    public void setPublico(String publico) {
        this.publico = publico;
    }

    public String getGabarito() {
        return gabarito;
    }

    public void setGabarito(String gabarito) {
        this.gabarito = gabarito;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}
