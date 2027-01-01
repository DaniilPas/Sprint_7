import io.qameta.allure.Step;
import io.restassured.RestAssured;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class CourierLoginTest {

    private String login;
    private String password;
    private String firstName;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = Config.BASE_URI;
        login = "courier_" + System.currentTimeMillis();
        password = "pass_" + System.currentTimeMillis();
        firstName = "TestName";
        createCourier();
    }

    @AfterEach
    public void tearDown() {
        Integer courierId = loginAndGetId();
        if (courierId != null) {
            deleteCourier(courierId);
        }
    }

    @Step("Создать курьера для теста")
    private void createCourier() {
        given()
                .header("Content-type", "application/json")
                .body("{\"login\":\"" + login + "\",\"password\":\"" + password + "\",\"firstName\":\"" + firstName + "\"}")
                .when()
                .post("/api/v1/courier")
                .then()
                .statusCode(201);
    }

    @Step("Получить id курьера через логин")
    private Integer loginAndGetId() {
        return given()
                .header("Content-type", "application/json")
                .body("{\"login\":\"" + login + "\",\"password\":\"" + password + "\"}")
                .when()
                .post("/api/v1/courier/login")
                .then()
                .extract().path("id");
    }

    @Step("Удалить курьера")
    private void deleteCourier(Integer courierId) {
        given()
                .delete("/api/v1/courier/" + courierId)
                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("Авторизация курьера в системе")
    public void authCourierSuccess() {
        given()
                .header("Content-type", "application/json")
                .body("{\"login\":\"" + login + "\",\"password\":\"" + password + "\"}")
                .when()
                .post("/api/v1/courier/login")
                .then()
                .statusCode(200)
                .body("id", notNullValue());
    }

    @Test
    @DisplayName("Авторизация без логина")
    public void authWithoutLogin() {
        given()
                .header("Content-type", "application/json")
                .body("{\"password\":\"" + password + "\"}")
                .when()
                .post("/api/v1/courier/login")
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Авторизация без пароля")
    public void authWithoutPassword() {
        given()
                .header("Content-type", "application/json")
                .body("{\"login\":\"" + login + "\"}")
                .when()
                .post("/api/v1/courier/login")
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Авторизация с неверным паролем")
    public void authWithWrongPassword() {
        given()
                .header("Content-type", "application/json")
                .body("{\"login\":\"" + login + "\",\"password\":\"wrongPassword\"}")
                .when()
                .post("/api/v1/courier/login")
                .then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Авторизация под несуществующим пользователем")
    public void authWithNonExistentUser() {
        given()
                .header("Content-type", "application/json")
                .body("{\"login\":\"nonExistentLogin_" + System.currentTimeMillis() + "\",\"password\":\"somePass\"}")
                .when()
                .post("/api/v1/courier/login")
                .then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }
}