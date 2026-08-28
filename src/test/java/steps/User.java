package steps;

import apiStellarBurgers.CreateUser;
import apiStellarBurgers.LoginUser;
import apiStellarBurgers.UpdateUser;
import constant.Endpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static constant.Endpoints.*;
import static io.restassured.RestAssured.given;

public class User {

    @Step("Создание курьера")
    public Response createUser(CreateUser createUser) {
        return given()
                .header("Content-type", "application/json")
                .body(createUser)
                .when()
                .post(CREATE_USER);
    }

    @Step("Авторизация пользователя")
    public Response loginUser(LoginUser loginUser) {
        return given()
                .header("Content-type", "application/json")
                .body(loginUser)
                .when()
                .post(LOGIN_USER);
    }

    @Step("Обновление данных пользователя c токеном")
    public Response updateUser(UpdateUser updateUser, String accessToken) {
        return given()
                .header("Content-type", "application/json")
                .header("Authorization", accessToken)
                .body(updateUser)
                .patch(UPDATE_USER);
    }

    @Step("Обновление данных пользователя без токеноа")
    public Response updateUserWithoutToken(UpdateUser updateUser) {
        return given()
                .header("Content-type", "application/json")
                .body(updateUser)
                .patch(UPDATE_USER);
    }

    @Step("Удаление пользователя")
    public Response deleteUser(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .delete(DELETE_USER);
    }

}
