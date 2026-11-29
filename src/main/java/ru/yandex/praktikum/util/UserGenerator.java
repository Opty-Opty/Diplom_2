package ru.yandex.praktikum.util;

import com.github.javafaker.Faker;
import ru.yandex.praktikum.model.UserRequest;

public class UserGenerator {
    private static final Faker FAKER = new Faker();

    public static UserRequest getRandomUser() {
        String email = FAKER.internet().safeEmailAddress();
        String password = FAKER.internet().password(8, 16);
        String name = FAKER.name().firstName();
        return new UserRequest(email, password, name);
    }
}
