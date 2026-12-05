package com.TravelBooking.selenium.tests;

import com.TravelBooking.selenium.base.BaseSeleniumTest;
import com.TravelBooking.selenium.pages.TourSearchPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Kiểm thử tự động luồng Tìm kiếm & Lọc Tour (/home -> /tours).
 */
public class TourSearchFlowTest extends BaseSeleniumTest {

    @Test(groups = {"smoke", "regression", "tours"},
            description = "Tìm kiếm tour từ Hero Banner trang chủ (/home) chuyển sang /tours/search đúng kết quả")
    public void testSearchFromHomeRedirectsWithMatchingTours() {
        TourSearchPage page = new TourSearchPage(getDriver())
                .openHome(baseUrl)
                .searchFromHome("Đà Lạt", "under-3m");

        Assert.assertTrue(getDriver().getCurrentUrl().contains("/tours"), "Phải điều hướng sang trang danh sách tour");
        Assert.assertTrue(page.getTourCount() >= 1, "Phải hiển thị ít nhất 1 tour Đà Lạt dưới 3 triệu");
        Assert.assertTrue(page.getDisplayedTitles().stream().anyMatch(t -> t.contains("Đà Lạt")));
    }

    @Test(groups = {"regression", "tours"},
            description = "Lọc ngân sách trên 5 triệu tại /tours chỉ hiển thị các tour >= 5.000.000 đ")
    public void testFilterToursAboveFiveMillion() {
        TourSearchPage page = new TourSearchPage(getDriver())
                .openTours(baseUrl)
                .filterTours("", "above-5m", "newest");

        List<Long> prices = page.getDisplayedPrices();
        Assert.assertFalse(prices.isEmpty(), "Phải có tour ở phân khúc trên 5 triệu");
        for (Long price : prices) {
            Assert.assertTrue(price >= 5_000_000L, "Giá tour vượt điều kiện lọc: " + price);
        }
    }

    @Test(groups = {"regression", "tours"},
            description = "Tìm từ khóa không khớp hiển thị empty state và bấm Xóa bộ lọc khôi phục toàn bộ tour")
    public void testEmptySearchAndClearFilters() {
        TourSearchPage page = new TourSearchPage(getDriver())
                .openTours(baseUrl)
                .filterTours("DiemDenKhongTonTai_999", "", null);

        Assert.assertTrue(page.isEmptyStateDisplayed(), "Phải hiển thị trạng thái không tìm thấy tour");

        page.clearFilters();
        Assert.assertTrue(page.getTourCount() >= 1, "Xóa bộ lọc phải khôi phục danh sách tour");
    }

    @Test(groups = {"regression", "tours"},
            description = "Sắp xếp danh sách tour theo giá tăng dần (price-asc)")
    public void testSortToursByPriceAscending() {
        TourSearchPage page = new TourSearchPage(getDriver())
                .openTours(baseUrl)
                .filterTours("", "", "price-asc");

        List<Long> prices = page.getDisplayedPrices();
        Assert.assertTrue(prices.size() >= 2, "Cần tối thiểu 2 tour để kiểm tra thứ tự sắp xếp");
        for (int i = 1; i < prices.size(); i++) {
            Assert.assertTrue(prices.get(i) >= prices.get(i - 1),
                    "Danh sách chưa sắp xếp giá tăng dần tại vị trí " + i);
        }
    }
}
