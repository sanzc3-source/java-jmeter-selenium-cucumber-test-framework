package com.e2eautomation.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

// Checkout step 1: what is in the cart
public class CartPage extends BasePage {

    private final By productTitle = dataTest("product-title");
    private final By proceed = dataTest("proceed-1");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage load() {
        open("/checkout");
        return this;
    }

    // Name of the first product in the cart
    public String firstProductName() {
        return text(productTitle);
    }

    public void proceed() {
        click(proceed);
    }
}
