package praktikum.tests;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import praktikum.model.User;
import praktikum.steps.UserSteps;

import static org.junit.Assert.*;

public abstract class BaseApiTest {

    protected final UserSteps userSteps = new UserSteps();

    @Step("Проверить успешный ответ: код {expectedStatus}, success=true")
    protected void assertSuccess(Response r, int expectedStatus) {
        r.then().statusCode(expectedStatus);
        assertTrue("Поле success должно быть true", (Boolean) r.path("success"));
    }

    @Step("Проверить ошибку: код {expectedStatus}, success=false, message присутствует")
    protected void assertError(Response r, int expectedStatus) {
        r.then().statusCode(expectedStatus);
        assertFalse("Поле success должно быть false", (Boolean) r.path("success"));
        assertNotNull("Поле message должно присутствовать", r.path("message"));
    }

    @Step("Сохранить токен из ответа")
    protected String extractAccessToken(Response r) {
        String token = r.path("accessToken");
        assertNotNull("accessToken должен присутствовать", token);
        return token;
    }

    @Step("Удалить пользователя (очистка), если токен есть")
    protected void cleanupUser(String token) {
        if (token != null) {
            userSteps.deleteUser(token);
        }
    }

    @Step("Проверить, что в ответе user.email = {expectedEmail}")
    protected void assertUserEmail(Response r, String expectedEmail) {
        assertEquals(expectedEmail, r.path("user.email"));
    }

    @Step("Проверить, что в ответе user.name = {expectedName}")
    protected void assertUserName(Response r, String expectedName) {
        assertEquals(expectedName, r.path("user.name"));
    }
}
