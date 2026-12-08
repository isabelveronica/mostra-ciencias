package edu.ifrs;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.Mockito.when;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.Test;

import edu.ifrs.client.IInfrastructureClient;
import edu.ifrs.client.IProjectClient;
import edu.ifrs.model.ProjectDTO;
import edu.ifrs.model.RoomDTO;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

@QuarkusTest
class ScheduleWSTest {

    @InjectMock
    @RestClient
    IProjectClient projectClient;

    @InjectMock
    @RestClient
    IInfrastructureClient infrastructureClient;

    @Test
    @TestSecurity(user = "admin", roles = "Admin")
    void testCreateQueryConflictAndDeleteSchedule() {
        when(projectClient.getProject(1L)).thenReturn(new ProjectDTO(
                1L, "Energia Solar", "Desc", "Ana", "Ensino Medio", "Ciencias Exatas", "APROVADO"));
        when(infrastructureClient.getRoom(10L)).thenReturn(new RoomDTO(
                10L, "Auditorio Principal", "Bloco A", 120, true));

        int id = given()
            .contentType(ContentType.JSON)
            .body("""
                {
                  "projectId": 1,
                  "roomId": 10,
                  "presentationDate": "2026-10-20",
                  "timeSlot": "09:00 - 10:00"
                }
                """)
        .when()
            .post("/schedules")
        .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("projectId", is(1))
            .body("roomId", is(10))
            .body("timeSlot", is("09:00 - 10:00"))
            .extract().path("id");

        // Conflito na mesma sala, data e horario deve retornar 409
        given()
            .contentType(ContentType.JSON)
            .body("""
                {
                  "projectId": 1,
                  "roomId": 10,
                  "presentationDate": "2026-10-20",
                  "timeSlot": "09:00 - 10:00"
                }
                """)
        .when()
            .post("/schedules")
        .then()
            .statusCode(409);

        // Consultas publicas por sala e por projeto
        given()
            .when().get("/schedules/room/10")
            .then()
                .statusCode(200)
                .body("id", hasItem(id));

        given()
            .when().get("/schedules/project/1")
            .then()
                .statusCode(200)
                .body("id", hasItem(id));

        // Cancelamento
        given()
            .when().delete("/schedules/" + id)
            .then().statusCode(204);
    }

    @Test
    @TestSecurity(user = "admin", roles = "Admin")
    void testNotFoundWhenProjectDoesNotExist() {
        when(projectClient.getProject(999L)).thenThrow(
                new WebApplicationException(Response.status(Response.Status.NOT_FOUND).build()));

        given()
            .contentType(ContentType.JSON)
            .body("""
                {
                  "projectId": 999,
                  "roomId": 10,
                  "presentationDate": "2026-10-21",
                  "timeSlot": "10:00 - 11:00"
                }
                """)
        .when()
            .post("/schedules")
        .then()
            .statusCode(404);
    }

    @Test
    @TestSecurity(user = "admin", roles = "Admin")
    void testFallbackWhenInfrastructureServiceIsUnavailable() {
        when(projectClient.getProject(2L)).thenReturn(new ProjectDTO(
                2L, "Robotica", "Desc", "Joao", "Ensino Medio", "Ciencias Exatas", "APROVADO"));
        when(infrastructureClient.getRoom(50L)).thenThrow(new RuntimeException("Connection refused"));

        given()
            .contentType(ContentType.JSON)
            .body("""
                {
                  "projectId": 2,
                  "roomId": 50,
                  "presentationDate": "2026-10-22",
                  "timeSlot": "14:00 - 15:00"
                }
                """)
        .when()
            .post("/schedules")
        .then()
            .statusCode(503)
            .body("error", containsString("infrastructure-service"));
    }

    @Test
    void testCreateScheduleWithoutAuthReturnsUnauthorized() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"projectId\":1,\"roomId\":10,\"presentationDate\":\"2026-10-20\",\"timeSlot\":\"09:00 - 10:00\"}")
        .when()
            .post("/schedules")
        .then()
            .statusCode(401);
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
