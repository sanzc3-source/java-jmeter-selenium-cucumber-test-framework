package com.e2eautomation.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

// Product detail page
public class ProductPage extends BasePage {

    private final By addToCart = dataTest("add-to-cart");
    private final By cartBadge = dataTest("cart-quantity");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    // Add the product and wait until the cart badge appears
    public void addToCart() {
        click(addToCart);
        waits.visible(cartBadge);
    }

    // Number shown on the cart icon
    public int cartCount() {
        return Integer.parseInt(text(cartBadge));
    }
}
