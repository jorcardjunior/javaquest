package br.com.academiadosdevs.javaquest.web;

import java.util.List;

/**
 * Resposta do tutor de IA (doc 05, seção 4.4 — EVOLUCAO-3 E3-8). O {@code modo}
 * diz quem respondeu: {@code OFFLINE} (banco curado de perguntas socráticas por
 * tipo) ou {@code IA} (endpoint local compatível com OpenAI, quando existir
 * chave no {@code .env}). Em {@code travei}, {@code mensagens} são perguntas
 * socráticas — nunca a resposta; em {@code explicar-erro}, é a explicação do
 * engano (só depois de o usuário responder — R9).
 */
public record TutorDto(Modo modo, List<String> mensagens) {

    public enum Modo {
        OFFLINE, IA
    }
}
