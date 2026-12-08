package edu.ifrs.web;

import java.util.List;

import edu.ifrs.model.Room;
import edu.ifrs.repository.RoomRepository;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Web service REST para gerenciamento de salas e espacos fisicos da Mostra de Ciencias.
 */
@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomWS {

    @Inject
    RoomRepository repository;

    /**
     * Cadastra uma nova sala ou espaco fisico.
     *
     * @param room dados da sala
     * @return sala criada, status 201
     */
    @POST
    @Transactional
    @RolesAllowed("Admin")
    public Response createRoom(Room room) {
        if (room == null || room.getName() == null || room.getName().isBlank()
                || room.getBuilding() == null || room.getBuilding().isBlank()
                || room.getCapacity() == null || room.getCapacity() <= 0) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Campos obrigatorios: name, building e capacity (> 0).\"}")
                    .build();
        }
        room.setId(null);
        if (room.getHasProjector() == null) {
            room.setHasProjector(Boolean.FALSE);
        }
        repository.persist(room);
        return Response.status(Response.Status.CREATED).entity(room).build();
    }

    /**
     * Lista todas as salas cadastradas.
     *
     * @return lista de salas, status 200
     */
    @GET
    @PermitAll
    public List<Room> listRooms() {
        return repository.listAll();
    }

    /**
     * Consulta os detalhes e recursos de uma sala especifica.
     *
     * @param id identificador da sala
     * @return sala encontrada (200) ou 404 se nao existir
     */
    @GET
    @Path("/{id}")
    @PermitAll
    public Response getRoom(@PathParam("id") Long id) {
        Room room = repository.findById(id);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(room).build();
    }

    /**
     * Atualiza informacoes de uma sala existente.
     *
     * @param id      identificador da sala
     * @param updated novos dados da sala
     * @return sala atualizada (200) ou 404 se nao existir
     */
    @PUT
    @Path("/{id}")
    @Transactional
    @RolesAllowed("Admin")
    public Response updateRoom(@PathParam("id") Long id, Room updated) {
        Room existing = repository.findById(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        if (updated.getName() != null) {
            existing.setName(updated.getName());
        }
        if (updated.getBuilding() != null) {
            existing.setBuilding(updated.getBuilding());
        }
        if (updated.getCapacity() != null) {
            existing.setCapacity(updated.getCapacity());
        }
        if (updated.getHasProjector() != null) {
            existing.setHasProjector(updated.getHasProjector());
        }
        return Response.ok(existing).build();
    }

    /**
     * Remove uma sala do sistema.
     *
     * @param id identificador da sala
     * @return 204 se removida ou 404 se nao existir
     */
    @DELETE
    @Path("/{id}")
    @Transactional
    @RolesAllowed("Admin")
    public Response deleteRoom(@PathParam("id") Long id) {
        boolean deleted = repository.deleteById(id);
        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.noContent().build();
    }
}
