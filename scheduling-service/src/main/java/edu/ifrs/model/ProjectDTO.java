package edu.ifrs.model;

/**
 * DTO representando um projeto retornado pelo project-service via REST Client.
 *
 * @param id               identificador do projeto
 * @param title            titulo do projeto
 * @param description      descricao resumida
 * @param authors          autores do trabalho
 * @param educationalLevel nivel de ensino
 * @param knowledgeArea    area de conhecimento
 * @param status           status da inscricao (ex: INSCRITO, APROVADO)
 */
public record ProjectDTO(
        Long id,
        String title,
        String description,
        String authors,
        String educationalLevel,
        String knowledgeArea,
        String status) {
}
