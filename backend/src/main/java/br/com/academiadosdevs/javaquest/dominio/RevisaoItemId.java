package br.com.academiadosdevs.javaquest.dominio;

import java.io.Serializable;
import java.util.Objects;

/**
 * Chave composta de {@link RevisaoItem}.
 */
public class RevisaoItemId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long usuarioId;
    private String exercicioCodigo;

    public RevisaoItemId() {
    }

    public RevisaoItemId(Long usuarioId, String exercicioCodigo) {
        this.usuarioId = usuarioId;
        this.exercicioCodigo = exercicioCodigo;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RevisaoItemId outra)) {
            return false;
        }
        return Objects.equals(usuarioId, outra.usuarioId)
                && Objects.equals(exercicioCodigo, outra.exercicioCodigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(usuarioId, exercicioCodigo);
    }
}
