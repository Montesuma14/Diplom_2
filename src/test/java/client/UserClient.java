package client;

import static io.restassured.RestAssured.given;

import io.restassured.response.Response;
import support.ApiClient;
import support.User;

public class UserClient {

    public static Response createUserRequest(User user) {
        return given()
                .spec(ApiClient.SPEC)
                .body(user)
                .when()
                .post("/api/auth/register");
    }

    public static Response loginUserRequest(User user) {
        return given()
                .spec(ApiClient.SPEC)
                .body(user)
                .when()
                .post("/api/auth/login");
    }

    public static Response deleteUserRequest(String accessToken) {
        return given()
                .spec(ApiClient.SPEC)
                .header("Authorization", accessToken)
                .when()
                .delete("/api/auth/user");
    }
}
