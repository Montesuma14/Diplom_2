package steps;

import client.UserClient;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import support.User;

public class UserSteps extends BaseSteps {

    @Step("Отправка запроса POST /api/auth/register для регистрации пользователя")
    public static Response sendPostRequestUser(User user) {
        return UserClient.createUserRequest(user);
    }

    @Step("Отправка запроса POST /api/auth/login для авторизации пользователя")
    public static Response sendPostRequestUserLogin(User user) {
        return UserClient.loginUserRequest(user);
    }

    @Step("Отправка запроса DELETE /api/auth/user для удаления пользователя")
    public static Response sendDeleteRequestUser(String accessToken) {
        return UserClient.deleteUserRequest(accessToken);
    }
}
