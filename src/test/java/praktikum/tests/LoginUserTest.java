package praktikum.tests;

import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import praktikum.client.TestData;
import praktikum.model.User;

public class LoginUserTest extends BaseApiTest {

    private User user;
    private String tokenForCleanup;

    @Before
    public void setUp() {
        user = TestData.randomUser();
        Response created = userSteps.createUser(user);
        assertSuccess(created, 200);
        tokenForCleanup = extractAccessToken(created);
    }

    @After
    public void tearDown() {
        cleanupUser(tokenForCleanup);
    }

    @Test
    @Description("Логин пользователя: логин под существующим пользователем")
    public void loginWithExistingUserShouldReturn200() {
        Response r = userSteps.login(user);

        assertSuccess(r, 200);
        assertUserEmail(r, user.email);
    }

    @Test
    @Description("Логин пользователя: логин с неверным логином и паролем")
    public void loginWithWrongCredentialsShouldReturn401() {
        User wrong = new User("wrong_" + user.email, "wrong_password", user.name);

        Response r = userSteps.login(wrong);

        assertError(r, 401);
    }
}
