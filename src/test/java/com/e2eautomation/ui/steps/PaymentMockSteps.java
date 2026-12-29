package com.e2eautomation.ui.steps;

import com.e2eautomation.core.DriverProvider;
import com.e2eautomation.hooks.MockHooks;
import com.e2eautomation.ui.pages.CartPage;
import com.e2eautomation.ui.pages.CheckoutPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

// Steps for the mocked payment scenarios
public class PaymentMockSteps {

    private CheckoutPage checkoutPage() { return new CheckoutPage(DriverProvider.get()); }

    // Set the reply WireMock gives to the payment check
    @Given("the payment service answers {int} {string}")
    public void paymentServiceAnswers(int status, String message) {
        MockHooks.server().stubFor(post(urlEqualTo(MockHooks.PAYMENT_PATH)).willReturn(aResponse()
                .withStatus(status)
                .withHeader("Access-Control-Allow-Origin", "*")
                .withHeader("Content-Type", "application/json")
                .withBody("{\"error\":\"" + message + "\"}")));
    }

    @When("I try to pay with cash on delivery")
    public void tryToPay() {
        new CartPage(DriverProvider.get()).load().proceed();
        checkoutPage().continueSignedIn();
        checkoutPage().enterBillingAddress();
        checkoutPage().submitCashOnDelivery();
    }

    @Then("the payment error says {string}")
    public void paymentErrorSays(String message) {
        assertEquals(checkoutPage().paymentError(), message, "Payment error message");
    }

    @Then("no order is placed")
    public void noOrderPlaced() {
        assertFalse(checkoutPage().hasConfirmation(), "An order was confirmed after a failed payment");
    }

    // Proves the error came from the mock and the shop did not retry
    @Then("the payment service was called once")
    public void calledOnce() {
        MockHooks.server().verify(1, postRequestedFor(urlEqualTo(MockHooks.PAYMENT_PATH)));
    }
}
