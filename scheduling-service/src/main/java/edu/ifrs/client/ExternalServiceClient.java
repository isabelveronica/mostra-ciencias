package edu.ifrs.client;

import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import edu.ifrs.model.ProjectDTO;
import edu.ifrs.model.RoomDTO;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;

/**
 * Camada resiliente de acesso aos servicos externos com @CircuitBreaker e @Fallback.
 */
@ApplicationScoped
public class ExternalServiceClient {

    @RestClient
    @Inject
    IProjectClient projectClient;

    @RestClient
    @Inject
    IInfrastructureClient infrastructureClient;

    /**
     * Consulta um projeto no project-service com tolerancia a falhas.
     * Erros HTTP de negocio (ex: 404) sao propagados sem abrir o Circuit Breaker.
     *
     * @param projectId identificador do projeto
     * @return dados do projeto
     */
    @CircuitBreaker(
            requestVolumeThreshold = 4,
            failureRatio = 0.5,
            delay = 10000,
            skipOn = WebApplicationException.class)
    @Fallback(fallbackMethod = "projectFallback", skipOn = WebApplicationException.class)
    public ProjectDTO getProject(Long projectId) {
        return projectClient.getProject(projectId);
    }

    ProjectDTO projectFallback(Long projectId) {
        throw new ExternalServiceUnavailableException(
                "O project-service esta temporariamente indisponivel. Nao foi possivel validar o projeto " + projectId + ".");
    }

    /**
     * Consulta uma sala no infrastructure-service com tolerancia a falhas.
     * Erros HTTP de negocio (ex: 404) sao propagados sem abrir o Circuit Breaker.
     *
     * @param roomId identificador da sala
     * @return dados da sala
     */
    @CircuitBreaker(
            requestVolumeThreshold = 4,
            failureRatio = 0.5,
            delay = 10000,
            skipOn = WebApplicationException.class)
    @Fallback(fallbackMethod = "roomFallback", skipOn = WebApplicationException.class)
    public RoomDTO getRoom(Long roomId) {
        return infrastructureClient.getRoom(roomId);
    }

    RoomDTO roomFallback(Long roomId) {
        throw new ExternalServiceUnavailableException(
                "O infrastructure-service esta temporariamente indisponivel. Nao foi possivel validar a sala " + roomId + ".");
    }
}
