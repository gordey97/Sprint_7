package ru.yandex.practicum.scooter;

import io.qameta.allure.junit4.DisplayName;
import org.junit.After;
import org.junit.Test;
import ru.yandex.practicum.scooter.client.CourierClient;
import ru.yandex.practicum.scooter.config.ApiConfig;
import ru.yandex.practicum.scooter.data.TestDataGenerator;
import ru.yandex.practicum.scooter.model.CourierRequest;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;

public class CourierDeleteTest {

    private final CourierClient courierClient = new CourierClient();
    private Integer courierId;

    @After
    public void deleteCourierIfTestDidNotDeleteIt() {
        if (courierId != null) {
            courierClient.deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Курьера можно удалить")
    public void courierCanBeDeleted() {
        CourierRequest courier = TestDataGenerator.newCourier();
        courierClient.createCourier(courier)
                .then()
                .statusCode(201)
                .body("ok", equalTo(true));

        courierId = courierClient.loginCourier(TestDataGenerator.credentialsFor(courier))
                .then()
                .statusCode(200)
                .extract()
                .path("id");

        courierClient.deleteCourier(courierId)
                .then()
                .statusCode(200)
                .body("ok", equalTo(true));
        courierId = null;
    }

    @Test
    @DisplayName("Запрос на удаление курьера без id возвращает ошибку")
    public void courierCannotBeDeletedWithoutId() {
        courierClient.deleteCourierWithoutId()
                .then()
                .statusCode(404)
                .body("message", equalTo("Not Found."));
    }

    @Test
    @DisplayName("Запрос на удаление несуществующего курьера возвращает ошибку")
    public void nonExistingCourierCannotBeDeleted() {
        courierClient.deleteCourier(ApiConfig.NON_EXISTING_ID)
                .then()
                .statusCode(404)
                .body("message", containsString("Курьера с таким id нет"));
    }
}
