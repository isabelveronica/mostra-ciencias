package edu.ifrs.client;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import edu.ifrs.model.ProjectDTO;
import io.quarkus.oidc.token.propagation.common.AccessToken;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * REST Client utilizado para consumir o project-service.
 */
@RegisterRestClient(configKey = "project-api")
@ApplicationScoped
@AccessToken
public interface IProjectClient {

    /**
     * Consulta os detalhes de um projeto pelo identificador.
     *
     * @param id identificador do projeto
     * @return dados do projeto
     */
    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    ProjectDTO getProject(@PathParam("id") Long id);
}
