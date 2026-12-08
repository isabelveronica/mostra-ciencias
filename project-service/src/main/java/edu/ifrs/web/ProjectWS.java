package edu.ifrs.web;

import java.util.List;

import edu.ifrs.model.Project;
import edu.ifrs.repository.ProjectRepository;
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
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Web service REST para gerenciamento de projetos da Mostra de Ciencias.
 */
@Path("/projects")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProjectWS {

    @Inject
    ProjectRepository repository;

    /**
     * Cadastra um novo projeto na mostra.
     *
     * @param project dados do projeto
     * @return projeto criado, status 201
     */
    @POST
    @Transactional
    @RolesAllowed("Admin")
    public Response createProject(Project project) {
        if (project == null || project.getTitle() == null || project.getTitle().isBlank()
                || project.getAuthors() == null || project.getAuthors().isBlank()
                || project.getEducationalLevel() == null || project.getEducationalLevel().isBlank()
                || project.getKnowledgeArea() == null || project.getKnowledgeArea().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Campos obrigatorios: title, authors, educationalLevel e knowledgeArea.\"}")
                    .build();
        }
        project.setId(null);
        if (project.getStatus() == null || project.getStatus().isBlank()) {
            project.setStatus("INSCRITO");
        }
        repository.persist(project);
        return Response.status(Response.Status.CREATED).entity(project).build();
    }

    /**
     * Lista todos os projetos com filtros opcionais por area de conhecimento ou nivel de ensino.
     *
     * @param knowledgeArea    filtro opcional por area de conhecimento
     * @param educationalLevel filtro opcional por nivel de ensino
     * @return lista de projetos, status 200
     */
    @GET
    @PermitAll
    public List<Project> listProjects(
            @QueryParam("knowledgeArea") String knowledgeArea,
            @QueryParam("educationalLevel") String educationalLevel) {
        return repository.findByFilters(knowledgeArea, educationalLevel);
    }

    /**
     * Retorna os detalhes de um projeto especifico.
     *
     * @param id identificador do projeto
     * @return projeto encontrado (200) ou 404 se nao existir
     */
    @GET
    @Path("/{id}")
    @PermitAll
    public Response getProject(@PathParam("id") Long id) {
        Project project = repository.findById(id);
        if (project == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(project).build();
    }

    /**
     * Atualiza os dados de um projeto existente.
     *
     * @param id      identificador do projeto
     * @param updated novos dados do projeto
     * @return projeto atualizado (200) ou 404 se nao existir
     */
    @PUT
    @Path("/{id}")
    @Transactional
    @RolesAllowed("Admin")
    public Response updateProject(@PathParam("id") Long id, Project updated) {
        Project existing = repository.findById(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        if (updated.getTitle() != null) {
            existing.setTitle(updated.getTitle());
        }
        if (updated.getDescription() != null) {
            existing.setDescription(updated.getDescription());
        }
        if (updated.getAuthors() != null) {
            existing.setAuthors(updated.getAuthors());
        }
        if (updated.getEducationalLevel() != null) {
            existing.setEducationalLevel(updated.getEducationalLevel());
        }
        if (updated.getKnowledgeArea() != null) {
            existing.setKnowledgeArea(updated.getKnowledgeArea());
        }
        if (updated.getStatus() != null) {
            existing.setStatus(updated.getStatus());
        }
        return Response.ok(existing).build();
    }

    /**
     * Remove um projeto do sistema.
     *
     * @param id identificador do projeto
     * @return 204 se removido ou 404 se nao existir
     */
    @DELETE
    @Path("/{id}")
    @Transactional
    @RolesAllowed("Admin")
    public Response deleteProject(@PathParam("id") Long id) {
        boolean deleted = repository.deleteById(id);
        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.noContent().build();
    }
}
