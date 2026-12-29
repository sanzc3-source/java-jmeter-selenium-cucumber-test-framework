package com.e2eautomation.api.client;

import com.e2eautomation.config.TestConfig;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

// All calls to the shop API live here, so steps never build requests themselves
public class ShopApiClient {

    // API_BASE_URL is set by Docker Compose; config.properties is used outside Docker
    private final String baseUrl = System.getenv("API_BASE_URL") != null ? System.getenv("API_BASE_URL") : TestConfig.apiBaseUrl();

    // Defaults shared by every request
    private RequestSpecification request() {
        return RestAssured.given().baseUri(baseUrl).accept(ContentType.JSON);
    }

    // GET without a login
    public Response get(String path) {
        return request().when().get(path);
    }

    // GET with a login token in the Authorization header
    public Response get(String path, String token) {
        return request().header("Authorization", "Bearer " + token).when().get(path);
    }

    // POST /users/login with an email and password
    public Response login(String email, String password) {
        return request().contentType(ContentType.JSON).body(Map.of("email", email, "password", password)).when().post("/users/login");
    }
}
