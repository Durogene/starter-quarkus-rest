package org.acme.ia;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
class IaResourceTest {

    @Test
    void translates() {
        given().contentType(ContentType.JSON)
                .body("{\"text\":\"Bonjour\",\"targetLanguage\":\"anglais\"}")
                .when().post("/api/v1/ia/translate")
                .then().statusCode(200)
                .body("text", is("[anglais] Bonjour"));
    }

    @Test
    void refusesAnEmptyText() {
        given().contentType(ContentType.JSON)
                .body("{\"text\":\"\",\"targetLanguage\":\"anglais\"}")
                .when().post("/api/v1/ia/translate")
                .then().statusCode(400);
    }
}
