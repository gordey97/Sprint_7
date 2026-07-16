package ru.yandex.practicum.scooter.data;

import ru.yandex.practicum.scooter.model.CourierLoginRequest;
import ru.yandex.practicum.scooter.model.CourierRequest;
import ru.yandex.practicum.scooter.model.OrderRequest;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class TestDataGenerator {

    public static final String BLACK = "BLACK";
    public static final String GREY = "GREY";

    private TestDataGenerator() {
    }

    public static CourierRequest newCourier() {
        String suffix = uniqueSuffix();
        return new CourierRequest(
                "courier-" + suffix,
                "password-" + suffix,
                "Gordey-" + suffix
        );
    }

    public static CourierLoginRequest credentialsFor(CourierRequest courier) {
        return new CourierLoginRequest(courier.getLogin(), courier.getPassword());
    }

    public static CourierLoginRequest nonExistingCourierCredentials() {
        String suffix = uniqueSuffix();
        return new CourierLoginRequest(
                "unknown-" + suffix,
                "unknown-password-" + suffix
        );
    }

    public static OrderRequest newOrder(List<String> colors) {
        String suffix = uniqueSuffix();
        return new OrderRequest(
                "Gordey",
                "Surkov",
                "Vilnius, Test street " + suffix,
                4,
                "+3706" + Integer.toUnsignedString(suffix.hashCode()),
                3,
                LocalDate.now().plusDays(3).toString(),
                "Sprint 7 order " + suffix,
                colors
        );
    }

    public static String uniqueSuffix() {
        return UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12);
    }
}
