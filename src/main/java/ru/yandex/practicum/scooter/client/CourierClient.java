package ru.yandex.practicum.scooter.client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import ru.yandex.practicum.scooter.config.ApiConfig;
import ru.yandex.practicum.scooter.model.CourierLoginRequest;
import ru.yandex.practicum.scooter.model.CourierRequest;

import static io.restassured.RestAssured.given;

public class CourierClient extends BaseClient {

    @Step("Отправить запрос на создание курьера")
    public Response createCourier(CourierRequest courier) {
        return given()
                .spec(request())
                .body(courier)
                .when()
                .post(ApiConfig.COURIER);
    }

    @Step("Отправить запрос на авторизацию курьера")
    public Response loginCourier(CourierLoginRequest credentials) {
        return given()
                .spec(request())
                .body(credentials)
                .when()
                .post(ApiConfig.COURIER_LOGIN);
    }

    @Step("Удалить курьера с id {courierId}")
    public Response deleteCourier(int courierId) {
        return given()
                .spec(request())
                .pathParam("id", courierId)
                .when()
                .delete(ApiConfig.COURIER_BY_ID);
    }

    @Step("Отправить запрос на удаление курьера без id")
    public Response deleteCourierWithoutId() {
        return given()
                .spec(request())
                .when()
                .delete(ApiConfig.COURIER);
    }
}
