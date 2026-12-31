package br.com.academiadosdevs.javaquest.dominio;

import java.io.Serializable;
import java.util.Objects;

/**
 * Chave composta de {@link ProjetoProgresso}.
 */
public class ProjetoProgressoId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long usuarioId;
    private String projetoCodigo;

    public ProjetoProgressoId() {
    }

    public ProjetoProgressoId(Long usuarioId, String projetoCodigo) {
        this.usuarioId = usuarioId;
        this.projetoCodigo = projetoCodigo;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProjetoProgressoId outra)) {
            return false;
        }
        return Objects.equals(usuarioId, outra.usuarioId)
                && Objects.equals(projetoCodigo, outra.projetoCodigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(usuarioId, projetoCodigo);
    }
}
