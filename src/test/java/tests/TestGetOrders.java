package tests;

import apiStellarBurgers.CreateOrder;
import apiStellarBurgers.CreateUser;
import apiStellarBurgers.LoginUser;
import constant.Base;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import steps.Orders;
import steps.User;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;

public class TestGetOrders extends Base {

    private final User user = new User();
    private final Orders orders = new Orders();
    private String email;
    private String password;
    private String name;
    private String accessToken;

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
        List<String> ingredientIds = ingredientsResponse.jsonPath().getList("data._id", String.class).subList(0, 1);

        orders.createOrders(new CreateOrder(ingredientIds), accessToken);
    }
    @AfterEach
    public void tearDown() {
        Response loginResponse = user.loginUser(new LoginUser(email, password));
        if (loginResponse.statusCode() == 200) {
            String accessToken = loginResponse.jsonPath().getString("accessToken");
            user.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Получение заказов авторизованным пользователем")
    public void getOrdersWithToken() {
        Response response = orders.getOrders(accessToken);
        response.then().statusCode(200)
                .body("success", is(true))
                .body("total", greaterThanOrEqualTo(1));
    }
    @Test
    @DisplayName("Получение заказов неавторизованным пользователем")
    public void getOrdersWithoutToken() {
        Response response = orders.getOrdersWithoutToken();
        response.then().statusCode(401)
                .body("success", is(false))
                .body("message", equalTo("You should be authorised"));
    }
}
