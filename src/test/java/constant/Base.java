package constant;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;

import static constant.Url.BASE_URL;

public class Base {

    @BeforeAll
    public static void setUpBase() {
        RestAssured.baseURI = BASE_URL;
    }
}
