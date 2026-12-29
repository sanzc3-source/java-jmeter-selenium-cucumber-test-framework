package com.e2eautomation.hooks;

import com.e2eautomation.config.TestConfig;
import com.e2eautomation.core.DriverManager;
import com.e2eautomation.core.DriverProvider;
import com.e2eautomation.core.SessionInjector;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.time.Duration;
import java.util.Map;

// Browser set up and clean up for @ui scenarios
public class Hook {

    // BEFORE: a fresh browser for every UI scenario (order 2: after the API login)
    @Before(value = "@ui", order = 2)
    public void beforeUi() {
        WebDriver driver = DriverManager.createDriver();
        DriverProvider.set(driver);
        driver.manage().window().setSize(new Dimension(1920, 1080));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        driver.get(TestConfig.uiBaseUrl());
    }

    // BEFORE: hand the API login token to the browser, so the login screen is skipped (order 3: browser is open)
    @Before(value = "@ui and @preauth", order = 3)
    public void logInBrowser() {
        SessionInjector.setLocalStorage(DriverProvider.get(), Map.of("auth-token", ApiHooks.token()));
        DriverProvider.get().navigate().refresh();
    }

    // AFTER: screenshot a failure into the report and artifacts folder, then close the browser
    @After("@ui")
    public void afterUi(Scenario scenario) {
        WebDriver driver = DriverProvider.get();
        try {
            if (scenario.isFailed()) {
                byte[] image = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                scenario.attach(image, "image/png", "failure");
                String fileName = scenario.getName().replaceAll("[^a-zA-Z0-9-_]", "_") + ".png";
                FileUtils.writeByteArrayToFile(new File(TestConfig.screenshotDir(), fileName), image);
            }
        } catch (Exception e) {
            System.out.println("Could not save the failure screenshot: " + e.getMessage());
        } finally {
            DriverManager.quitDriver(driver);
            DriverProvider.remove();
        }
    }
}
