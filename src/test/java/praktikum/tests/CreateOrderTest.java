package praktikum.tests;

import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import praktikum.client.TestData;
import praktikum.model.OrderRequest;
import praktikum.model.User;
import praktikum.steps.IngredientSteps;
import praktikum.steps.OrderSteps;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class CreateOrderTest extends BaseApiTest {

    private final IngredientSteps ingredientSteps = new IngredientSteps();
    private final OrderSteps orderSteps = new OrderSteps();

    private List<String> validIngredientIds;

    @Before
    public void loadIngredients() {
        Response r = ingredientSteps.getIngredients();
        r.then().statusCode(200);
        String id1 = r.path("data[0]._id");
        String id2 = r.path("data[1]._id");
        validIngredientIds = Arrays.asList(id1, id2);
    }

    @Test
    @Description("Создание заказа: с авторизацией, с ингредиентами")
    public void createOrderWithAuthAndIngredientsShouldReturn200() {
        User user = TestData.randomUser();
        String token = null;

        try {
            Response created = userSteps.createUser(user);
            assertSuccess(created, 200);
            token = extractAccessToken(created);

            Response r = orderSteps.createOrder(token, new OrderRequest(validIngredientIds));
            r.then().statusCode(200);

            assertTrue((Boolean) r.path("success"));
            assertNotNull(r.path("order.number"));
        } finally {
            cleanupUser(token);
        }
    }

    @Test
    @Description("Создание заказа: без авторизации, с ингредиентами")
    public void createOrderWithoutAuthAndIngredientsShouldReturn200() {
        Response r = orderSteps.createOrderWithoutAuth(new OrderRequest(validIngredientIds));
        r.then().statusCode(200);

        assertTrue((Boolean) r.path("success"));
        assertNotNull(r.path("order.number"));
    }

    @Test
    @Description("Создание заказа: с авторизацией, без ингредиентов")
    public void createOrderWithAuthWithoutIngredientsShouldReturn400() {
        User user = TestData.randomUser();
        String token = null;

        try {
            Response created = userSteps.createUser(user);
            assertSuccess(created, 200);
            token = extractAccessToken(created);

            Response r = orderSteps.createOrder(token, new OrderRequest(Arrays.asList()));
            r.then().statusCode(400);

            assertFalse((Boolean) r.path("success"));
            assertNotNull(r.path("message"));
        } finally {
            cleanupUser(token);
        }
    }

    @Test
    @Description("Создание заказа: без авторизации, без ингредиентов")
    public void createOrderWithoutAuthWithoutIngredientsShouldReturn400() {
        Response r = orderSteps.createOrderWithoutAuth(new OrderRequest(Arrays.asList()));
        r.then().statusCode(400);

        assertFalse((Boolean) r.path("success"));
        assertNotNull(r.path("message"));
    }

    @Test
    @Description("Создание заказа: с неверным хешем ингредиентов (с авторизацией)")
    public void createOrderWithAuthWithInvalidIngredientsShouldReturn400() {
        User user = TestData.randomUser();
        String token = null;

        try {
            Response created = userSteps.createUser(user);
            assertSuccess(created, 200);
            token = extractAccessToken(created);

            Response r = orderSteps.createOrder(token, new OrderRequest(Arrays.asList("invalid_hash")));

            assertError(r, 400);
        } finally {
            cleanupUser(token);
        }
    }

    @Test
    @Description("Создание заказа: с неверным хешем ингредиентов (без авторизации)")
    public void createOrderWithoutAuthWithInvalidIngredientsShouldReturn400() {
        Response r = orderSteps.createOrderWithoutAuth(new OrderRequest(Arrays.asList("invalid_hash")));

        assertError(r, 400);
    }

}
