package com.TravelBooking.selenium.pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object cho giao diện CRUD Quản lý Khuyến mãi (/admin/promotions).
 */
public class AdminPromotionPage extends BasePage {

    private static final By ADD_PROMOTION_LINK = By.cssSelector("a[href*='action=create']");
    private static final By SEARCH_INPUT = By.cssSelector("form.searchbar input[name='keyword']");
    private static final By SEARCH_BUTTON = By.cssSelector("form.searchbar button");
    private static final By RESET_LINK = By.cssSelector("form.searchbar a");

    private static final By MODAL_NAME_INPUT = By.cssSelector(".modal.show input[name='promotionName']");
    private static final By MODAL_DISCOUNT_INPUT = By.cssSelector(".modal.show input[name='discountPercent']");
    private static final By MODAL_START_DATE = By.cssSelector(".modal.show input[name='startDate']");
    private static final By MODAL_END_DATE = By.cssSelector(".modal.show input[name='endDate']");
    private static final By MODAL_SUBMIT_BUTTON = By.cssSelector(".modal.show button.primary");

    private static final By SUCCESS_NOTICE = By.cssSelector(".notice.success");
    private static final By ERROR_NOTICE = By.cssSelector(".notice.error");

    public AdminPromotionPage(WebDriver driver) {
        super(driver);
    }

    public AdminPromotionPage open(String baseUrl) {
        driver.get(baseUrl + "/admin/promotions");
        waitVisible(SEARCH_INPUT);
        return this;
    }

    public void createPromotion(String name, String discountPercent, String startDate, String endDate) {
        waitForReloadAfter(() -> click(ADD_PROMOTION_LINK));
        fillAndSubmitModal(name, discountPercent, startDate, endDate);
    }

    public void searchByKeyword(String keyword) {
        type(SEARCH_INPUT, keyword);
        waitForReloadAfter(() -> click(SEARCH_BUTTON));
    }

    public void resetSearch() {
        waitForReloadAfter(() -> click(RESET_LINK));
    }

    public boolean containsPromotionRow(String promotionName) {
        By rowLocator = By.xpath("//table//tbody//tr[td//strong[contains(normalize-space(.), '" + promotionName + "')]]");
        return isPresent(rowLocator);
    }

    public String getDiscountOfPromotion(String promotionName) {
        By discountCell = By.xpath("//table//tbody//tr[td//strong[contains(normalize-space(.), '" + promotionName + "')]]//span[contains(@class,'discount')]");
        return getText(discountCell);
    }

    public void updatePromotion(String currentName, String newName, String newDiscount, String startDate, String endDate) {
        By editLink = By.xpath("//table//tbody//tr[td//strong[contains(normalize-space(.), '" + currentName + "')]]//a[@title='Chỉnh sửa']");
        waitForReloadAfter(() -> click(editLink));
        fillAndSubmitModal(newName, newDiscount, startDate, endDate);
    }

    public void deletePromotion(String promotionName) {
        By deleteBtn = By.xpath("//table//tbody//tr[td//strong[contains(normalize-space(.), '" + promotionName + "')]]//button[@title='Xóa']");
        waitForReloadAfter(() -> {
            click(deleteBtn);
            Alert confirm = wait.until(ExpectedConditions.alertIsPresent());
            confirm.accept();
        });
    }

    public boolean hasSuccessNotice() {
        return isPresent(SUCCESS_NOTICE);
    }

    public boolean hasErrorNotice() {
        return isPresent(ERROR_NOTICE);
    }

    public String getSuccessNotice() {
        return getText(SUCCESS_NOTICE);
    }

    public String getErrorNotice() {
        return getText(ERROR_NOTICE);
    }

    public boolean isEmptyStateDisplayed() {
        return isPresent(By.cssSelector(".empty, .empty-state"));
    }

    private void fillAndSubmitModal(String name, String discountPercent, String startDate, String endDate) {
        type(MODAL_NAME_INPUT, name);
        type(MODAL_DISCOUNT_INPUT, discountPercent);
        setDateValue(MODAL_START_DATE, startDate);
        setDateValue(MODAL_END_DATE, endDate);
        waitForReloadAfter(() -> click(MODAL_SUBMIT_BUTTON));
    }

    private void waitForReloadAfter(Runnable action) {
        WebElement previousSearchInput = waitVisible(SEARCH_INPUT);
        action.run();
        wait.until(ExpectedConditions.stalenessOf(previousSearchInput));
        waitVisible(SEARCH_INPUT);
    }
}
