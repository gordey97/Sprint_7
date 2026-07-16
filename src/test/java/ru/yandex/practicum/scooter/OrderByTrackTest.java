package ru.yandex.practicum.scooter;

import io.qameta.allure.junit4.DisplayName;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.yandex.practicum.scooter.client.OrderClient;
import ru.yandex.practicum.scooter.config.ApiConfig;
import ru.yandex.practicum.scooter.data.TestDataGenerator;

import java.util.Collections;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class OrderByTrackTest {

    private final OrderClient orderClient = new OrderClient();
    private Integer track;

    @Before
    public void createOrder() {
        track = orderClient.createOrder(
                        TestDataGenerator.newOrder(Collections.singletonList(TestDataGenerator.GREY))
                )
                .then()
                .statusCode(201)
                .extract()
                .path("track");
    }

    @After
    public void cancelCreatedOrder() {
        if (track != null) {
            orderClient.cancelOrder(track)
                    .then()
                    .statusCode(200)
                    .body("ok", equalTo(true));
        }
    }

    @Test
    @DisplayName("Можно получить заказ по его трек-номеру")
    public void orderCanBeReceivedByTrack() {
        orderClient.getOrderByTrack(track)
                .then()
                .statusCode(200)
                .body("order", notNullValue())
                .body("order.track", equalTo(track));
    }

    @Test
    @DisplayName("Запрос заказа без трек-номера возвращает ошибку")
    public void orderCannotBeReceivedWithoutTrack() {
        orderClient.getOrderWithoutTrack()
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для поиска"));
    }

    @Test
    @DisplayName("Запрос заказа с несуществующим трек-номером возвращает ошибку")
    public void nonExistingOrderCannotBeReceived() {
        orderClient.getOrderByTrack(ApiConfig.NON_EXISTING_ID)
                .then()
                .statusCode(404)
                .body("message", equalTo("Заказ не найден"));
    }
}
