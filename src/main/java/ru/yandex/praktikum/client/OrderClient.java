package ru.yandex.praktikum.client;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import ru.yandex.praktikum.config.ApiConfig;
import ru.yandex.praktikum.model.IngredientsResponse;
import ru.yandex.praktikum.model.OrderRequest;

import static io.restassured.RestAssured.given;

public class OrderClient extends BaseHttpClient {

    @Step("Получение списка доступных ингредиентов")
    public IngredientsResponse getIngredients() {
        return given()
                .spec(getBaseSpec())
                .when()
                .get(ApiConfig.INGREDIENTS_ENDPOINT)
                .then()
                .statusCode(200)
                .extract()
                .as(IngredientsResponse.class);
    }

    @Step("Создание заказа с авторизацией")
    public ValidatableResponse createOrderWithAuth(OrderRequest orderRequest, String accessToken) {
        return given()
                .spec(getAuthSpec(accessToken))
                .body(orderRequest)
                .when()
                .post(ApiConfig.ORDERS_ENDPOINT)
                .then();
    }

    @Step("Создание заказа без авторизации")
    public ValidatableResponse createOrderWithoutAuth(OrderRequest orderRequest) {
        return given()
                .spec(getBaseSpec())
                .body(orderRequest)
                .when()
                .post(ApiConfig.ORDERS_ENDPOINT)
                .then();
    }
}
