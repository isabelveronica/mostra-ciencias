package edu.ifrs;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;

@QuarkusTest
class ProjectWSTest {

    @Test
    @TestSecurity(user = "admin", roles = "Admin")
    void testCreateAndGetProject() {
        int id = given()
            .contentType(ContentType.JSON)
            .body("""
                {
                  "title": "Energia Solar na Escola",
                  "description": "Prototipo de placa solar de baixo custo",
                  "authors": "Ana Silva, Joao Souza",
                  "educationalLevel": "Ensino Medio",
                  "knowledgeArea": "Ciencias Exatas",
                  "status": "APROVADO"
                }
                """)
        .when()
            .post("/projects")
        .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("title", is("Energia Solar na Escola"))
            .body("status", is("APROVADO"))
            .extract().path("id");

        given()
            .when().get("/projects/" + id)
            .then()
                .statusCode(200)
                .body("authors", is("Ana Silva, Joao Souza"));
    }

    @Test
    void testCreateProjectWithoutAuthReturnsUnauthorized() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"title\":\"Teste\",\"authors\":\"Maria\",\"educationalLevel\":\"Ensino Superior\",\"knowledgeArea\":\"Ciencias Humanas\"}")
        .when()
            .post("/projects")
        .then()
            .statusCode(401);
    }

    @Test
    @TestSecurity(user = "visitante", roles = "User")
    void testCreateProjectAsNonAdminReturnsForbidden() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"title\":\"Teste\",\"authors\":\"Maria\",\"educationalLevel\":\"Ensino Superior\",\"knowledgeArea\":\"Ciencias Humanas\"}")
        .when()
            .post("/projects")
        .then()
            .statusCode(403);
    }

    @Test
    @TestSecurity(user = "admin", roles = "Admin")
    void testFilterUpdateAndDeleteProject() {
        int id = given()
            .contentType(ContentType.JSON)
            .body("""
                {
                  "title": "Microplasticos no Guaiba",
                  "description": "Analise de amostras de agua",
                  "authors": "Isabel Rosa",
                  "educationalLevel": "Ensino Superior",
                  "knowledgeArea": "Ciencias Biologicas"
                }
                """)
        .when()
            .post("/projects")
        .then()
            .statusCode(201)
            .body("status", is("INSCRITO"))
            .extract().path("id");

        given()
            .queryParam("knowledgeArea", "Ciencias Biologicas")
            .queryParam("educationalLevel", "Ensino Superior")
        .when()
            .get("/projects")
        .then()
            .statusCode(200)
            .body("id", hasItem(id));

        given()
            .contentType(ContentType.JSON)
            .body("{\"status\":\"APROVADO\"}")
        .when()
            .put("/projects/" + id)
        .then()
            .statusCode(200)
            .body("status", is("APROVADO"));

        given()
            .when().delete("/projects/" + id)
            .then().statusCode(204);

        given()
            .when().get("/projects/" + id)
            .then().statusCode(404);
    }

    @Test
    void testHealthAndMetricsEndpoints() {
        given()
            .when().get("/q/health")
            .then()
                .statusCode(200)
                .body(containsString("UP"));

        given()
            .when().get("/q/metrics")
            .then()
                .statusCode(200);
    }
}
