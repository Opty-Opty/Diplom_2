package ru.yandex.praktikum;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.yandex.praktikum.client.UserClient;
import ru.yandex.praktikum.model.UserRequest;
import ru.yandex.praktikum.util.UserGenerator;

import static org.apache.http.HttpStatus.SC_FORBIDDEN;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class UserCreateTest {

    private UserClient userClient;
    private UserRequest user;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        user = UserGenerator.getRandomUser();
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    public void createUniqueUserReturnsSuccess() {
        ValidatableResponse response = userClient.createUser(user);
        accessToken = response.extract().path("accessToken");

        response.statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue())
                .body("user.email", equalTo(user.getEmail().toLowerCase()))
                .body("user.name", equalTo(user.getName()));
    }

    @Test
    @DisplayName("Создание уже зарегистрированного пользователя возвращает 403 Forbidden")
    public void createDuplicateUserReturnsForbidden() {
        ValidatableResponse firstResponse = userClient.createUser(user);
        accessToken = firstResponse.extract().path("accessToken");

        ValidatableResponse duplicateResponse = userClient.createUser(user);
        duplicateResponse.statusCode(SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Создание пользователя без заполнения поля email возвращает 403 Forbidden")
    public void createUserWithoutEmailReturnsForbidden() {
        user.setEmail(null);
        userClient.createUser(user)
                .statusCode(SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без заполнения поля password возвращает 403 Forbidden")
    public void createUserWithoutPasswordReturnsForbidden() {
        user.setPassword(null);
        userClient.createUser(user)
                .statusCode(SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без заполнения поля name возвращает 403 Forbidden")
    public void createUserWithoutNameReturnsForbidden() {
        user.setName(null);
        userClient.createUser(user)
                .statusCode(SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }
}
