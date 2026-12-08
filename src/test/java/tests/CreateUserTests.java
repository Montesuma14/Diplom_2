
package tests;

import io.qameta.allure.Description;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.qameta.allure.junit4.DisplayName;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestName;
import steps.UserSteps;
import support.User;

import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_FORBIDDEN;
import static org.hamcrest.Matchers.equalTo;

public class CreateUserTests {

    private String accessToken;
    private boolean isUserCreated = false;
    private User user;

    @Rule
    public TestName testName = new TestName();

    @Before
    public void setUpAllureSuite() {
        Allure.getLifecycle().updateTestCase(result -> {
            result.getLabels().removeIf(
                    label -> "suite".equals(label.getName())
            );

            result.getLabels().add(
                    new io.qameta.allure.model.Label()
                            .setName("suite")
                            .setValue("Создание пользователя")
            );
        });
    }

    @Before
    public void setUp() {
        if ("createAlreadyRegisteredUser".equals(testName.getMethodName())) {
            createTestUser();
        }
    }

    @Step("Создание тестового пользователя")
    private void createTestUser() {
        user = new User(
                User.generateRandomEmail(),
                "password123",
                "TestUser"
        );

        Response firstResponse = UserSteps.sendPostRequestUser(user);

        accessToken = firstResponse.jsonPath().getString("accessToken");
        if (accessToken != null) {
            isUserCreated = true;
        }

        UserSteps.compareRequestStatusCode(firstResponse, SC_OK);
        UserSteps.compareRequestSuccess(firstResponse);
    }

    @Test
    @DisplayName("Успешное создание пользователя")
    @Description("Проверка успешного создания нового пользователя")
    public void createUniqueUserAndCheckResponse() {

        User user = new User(
                User.generateRandomEmail(),
                "password123",
                "TestUser"
        );

        Response response = UserSteps.sendPostRequestUser(user);

        accessToken = response.jsonPath().getString("accessToken");

        if (accessToken != null) {
            isUserCreated = true;
        }

        UserSteps.compareRequestStatusCode(response, SC_OK);
        UserSteps.compareRequestSuccess(response);

        response.then()
                .body("user.email", equalTo(user.getEmail()))
                .body("user.name", equalTo(user.getName()));
    }

    @Test
    @DisplayName("Создание уже зарегистрированного пользователя")
    @Description("Проверка невозможности создания уже зарегистрированного пользователя")
    public void createAlreadyRegisteredUser() {
        Response secondResponse = UserSteps.sendPostRequestUser(user);

        UserSteps.compareRequestStatusCode(secondResponse, SC_FORBIDDEN);
        UserSteps.compareRequestErrorMessageText(
                secondResponse,
                "User already exists"
        );
    }

    @Test
    @DisplayName("Создание пользователя без name")
    @Description("Проверка невозможности создания пользователя без обязательного поля name")
    public void createUserWithoutRequiredField() {
        User user = new User(
                User.generateRandomEmail(),
                "password123"
        );

        Response response = UserSteps.sendPostRequestUser(user);

        UserSteps.compareRequestStatusCode(response, SC_FORBIDDEN);
        UserSteps.compareRequestErrorMessageText(
                response,
                "Email, password and name are required fields"
        );
    }

    @Test
    @DisplayName("Создание пользователя без email")
    @Description("Проверка невозможности создания пользователя без email")
    public void createUserWithoutEmail() {
        User user = new User();
        user.setPassword("password123");
        user.setName("TestUser");

        Response response = UserSteps.sendPostRequestUser(user);

        UserSteps.compareRequestStatusCode(response, SC_FORBIDDEN);
        UserSteps.compareRequestErrorMessageText(
                response,
                "Email, password and name are required fields"
        );
    }

    @Test
    @DisplayName("Создание пользователя без password")
    @Description("Проверка невозможности создания пользователя без password")
    public void createUserWithoutPassword() {
        User user = new User();
        user.setEmail(User.generateRandomEmail());
        user.setName("TestUser");

        Response response = UserSteps.sendPostRequestUser(user);

        UserSteps.compareRequestStatusCode(response, SC_FORBIDDEN);
        UserSteps.compareRequestErrorMessageText(
                response,
                "Email, password and name are required fields"
        );
    }

    @Test
    @DisplayName("Создание пользователя без обязательных полей")
    @Description("Проверка невозможности создания пользователя без всех обязательных полей")
    public void createUserWithoutAllRequiredFields() {
        User user = new User();

        Response response = UserSteps.sendPostRequestUser(user);

        UserSteps.compareRequestStatusCode(response, SC_FORBIDDEN);
        UserSteps.compareRequestErrorMessageText(
                response,
                "Email, password and name are required fields"
        );
    }

    @After
    public void tearDown() {

        Allure.getLifecycle().updateFixture(
                fixture -> fixture.setName("Очистка тестовых данных")
        );

        if (isUserCreated) {
            Response response = UserSteps.sendDeleteRequestUser(accessToken);

            UserSteps.compareRequestSuccess(response);

            isUserCreated = false;
        }
    }
}
