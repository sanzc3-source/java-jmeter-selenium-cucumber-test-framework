package com.e2eautomation.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

// Login screen and the account page it leads to
public class LoginPage extends BasePage {

    private final By email = dataTest("email");
    private final By password = dataTest("password");
    private final By submit = dataTest("login-submit");
    private final By accountMenu = dataTest("nav-menu");
    private final By pageTitle = dataTest("page-title");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage load() {
        open("/auth/login");
        waits.visible(submit);
        return this;
    }

    public void login(String userEmail, String userPassword) {
        type(email, userEmail);
        type(password, userPassword);
        click(submit);
    }

    // The account menu only exists for a logged in user
    public void waitUntilLoggedIn() {
        waits.visible(accountMenu);
    }

    public String accountPageTitle() {
        waits.urlContains("/account");
        return text(pageTitle);
    }

    public boolean isShown() {
        waits.urlContains("/auth/login");
        return waits.visible(submit).isDisplayed();
    }
}
