package com.TravelBooking.selenium.tests;

import com.TravelBooking.selenium.base.BaseSeleniumTest;
import com.TravelBooking.selenium.pages.AdminLoginPage;
import com.TravelBooking.selenium.pages.AdminPromotionPage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Kiểm thử tự động quy trình CRUD hoàn chỉnh & Validation biên trên giao diện Quản lý Khuyến mãi (/admin/promotions).
 */
public class PromotionCrudTest extends BaseSeleniumTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1000);

    private AdminPromotionPage signInAsAdmin() {
        String adminUser = System.getProperty("admin.user", "admin");
        String adminPass = System.getProperty("admin.pass", "Admin@123");
        AdminLoginPage adminLogin = new AdminLoginPage(getDriver()).open(baseUrl);
        adminLogin.loginAsAdmin(adminUser, adminPass);
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/admin/"));
        return new AdminPromotionPage(getDriver()).open(baseUrl);
    }

    @Test(groups = {"smoke", "regression", "crud"},
            description = "Kiểm thử End-to-End CRUD Khuyến mãi (Create -> Read/Search -> Update -> Delete)")
    public void testFullPromotionCrudWorkflow() {
        AdminPromotionPage promoPage = signInAsAdmin();

        // Bước 1 & 2: CREATE
        int suffix = SEQ.incrementAndGet();
        String createdName = "KM AutoTest " + suffix;
        String updatedName = "KM AutoTest Updated " + suffix;

        promoPage.createPromotion(createdName, "25", "2026-10-01", "2026-10-31");

        Assert.assertTrue(promoPage.hasSuccessNotice(), "Tạo khuyến mãi phải hiển thị thông báo thành công");
        Assert.assertTrue(promoPage.containsPromotionRow(createdName), "Khuyến mãi mới tạo phải xuất hiện trong bảng");

        // Bước 3: READ / SEARCH
        promoPage.searchByKeyword(createdName);
        Assert.assertTrue(promoPage.containsPromotionRow(createdName), "Tìm kiếm phải thấy khuyến mãi vừa tạo");
        Assert.assertEquals(promoPage.getDiscountOfPromotion(createdName), "25%");

        // Bước 4: UPDATE
        promoPage.updatePromotion(createdName, updatedName, "35", "2026-10-05", "2026-11-15");
        Assert.assertTrue(promoPage.hasSuccessNotice(), "Cập nhật khuyến mãi phải thành công");
        promoPage.searchByKeyword(updatedName);
        Assert.assertTrue(promoPage.containsPromotionRow(updatedName), "Tên khuyến mãi sau khi sửa phải được hiển thị");
        Assert.assertEquals(promoPage.getDiscountOfPromotion(updatedName), "35%");

        // Bước 5: DELETE
        promoPage.deletePromotion(updatedName);
        Assert.assertTrue(promoPage.hasSuccessNotice(), "Xóa khuyến mãi phải thành công");
        promoPage.searchByKeyword(updatedName);
        Assert.assertFalse(promoPage.containsPromotionRow(updatedName), "Khuyến mãi đã xóa không được xuất hiện lại");
    }

    @Test(groups = {"regression", "crud"},
            description = "Từ chối tạo khuyến mãi khi mức giảm ngoài biên 1..100% (101%)")
    public void testCreatePromotionFailsWithOutOfRangeDiscount() {
        AdminPromotionPage promoPage = signInAsAdmin();
        String promoName = "KM Invalid " + SEQ.incrementAndGet();

        promoPage.createPromotion(promoName, "101", "2026-10-01", "2026-10-31");

        Assert.assertTrue(promoPage.hasErrorNotice(), "Phải hiển thị .notice.error khi mức giảm > 100%");
        Assert.assertTrue(promoPage.getErrorNotice().contains("1 đến 100"),
                "Thông báo lỗi thực tế: " + promoPage.getErrorNotice());
        Assert.assertFalse(promoPage.containsPromotionRow(promoName));
    }

    @Test(groups = {"regression", "crud"},
            description = "Từ chối tạo khuyến mãi khi ngày kết thúc nhỏ hơn ngày bắt đầu")
    public void testCreatePromotionFailsWhenEndDateBeforeStartDate() {
        AdminPromotionPage promoPage = signInAsAdmin();
        String promoName = "KM BadDate " + SEQ.incrementAndGet();

        promoPage.createPromotion(promoName, "20", "2026-12-20", "2026-12-01");

        Assert.assertTrue(promoPage.hasErrorNotice(), "Phải hiển thị lỗi ngày kết thúc < ngày bắt đầu");
        Assert.assertTrue(promoPage.getErrorNotice().contains("Ngày kết thúc"),
                "Thông báo lỗi thực tế: " + promoPage.getErrorNotice());
    }

    @Test(groups = {"regression", "crud"},
            description = "Tìm kiếm từ khóa không tồn tại hiển thị trạng thái rỗng và nút Đặt lại khôi phục danh sách")
    public void testSearchNotFoundShowsEmptyAndResetRestoresTable() {
        AdminPromotionPage promoPage = signInAsAdmin();
        String createdName = "KM Reset Check " + SEQ.incrementAndGet();
        promoPage.createPromotion(createdName, "10", "2026-11-01", "2026-11-10");
        Assert.assertTrue(promoPage.hasSuccessNotice());

        promoPage.searchByKeyword("KHONG_TON_TAI_XYZ_999");
        Assert.assertTrue(promoPage.isEmptyStateDisplayed(), "Phải hiển thị khung empty state khi không tìm thấy");

        promoPage.resetSearch();
        Assert.assertTrue(promoPage.containsPromotionRow(createdName), "Bấm Đặt lại phải hiển thị lại danh sách");

        promoPage.deletePromotion(createdName);
        Assert.assertTrue(promoPage.hasSuccessNotice());
    }
}
