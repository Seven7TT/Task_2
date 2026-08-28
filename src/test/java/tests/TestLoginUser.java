package tests;

import apiStellarBurgers.CreateUser;
import apiStellarBurgers.LoginUser;
import constant.Base;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import steps.User;

import java.security.PublicKey;
import java.util.UUID;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

public class TestLoginUser extends Base {

    private final User user = new User();
    private String email;
    private String password;
    private String name;

    @BeforeEach
    public void setUp() {
        email = "pablo" + UUID.randomUUID().toString().substring(0, 8) + "@yandex.ru";
        password = "12345";
        name = "Pablo";

        CreateUser createUser = new CreateUser(email, password, name);

        user.createUser(createUser)
                .then()
                .statusCode(200);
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
    @DisplayName("Авторизация под существующим пользователем")
    public void userLogin() {
        LoginUser loginUser = new LoginUser(email,password);

        user.loginUser(loginUser)
                .then()
                .statusCode(200)
                .and()
                .body("success", is(true));
    }

    @Test
    @DisplayName("Авторизация с неверным логином и паролем")
    public void userNoLogin() {
        LoginUser loginUser = new LoginUser("jdjdhd@yandex.ru","123" );

        user.loginUser(loginUser)
                .then()
                .statusCode(401)
                .and()
                .body("success", is(false))
                .body("message", equalTo("email or password are incorrect"))
        ;
    }

}
