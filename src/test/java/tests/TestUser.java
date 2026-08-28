package tests;

import apiStellarBurgers.CreateUser;
import apiStellarBurgers.LoginUser;
import constant.Base;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.codehaus.groovy.ast.stmt.BreakStatement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import steps.User;

import java.net.URL;
import java.util.UUID;

import static constant.Url.BASE_URL;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

public class TestUser extends Base {

    private final User user = new User();
    private String email;
    private String password;
    private String name;
    private boolean userWasCreated = false;

    @BeforeEach
    public void setUp() {
        email = "pablo" + UUID.randomUUID().toString().substring(0, 8) + "@yandex.ru";
        password = "12345";
        name = "Pablo";
        userWasCreated = false;
    }

    @AfterEach
    public void tearDown() {
        if (!userWasCreated) {
            return;
        }
        Response loginResponse = user.loginUser(new LoginUser(email, password));

        if (loginResponse.statusCode() == 200) {
            String accessToken = loginResponse.jsonPath().getString("accessToken");
            user.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Создание пользователя")
    public void createNewUser() {
        CreateUser createUser = new CreateUser(email, password, name);
        Response response = user.createUser(createUser);
        userWasCreated = response.statusCode() == 200;
        response.then().statusCode(200)
                .body("success", is(true))
                .body("user.email", equalTo(createUser.getEmail()));
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован")
    public void notCreateTwoUser() {
        CreateUser createUser = new CreateUser(email, password, name);
        user.createUser(createUser)
                .then().statusCode(200)
                .body("success", is(true))
                .body("user.email", equalTo(createUser.getEmail()));

        Response secondResponse = user.createUser(createUser);

        secondResponse.then()
                .assertThat()
                .statusCode(403)
                .and()
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Создание пользователя без email")
    public void cannotCreateUserWithoutName() {
        CreateUser createUser = new CreateUser(null, password, name);
        Response response = user.createUser(createUser);
        userWasCreated = response.statusCode() == 200;
        response.then().statusCode(403)
                .and()
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без email")
    public void cannotCreateUserWithoutPassword() {
        CreateUser createUser = new CreateUser(email, null, name);
        Response response = user.createUser(createUser);
        userWasCreated = response.statusCode() == 200;
        response.then().statusCode(403)
                .and()
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без email")
    public void cannotCreateUserWithoutEmail() {
        CreateUser createUser = new CreateUser(email, password, null);
        Response response = user.createUser(createUser);
        userWasCreated = response.statusCode() == 200;
        response.then().statusCode(403)
                .and()
                .body("message", equalTo("Email, password and name are required fields"));
    }
}
