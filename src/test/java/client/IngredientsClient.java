package client;

import static io.restassured.RestAssured.given;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import support.ApiClient;

public class IngredientsClient {

    @Step("Выполнение запроса на получение списка ингредиентов")
    public static Response getIngredientsRequest() {
        return given()
                .spec(ApiClient.SPEC)
                .when()
                .get("/api/ingredients");
    }
}
