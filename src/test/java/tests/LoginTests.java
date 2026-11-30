package tests;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import steps.UserSteps;
import support.User;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class LoginTests {
    private String accessToken;

    @Before
    public void setUpAllureSuite() {
        Allure.getLifecycle().updateTestCase(result -> {
            result.getLabels().removeIf(
                    label -> "suite".equals(label.getName())
            );

            result.getLabels().add(
                    new io.qameta.allure.model.Label()
                            .setName("suite")
                            .setValue("Авторизация пользователя")
            );
        });
    }


    @Test
    @DisplayName("Успешная авторизация пользователя")
    @Description("Проверка успешной авторизации существующего пользователя")
    public void loginExistingUser() {
        User user = new User(
                User.generateRandomEmail(),
                "password123",
                "TestUser"
        );

        // Создаём пользователя
        Response createResponse = UserSteps.sendPostRequestUser(user);

        UserSteps.compareRequestStatusCode(createResponse, 200);
        UserSteps.compareRequestSuccess(createResponse);

        accessToken = createResponse.jsonPath().getString("accessToken");

        // Авторизуемся под созданным пользователем
        Response loginResponse = UserSteps.sendPostRequestUserLogin(user);

        UserSteps.compareRequestStatusCode(loginResponse, 200);
        UserSteps.compareRequestSuccess(loginResponse);

        loginResponse.then()
                .body("user.email", equalTo(user.getEmail()))
                .body("user.name", equalTo(user.getName()))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());
    }


    @Test
    @DisplayName("Авторизация с неверным паролем")
    @Description("Проверка невозможности авторизации с неверным паролем")
    public void loginWithIncorrectPassword() {
        User user = new User(
                User.generateRandomEmail(),
                "password123",
                "TestUser"
        );

        // Регистрируем пользователя
        Response createResponse = UserSteps.sendPostRequestUser(user);

        accessToken = createResponse.jsonPath().getString("accessToken");

        UserSteps.compareRequestStatusCode(createResponse, 200);
        UserSteps.compareRequestSuccess(createResponse);

        // Создаём объект с тем же email, но неверным паролем
        User incorrectUser = new User(
                user.getEmail(),
                "wrongPassword"
        );

        // Пытаемся авторизоваться
        Response loginResponse = UserSteps.sendPostRequestUserLogin(incorrectUser);

        UserSteps.compareRequestStatusCode(loginResponse, 401);
        UserSteps.compareRequestErrorMessageText(
                loginResponse,
                "email or password are incorrect"
        );
    }



    @After
    public void tearDown() {
        if (accessToken != null) {
            Response response = UserSteps.sendDeleteRequestUser(accessToken);
            UserSteps.compareRequestSuccess(response);
            accessToken = null;
        }
    }
}
