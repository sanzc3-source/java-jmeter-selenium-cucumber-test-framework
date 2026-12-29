package com.e2eautomation.core;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.function.Function;

// Explicit waits only. Mixing them with an implicit wait gives unpredictable timeouts.
public class Waits {

    private final WebDriverWait wait;

    public Waits(WebDriver driver) {
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        // Retry when the page redraws an element or a popup briefly covers it
        this.wait.ignoring(StaleElementReferenceException.class);
        this.wait.ignoring(ElementClickInterceptedException.class);
    }

    // Wait until the element is on screen
    public WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    // Wait until the address contains this text
    public boolean urlContains(String partial) {
        return wait.until(ExpectedConditions.urlContains(partial));
    }

    // Wait for any other condition
    public <T> T until(Function<WebDriver, T> condition) {
        return wait.until(condition);
    }
}
