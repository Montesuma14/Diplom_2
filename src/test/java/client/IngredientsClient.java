package client;

import static io.restassured.RestAssured.given;

import io.restassured.response.Response;
import support.ApiClient;

public class IngredientsClient {

    public static Response getIngredientsRequest() {
        return given()
                .spec(ApiClient.SPEC)
                .when()
                .get("/api/ingredients");
    }
}
