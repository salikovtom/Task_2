package praktikum.steps;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import praktikum.client.RestAssuredClient;
import praktikum.model.User;

import static io.restassured.RestAssured.given;

public class UserSteps extends RestAssuredClient {

    @Step("Создать пользователя: {user.email}")
    public Response createUser(User user) {
        return given().spec(spec())
                .body(user)
                .post("/auth/register");
    }

    @Step("Авторизоваться пользователем: {user.email}")
    public Response login(User user) {
        return given().spec(spec())
                .body(user)
                .post("/auth/login");
    }

    @Step("Изменить данные пользователя с авторизацией")
    public Response updateUser(String accessToken, Object body) {
        return given().spec(spec())
                .header("Authorization", accessToken)
                .body(body)
                .patch("/auth/user");
    }

    @Step("Изменить данные пользователя без авторизации")
    public Response updateUserWithoutAuth(Object body) {
        return given().spec(spec())
                .body(body)
                .patch("/auth/user");
    }

    @Step("Удалить пользователя (очистка после теста)")
    public Response deleteUser(String accessToken) {
        return given().spec(spec())
                .header("Authorization", accessToken)
                .delete("/auth/user");
    }
}
