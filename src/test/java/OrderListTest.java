import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;

public class OrderListTest {

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = Config.BASE_URI;
    }

    @Step("Получить список заказов")
    private Response getOrders() {
        return given()
                .queryParam("limit", 5)
                .queryParam("page", 0)
                .when()
                .get("/api/v1/orders");
    }

    @Test
    @DisplayName("Получение списка заказов")
    public void getOrdersList() {
        getOrders()
                .then()
                .statusCode(200)
                .body("orders", notNullValue())
                .body("orders", instanceOf(java.util.List.class));
    }
}