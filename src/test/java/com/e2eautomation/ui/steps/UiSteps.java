package com.e2eautomation.ui.steps;

import com.e2eautomation.config.TestConfig;
import com.e2eautomation.core.DriverProvider;
import com.e2eautomation.ui.pages.CartPage;
import com.e2eautomation.ui.pages.CheckoutPage;
import com.e2eautomation.ui.pages.HomePage;
import com.e2eautomation.ui.pages.LoginPage;
import com.e2eautomation.ui.pages.ProductPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

// Steps say what the user does. Locators and clicks live in the page objects.
public class UiSteps {

    private WebDriver driver() {
        return DriverProvider.get();
    }

    private HomePage homePage() { return new HomePage(driver()); }
    private ProductPage productPage() { return new ProductPage(driver()); }
    private CartPage cartPage() { return new CartPage(driver()); }
    private CheckoutPage checkoutPage() { return new CheckoutPage(driver()); }
    private LoginPage loginPage() { return new LoginPage(driver()); }

    @Given("I am on the shop home page")
    public void onHomePage() {
        homePage().load();
    }

    @Given("I am on the login page")
    public void onLoginPage() {
        loginPage().load();
    }

    // The @preauth hooks did the login. This proves the browser really is logged in.
    @Given("I am logged in")
    public void loggedIn() {
        loginPage().waitUntilLoggedIn();
    }

    @When("I search for {string}")
    public void searchFor(String term) {
        homePage().search(term);
    }

    @Then("every product in the results contains {string}")
    public void resultsContain(String term) {
        List<String> names = homePage().resultNames();
        assertTrue(!names.isEmpty(), "The search returned no products");
        assertTrue(names.stream().allMatch(name -> name.contains(term)), "Unexpected results: " + names);
    }

    @When("I add {string} to the cart")
    public void addToCart(String product) {
        HomePage home = homePage().load();
        home.search(product);
        home.openProduct(product);
        productPage().addToCart();
    }

    @Then("the cart badge shows {int}")
    public void cartBadgeShows(int expected) {
        assertEquals(productPage().cartCount(), expected, "Cart badge count");
    }

    @Then("the cart lists {string}")
    public void cartLists(String product) {
        assertEquals(cartPage().load().firstProductName(), product, "Product in the cart");
    }

    @When("I check out with cash on delivery")
    public void checkOut() {
        cartPage().load().proceed();
        checkoutPage().continueSignedIn();
        checkoutPage().enterBillingAddress();
        checkoutPage().payCashOnDelivery();
    }

    @Then("I see an order confirmation with an invoice number")
    public void seeConfirmation() {
        String message = checkoutPage().confirmationText();
        assertTrue(message.matches("(?s).*INV-\\d+.*"), "No invoice number in: " + message);
    }

    @When("I log in as the demo customer")
    public void logInAsDemoCustomer() {
        loginPage().login(TestConfig.getProperty("shop.customer.email"), TestConfig.getProperty("shop.customer.password"));
    }

    @Then("I land on my account page")
    public void onAccountPage() {
        assertEquals(loginPage().accountPageTitle(), "My account", "Account page title");
    }

    @When("I open the admin dashboard")
    public void openAdminDashboard() {
        driver().get(TestConfig.uiBaseUrl() + "/admin/dashboard");
    }

    @Then("I am sent to the login page")
    public void sentToLoginPage() {
        assertTrue(loginPage().isShown(), "The login page was not shown");
    }
}
