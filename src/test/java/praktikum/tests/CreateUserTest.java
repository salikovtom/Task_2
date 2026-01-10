package praktikum.tests;

import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import praktikum.client.TestData;
import praktikum.model.User;

import java.util.Arrays;
import java.util.Collection;

import static org.junit.Assert.*;

public class CreateUserTest extends BaseApiTest {

    private String tokenForCleanup;

    @After
    public void tearDown() {
        cleanupUser(tokenForCleanup);
    }

    @Test
    @Description("Создание пользователя: создать уникального пользователя")
    public void createUniqueUserShouldReturn200() {
        User user = TestData.randomUser();

        Response r = userSteps.createUser(user);

        assertSuccess(r, 200);
        tokenForCleanup = extractAccessToken(r);
        assertUserEmail(r, user.email);
    }

    @Test
    @Description("Создание пользователя: создать пользователя, который уже зарегистрирован")
    public void createExistingUserShouldReturn403() {
        User user = TestData.randomUser();

        Response created = userSteps.createUser(user);
        assertSuccess(created, 200);
        tokenForCleanup = extractAccessToken(created);

        Response second = userSteps.createUser(user);
        assertError(second, 403);
    }

    @RunWith(Parameterized.class)
    public static class CreateUserMissingFieldTest extends BaseApiTest {

        private final String email;
        private final String password;
        private final String name;

        public CreateUserMissingFieldTest(String email, String password, String name) {
            this.email = email;
            this.password = password;
            this.name = name;
        }

        @Parameterized.Parameters(name = "email={0}, password={1}, name={2}")
        public static Collection<Object[]> data() {
            return Arrays.asList(new Object[][]{
                    {null, "123", "Name"},
                    {"a@b.ru", null, "Name"},
                    {"a@b.ru", "123", null}
            });
        }

        @Test
        @Description("Создание пользователя: создать пользователя и не заполнить одно из обязательных полей")
        public void createUserWithMissingRequiredFieldShouldReturn403() {
            User user = new User(email, password, name);

            Response r = userSteps.createUser(user);

            assertError(r, 403);
        }
    }
}
