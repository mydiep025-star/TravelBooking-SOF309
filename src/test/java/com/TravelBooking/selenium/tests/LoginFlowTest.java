package com.TravelBooking.selenium.tests;

import com.TravelBooking.selenium.base.BaseSeleniumTest;
import com.TravelBooking.selenium.pages.AdminLoginPage;
import com.TravelBooking.selenium.pages.LoginPage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Kiểm thử tự động chức năng Đăng nhập (/login) kết hợp Data-Driven Testing từ CSV.
 */
public class LoginFlowTest extends BaseSeleniumTest {

    @DataProvider(name = "loginCsvData")
    public Object[][] readLoginCsv() throws Exception {
        List<Object[]> rows = new ArrayList<>();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("testdata/login_data.csv");
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            boolean header = true;
            while ((line = reader.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }
                if (line.isBlank()) continue;
                String[] parts = line.split(",", 4);
                rows.add(new Object[]{parts[0].trim(), parts[1].trim(), parts[2].trim(), parts[3].trim()});
            }
        }
        return rows.toArray(new Object[0][]);
    }

    @Test(groups = {"smoke", "regression", "auth"},
            description = "Đăng nhập thành công với tài khoản khách hàng hợp lệ")
    public void testLoginSuccessRedirectsToHome() {
        String user = System.getProperty("test.user", "customer01");
        String pass = System.getProperty("test.pass", "Pass1234");

        LoginPage loginPage = new LoginPage(getDriver()).open(baseUrl);
        loginPage.login(user, pass, true);

        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/home"));
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/home"),
                "Sau khi đăng nhập thành công phải chuyển về /home");
    }

    @Test(dataProvider = "loginCsvData",
            groups = {"regression", "auth"},
            description = "Data-Driven kiểm thử nhiều bộ dữ liệu đăng nhập từ login_data.csv")
    public void testLoginDataDriven(String username, String password, String expectedOutcome, String scenario) {
        System.out.println("[Data-Driven] Đang chạy kịch bản: " + scenario + " | user=" + username);
        LoginPage loginPage = new LoginPage(getDriver()).open(baseUrl);
        loginPage.login(username, password, false);

        if ("SUCCESS".equalsIgnoreCase(expectedOutcome)) {
            new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                    .until(ExpectedConditions.urlContains("/home"));
            Assert.assertTrue(getDriver().getCurrentUrl().contains("/home"), scenario);
        } else {
            Assert.assertTrue(loginPage.hasError(), "Kỳ vọng hiển thị lỗi cho kịch bản: " + scenario);
            Assert.assertFalse(loginPage.getErrorMessage().isBlank());
        }
    }

    @Test(groups = {"regression", "auth"},
            description = "Đăng nhập quản trị thất bại khi sai tài khoản hoặc mật khẩu")
    public void testAdminLoginFailsWithWrongCredentials() {
        AdminLoginPage adminLogin = new AdminLoginPage(getDriver()).open(baseUrl);
        adminLogin.loginAsAdmin("fakeadmin", "WrongPass@999");

        Assert.assertTrue(adminLogin.hasError(), "Trang /admin-login phải hiển thị thông báo lỗi");
    }

    @Test(groups = {"smoke", "regression", "auth"},
            description = "Đăng nhập quản trị thành công điều hướng vào khu vực /admin/")
    public void testAdminLoginSuccessRedirectsToAdminArea() {
        String adminUser = System.getProperty("admin.user", "admin");
        String adminPass = System.getProperty("admin.pass", "Admin@123");

        AdminLoginPage adminLogin = new AdminLoginPage(getDriver()).open(baseUrl);
        adminLogin.loginAsAdmin(adminUser, adminPass);

        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/admin/"));
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/admin/"));
    }
}
