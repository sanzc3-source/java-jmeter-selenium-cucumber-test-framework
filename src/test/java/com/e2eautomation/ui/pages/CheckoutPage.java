package com.e2eautomation.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

// Checkout steps 2 to 4: signed in check, billing address, payment
public class CheckoutPage extends BasePage {

    private final By proceedSignedIn = dataTest("proceed-2");
    private final By country = dataTest("country");
    private final By postalCode = dataTest("postal_code");
    private final By houseNumber = dataTest("house_number");
    private final By street = dataTest("street");
    private final By city = dataTest("city");
    private final By state = dataTest("state");
    private final By proceedAddress = dataTest("proceed-3");
    private final By paymentMethod = dataTest("payment-method");
    private final By finish = dataTest("finish");
    private final By paymentSuccess = dataTest("payment-success-message");
    private final By confirmation = By.id("order-confirmation");
    private final By paymentFailure = dataTest("payment-error-message");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    // Already logged in, so this step only needs a click
    public void continueSignedIn() {
        click(proceedSignedIn);
    }

    // Made-up address. The shop looks up the street from the postal code and house number.
    public void enterBillingAddress() {
        new Select(waits.visible(country)).selectByValue("AT");
        type(postalCode, "1010");
        type(houseNumber, "1");
        waitForAddressLookup();
        fillIfEmpty(street, "Test Street");
        fillIfEmpty(city, "Test City");
        fillIfEmpty(state, "Test State");
        click(proceedAddress);
    }

    // The lookup overwrites the fields, so give it time before filling any gaps
    private void waitForAddressLookup() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(d -> !d.findElement(state).getAttribute("value").isEmpty());
        } catch (TimeoutException ignored) {
            // No lookup result: the fields are filled by hand below
        }
    }

    private void fillIfEmpty(By locator, String value) {
        if (waits.visible(locator).getAttribute("value").isEmpty()) {
            type(locator, value);
        }
    }

    // The same button is clicked twice: first it checks the payment, then it places the order
    public void payCashOnDelivery() {
        submitCashOnDelivery();
        waits.visible(paymentSuccess);
        click(finish);
    }

    // First click only: asks the payment service to check the payment
    public void submitCashOnDelivery() {
        new Select(waits.visible(paymentMethod)).selectByValue("cash-on-delivery");
        click(finish);
    }

    public String paymentError() {
        return text(paymentFailure);
    }

    public boolean hasConfirmation() {
        return !driver.findElements(confirmation).isEmpty();
    }

    public String confirmationText() {
        return text(confirmation);
    }
}
