package br.com.academiadosdevs.javaquest.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

/**
 * Configuracao de IA que o proprio usuario guarda para o tutor (aba Tutor —
 * pedido do Jorge, 2026-12-31; doc 05, secao 4.4). Uma linha por usuario
 * ({@code usuario_id} e a PK — FK para {@link Usuario}).
 *
 * <p>A chave fica em texto puro no banco local do MVP; a cifragem em repouso
 * entra com o deploy publico (Fase 5 — DECISOES). A chave <b>nunca</b> sai
 * pela API (write-only) nem vai para log (R11).</p>
 */
@Entity
@Table(name = "config_ia")
public class ConfigIa {

    @Id
    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(name = "api_url", length = 500, nullable = false)
    private String apiUrl;

    @Column(name = "api_key", length = 500)
    private String apiKey;

    @Column(name = "modelo", length = 200, nullable = false)
    private String modelo;

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    protected ConfigIa() {
    }

    public ConfigIa(Long usuarioId, String apiUrl, String apiKey, String modelo,
                    OffsetDateTime atualizadoEm) {
        this.usuarioId = usuarioId;
        this.apiUrl = apiUrl;
        this.apiKey = apiKey;
        this.modelo = modelo;
        this.atualizadoEm = atualizadoEm;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public void setAtualizadoEm(OffsetDateTime atualizadoEm) {
        this.atualizadoEm = atualizadoEm;
    }

    /** URL + modelo preenchidos = a IA desta pessoa esta ligada. */
    public boolean temUrlEModelo() {
        return apiUrl != null && !apiUrl.isBlank()
                && modelo != null && !modelo.isBlank();
    }
}
