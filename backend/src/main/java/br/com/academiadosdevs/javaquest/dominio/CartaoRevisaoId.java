package br.com.academiadosdevs.javaquest.dominio;

import java.io.Serializable;
import java.util.Objects;

/**
 * Chave composta de {@link CartaoRevisao}.
 */
public class CartaoRevisaoId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long usuarioId;
    private String cartaoCodigo;

    public CartaoRevisaoId() {
    }

    public CartaoRevisaoId(Long usuarioId, String cartaoCodigo) {
        this.usuarioId = usuarioId;
        this.cartaoCodigo = cartaoCodigo;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CartaoRevisaoId outra)) {
            return false;
        }
        return Objects.equals(usuarioId, outra.usuarioId)
                && Objects.equals(cartaoCodigo, outra.cartaoCodigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(usuarioId, cartaoCodigo);
    }
}
