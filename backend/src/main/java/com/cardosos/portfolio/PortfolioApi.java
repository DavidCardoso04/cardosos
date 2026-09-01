package com.cardosos.portfolio;

import org.springframework.modulith.NamedInterface;

/**
 * Superficie sincrona do modulo portfolio (Documento Tecnico §340). E por aqui que o
 * modulo chat le contexto — nunca por portfolio.domain, que o Modulith nao deixa outro
 * modulo tocar.
 */
@NamedInterface("api")
public interface PortfolioApi {

    /**
     * Base de conhecimento em texto corrido, para o system prompt do chat.
     *
     * So inclui o que existe mesmo na base de dados: campos vazios ficam de fora em vez
     * de serem preenchidos por deducao. E disto que depende o criterio da semana — o
     * assistente recusar inventar o que nao sabe.
     */
    String knowledgeBaseAsText();

    /**
     * O nome de quem e o portfolio. O modulo chat precisa dele para o prompt e nao pode
     * ler a tabela do perfil diretamente — a fronteira e esta.
     */
    String ownerName();
}
