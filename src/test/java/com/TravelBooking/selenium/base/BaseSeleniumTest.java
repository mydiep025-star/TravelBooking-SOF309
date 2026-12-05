package com.TravelBooking.selenium.base;

import com.TravelBooking.selenium.listeners.ExtentReportListener;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.*;

/**
 * Lớp cha quản lý vòng đời WebDriver và URL ứng dụng cho toàn bộ Selenium TestNG tests.
 */
@Listeners(ExtentReportListener.class)
public abstract class BaseSeleniumTest {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    protected static String baseUrl;

    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    @BeforeSuite(alwaysRun = true)
    public void beforeSuite() {
        boolean useMock = Boolean.parseBoolean(System.getProperty("mockServer", "false"));
        if (useMock) {
            baseUrl = EmbeddedMockServer.startIfNeeded();
        } else {
            baseUrl = System.getProperty("app.baseUrl", "http://localhost:8080/TravelBooking");
        }
    }

    @Parameters({"browser"})
    @BeforeMethod(alwaysRun = true)
    public void setUpDriver(@Optional("chrome") String xmlBrowser) {
        String browser = System.getProperty("browser", xmlBrowser);
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));
        if (baseUrl == null) {
            beforeSuite();
        }
        DRIVER.set(DriverFactory.createDriver(browser, headless));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            driver.quit();
            DRIVER.remove();
        }
    }

    @AfterSuite(alwaysRun = true)
    public void afterSuite() {
        EmbeddedMockServer.stop();
    }
}
