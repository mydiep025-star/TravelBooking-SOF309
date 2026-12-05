package com.TravelBooking.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object cho trang Chủ (/home) và Tìm kiếm Tour (/tours).
 */
public class TourSearchPage extends BasePage {

    private static final By HOME_DESTINATION_INPUT = By.cssSelector("form.search-box input[name='destination']");
    private static final By HOME_BUDGET_SELECT = By.cssSelector("form.search-box select[name='budget']");
    private static final By HOME_SEARCH_BUTTON = By.cssSelector("form.search-box button.btn-search");

    private static final By FILTER_KEYWORD_INPUT = By.cssSelector(".filter-card input[name='keyword']");
    private static final By FILTER_BUDGET_SELECT = By.cssSelector(".filter-card select[name='budget']");
    private static final By FILTER_SORT_SELECT = By.cssSelector("select[name='sort']");
    private static final By FILTER_SUBMIT_BUTTON = By.cssSelector(".filter-card button[type='submit']");
    private static final By CLEAR_FILTER_LINK = By.cssSelector("a.clear-filter");

    private static final By RESULT_HEADING = By.cssSelector(".results-head h2");
    private static final By TOUR_CARDS = By.cssSelector(".tour-card");
    private static final By TOUR_TITLES = By.cssSelector(".tour-card h3");
    private static final By TOUR_PRICES = By.cssSelector(".tour-card .tour-bottom strong");
    private static final By EMPTY_STATE = By.cssSelector(".empty-state");

    public TourSearchPage(WebDriver driver) {
        super(driver);
    }

    public TourSearchPage openHome(String baseUrl) {
        driver.get(baseUrl + "/home");
        waitVisible(HOME_DESTINATION_INPUT);
        return this;
    }

    public TourSearchPage openTours(String baseUrl) {
        driver.get(baseUrl + "/tours");
        waitVisible(FILTER_KEYWORD_INPUT);
        return this;
    }

    public TourSearchPage searchFromHome(String destination, String budgetValue) {
        type(HOME_DESTINATION_INPUT, destination);
        if (budgetValue != null) {
            new Select(waitVisible(HOME_BUDGET_SELECT)).selectByValue(budgetValue);
        }
        click(HOME_SEARCH_BUTTON);
        waitVisible(FILTER_KEYWORD_INPUT);
        return this;
    }

    public TourSearchPage filterTours(String keyword, String budgetValue, String sortValue) {
        type(FILTER_KEYWORD_INPUT, keyword);
        if (budgetValue != null) {
            new Select(waitVisible(FILTER_BUDGET_SELECT)).selectByValue(budgetValue);
        }
        if (sortValue != null && isPresent(FILTER_SORT_SELECT)) {
            new Select(waitVisible(FILTER_SORT_SELECT)).selectByValue(sortValue);
        }
        WebElement oldHeading = waitVisible(RESULT_HEADING);
        click(FILTER_SUBMIT_BUTTON);
        wait.until(ExpectedConditions.stalenessOf(oldHeading));
        waitVisible(RESULT_HEADING);
        return this;    }

    public TourSearchPage clearFilters() {
        WebElement oldHeading = waitVisible(RESULT_HEADING);
        click(CLEAR_FILTER_LINK);
        wait.until(ExpectedConditions.stalenessOf(oldHeading));
        waitVisible(RESULT_HEADING);
        return this;
    }

    public int getTourCount() {
        return driver.findElements(TOUR_CARDS).size();
    }

    public String getResultHeading() {
        return getText(RESULT_HEADING);
    }

    public boolean isEmptyStateDisplayed() {
        return isPresent(EMPTY_STATE);
    }

    public List<String> getDisplayedTitles() {
        return driver.findElements(TOUR_TITLES).stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    public List<Long> getDisplayedPrices() {
        return driver.findElements(TOUR_PRICES).stream()
                .map(e -> Long.parseLong(e.getText().replaceAll("\\D", "")))
                .collect(Collectors.toList());
    }
}
