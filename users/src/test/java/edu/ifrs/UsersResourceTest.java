package edu.ifrs;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

@QuarkusTest
class UsersResourceTest {

    @Test
    void testGetJwtReturnsSignedToken() {
        given()
            .contentType(ContentType.URLENC)
            .formParam("email", "admin@ifrs.edu.br")
            .formParam("password", "123456")
        .when()
            .post("/users/getJwt")
        .then()
            .statusCode(200)
            .body(notNullValue())
            .body(containsString("."));
    }

    @Test
    void testHealthEndpoint() {
        given()
            .when().get("/q/health/live")
            .then()
                .statusCode(200)
                .body(containsString("UP"));
    }
}
