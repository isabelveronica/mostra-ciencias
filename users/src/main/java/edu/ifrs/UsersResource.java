package edu.ifrs;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import io.smallrye.jwt.build.Jwt;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * Web service responsavel pela emissao de tokens JWT para a Mostra de Ciencias.
 */
@Path("/users")
public class UsersResource {

    private static final String ISSUER = "users";

    /**
     * Gera um token JWT assinado com a chave privada para autenticacao nos microsservicos.
     *
     * @param email    e-mail do usuario autenticado
     * @param password senha do usuario
     * @param role     perfil opcional ("User" ou "Admin"; padrao concede "User" e "Admin")
     * @return token JWT em texto puro
     */
    @POST
    @Path("/getJwt")
    @PermitAll
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_PLAIN)
    public String generate(
            @FormParam("email") String email,
            @FormParam("password") String password,
            @FormParam("role") String role) {

        String upn = (email == null || email.isBlank()) ? "admin@ifrs.edu.br" : email;
        Set<String> groups = "User".equalsIgnoreCase(role)
                ? new HashSet<>(Arrays.asList("User"))
                : new HashSet<>(Arrays.asList("User", "Admin"));

        return Jwt.issuer(ISSUER)
                .upn(upn)
                .groups(groups)
                .sign();
    }
}
