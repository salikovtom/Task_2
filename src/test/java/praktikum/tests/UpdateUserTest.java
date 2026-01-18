package praktikum.tests;

import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import praktikum.client.TestData;
import praktikum.model.User;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class UpdateUserTest extends BaseApiTest {

    private User user;
    private String token;

    @Before
    public void setUp() {
        user = TestData.randomUser();
        Response created = userSteps.createUser(user);
        assertSuccess(created, 200);
        token = extractAccessToken(created);
    }

    @After
    public void tearDown() {
        cleanupUser(token);
    }

    @Test
    @Description("Изменение данных пользователя: с авторизацией — можно изменить имя")
    public void updateNameWithAuthShouldReturn200() {
        Map<String, Object> body = new HashMap<>();
        body.put("name", "New Name");

        Response r = userSteps.updateUser(token, body);

        assertSuccess(r, 200);
        assertUserName(r, "New Name");
    }

    @Test
    @Description("Изменение данных пользователя: с авторизацией — можно изменить email")
    public void updateEmailWithAuthShouldReturn200() {
        String newEmail = "new_" + user.email;

        Map<String, Object> body = new HashMap<>();
        body.put("email", newEmail);

        Response r = userSteps.updateUser(token, body);

        assertSuccess(r, 200);
        assertUserEmail(r, newEmail);

        // обновим локально, чтобы дальнейшие шаги были корректны
        user.email = newEmail;
    }

    @Test
    @Description("Изменение данных пользователя: с авторизацией — можно изменить пароль")
    public void updatePasswordWithAuthShouldReturn200() {
        String newPassword = "NewPass123";

        Map<String, Object> body = new HashMap<>();
        body.put("password", newPassword);

        Response r = userSteps.updateUser(token, body);

        assertSuccess(r, 200);

        // Проверка: логин с новым паролем проходит
        User relogin = new User(user.email, newPassword, user.name);
        Response login = userSteps.login(relogin);
        assertSuccess(login, 200);

        user.password = newPassword;
    }

    @Test
    @Description("Изменение данных пользователя: без авторизации — попытка изменить имя возвращает ошибку")
    public void updateNameWithoutAuthShouldReturn401() {
        Map<String, Object> body = new HashMap<>();
        body.put("name", "NoAuth Name");

        Response r = userSteps.updateUserWithoutAuth(body);

        assertError(r, 401);
    }

    @Test
    @Description("Изменение данных пользователя: без авторизации — попытка изменить email возвращает ошибку")
    public void updateEmailWithoutAuthShouldReturn401() {
        Map<String, Object> body = new HashMap<>();
        body.put("email", "noauth_" + user.email);

        Response r = userSteps.updateUserWithoutAuth(body);

        assertError(r, 401);
    }

    @Test
    @Description("Изменение данных пользователя: без авторизации — попытка изменить пароль возвращает ошибку")
    public void updatePasswordWithoutAuthShouldReturn401() {
        Map<String, Object> body = new HashMap<>();
        body.put("password", "noauth_pass");

        Response r = userSteps.updateUserWithoutAuth(body);

        assertError(r, 401);
    }
}
