package tests;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestName;
import steps.IngredientsSteps;
import steps.OrderSteps;
import steps.UserSteps;
import support.Order;
import support.User;

import java.util.ArrayList;
import java.util.List;

import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNAUTHORIZED;
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.hamcrest.Matchers.notNullValue;

public class CreateOrderTests {
    private String accessToken;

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
                            .setValue("Создание заказа")
            );
        });
    }

    @Before
    public void setUp() {
        if (!"createOrderWithoutAuthorization".equals(testName.getMethodName())) {
            createAuthorizedUser();
        }
    }

    @Step("Создание авторизованного пользователя")
    private void createAuthorizedUser() {
        User user = new User(
                User.generateRandomEmail(),
                "password123",
                "TestUser"
        );

        Response response = UserSteps.sendPostRequestUser(user);

        accessToken = response.jsonPath().getString("accessToken");

        UserSteps.compareRequestStatusCode(response, SC_OK);
        UserSteps.compareRequestSuccess(response);
    }

    @Step("Получение идентификаторов ингредиентов")
    private List<String> getIngredientsIds() {
        Response response = IngredientsSteps.sendGetRequestIngredients();

        UserSteps.compareRequestStatusCode(response, SC_OK);
        UserSteps.compareRequestSuccess(response);

        List<String> ingredientsIds = new ArrayList<>();
        ingredientsIds.add(response.jsonPath().getString("data[0]._id"));
        ingredientsIds.add(response.jsonPath().getString("data[1]._id"));

        return ingredientsIds;
    }

    @Test
    @DisplayName("Создание заказа с авторизацией")
    @Description("Проверка создания заказа с авторизацией и ингредиентами")
    public void createOrderWithAuthorizationAndIngredients() {

        List<String> ingredientsIds = getIngredientsIds();

        Order order = new Order(ingredientsIds);

        Response response = OrderSteps.sendPostRequestOrder(
                order,
                accessToken
        );

        UserSteps.compareRequestStatusCode(response, SC_OK);
        UserSteps.compareRequestSuccess(response);

        response.then()
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Description("Проверка невозможности создания заказа без авторизации")
    public void createOrderWithoutAuthorization() {

        List<String> ingredientsIds = getIngredientsIds();

        Order order = new Order(ingredientsIds);

        Response response =
                OrderSteps.sendPostRequestOrderWithoutAuthorization(order);

        UserSteps.compareRequestStatusCode(response, SC_UNAUTHORIZED);
        UserSteps.compareRequestErrorMessageText(
                response,
                "You should be authorised"
        );
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("Проверка невозможности создания заказа без ингредиентов")
    public void createOrderWithoutIngredients() {

        Order order = new Order(new ArrayList<>());

        Response response = OrderSteps.sendPostRequestOrder(
                order,
                accessToken
        );

        UserSteps.compareRequestStatusCode(response, SC_BAD_REQUEST);
        UserSteps.compareRequestErrorMessageText(
                response,
                "Ingredient ids must be provided"
        );
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиента")
    @Description("Проверка невозможности создания заказа с неверным хешем ингредиента")
    public void createOrderWithInvalidIngredientHash() {

        List<String> ingredientsIds = new ArrayList<>();
        ingredientsIds.add("invalid-ingredient-id");

        Order order = new Order(ingredientsIds);

        Response response = OrderSteps.sendPostRequestOrder(
                order,
                accessToken
        );

        UserSteps.compareRequestStatusCode(response, SC_INTERNAL_SERVER_ERROR);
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
