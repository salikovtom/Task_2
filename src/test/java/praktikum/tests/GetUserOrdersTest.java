package praktikum.tests;

import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import praktikum.client.TestData;
import praktikum.model.OrderRequest;
import praktikum.model.User;
import praktikum.steps.IngredientSteps;
import praktikum.steps.OrderSteps;

import java.util.Arrays;

import static org.junit.Assert.*;

public class GetUserOrdersTest extends BaseApiTest {

    private final OrderSteps orderSteps = new OrderSteps();
    private final IngredientSteps ingredientSteps = new IngredientSteps();

    private String token;

    @Before
    public void setUp() {
        User user = TestData.randomUser();
        Response created = userSteps.createUser(user);
        assertSuccess(created, 200);
        token = extractAccessToken(created);

        // создаём заказ, чтобы у пользователя было что получать
        Response ing = ingredientSteps.getIngredients();
        ing.then().statusCode(200);
        String id1 = ing.path("data[0]._id");

        Response order = orderSteps.createOrder(token, new OrderRequest(Arrays.asList(id1)));
        order.then().statusCode(200);
        assertTrue((Boolean) order.path("success"));
    }

    @After
    public void tearDown() {
        cleanupUser(token);
    }

    @Test
    @Description("Получение заказов конкретного пользователя: авторизованный пользователь")
    public void getOrdersWithAuthShouldReturn200() {
        Response r = orderSteps.getUserOrders(token);
        r.then().statusCode(200);

        assertTrue((Boolean) r.path("success"));
        assertNotNull(r.path("orders"));
    }

    @Test
    @Description("Получение заказов конкретного пользователя: неавторизованный пользователь")
    public void getOrdersWithoutAuthShouldReturn401() {
        Response r = orderSteps.getUserOrdersWithoutAuth();
        r.then().statusCode(401);

        assertFalse((Boolean) r.path("success"));
        assertEquals("You should be authorised", r.path("message"));
    }
}
