package br.com.academiadosdevs.javaquest.dominio;

import java.io.Serializable;
import java.util.Objects;

/**
 * Chave composta de {@link ProgressoModulo}.
 */
public class ProgressoModuloId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long usuarioId;
    private String moduloCodigo;

    public ProgressoModuloId() {
    }

    public ProgressoModuloId(Long usuarioId, String moduloCodigo) {
        this.usuarioId = usuarioId;
        this.moduloCodigo = moduloCodigo;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProgressoModuloId outra)) {
            return false;
        }
        return Objects.equals(usuarioId, outra.usuarioId)
                && Objects.equals(moduloCodigo, outra.moduloCodigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(usuarioId, moduloCodigo);
    }
}
