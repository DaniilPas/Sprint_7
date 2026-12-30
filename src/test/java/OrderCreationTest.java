import io.qameta.allure.Step;
import io.restassured.RestAssured;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

public class OrderCreationTest {

    private Integer track;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = Config.BASE_URI;
    }

    @AfterEach
    public void tearDown() {
        if (track != null) {
            cancelOrder(track);
        }
    }

    @Step("Отменить заказ")
    private void cancelOrder(Integer track) {
        given()
                .header("Content-type", "application/json")
                .body("{\"track\":" + track + "}")
                .when()
                .put("/api/v1/orders/cancel")
                .then()
                .statusCode(200);
    }

    static Stream<Arguments> orderColors() {
        return Stream.of(
                Arguments.of(List.of("BLACK")),
                Arguments.of(List.of("GREY")),
                Arguments.of(List.of("BLACK", "GREY")),
                Arguments.of(Collections.emptyList())
        );
    }

    @ParameterizedTest
    @MethodSource("orderColors")
    @DisplayName("Создание заказа")
    public void createOrder(List<String> colors) {
        Order order = new Order(
                "Naruto",
                "Uchiha",
                "Konoha, 142 apt.",
                "4",
                "+7 800 355 35 35",
                5,
                "2020-06-06",
                "Saske, come back to Konoha",
                colors
        );

        track = given()
                .header("Content-type", "application/json")
                .body(order)
                .when()
                .post("/api/v1/orders")
                .then()
                .statusCode(201)
                .body("track", notNullValue())
                .extract().path("track");
    }
}