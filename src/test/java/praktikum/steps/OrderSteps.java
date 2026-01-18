package praktikum.steps;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import praktikum.client.RestAssuredClient;
import praktikum.model.OrderRequest;

import static io.restassured.RestAssured.given;

public class OrderSteps extends RestAssuredClient {

    @Step("Создать заказ с авторизацией")
    public Response createOrder(String accessToken, OrderRequest order) {
        return given().spec(spec())
                .header("Authorization", accessToken)
                .body(order)
                .post("/orders");
    }

    @Step("Создать заказ без авторизации")
    public Response createOrderWithoutAuth(OrderRequest order) {
        return given().spec(spec())
                .body(order)
                .post("/orders");
    }

    @Step("Получить заказы пользователя с авторизацией")
    public Response getUserOrders(String accessToken) {
        return given().spec(spec())
                .header("Authorization", accessToken)
                .get("/orders");
    }

    @Step("Получить заказы пользователя без авторизации")
    public Response getUserOrdersWithoutAuth() {
        return given().spec(spec())
                .get("/orders");
    }
}
