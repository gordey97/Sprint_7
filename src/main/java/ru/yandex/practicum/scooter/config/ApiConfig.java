package ru.yandex.practicum.scooter.config;

public final class ApiConfig {

    public static final String BASE_URI = "https://qa-scooter.praktikum-services.ru";

    public static final String API_BASE_PATH = "/api/v1";

    public static final String COURIER = "/courier";
    public static final String COURIER_LOGIN = "/courier/login";
    public static final String COURIER_BY_ID = "/courier/{id}";

    public static final String ORDERS = "/orders";
    public static final String ORDER_BY_TRACK = "/orders/track";
    public static final String ACCEPT_ORDER = "/orders/accept/{id}";
    public static final String ACCEPT_ORDER_WITHOUT_ID = "/orders/accept";
    public static final String CANCEL_ORDER = "/orders/cancel";
    public static final String FINISH_ORDER = "/orders/finish/{id}";

    public static final int REQUEST_TIMEOUT_MS = 120_000;
    public static final int NON_EXISTING_ID = 2_000_000_000;

    private ApiConfig() {
    }
}
