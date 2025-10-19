package org.rest;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.withArgs;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@DisplayName("API-тесты для /api/food")
public class FoodApiTest {

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "http://localhost:8080";
    }

    @Test
    @DisplayName("Проверка: API возвращает список еды (200 OK)")
    void shouldReturnListOfFood() {
        given()
                .when()
                .get("/api/food")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body(notNullValue())
                .body("size()", greaterThan(0));
    }

    @ParameterizedTest(name = "Проверка свойств продукта: {0}")
    @CsvSource({
            "Яблоко, FRUIT, false",
            "Капуста, VEGETABLE, false",
            "Apple, FRUIT, false",
            "Carrot, VEGETABLE, false"
    })
    @DisplayName("Проверка свойств конкретных продуктов")
    void shouldValidateFoodProperties(String name, String type, boolean exotic) {
        given()
                .when()
                .get("/api/food")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("find { it.name == '%s' }.type", withArgs(name), equalTo(type))
                .body("find { it.name == '%s' }.exotic", withArgs(name), equalTo(exotic));
    }

    @Test
    @DisplayName("Проверка структуры всех элементов в ответе")
    void shouldValidateStructureOfAllItems() {
        JsonPath response = given()
                .when()
                .get("/api/food")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .extract()
                .jsonPath();

        List<Map<String, Object>> foods = response.getList("$");

        assertThat("Список еды не должен быть пустым", foods, is(not(empty())));

        for (Map<String, Object> item : foods) {
            assertThat("Каждый элемент должен содержать 'name'", item, hasKey("name"));
            assertThat("Каждый элемент должен содержать 'type'", item, hasKey("type"));
            assertThat("Каждый элемент должен содержать 'exotic'", item, hasKey("exotic"));

            assertThat("'name' должен быть строкой", item.get("name"), instanceOf(String.class));
            assertThat("'type' должен быть строкой", item.get("type"), instanceOf(String.class));
            assertThat("'exotic' должен быть булевым", item.get("exotic"), instanceOf(Boolean.class));
        }
    }
}
