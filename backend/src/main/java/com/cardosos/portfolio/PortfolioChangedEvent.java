package com.cardosos.portfolio;

/**
 * Alguma coisa do portfolio mudou — perfil, percurso, stack ou projetos, pelo painel ou
 * pela sincronizacao. Quem tiver copias do conteudo (o system prompt do chat) deita-as
 * fora. Ate 2026-09-03 o PromptBuilder.invalidate() existia e ninguem lhe chamava: uma
 * edicao no painel demorava ate uma hora a chegar ao assistente.
 *
 * Sem carga de proposito: o que mudou nao interessa a quem ouve, so que mudou.
 */
public record PortfolioChangedEvent() {
}
