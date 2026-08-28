package tests;

import apiStellarBurgers.CreateUser;
import apiStellarBurgers.LoginUser;
import apiStellarBurgers.UpdateUser;
import constant.Base;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import steps.User;

import java.util.UUID;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

public class TestUpdateUser extends Base {

    private final User user = new User();
    private String email;
    private String password;
    private String name;
    private String accessToken;
    private boolean userWasCreated = false;

    @BeforeEach
    public void setUp() {
        email = "pablo" + UUID.randomUUID().toString().substring(0, 8) + "@yandex.ru";
        password = "12345";
        name = "Pablo";
        accessToken = null;
        userWasCreated =false;

        CreateUser createUser = new CreateUser(email, password, name);
        Response createResponse = user.createUser(createUser);

        createResponse.then().statusCode(200);

        accessToken = createResponse.jsonPath().getString("accessToken");

        userWasCreated = true;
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
    @DisplayName("Изменения email пользователя с авторизацией")
    public void updateUserEmailWithToken() {

        String newEmail = "alehandro" + UUID.randomUUID().toString().substring(0, 8) + "@yandex.ru";

        UpdateUser updateUser = new UpdateUser(newEmail, name);

        Response response = user.updateUser(updateUser, accessToken);
        response.then().statusCode(200)
                .body("success", is(true))
                .body("user.email", equalTo(newEmail.toLowerCase()))
                .body("user.name", equalTo(name));
    }

    @Test
    @DisplayName("Изменения name пользователя с авторизацией")
    public void updateUserNameWithToken() {

        String newName = "alehandro";

        UpdateUser updateUser = new UpdateUser(email, newName);

        Response response = user.updateUser(updateUser, accessToken);
        response.then().statusCode(200)
                .body("success", is(true))
                .body("user.email", equalTo(email))
                .body("user.name", equalTo(newName));
    }

    @Test
    @DisplayName("Изменения данных пользователя без авторизации")
    public void updateUserEmailWithoutToken() {

        String newEmail = "alehandro" + UUID.randomUUID().toString().substring(0, 8) + "@yandex.ru";

        UpdateUser updateUser = new UpdateUser(newEmail, name);

        Response response = user.updateUserWithoutToken(updateUser);
        response.then().statusCode(401)
                .body("success", is(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Test
    @DisplayName("Изменения name пользователя без авторизации")
    public void updateUserNameWithoutToken() {

        String newName = "alehandro";

        UpdateUser updateUser = new UpdateUser(email, newName);

        Response response = user.updateUserWithoutToken(updateUser);
        response.then().statusCode(401)
                .body("success", is(false))
                .body("message", equalTo("You should be authorised"));
    }
}
