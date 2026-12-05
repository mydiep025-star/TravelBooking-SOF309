package com.TravelBooking.selenium.tests;

import com.TravelBooking.selenium.base.BaseSeleniumTest;
import com.TravelBooking.selenium.pages.RegisterPage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * Kiểm thử tự động chức năng Đăng ký (/register) bằng Selenium + TestNG.
 */
public class RegisterFlowTest extends BaseSeleniumTest {

    @Test(groups = {"smoke", "regression", "auth"},
            description = "Đăng ký hợp lệ chuyển sang bước xác thực OTP /verify-registration")
    public void testRegisterValidUserRedirectsToOtpVerification() {
    	String unique = String.format("%05d", System.currentTimeMillis() % 100000);
        RegisterPage page = new RegisterPage(getDriver()).open(baseUrl);

        page.fillForm(
                "Nguyen Van Test",
                "09091" + unique,
                "autotest" + unique + "@example.com",
                "autouser" + unique,
                "Travel@1234",
                "Travel@1234",
                true
        );
        page.submit();

        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/verify-registration"));
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/verify-registration"),
                "Phải chuyển hướng sang /verify-registration sau khi gửi OTP hợp lệ");
    }

    @Test(groups = {"regression", "auth"},
            description = "Đăng ký thất bại khi mật khẩu xác nhận không khớp")
    public void testRegisterFailsWhenConfirmPasswordMismatch() {
        RegisterPage page = new RegisterPage(getDriver()).open(baseUrl);

        page.fillForm(
                "Tran Thi B",
                "0912345678",
                "tranthib@example.com",
                "tranthib01",
                "Travel@1234",
                "KhacMatKhau99",
                true
        );
        page.submit();

        Assert.assertTrue(page.hasError(), "Phải hiển thị thông báo lỗi khi xác nhận mật khẩu không khớp");
        Assert.assertTrue(page.getErrorMessage().contains("không khớp"),
                "Thông báo lỗi thực tế: " + page.getErrorMessage());
    }

    @Test(groups = {"regression", "auth"},
            description = "Đăng ký thất bại khi số điện thoại sai định dạng (không bắt đầu bằng 0)")
    public void testRegisterFailsWithInvalidPhoneFormat() {
        RegisterPage page = new RegisterPage(getDriver()).open(baseUrl);

        page.fillForm(
                "Le Van C",
                "8490123456",
                "levanc@example.com",
                "levanc01",
                "Travel@1234",
                "Travel@1234",
                true
        );
        page.submit();

        Assert.assertTrue(page.hasError(), "Phải hiển thị lỗi định dạng số điện thoại");
        Assert.assertTrue(page.getErrorMessage().contains("Số điện thoại"),
                "Thông báo lỗi thực tế: " + page.getErrorMessage());
    }

    @Test(groups = {"regression", "auth"},
            description = "Đăng ký thất bại khi mật khẩu chỉ gồm chữ cái (thiếu chữ số)")
    public void testRegisterFailsWhenPasswordHasNoDigits() {
        RegisterPage page = new RegisterPage(getDriver()).open(baseUrl);

        page.fillForm(
                "Pham Thi D",
                "0934567890",
                "phamthid@example.com",
                "phamthid01",
                "OnlyLetters",
                "OnlyLetters",
                true
        );
        page.submit();

        Assert.assertTrue(page.hasError(), "Phải hiển thị lỗi quy tắc mật khẩu");
        Assert.assertTrue(page.getErrorMessage().contains("Mật khẩu"),
                "Thông báo lỗi thực tế: " + page.getErrorMessage());
    }

    @Test(groups = {"regression", "auth"},
            description = "Đăng ký thất bại khi chưa đồng ý điều khoản sử dụng")
    public void testRegisterFailsWithoutAcceptingTerms() {
        RegisterPage page = new RegisterPage(getDriver()).open(baseUrl);

        page.fillForm(
                "Hoang Van E",
                "0945678901",
                "hoangvane@example.com",
                "hoangvane01",
                "Travel@1234",
                "Travel@1234",
                false
        );
        page.submit();

        Assert.assertTrue(page.hasError(), "Phải hiển thị lỗi khi chưa tích đồng ý điều khoản");
        Assert.assertTrue(page.getErrorMessage().contains("điều khoản"),
                "Thông báo lỗi thực tế: " + page.getErrorMessage());
    }

    @Test(groups = {"regression", "auth"},
            description = "Đăng ký thất bại khi tên đăng nhập đã tồn tại")
    public void testRegisterFailsWhenUsernameAlreadyExists() {
        RegisterPage page = new RegisterPage(getDriver()).open(baseUrl);

        page.fillForm(
                "Nguyen Existing",
                "0967890123",
                "existing@example.com",
                "existinguser",
                "Travel@1234",
                "Travel@1234",
                true
        );
        page.submit();

        Assert.assertTrue(page.hasError(), "Phải báo lỗi tên đăng nhập đã được sử dụng");
        Assert.assertTrue(page.getErrorMessage().contains("đã được sử dụng"),
                "Thông báo lỗi thực tế: " + page.getErrorMessage());
    }

    @Test(groups = {"regression", "auth"},
            description = "Đăng ký thất bại khi họ tên chỉ có 1 ký tự (dưới biên tối thiểu 2)")
    public void testRegisterFailsWhenFullNameTooShort() {
        RegisterPage page = new RegisterPage(getDriver()).open(baseUrl);

        page.fillForm(
                "A",
                "0988776655",
                "shortname@example.com",
                "shortname01",
                "Travel@1234",
                "Travel@1234",
                true
        );
        page.submit();

        Assert.assertTrue(page.hasError(), "Phải báo lỗi độ dài họ tên");
        Assert.assertTrue(page.getErrorMessage().contains("Họ tên"),
                "Thông báo lỗi thực tế: " + page.getErrorMessage());
    }
}
