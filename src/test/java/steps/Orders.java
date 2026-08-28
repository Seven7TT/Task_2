package steps;

import apiStellarBurgers.CreateOrder;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static constant.Endpoints.*;
import static io.restassured.RestAssured.given;

public class Orders {

    @Step("Создание заказа с авторизацией")
    public Response createOrders(CreateOrder order, String accessToken) {
        return given()
                .header("Content-type","application/json")
                .header("Authorization", accessToken)
                .body(order)
                .when()
                .post(CREATE_ORDERS);
    }

    @Step("Создание заказа без авторизации")
    public Response createOrderWithoutToken(CreateOrder order) {
        return given()
                .header("Content-type","application/json")
                .body(order)
                .when()
                .post(CREATE_ORDERS);
    }

    @Step("Получение списка ингредиентов")
    public Response getIngredients() {
        return given()
                .when()
                .get(GET_INGREDIENTS);
    }

    @Step("Получение заказов пользователя с авторизацией")
    public Response getOrders(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .when()
                .get(GET_ORDERS);
    }
    @Step("Получение заказов пользователя без авторизации")
    public Response getOrdersWithoutToken() {
        return given()
                .when()
                .get(GET_ORDERS);
    }
}
