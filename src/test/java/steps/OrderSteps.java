package steps;

import client.OrderClient;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import support.Order;

public class OrderSteps extends BaseSteps {

    @Step("Отправка POST-запроса для создания заказа с авторизацией")
    public static Response sendPostRequestOrder(
            Order order,
            String accessToken
    ) {
        return OrderClient.createOrderRequest(order, accessToken);
    }

    @Step("Отправка POST-запроса для создания заказа без авторизации")
    public static Response sendPostRequestOrderWithoutAuthorization(
            Order order
    ) {
        return OrderClient.createOrderWithoutAuthorizationRequest(order);
    }
}
