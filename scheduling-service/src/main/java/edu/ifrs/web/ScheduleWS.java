package edu.ifrs.web;

import java.util.List;
import java.util.Map;

import edu.ifrs.client.ExternalServiceClient;
import edu.ifrs.client.ExternalServiceUnavailableException;
import edu.ifrs.model.ProjectDTO;
import edu.ifrs.model.RoomDTO;
import edu.ifrs.model.Schedule;
import edu.ifrs.repository.ScheduleRepository;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Web service REST para agendamento e alocacao de apresentacoes da Mostra de Ciencias.
 * Consome project-service e infrastructure-service via REST Client com tolerancia a falhas.
 */
@Path("/schedules")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ScheduleWS {

    @Inject
    ScheduleRepository repository;

    @Inject
    ExternalServiceClient externalServiceClient;

    /**
     * Realiza o agendamento de um projeto em uma sala disponivel.
     * Valida via REST Client se o projeto e a sala existem e estao validos.
     *
     * @param schedule dados do agendamento
     * @return agendamento criado (201), 400 se invalido, 404 se projeto/sala nao existir,
     *         409 se houver conflito de horario na sala, ou 503 se servico externo cair
     */
    @POST
    @Transactional
    @RolesAllowed("Admin")
    public Response createSchedule(Schedule schedule) {
        if (schedule == null || schedule.getProjectId() == null || schedule.getRoomId() == null
                || schedule.getPresentationDate() == null
                || schedule.getTimeSlot() == null || schedule.getTimeSlot().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Campos obrigatorios: projectId, roomId, presentationDate e timeSlot."))
                    .build();
        }

        ProjectDTO project;
        try {
            project = externalServiceClient.getProject(schedule.getProjectId());
        } catch (WebApplicationException e) {
            if (e.getResponse().getStatus() == Response.Status.NOT_FOUND.getStatusCode()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("error", "Projeto " + schedule.getProjectId() + " nao encontrado."))
                        .build();
            }
            throw e;
        } catch (ExternalServiceUnavailableException e) {
            return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }

        if (project == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Projeto " + schedule.getProjectId() + " nao encontrado."))
                    .build();
        }

        RoomDTO room;
        try {
            room = externalServiceClient.getRoom(schedule.getRoomId());
        } catch (WebApplicationException e) {
            if (e.getResponse().getStatus() == Response.Status.NOT_FOUND.getStatusCode()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("error", "Sala " + schedule.getRoomId() + " nao encontrada."))
                        .build();
            }
            throw e;
        } catch (ExternalServiceUnavailableException e) {
            return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }

        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Sala " + schedule.getRoomId() + " nao encontrada."))
                    .build();
        }

        if (room.capacity() == null || room.capacity() <= 0) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "A sala informada nao possui capacidade valida para apresentacoes."))
                    .build();
        }

        if (repository.existsRoomSlotConflict(
                schedule.getRoomId(), schedule.getPresentationDate(), schedule.getTimeSlot())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(Map.of("error", "Ja existe uma apresentacao agendada nesta sala para esta data e horario."))
                    .build();
        }

        schedule.setId(null);
        repository.persist(schedule);
        return Response.status(Response.Status.CREATED).entity(schedule).build();
    }

    /**
     * Lista todas as apresentacoes agendadas.
     *
     * @return lista de agendamentos, status 200
     */
    @GET
    @PermitAll
    public List<Schedule> listSchedules() {
        return repository.listAll();
    }

    /**
     * Retorna a agenda de apresentacoes de uma sala especifica.
     *
     * @param roomId identificador da sala
     * @return lista de agendamentos da sala, status 200
     */
    @GET
    @Path("/room/{roomId}")
    @PermitAll
    public List<Schedule> listByRoom(@PathParam("roomId") Long roomId) {
        return repository.findByRoomId(roomId);
    }

    /**
     * Consulta onde e quando um projeto especifico vai se apresentar.
     *
     * @param projectId identificador do projeto
     * @return lista de agendamentos do projeto, status 200
     */
    @GET
    @Path("/project/{projectId}")
    @PermitAll
    public List<Schedule> listByProject(@PathParam("projectId") Long projectId) {
        return repository.findByProjectId(projectId);
    }

    /**
     * Cancela um agendamento existente.
     *
     * @param id identificador do agendamento
     * @return 204 se cancelado ou 404 se nao existir
     */
    @DELETE
    @Path("/{id}")
    @Transactional
    @RolesAllowed("Admin")
    public Response deleteSchedule(@PathParam("id") Long id) {
        boolean deleted = repository.deleteById(id);
        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.noContent().build();
    }
}
