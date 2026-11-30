package steps;

import static org.hamcrest.Matchers.equalTo;

import io.qameta.allure.Step;
import io.restassured.response.Response;

public class BaseSteps {

    @Step("Проверка кода ответа запроса")
    public static void compareRequestStatusCode(Response response, int statusCode) {
        response.then().statusCode(statusCode);
    }

    @Step("Проверка сообщения об ошибке")
    public static void compareRequestErrorMessageText(Response response, String messageText) {
        response.then()
                .body("message", equalTo(messageText));
    }

    @Step("Проверка успешного выполнения запроса")
    public static void compareRequestSuccess(Response response) {
        response.then()
                .body("success", equalTo(true));
    }
}
