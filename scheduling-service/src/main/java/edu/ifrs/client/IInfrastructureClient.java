package edu.ifrs.client;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import edu.ifrs.model.RoomDTO;
import io.quarkus.oidc.token.propagation.common.AccessToken;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * REST Client utilizado para consumir o infrastructure-service.
 */
@RegisterRestClient(configKey = "infrastructure-api")
@ApplicationScoped
@AccessToken
public interface IInfrastructureClient {

    /**
     * Consulta os detalhes e recursos de uma sala pelo identificador.
     *
     * @param id identificador da sala
     * @return dados da sala
     */
    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    RoomDTO getRoom(@PathParam("id") Long id);
}
