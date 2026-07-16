package ru.yandex.practicum.scooter.client;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import ru.yandex.practicum.scooter.config.ApiConfig;

public abstract class BaseClient {

    private final RequestSpecification requestSpecification = new RequestSpecBuilder()
            .setBaseUri(ApiConfig.BASE_URI)
            .setBasePath(ApiConfig.API_BASE_PATH)
            .setContentType(ContentType.JSON)
            .setAccept(ContentType.JSON)
            .setConfig(RestAssuredConfig.config().httpClient(
                    HttpClientConfig.httpClientConfig()
                            .setParam("http.connection.timeout", ApiConfig.REQUEST_TIMEOUT_MS)
                            .setParam("http.socket.timeout", ApiConfig.REQUEST_TIMEOUT_MS)
            ))
            .build();

    protected RequestSpecification request() {
        return requestSpecification;
    }
}
