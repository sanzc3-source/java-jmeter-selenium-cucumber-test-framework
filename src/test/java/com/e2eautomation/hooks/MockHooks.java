package com.e2eautomation.hooks;

import com.e2eautomation.core.DriverProvider;
import com.e2eautomation.core.SessionInjector;
import com.github.tomakehurst.wiremock.WireMockServer;
import io.cucumber.java.After;
import io.cucumber.java.Before;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.options;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

// Starts and stops the fake payment service around @mock scenarios
public class MockHooks {

    public static final String PAYMENT_PATH = "/payment/check";

    private static final ThreadLocal<WireMockServer> SERVER = new ThreadLocal<>();

    // Steps add replies and check calls through this
    public static WireMockServer server() {
        return SERVER.get();
    }

    // BEFORE: start WireMock on a free port (order 1: before the browser opens)
    @Before(value = "@mock", order = 1)
    public void startMock() {
        WireMockServer server = new WireMockServer(wireMockConfig().dynamicPort());
        server.start();
        // The browser first asks permission to call another address (CORS preflight)
        server.stubFor(options(urlEqualTo(PAYMENT_PATH)).willReturn(aResponse()
                .withStatus(204)
                .withHeader("Access-Control-Allow-Origin", "*")
                .withHeader("Access-Control-Allow-Methods", "POST, OPTIONS")
                .withHeader("Access-Control-Allow-Headers", "authorization, content-type, accept")));
        SERVER.set(server);
    }

    // BEFORE: tell the shop to send its payment check to WireMock (order 4: browser is open)
    // The shop reads this PAYMENT_ENDPOINT setting from the browser's local storage.
    @Before(value = "@ui and @mock", order = 4)
    public void pointShopAtMock() throws UnknownHostException {
        String endpoint = "http://" + mockHost() + ":" + server().port() + PAYMENT_PATH;
        SessionInjector.setLocalStorage(DriverProvider.get(), Map.of("PAYMENT_ENDPOINT", endpoint));
    }

    // AFTER: stop WireMock so the next scenario starts clean
    @After("@mock")
    public void stopMock() {
        WireMockServer server = SERVER.get();
        if (server != null) {
            server.stop();
            SERVER.remove();
        }
    }

    // In Docker the browser is in another container, so it needs this container's network address
    private String mockHost() throws UnknownHostException {
        String remote = System.getenv("SELENIUM_REMOTE_URL");
        return remote == null || remote.isBlank() ? "localhost" : InetAddress.getLocalHost().getHostAddress();
    }
}
