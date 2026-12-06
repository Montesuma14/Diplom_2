package steps;

import client.IngredientsClient;
import io.qameta.allure.Step;
import io.restassured.response.Response;

public class IngredientsSteps extends BaseSteps {

    @Step("Отправка GET-запроса для получения списка ингредиентов")
    public static Response sendGetRequestIngredients() {
        return IngredientsClient.getIngredientsRequest();
    }
}
