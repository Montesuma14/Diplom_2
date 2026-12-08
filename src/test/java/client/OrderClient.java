package client;

import static io.restassured.RestAssured.given;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import support.ApiClient;
import support.Order;

public class OrderClient {

    @Step("Выполнение запроса на создание заказа с авторизацией")
    public static Response createOrderRequest(
            Order order,
            String accessToken
    ) {
        return given()
                .spec(ApiClient.SPEC)
                .header("Authorization", accessToken)
                .body(order)
                .when()
                .post("/api/orders");
    }

    @Step("Выполнение запроса на создание заказа без авторизации")
    public static Response createOrderWithoutAuthorizationRequest(
            Order order
    ) {
        return given()
                .spec(ApiClient.SPEC)
                .body(order)
                .when()
                .post("/api/orders");
    }
}
