package com.e2eautomation.api.steps;

import com.e2eautomation.api.client.ShopApiClient;
import com.e2eautomation.config.TestConfig;
import com.e2eautomation.hooks.ApiHooks;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

// The code behind each line of shop-api.feature
public class ApiSteps {

    private final ShopApiClient client = new ShopApiClient();
    private Response response;

    @When("I request {string} without logging in")
    public void requestWithoutLogin(String path) {
        response = client.get(path);
    }

    @When("I request {string} with my login")
    public void requestWithLogin(String path) {
        assertNotNull(ApiHooks.token(), "No token. Is the scenario tagged @preauth?");
        response = client.get(path, ApiHooks.token());
    }

    @When("I log in with an unknown account")
    public void logInWithUnknownAccount() {
        response = client.login("nobody@example.com", "not-a-real-one");
    }

    @Then("the response status is {int}")
    public void checkStatus(int expected) {
        assertEquals(response.getStatusCode(), expected, "Wrong status. Body: " + response.asString());
    }

    @Then("the {string} header contains {string}")
    public void checkHeader(String name, String expected) {
        String actual = response.getHeader(name);
        assertNotNull(actual, "Missing header: " + name);
        assertTrue(actual.contains(expected), name + " was: " + actual);
    }

    @Then("the product list is not empty")
    public void checkProducts() {
        List<Object> products = response.jsonPath().getList("data");
        assertNotNull(products, "No data list in the response");
        assertFalse(products.isEmpty(), "The product list is empty");
    }

    @Then("the response has no access token")
    public void checkNoToken() {
        assertNull(response.jsonPath().getString("access_token"), "A failed login must not return a token");
    }

    @Then("the profile belongs to the demo customer")
    public void checkProfile() {
        assertEquals(response.jsonPath().getString("email"), TestConfig.getProperty("shop.customer.email"));
    }
}
