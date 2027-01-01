package br.com.academiadosdevs.javaquest.servico;

import br.com.academiadosdevs.javaquest.dominio.ConfigIa;
import br.com.academiadosdevs.javaquest.regras.RespostaInvalidaException;
import br.com.academiadosdevs.javaquest.repositorio.ConfigIaRepository;
import br.com.academiadosdevs.javaquest.web.ConfiguracaoIaDto;
import br.com.academiadosdevs.javaquest.web.ConfiguracaoIaRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * "Minha IA" do tutor (doc 05, seção 4.4 — aba Tutor, pedido do Jorge,
 * 2026-12-31) contra o banco de verdade: upsert de 1 linha por usuário,
 * chave write-only (gravada no banco mas NUNCA no DTO), chave vazia mantém
 * a atual, URL/modelo validados (422), barras do fim removidas e base sem
 * caminho completada com /v1 (convenção OpenAI-compatível — bug do Jorge,
 * 2027-01-01).
 */
@SpringBootTest
@Transactional
class ConfiguracaoIaServiceTest {

    @DynamicPropertySource
    static void semIaGlobal(DynamicPropertyRegistry registro) {
        // Determinismo: o .env global forçado vazio para o
        // globalConfigurada não depender da máquina que roda o teste.
        registro.add("TUTOR_API_URL", () -> "");
        registro.add("TUTOR_MODELO", () -> "");
    }

    @Autowired
    private ConfiguracaoIaService service;

    @Autowired
    private ConfigIaRepository configIaRepository;

    @Test
    void semConfiguracaoDevolveNuloEChaveFalsa() {
        ConfiguracaoIaDto dto = service.configuracao();

        assertNull(dto.apiUrl(), "sem linha, sem URL");
        assertNull(dto.modelo(), "sem linha, sem modelo");
        assertFalse(dto.chaveConfigurada(), "sem chave");
        assertFalse(dto.globalConfigurada(), "env forçado vazio no teste");
    }

    @Test
    void salvarGravaUrlModeloEChaveSemDevolverAChave() {
        ConfiguracaoIaDto dto = service.salvar(new ConfiguracaoIaRequest(
                "http://localhost:11434/v1/", "minha-chave-secreta", "llama3.2"));

        assertEquals("http://localhost:11434/v1", dto.apiUrl(), "barras do fim saem");
        assertEquals("llama3.2", dto.modelo());
        assertTrue(dto.chaveConfigurada(), "chave existe (write-only: só o boolean sai)");

        ConfigIa gravado = configIaRepository.findById(1L).orElseThrow();
        assertEquals("minha-chave-secreta", gravado.getApiKey(), "chave fica no banco");
        assertNotNull(gravado.getAtualizadoEm());
    }

    @Test
    void chaveVaziaMantemAAtual() {
        service.salvar(new ConfiguracaoIaRequest("https://ia.exemplo.com/v1", "chave-1", "modelo-1"));

        service.salvar(new ConfiguracaoIaRequest("https://ia.exemplo.com/v1", "", "modelo-2"));
        assertEquals("modelo-2", service.configuracao().modelo());
        assertEquals("chave-1", configIaRepository.findById(1L).orElseThrow().getApiKey(),
                "chave vazia no PUT mantém a atual");

        service.salvar(new ConfiguracaoIaRequest("https://ia.exemplo.com/v1", null, "modelo-3"));
        assertEquals("chave-1", configIaRepository.findById(1L).orElseThrow().getApiKey(),
                "chave nula no PUT também mantém a atual");
    }

    @Test
    void salvarDuasVezesEhUpsert() {
        service.salvar(new ConfiguracaoIaRequest("http://a.com/v1", "k1", "m1"));
        service.salvar(new ConfiguracaoIaRequest("http://b.com/v2", "k2", "m2"));

        Optional<ConfigIa> linha = configIaRepository.findById(1L);
        assertTrue(linha.isPresent());
        assertEquals("http://b.com/v2", linha.get().getApiUrl());
        assertEquals("m2", linha.get().getModelo());
        assertEquals(1, configIaRepository.count(), "1 linha por usuário");
    }

    @Test
    void salvarCompletaBaseSemCaminhoComV1() {
        ConfiguracaoIaDto semCaminho = service.salvar(new ConfiguracaoIaRequest(
                "http://127.0.0.1:8084/", "k", "qwen4-local"));
        assertEquals("http://127.0.0.1:8084/v1", semCaminho.apiUrl(),
                "base sem caminho ganha /v1 (convencao OpenAI-compativel)");

        ConfiguracaoIaDto jaComV1 = service.salvar(new ConfiguracaoIaRequest(
                "http://127.0.0.1:8084/v1", "k", "qwen4-local"));
        assertEquals("http://127.0.0.1:8084/v1", jaComV1.apiUrl(), "nao duplica /v1");

        ConfiguracaoIaDto comOutroCaminho = service.salvar(new ConfiguracaoIaRequest(
                "http://ia.exemplo.com/openai", "k", "m"));
        assertEquals("http://ia.exemplo.com/openai", comOutroCaminho.apiUrl(),
                "caminho existente nao e tocado");
    }

    @Test
    void putValidaUrlModeloEChave() {
        assertThrows(RespostaInvalidaException.class, () -> service.salvar(null),
                "corpo ausente");
        assertThrows(RespostaInvalidaException.class,
                () -> service.salvar(new ConfiguracaoIaRequest("  ", "k", "m")),
                "url vazia");
        assertThrows(RespostaInvalidaException.class,
                () -> service.salvar(new ConfiguracaoIaRequest("localhost:11434/v1", "k", "m")),
                "url sem esquema");
        assertThrows(RespostaInvalidaException.class,
                () -> service.salvar(new ConfiguracaoIaRequest("http://" + "x".repeat(500), "k", "m")),
                "url longa demais");
        assertThrows(RespostaInvalidaException.class,
                () -> service.salvar(new ConfiguracaoIaRequest("http://a.com/v1", "k", "  ")),
                "modelo vazio");
        assertThrows(RespostaInvalidaException.class,
                () -> service.salvar(new ConfiguracaoIaRequest("http://a.com/v1", "k", "x".repeat(201))),
                "modelo longo demais");
        assertThrows(RespostaInvalidaException.class,
                () -> service.salvar(new ConfiguracaoIaRequest("http://a.com/v1", "x".repeat(501), "m")),
                "chave longa demais");
        assertTrue(configIaRepository.findById(1L).isEmpty(),
                "nada gravado quando o corpo é inválido");
    }
}
