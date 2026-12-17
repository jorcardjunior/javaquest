package br.com.academiadosdevs.javaquest.dominio;

import java.io.Serializable;
import java.util.Objects;

/**
 * Chave composta de {@link UsuarioConquista}.
 */
public class UsuarioConquistaId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long usuarioId;
    private String conquistaCodigo;

    public UsuarioConquistaId() {
    }

    public UsuarioConquistaId(Long usuarioId, String conquistaCodigo) {
        this.usuarioId = usuarioId;
        this.conquistaCodigo = conquistaCodigo;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UsuarioConquistaId outra)) {
            return false;
        }
        return Objects.equals(usuarioId, outra.usuarioId)
                && Objects.equals(conquistaCodigo, outra.conquistaCodigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(usuarioId, conquistaCodigo);
    }
}
