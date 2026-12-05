package com.TravelBooking.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Page Object cho màn hình Đăng nhập khách hàng (/login).
 */
public class LoginPage extends BasePage {

    private static final By USERNAME_INPUT = By.id("username");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By REMEMBER_CHECKBOX = By.cssSelector("input[name='remember']");
    private static final By SUBMIT_BUTTON = By.cssSelector("button.submit-button");
    private static final By ERROR_ALERT = By.cssSelector(".alert-error span");
    private static final By SUCCESS_ALERT = By.cssSelector(".alert-success span");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open(String baseUrl) {
        driver.get(baseUrl + "/login");
        waitVisible(USERNAME_INPUT);
        return this;
    }

    public void login(String username, String password, boolean remember) {
        type(USERNAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        WebElement checkbox = waitVisible(REMEMBER_CHECKBOX);
        if (checkbox.isSelected() != remember) {
            checkbox.click();
        }
        click(SUBMIT_BUTTON);
    }

    public boolean hasError() {
        return isPresent(ERROR_ALERT);
    }

    public String getErrorMessage() {
        return getText(ERROR_ALERT);
    }

    public boolean hasSuccessMessage() {
        return isPresent(SUCCESS_ALERT);
    }
}
