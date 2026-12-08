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
class RoomWSTest {

    @Test
    @TestSecurity(user = "admin", roles = "Admin")
    void testCreateListUpdateAndDeleteRoom() {
        int id = given()
            .contentType(ContentType.JSON)
            .body("""
                {
                  "name": "Laboratorio de Informatica 01",
                  "building": "Bloco A",
                  "capacity": 40,
                  "hasProjector": true
                }
                """)
        .when()
            .post("/rooms")
        .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("name", is("Laboratorio de Informatica 01"))
            .body("hasProjector", is(true))
            .extract().path("id");

        given()
            .when().get("/rooms")
            .then()
                .statusCode(200)
                .body("id", hasItem(id));

        given()
            .when().get("/rooms/" + id)
            .then()
                .statusCode(200)
                .body("building", is("Bloco A"));

        given()
            .contentType(ContentType.JSON)
            .body("{\"capacity\": 50}")
        .when()
            .put("/rooms/" + id)
        .then()
            .statusCode(200)
            .body("capacity", is(50));

        given()
            .when().delete("/rooms/" + id)
            .then().statusCode(204);

        given()
            .when().get("/rooms/" + id)
            .then().statusCode(404);
    }

    @Test
    void testCreateRoomWithoutAuthReturnsUnauthorized() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"name\":\"Auditorio\",\"building\":\"Bloco B\",\"capacity\":100,\"hasProjector\":true}")
        .when()
            .post("/rooms")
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
