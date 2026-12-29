package com.e2eautomation.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

// Home page: product list and search
public class HomePage extends BasePage {

    private final By searchBox = dataTest("search-query");
    private final By searchButton = dataTest("search-submit");
    private final By searchDone = dataTest("search_completed");
    private final By productNames = dataTest("product-name");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    // Open the home page and wait for the products to load
    public HomePage load() {
        open("/");
        waits.visible(productNames);
        return this;
    }

    // Search and wait for the shop to say the search has finished
    public void search(String term) {
        type(searchBox, term);
        click(searchButton);
        waits.visible(searchDone);
    }

    // Names of the products found by the search
    public List<String> resultNames() {
        return waits.until(d -> d.findElement(searchDone).findElements(productNames).stream()
                .map(WebElement::getText)
                .collect(Collectors.toList()));
    }

    // Open the product with exactly this name
    public void openProduct(String name) {
        click(By.xpath("//*[@data-test='product-name' and normalize-space()='" + name + "']"));
    }
}
