package edu.ifrs.model;

/**
 * DTO representando uma sala retornada pelo infrastructure-service via REST Client.
 *
 * @param id           identificador da sala
 * @param name         nome da sala ou auditorio
 * @param building     predio/bloco
 * @param capacity     capacidade de lotacao
 * @param hasProjector indica se possui projetor
 */
public record RoomDTO(
        Long id,
        String name,
        String building,
        Integer capacity,
        Boolean hasProjector) {
}
