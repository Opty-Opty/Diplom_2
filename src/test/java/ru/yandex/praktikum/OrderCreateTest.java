package ru.yandex.praktikum;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.yandex.praktikum.client.OrderClient;
import ru.yandex.praktikum.client.UserClient;
import ru.yandex.praktikum.model.Ingredient;
import ru.yandex.praktikum.model.OrderRequest;
import ru.yandex.praktikum.model.UserRequest;
import ru.yandex.praktikum.util.UserGenerator;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class OrderCreateTest {

    private UserClient userClient;
    private OrderClient orderClient;
    private String accessToken;
    private List<String> validIngredientIds;

    @Before
    public void setUp() {
        userClient = new UserClient();
        orderClient = new OrderClient();

        UserRequest user = UserGenerator.getRandomUser();
        ValidatableResponse registerResponse = userClient.createUser(user);
        accessToken = registerResponse.extract().path("accessToken");

        List<Ingredient> ingredients = orderClient.getIngredients().getData();
        validIngredientIds = ingredients.stream()
                .limit(2)
                .map(Ingredient::getId)
                .collect(Collectors.toList());
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и ингредиентами")
    public void createOrderWithAuthAndIngredientsReturnsSuccess() {
        OrderRequest orderRequest = new OrderRequest(validIngredientIds);

        orderClient.createOrderWithAuth(orderRequest, accessToken)
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без авторизации с ингредиентами")
    public void createOrderWithoutAuthAndWithIngredientsReturnsSuccess() {
        OrderRequest orderRequest = new OrderRequest(validIngredientIds);

        orderClient.createOrderWithoutAuth(orderRequest)
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа с авторизацией без ингредиентов возвращает 400 Bad Request")
    public void createOrderWithAuthWithoutIngredientsReturnsBadRequest() {
        OrderRequest orderRequest = new OrderRequest(Collections.emptyList());

        orderClient.createOrderWithAuth(orderRequest, accessToken)
                .statusCode(SC_BAD_REQUEST)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа без авторизации и без ингредиентов возвращает 400 Bad Request")
    public void createOrderWithoutAuthAndWithoutIngredientsReturnsBadRequest() {
        OrderRequest orderRequest = new OrderRequest(Collections.emptyList());

        orderClient.createOrderWithoutAuth(orderRequest)
                .statusCode(SC_BAD_REQUEST)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов возвращает 500 Internal Server Error")
    public void createOrderWithInvalidIngredientHashReturnsServerError() {
        OrderRequest orderRequest = new OrderRequest(Arrays.asList("invalid_hash_12345", "wrong_id_67890"));

        orderClient.createOrderWithAuth(orderRequest, accessToken)
                .statusCode(SC_INTERNAL_SERVER_ERROR);
    }
}
