package com.e2eautomation.hooks;

import com.e2eautomation.api.client.ShopApiClient;
import com.e2eautomation.config.TestConfig;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.restassured.response.Response;

import static org.testng.Assert.assertEquals;

// Runs around API scenarios
public class ApiHooks {

    // One token per thread, so parallel scenarios do not share a login
    private static final ThreadLocal<String> TOKEN = new ThreadLocal<>();

    // Steps read the token from here
    public static String token() {
        return TOKEN.get();
    }

    // BEFORE: scenarios tagged @preauth start already logged in
    @Before(value = "@preauth", order = 1)
    public void logInFirst() {
        Response response = new ShopApiClient().login(TestConfig.getProperty("shop.customer.email"), TestConfig.getProperty("shop.customer.password"));
        assertEquals(response.getStatusCode(), 200, "Pre-authorization login failed. Is the shop running?");
        TOKEN.set(response.jsonPath().getString("access_token"));
    }

    // AFTER: forget the token so the next scenario starts clean
    @After("@api or @preauth")
    public void forgetLogin() {
        TOKEN.remove();
    }
}
