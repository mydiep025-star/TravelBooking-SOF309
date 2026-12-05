package com.TravelBooking.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object cho màn hình Đăng nhập Quản trị (/admin-login).
 */
public class AdminLoginPage extends BasePage {

    private static final By IDENTITY_INPUT = By.id("identity");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By SUBMIT_BUTTON = By.cssSelector("button.submit-button");
    private static final By ERROR_ALERT = By.cssSelector(".alert-error span");

    public AdminLoginPage(WebDriver driver) {
        super(driver);
    }

    public AdminLoginPage open(String baseUrl) {
        driver.get(baseUrl + "/admin-login");
        waitVisible(IDENTITY_INPUT);
        return this;
    }

    public void loginAsAdmin(String identity, String password) {
        type(IDENTITY_INPUT, identity);
        type(PASSWORD_INPUT, password);
        click(SUBMIT_BUTTON);
    }

    public boolean hasError() {
        return isPresent(ERROR_ALERT);
    }
}
