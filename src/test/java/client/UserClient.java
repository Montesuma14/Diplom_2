package client;

import static io.restassured.RestAssured.given;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import support.ApiClient;
import support.User;

public class UserClient {

    @Step("Выполнение запроса на регистрацию пользователя")
    public static Response createUserRequest(User user) {
        return given()
                .spec(ApiClient.SPEC)
                .body(user)
                .when()
                .post("/api/auth/register");
    }

    @Step("Выполнение запроса на авторизацию пользователя")
    public static Response loginUserRequest(User user) {
        return given()
                .spec(ApiClient.SPEC)
                .body(user)
                .when()
                .post("/api/auth/login");
    }

    @Step("Выполнение запроса на удаление пользователя")
    public static Response deleteUserRequest(String accessToken) {
        return given()
                .spec(ApiClient.SPEC)
                .header("Authorization", accessToken)
                .when()
                .delete("/api/auth/user");
    }
}
