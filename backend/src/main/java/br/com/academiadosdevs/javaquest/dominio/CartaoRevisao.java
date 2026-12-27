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
 * Revisão espaçada (caixas de Leitner, doc 03 seção 9.4) de um cartão de teoria.
 * Chave composta (usuario_id, cartao_codigo). Mesmas caixas e intervalos da
 * revisão de exercícios; errar volta para a caixa 1, acertar sobe uma caixa e
 * acertar na caixa 5 domina o cartão (sai da revisão).
 */
@Entity
@Table(name = "cartao_revisao")
@IdClass(CartaoRevisaoId.class)
public class CartaoRevisao {

    @Id
    @Column(name = "usuario_id")
    private Long usuarioId;

    @Id
    @Column(name = "cartao_codigo", length = 16)
    private String cartaoCodigo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", insertable = false, updatable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cartao_codigo", insertable = false, updatable = false)
    private Cartao cartao;

    @Column(name = "caixa", nullable = false)
    private short caixa;

    @Column(name = "proxima_revisao", nullable = false)
    private LocalDate proximaRevisao;

    public CartaoRevisao() {
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getCartaoCodigo() {
        return cartaoCodigo;
    }

    public void setCartaoCodigo(String cartaoCodigo) {
        this.cartaoCodigo = cartaoCodigo;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Cartao getCartao() {
        return cartao;
    }

    public void setCartao(Cartao cartao) {
        this.cartao = cartao;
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
