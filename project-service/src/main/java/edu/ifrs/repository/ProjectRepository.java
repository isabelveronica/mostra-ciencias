package edu.ifrs.repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import edu.ifrs.model.Project;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Repositorio Panache para persistencia de projetos da Mostra de Ciencias.
 */
@ApplicationScoped
public class ProjectRepository implements PanacheRepository<Project> {

    /**
     * Lista projetos aplicando filtros opcionais por area de conhecimento e nivel de ensino.
     *
     * @param knowledgeArea    area de conhecimento (opcional)
     * @param educationalLevel nivel de ensino (opcional)
     * @return lista de projetos filtrados
     */
    public List<Project> findByFilters(String knowledgeArea, String educationalLevel) {
        boolean hasArea = knowledgeArea != null && !knowledgeArea.isBlank();
        boolean hasLevel = educationalLevel != null && !educationalLevel.isBlank();

        if (!hasArea && !hasLevel) {
            return listAll();
        }

        StringBuilder query = new StringBuilder();
        Map<String, Object> params = new HashMap<>();

        if (hasArea) {
            query.append("LOWER(knowledgeArea) = LOWER(:knowledgeArea)");
            params.put("knowledgeArea", knowledgeArea);
        }
        if (hasLevel) {
            if (!query.isEmpty()) {
                query.append(" and ");
            }
            query.append("LOWER(educationalLevel) = LOWER(:educationalLevel)");
            params.put("educationalLevel", educationalLevel);
        }

        return list(query.toString(), params);
    }
}
