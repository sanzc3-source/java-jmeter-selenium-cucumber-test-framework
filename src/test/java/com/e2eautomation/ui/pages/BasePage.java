package com.e2eautomation.ui.pages;

import com.e2eautomation.config.TestConfig;
import com.e2eautomation.core.Waits;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

// Shared actions for all page objects
public abstract class BasePage {
    protected final WebDriver driver;
    protected final Waits waits;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.waits = new Waits(driver);
    }

    // The shop marks elements with data-test, which survives styling changes
    protected static By dataTest(String name) {
        return By.cssSelector("[data-test='" + name + "']");
    }

    // Open a page of the shop, for example "/checkout"
    protected void open(String path) {
        driver.get(TestConfig.uiBaseUrl() + path);
    }

    // Scroll to the element and click it once it is ready
    protected void click(By locator) {
        waits.until(d -> {
            WebElement element = d.findElement(locator);
            ((JavascriptExecutor) d).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
            if (!element.isDisplayed() || !element.isEnabled()) {
                return false;
            }
            element.click();
            return true;
        });
    }

    // Replace the text in a field
    protected void type(By locator, String text) {
        WebElement field = waits.visible(locator);
        field.clear();
        field.sendKeys(text);
    }

    // Read the text of an element
    protected String text(By locator) {
        return waits.visible(locator).getText().trim();
    }
}
