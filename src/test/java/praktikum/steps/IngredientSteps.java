package praktikum.steps;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import praktikum.client.RestAssuredClient;

import static io.restassured.RestAssured.given;

public class IngredientSteps extends RestAssuredClient {

    @Step("Получить список ингредиентов")
    public Response getIngredients() {
        return given().spec(spec())
                .get("/ingredients");
    }
}
