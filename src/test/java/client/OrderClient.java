package client;

import static io.restassured.RestAssured.given;

import io.restassured.response.Response;
import support.ApiClient;
import support.Order;

public class OrderClient {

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
