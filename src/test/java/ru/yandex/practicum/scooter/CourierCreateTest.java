package ru.yandex.practicum.scooter;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;
import ru.yandex.practicum.scooter.client.CourierClient;
import ru.yandex.practicum.scooter.data.TestDataGenerator;
import ru.yandex.practicum.scooter.model.CourierRequest;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;

public class CourierCreateTest {

    private static final String NOT_ENOUGH_DATA_MESSAGE =
            "Недостаточно данных для создания учетной записи";

    private final CourierClient courierClient = new CourierClient();
    private CourierRequest createdCourier;
    private boolean courierWasCreated;

    @After
    public void deleteCreatedCourier() {
        if (!courierWasCreated || createdCourier == null) {
            return;
        }

        Response loginResponse = courierClient.loginCourier(
                TestDataGenerator.credentialsFor(createdCourier)
        );
        if (loginResponse.statusCode() == 200) {
            int courierId = loginResponse.path("id");
            courierClient.deleteCourier(courierId)
                    .then()
                    .statusCode(200)
                    .body("ok", equalTo(true));
        }
    }

    @Test
    @DisplayName("Курьера можно создать")
    @Description("Успешный запрос возвращает код 201 и ok: true")
    public void courierCanBeCreated() {
        createdCourier = TestDataGenerator.newCourier();

        Response response = courierClient.createCourier(createdCourier);
        courierWasCreated = response.statusCode() == 201;

        response.then()
                .statusCode(201)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Нельзя создать двух курьеров с одинаковым логином")
    public void duplicateCourierCannotBeCreated() {
        createdCourier = TestDataGenerator.newCourier();

        Response firstResponse = courierClient.createCourier(createdCourier);
        courierWasCreated = firstResponse.statusCode() == 201;
        firstResponse.then().statusCode(201);

        courierClient.createCourier(createdCourier)
                .then()
                .statusCode(409)
                .body("message", containsString("Этот логин уже используется"));
    }

    @Test
    @DisplayName("Нельзя создать курьера без логина")
    public void courierWithoutLoginCannotBeCreated() {
        CourierRequest courier = TestDataGenerator.newCourier();
        CourierRequest courierWithoutLogin = new CourierRequest(
                null,
                courier.getPassword(),
                courier.getFirstName()
        );

        courierClient.createCourier(courierWithoutLogin)
                .then()
                .statusCode(400)
                .body("message", equalTo(NOT_ENOUGH_DATA_MESSAGE));
    }

    @Test
    @DisplayName("Нельзя создать курьера без пароля")
    public void courierWithoutPasswordCannotBeCreated() {
        CourierRequest courier = TestDataGenerator.newCourier();
        CourierRequest courierWithoutPassword = new CourierRequest(
                courier.getLogin(),
                null,
                courier.getFirstName()
        );

        courierClient.createCourier(courierWithoutPassword)
                .then()
                .statusCode(400)
                .body("message", equalTo(NOT_ENOUGH_DATA_MESSAGE));
    }
}
