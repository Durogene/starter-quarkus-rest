package org.acme.catalog.user.api;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/** Test d'integration : l'application demarre vraiment, avec une base PostgreSQL. */
@QuarkusTest
class UserResourceIT {

    private static final String ID = "987654321098765432";
    private static final String BODY = """
            {"discordId": "%s", "username": "judy", "displayName": "Judy"}
            """;

    @Test
    void fullLifeCycleOfAUser() {
        given().contentType(ContentType.JSON).body(BODY.formatted(ID))
                .when().post("/api/v1/users")
                .then().statusCode(201).body("username", is("judy"));

        // Le meme utilisateur une deuxieme fois
        given().contentType(ContentType.JSON).body(BODY.formatted(ID))
                .when().post("/api/v1/users")
                .then().statusCode(409);

        given().queryParam("page", 0).queryParam("size", 5).queryParam("name", "JUD")
                .when().get("/api/v1/users")
                .then().statusCode(200).body("discordId", hasItem(ID));

        deleteUser();

        given().when().get("/api/v1/users/" + ID).then().statusCode(404);
    }

    private void deleteUser() {
        given().contentType(ContentType.JSON)
                .when().delete("/api/v1/users/" + ID)
                .then().statusCode(204);
    }

    @Test
    void refusesAnInvalidDiscordId() {
        given().contentType(ContentType.JSON).body(BODY.formatted("abc"))
                .when().post("/api/v1/users")
                .then().statusCode(400);
    }
}
