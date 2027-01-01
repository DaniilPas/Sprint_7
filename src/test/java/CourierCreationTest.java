import io.qameta.allure.Step;
import io.restassured.RestAssured;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class CourierCreationTest {

    private String login;
    private String password;
    private String firstName;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = Config.BASE_URI;
        login = "courier_" + System.currentTimeMillis();
        password = "pass_" + System.currentTimeMillis();
        firstName = "TestName";
    }

    @AfterEach
    public void tearDown() {
        Integer courierId = loginAndGetId();
        if (courierId != null) {
            deleteCourier(courierId);
        }
    }

    @Step("Создать курьера")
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
    @DisplayName("Создание курьера")
    public void createCourierSuccess() {
        given()
                .header("Content-type", "application/json")
                .body("{\"login\":\"" + login + "\",\"password\":\"" + password + "\",\"firstName\":\"" + firstName + "\"}")
                .when()
                .post("/api/v1/courier")
                .then()
                .statusCode(201)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Создание двух одинаковых курьеров")
    public void createDuplicateCourier() {
        createCourier();

        given()
                .header("Content-type", "application/json")
                .body("{\"login\":\"" + login + "\",\"password\":\"otherPass\",\"firstName\":\"Other\"}")
                .when()
                .post("/api/v1/courier")
                .then()
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется"));
    }

    @Test
    @DisplayName("Создание курьера без login возвращает ошибку")
    public void createCourierWithoutLogin() {
        given()
                .header("Content-type", "application/json")
                .body("{\"password\":\"" + password + "\",\"firstName\":\"" + firstName + "\"}")
                .when()
                .post("/api/v1/courier")
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание курьера без password возвращает ошибку")
    public void createCourierWithoutPassword() {
        given()
                .header("Content-type", "application/json")
                .body("{\"login\":\"" + login + "\",\"firstName\":\"" + firstName + "\"}")
                .when()
                .post("/api/v1/courier")
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }
}