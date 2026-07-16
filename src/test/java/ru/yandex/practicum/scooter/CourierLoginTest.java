package ru.yandex.practicum.scooter;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.yandex.practicum.scooter.client.CourierClient;
import ru.yandex.practicum.scooter.data.TestDataGenerator;
import ru.yandex.practicum.scooter.model.CourierLoginRequest;
import ru.yandex.practicum.scooter.model.CourierRequest;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class CourierLoginTest {

    private static final String NOT_ENOUGH_DATA_MESSAGE = "Недостаточно данных для входа";
    private static final String ACCOUNT_NOT_FOUND_MESSAGE = "Учетная запись не найдена";

    private final CourierClient courierClient = new CourierClient();
    private CourierRequest courier;
    private boolean courierWasCreated;

    @Before
    public void createCourier() {
        courier = TestDataGenerator.newCourier();
        Response response = courierClient.createCourier(courier);
        courierWasCreated = response.statusCode() == 201;
        response.then()
                .statusCode(201)
                .body("ok", equalTo(true));
    }

    @After
    public void deleteCourier() {
        if (!courierWasCreated) {
            return;
        }

        Response loginResponse = courierClient.loginCourier(
                TestDataGenerator.credentialsFor(courier)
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
    @DisplayName("Курьер может авторизоваться")
    public void courierCanLogin() {
        courierClient.loginCourier(TestDataGenerator.credentialsFor(courier))
                .then()
                .statusCode(200)
                .body("id", notNullValue());
    }

    @Test
    @DisplayName("Для авторизации нужно передать логин")
    public void courierCannotLoginWithoutLogin() {
        CourierLoginRequest credentials = new CourierLoginRequest(null, courier.getPassword());

        courierClient.loginCourier(credentials)
                .then()
                .statusCode(400)
                .body("message", equalTo(NOT_ENOUGH_DATA_MESSAGE));
    }

    @Test
    @DisplayName("Для авторизации нужно передать пароль")
    public void courierCannotLoginWithoutPassword() {
        CourierLoginRequest credentials = new CourierLoginRequest(courier.getLogin(), null);

        courierClient.loginCourier(credentials)
                .then()
                .statusCode(400)
                .body("message", equalTo(NOT_ENOUGH_DATA_MESSAGE));
    }

    @Test
    @DisplayName("Нельзя авторизоваться с неправильным логином")
    public void courierCannotLoginWithWrongLogin() {
        CourierLoginRequest credentials = new CourierLoginRequest(
                courier.getLogin() + "-wrong",
                courier.getPassword()
        );

        courierClient.loginCourier(credentials)
                .then()
                .statusCode(404)
                .body("message", equalTo(ACCOUNT_NOT_FOUND_MESSAGE));
    }

    @Test
    @DisplayName("Нельзя авторизоваться с неправильным паролем")
    public void courierCannotLoginWithWrongPassword() {
        CourierLoginRequest credentials = new CourierLoginRequest(
                courier.getLogin(),
                courier.getPassword() + "-wrong"
        );

        courierClient.loginCourier(credentials)
                .then()
                .statusCode(404)
                .body("message", equalTo(ACCOUNT_NOT_FOUND_MESSAGE));
    }

    @Test
    @DisplayName("Несуществующий курьер не может авторизоваться")
    public void nonExistingCourierCannotLogin() {
        courierClient.loginCourier(TestDataGenerator.nonExistingCourierCredentials())
                .then()
                .statusCode(404)
                .body("message", equalTo(ACCOUNT_NOT_FOUND_MESSAGE));
    }
}
