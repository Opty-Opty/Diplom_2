package ru.yandex.praktikum.client;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import ru.yandex.praktikum.config.ApiConfig;
import ru.yandex.praktikum.model.UserCredentials;
import ru.yandex.praktikum.model.UserRequest;

import static io.restassured.RestAssured.given;

public class UserClient extends BaseHttpClient {

    @Step("Регистрация нового пользователя")
    public ValidatableResponse createUser(UserRequest userRequest) {
        return given()
                .spec(getBaseSpec())
                .body(userRequest)
                .when()
                .post(ApiConfig.REGISTER_ENDPOINT)
                .then();
    }

    @Step("Авторизация пользователя")
    public ValidatableResponse loginUser(UserCredentials credentials) {
        return given()
                .spec(getBaseSpec())
                .body(credentials)
                .when()
                .post(ApiConfig.LOGIN_ENDPOINT)
                .then();
    }

    @Step("Удаление пользователя")
    public ValidatableResponse deleteUser(String accessToken) {
        return given()
                .spec(getAuthSpec(accessToken))
                .when()
                .delete(ApiConfig.USER_ENDPOINT)
                .then();
    }
}
