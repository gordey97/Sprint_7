package ru.yandex.practicum.scooter;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import ru.yandex.practicum.scooter.client.OrderClient;
import ru.yandex.practicum.scooter.data.TestDataGenerator;
import ru.yandex.practicum.scooter.model.OrderRequest;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@RunWith(Parameterized.class)
public class OrderCreateTest {

    private final OrderClient orderClient = new OrderClient();
    private final List<String> colors;
    private Integer track;

    public OrderCreateTest(String caseName, List<String> colors) {
        this.colors = colors;
    }

    @Parameterized.Parameters(name = "{0}")
    public static Collection<Object[]> colorData() {
        return Arrays.asList(new Object[][]{
                {"Только BLACK", Collections.singletonList(TestDataGenerator.BLACK)},
                {"Только GREY", Collections.singletonList(TestDataGenerator.GREY)},
                {"BLACK и GREY", Arrays.asList(TestDataGenerator.BLACK, TestDataGenerator.GREY)},
                {"Цвет не указан", null}
        });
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
    @DisplayName("Создание заказа с разными вариантами цвета")
    public void orderCanBeCreatedWithSelectedColors() {
        OrderRequest order = TestDataGenerator.newOrder(colors);

        Response response = orderClient.createOrder(order);
        if (response.statusCode() == 201) {
            track = response.path("track");
        }

        response.then()
                .statusCode(201)
                .body("track", notNullValue());
    }
}
