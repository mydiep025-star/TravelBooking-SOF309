package com.TravelBooking.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Page Object cho màn hình Đăng ký (/register).
 */
public class RegisterPage extends BasePage {

    private static final By FULL_NAME_INPUT = By.id("fullName");
    private static final By PHONE_INPUT = By.id("phone");
    private static final By EMAIL_INPUT = By.id("email");
    private static final By USERNAME_INPUT = By.id("username");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By CONFIRM_PASSWORD_INPUT = By.id("confirmPassword");
    private static final By ACCEPT_TERMS_CHECKBOX = By.cssSelector("input[name='acceptTerms']");
    private static final By SUBMIT_BUTTON = By.cssSelector("button.register-button");
    private static final By ERROR_ALERT = By.cssSelector(".alert-error span");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open(String baseUrl) {
        driver.get(baseUrl + "/register");
        waitVisible(USERNAME_INPUT);
        return this;
    }

    public RegisterPage fillForm(String fullName, String phone, String email,
                                 String username, String password, String confirmPassword,
                                 boolean acceptTerms) {
        type(FULL_NAME_INPUT, fullName);
        type(PHONE_INPUT, phone);
        type(EMAIL_INPUT, email);
        type(USERNAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        type(CONFIRM_PASSWORD_INPUT, confirmPassword);

        WebElement terms = waitVisible(ACCEPT_TERMS_CHECKBOX);
        if (terms.isSelected() != acceptTerms) {
            terms.click();
        }
        return this;
    }

    public void submit() {
        click(SUBMIT_BUTTON);
    }

    public boolean hasError() {
        return isPresent(ERROR_ALERT);
    }

    public String getErrorMessage() {
        return getText(ERROR_ALERT);
    }
}
