package br.com.academiadosdevs.javaquest.web;

/**
 * Corpo do checklist do recrutador (doc 05 §4.5): "roda? tem teste? README
 * explica?". As três perguntas são obrigatórias — corpo ausente/inválido é
 * validado pelo serviço (422, padrão do tutor).
 */
public record ChecklistProjetoRequest(Boolean roda, Boolean temTestes, Boolean readmeExplica) {
}
