package ru.yandex.practicum.scooter;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.yandex.practicum.scooter.client.CourierClient;
import ru.yandex.practicum.scooter.client.OrderClient;
import ru.yandex.practicum.scooter.config.ApiConfig;
import ru.yandex.practicum.scooter.data.TestDataGenerator;
import ru.yandex.practicum.scooter.model.CourierRequest;

import java.util.Collections;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;

public class OrderAcceptTest {

    private final CourierClient courierClient = new CourierClient();
    private final OrderClient orderClient = new OrderClient();

    private Integer courierId;
    private Integer track;
    private Integer orderId;
    private boolean orderWasAccepted;

    @Before
    public void prepareCourierAndOrder() {
        CourierRequest courier = TestDataGenerator.newCourier();
        courierClient.createCourier(courier)
                .then()
                .statusCode(201);

        courierId = courierClient.loginCourier(TestDataGenerator.credentialsFor(courier))
                .then()
                .statusCode(200)
                .extract()
                .path("id");

        track = orderClient.createOrder(
                        TestDataGenerator.newOrder(Collections.singletonList(TestDataGenerator.BLACK))
                )
                .then()
                .statusCode(201)
                .extract()
                .path("track");

        orderId = orderClient.getOrderByTrack(track)
                .then()
                .statusCode(200)
                .extract()
                .path("order.id");
    }

    @After
    public void cleanUpTestData() {
        try {
            if (track != null && orderId != null) {
                if (orderWasAccepted) {
                    orderClient.finishOrder(orderId);
                } else {
                    orderClient.cancelOrder(track);
                }
            }
        } finally {
            if (courierId != null) {
                courierClient.deleteCourier(courierId)
                        .then()
                        .statusCode(200)
                        .body("ok", equalTo(true));
            }
        }
    }

    @Test
    @DisplayName("Курьер может принять заказ")
    public void orderCanBeAccepted() {
        Response response = orderClient.acceptOrder(orderId, courierId);
        orderWasAccepted = response.statusCode() == 200;

        response.then()
                .statusCode(200)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Нельзя принять заказ без id курьера")
    public void orderCannotBeAcceptedWithoutCourierId() {
        orderClient.acceptOrderWithoutCourierId(orderId)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для поиска"));
    }

    @Test
    @DisplayName("Нельзя принять заказ с несуществующим id курьера")
    public void orderCannotBeAcceptedByNonExistingCourier() {
        orderClient.acceptOrder(orderId, ApiConfig.NON_EXISTING_ID)
                .then()
                .statusCode(404)
                .body("message", containsString("Курьера с таким id не существует"));
    }

    @Test
    @DisplayName("Нельзя принять заказ без номера заказа")
    public void orderCannotBeAcceptedWithoutOrderId() {
        orderClient.acceptOrderWithoutOrderId(courierId)
                .then()
                .statusCode(404)
                .body("message", equalTo("Not Found."));
    }

    @Test
    @DisplayName("Нельзя принять заказ с несуществующим номером")
    public void nonExistingOrderCannotBeAccepted() {
        orderClient.acceptOrder(ApiConfig.NON_EXISTING_ID, courierId)
                .then()
                .statusCode(404)
                .body("message", containsString("Заказа с таким id не существует"));
    }
}
