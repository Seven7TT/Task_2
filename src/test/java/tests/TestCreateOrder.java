package tests;

import apistellarburgers.CreateOrder;
import apistellarburgers.CreateUser;
import apistellarburgers.LoginUser;
import constant.Base;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import steps.Orders;
import steps.User;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;

public class TestCreateOrder extends Base {

    private final User user = new User();
    private final Orders orders = new Orders();
    private String email;
    private String password;
    private String name;
    private String accessToken;
    private List<String> ingredientIds;

    @BeforeEach
    public void setUp() {
        email = "pablo" + UUID.randomUUID().toString().substring(0, 8) + "@yandex.ru";
        password = "12345";
        name = "Pablo";
        accessToken = null;
        CreateUser createUser = new CreateUser(email, password, name);
        Response createResponse = user.createUser(createUser);

        createResponse.then().statusCode(200);
        accessToken = createResponse.jsonPath().getString("accessToken");

        Response ingredientsResponse = orders.getIngredients();
        ingredientIds = ingredientsResponse.jsonPath().getList("data._id", String.class).subList(0, 2);
    }
    @AfterEach
    public void tearDown() {
        Response loginResponse =
                user.loginUser(new LoginUser(email, password));
        if (loginResponse.statusCode() == 200) {
            String accessToken = loginResponse.jsonPath().getString("accessToken");
            user.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Создание заказа с авторизацией")
    public void createOrderWithToken() {
        CreateOrder createOrder = new CreateOrder(ingredientIds);
        Response response = orders.createOrders(createOrder, accessToken);
        response.then().statusCode(200)
                .body("success", is(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    public void createOrderWithoutToken() {
        CreateOrder createOrder = new CreateOrder(ingredientIds);
        Response response = orders.createOrderWithoutToken(createOrder);
        response.then().statusCode(200)
                .body("success", is(true))
                .body("order.number", notNullValue());
    }
    @Test
    @DisplayName("Создание заказа без ингредиентов")
    public void
    createOrderWithoutIngredients() {
        CreateOrder createOrder = new CreateOrder(Collections.emptyList());
        Response response = orders.createOrders(createOrder, accessToken);
        response.then().statusCode(400)
                .body("success", is(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }
    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    public void
    createOrderWithInvalidHash() {
        CreateOrder createOrder = new CreateOrder(List.of("invalidhash12345"));
        Response response = orders.createOrders(createOrder, accessToken);
        response.then().statusCode(500);
    }
}
