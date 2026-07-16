package ru.yandex.practicum.scooter;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.yandex.practicum.scooter.client.OrderClient;
import ru.yandex.practicum.scooter.data.TestDataGenerator;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;

public class OrderListTest {

    private final OrderClient orderClient = new OrderClient();
    private Integer track;

    @Before
    public void createOrder() {
        Response response = orderClient.createOrder(
                TestDataGenerator.newOrder(Collections.singletonList(TestDataGenerator.BLACK))
        );
        response.then().statusCode(201);
        track = response.path("track");
    }

    @After
    public void cancelOrder() {
        if (track != null) {
            orderClient.cancelOrder(track)
                    .then()
                    .statusCode(200)
                    .body("ok", equalTo(true));
        }
    }

    @Test
    @DisplayName("В ответе на запрос списка заказов возвращается массив orders")
    public void ordersListIsReturned() {
        orderClient.getOrders()
                .then()
                .statusCode(200)
                .body("orders", notNullValue())
                .body("orders", instanceOf(List.class));
    }
}
