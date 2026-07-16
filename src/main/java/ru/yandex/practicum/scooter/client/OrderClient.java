package ru.yandex.practicum.scooter.client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import ru.yandex.practicum.scooter.config.ApiConfig;
import ru.yandex.practicum.scooter.model.OrderRequest;

import static io.restassured.RestAssured.given;

public class OrderClient extends BaseClient {

    @Step("Отправить запрос на создание заказа")
    public Response createOrder(OrderRequest order) {
        return given()
                .spec(request())
                .body(order)
                .when()
                .post(ApiConfig.ORDERS);
    }

    @Step("Получить список заказов")
    public Response getOrders() {
        return given()
                .spec(request())
                .when()
                .get(ApiConfig.ORDERS);
    }

    @Step("Получить заказ по трек-номеру {track}")
    public Response getOrderByTrack(int track) {
        return given()
                .spec(request())
                .queryParam("t", track)
                .when()
                .get(ApiConfig.ORDER_BY_TRACK);
    }

    @Step("Получить заказ без передачи трек-номера")
    public Response getOrderWithoutTrack() {
        return given()
                .spec(request())
                .when()
                .get(ApiConfig.ORDER_BY_TRACK);
    }

    @Step("Принять заказ {orderId} курьером {courierId}")
    public Response acceptOrder(int orderId, int courierId) {
        return given()
                .spec(request())
                .pathParam("id", orderId)
                .queryParam("courierId", courierId)
                .when()
                .put(ApiConfig.ACCEPT_ORDER);
    }

    @Step("Принять заказ {orderId} без передачи id курьера")
    public Response acceptOrderWithoutCourierId(int orderId) {
        return given()
                .spec(request())
                .pathParam("id", orderId)
                .when()
                .put(ApiConfig.ACCEPT_ORDER);
    }

    @Step("Принять заказ без передачи номера заказа")
    public Response acceptOrderWithoutOrderId(int courierId) {
        return given()
                .spec(request())
                .queryParam("courierId", courierId)
                .when()
                .put(ApiConfig.ACCEPT_ORDER_WITHOUT_ID);
    }

    @Step("Отменить заказ с трек-номером {track}")
    public Response cancelOrder(int track) {
        return given()
                .spec(request())
                .queryParam("track", track)
                .when()
                .put(ApiConfig.CANCEL_ORDER);
    }

    @Step("Завершить заказ с id {orderId}")
    public Response finishOrder(int orderId) {
        return given()
                .spec(request())
                .pathParam("id", orderId)
                .when()
                .put(ApiConfig.FINISH_ORDER);
    }
}
