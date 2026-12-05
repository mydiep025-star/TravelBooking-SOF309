# Minh Chứng Sử Dụng AI Toàn Diện (Y6)

Tài liệu này tổng hợp đầy đủ minh chứng cho 5 giai đoạn bắt buộc theo bảng yêu cầu **Y6** trong đề Assignment (Giai đoạn 1 đã trình bày chi tiết kèm RAG context ở [02_MinhChung_AI_Y2_RAG_TestCase.md](./02_MinhChung_AI_Y2_RAG_TestCase.md)).

---

## Giai đoạn 1: Thiết kế Test Case & Test Plan (Gen AI + RAG)
- **Minh chứng đầy đủ:** Xem [02_MinhChung_AI_Y2_RAG_TestCase.md](./02_MinhChung_AI_Y2_RAG_TestCase.md) và bảng kết quả cuối trong [01_TestPlan_va_TestCases.md](./01_TestPlan_va_TestCases.md).

---

## Giai đoạn 2: Viết Page Object & Test Script (Cursor AI / Gen AI)

### 2.1. Prompt viết Page Object & Test Script
```text
Dựa trên DOM của trang /admin/promotions (nút tạo a[href*='action=create'], ô tìm kiếm form.searchbar input[name='keyword'], modal .modal.show với input[name='promotionName'], discountPercent, startDate, endDate, nút xóa button[title='Xóa'] có confirm alert), hãy viết class AdminPromotionPage theo Page Object Model (Selenium 4 + Java 17) và TestNG test kiểm thử trọn vẹn luồng Create -> Search -> Update -> Delete.
```

### 2.2. So sánh Code AI sinh ban đầu vs Code cuối cùng

| Tiêu chí | Phiên bản AI sinh ban đầu | Phiên bản cuối cùng đã chỉnh sửa |
|---|---|---|
| **Cơ chế chờ (Wait)** | AI dùng `Thread.sleep(2000)` sau khi mở modal và sau khi submit form -> chậm và dễ flaky khi CI chạy chậm. | Tách lớp cha `BasePage` dùng `WebDriverWait` (`ExpectedConditions.visibilityOfElementLocated`, `elementToBeClickable`), bỏ toàn bộ `Thread.sleep()`. |
| **Nhập ngày (`<input type="date">`)** | AI dùng `driver.findElement(...).sendKeys("2026-10-01")` -> dễ sai thứ tự ngày/tháng trên Chrome locale `vi-VN` vs `en-US` trên Linux CI. | Viết helper `setDateValue()` dùng `JavascriptExecutor` gán chuẩn ISO `yyyy-MM-dd` và bắn sự kiện `input` + `change`. |
| **Xử lý `confirm()` khi Delete** | AI click nút Xóa rồi assert ngay -> gây `UnhandledAlertException`. | Bổ sung `wait.until(ExpectedConditions.alertIsPresent()).accept()` trong `AdminPromotionPage.deletePromotion()`. |
| **Chống `StaleElementReferenceException`** | Không có xử lý khi DOM re-render lúc lọc bảng. | Thêm retry 1 lần khi bắt `StaleElementReferenceException` trong `BasePage.click()`. |
| **Đa trình duyệt & CI** | Khởi tạo cứng `new ChromeDriver()`. | Viết `DriverFactory` hỗ trợ Chrome/Firefox/Edge + `-Dheadless=true`, quản lý `ThreadLocal<WebDriver>` an toàn khi chạy `parallel="classes"`, kèm `ExtentReportListener` tự chụp screenshot base64 khi Fail. |

---

## Giai đoạn 3: Xử Lý Lỗi & Debug (Đưa Stack Trace cho AI phân tích)

### Lỗi 1: Maven build sai `<sourceDirectory>` khi cấu trúc chuẩn hóa từ Eclipse WTP
- **Log lỗi:**
  ```text
  [ERROR] Failed to execute goal org.apache.maven.plugins:maven-compiler-plugin:3.13.0:compile
  [ERROR] Source directory 'src' compiles 'main.java.com.TravelBooking.entity.Account' -> package com.TravelBooking.entity does not match file path
  ```
- **Phân tích từ AI:** Trong `pom.xml` cũ có `<sourceDirectory>src</sourceDirectory>`, khiến Maven xem `src/` là gốc package Java thay vì `src/main/java/`. Ngoài ra project không có `WEB-INF/web.xml` (dùng `@WebServlet`), nên `maven-war-plugin` mặc định sẽ báo lỗi thiếu `web.xml`.
- **Cách sửa đã áp dụng:** Xóa thẻ `<sourceDirectory>src</sourceDirectory>` để Maven dùng chuẩn `src/main/java` và `src/test/java`; thêm `<failOnMissingWebXml>false</failOnMissingWebXml>` vào `maven-war-plugin`.

### Lỗi 2: Unit Test Servlet văng `ExceptionInInitializerError` và `NullPointerException` ở `getServletContext()`
- **Log lỗi (Stack Trace):**
  ```text
  java.lang.ExceptionInInitializerError
      at com.TravelBooking.servlet.BookingCheckoutServlet.doGet(BookingCheckoutServlet.java:40)
  Caused by: javax.persistence.PersistenceException: Unable to build Hibernate SessionFactory
      at com.TravelBooking.utils.JpaUtil.<clinit>(JpaUtil.java:17)

  java.lang.NullPointerException: Cannot invoke "javax.servlet.ServletContext.log(String, Throwable)" because the return value of "com.TravelBooking.servlet.RegisterServlet.getServletContext()" is null
      at com.TravelBooking.servlet.RegisterServlet.doPost(RegisterServlet.java:74)
  ```
- **Prompt gửi AI:** *"Khi chạy JUnit 5 mock test cho BookingCheckoutServlet và RegisterServlet không có SQL Server, tôi gặp 2 stack trace trên. Hãy giải thích nguyên nhân gốc rễ và cách khắc phục không làm hỏng code chạy trên Tomcat."*
- **Hỗ trợ của AI & Cách sửa:**
  1. `JpaUtil` khởi tạo `EntityManagerFactory` trong block `static { ... }`, nên ngay khi lớp được load đã cố kết nối SQL Server `localhost:1433`. Đã refactor `JpaUtil` sang **lazy initialization** (double-checked locking) -> `MockedStatic<JpaUtil>` trong JUnit chạy tức thì không cần DB.
  2. `HttpServlet.getServletContext()` lấy từ `ServletConfig` được Tomcat truyền vào qua `init(ServletConfig)`. Trong unit test thuần, cần mock `ServletConfig`/`ServletContext` và gọi `servlet.init(servletConfig)` trong `@BeforeEach`.

### Lỗi 3: Selenium `ElementNotInteractableException` / sai định dạng ngày & `UnhandledAlertException` trên trang Khuyến mãi
- **Log lỗi:**
  ```text
  org.openqa.selenium.UnhandledAlertException: unexpected alert open: {Alert text : Xóa khuyến mãi này?}
  ```
- **Phân tích của AI:** Nút xóa trong `promotions.jsp` gắn `onsubmit="return confirm('Xóa khuyến mãi này?')"`. Khi Selenium click xong mà chưa xử lý hộp thoại confirm của trình duyệt, lệnh tiếp theo sẽ văng `UnhandledAlertException`.
- **Cách sửa:** Dùng `wait.until(ExpectedConditions.alertIsPresent()).accept()` ngay sau hành động click xóa.

---

## Giai đoạn 4: Viết GitHub Actions Workflow

### 4.1. Prompt sinh Workflow
```text
Hãy viết file .github/workflows/selenium-ci.yml cho dự án Maven Java 17 (JUnit 5 + TestNG + Selenium):
- Trigger khi push hoặc pull_request vào main/master và cho phép chạy tay workflow_dispatch chọn group (smoke / all) và browser (chrome / firefox).
- Chạy trên ubuntu-latest, setup JDK 17, cache Maven.
- Cài Chrome headless, build WAR, chạy test theo group smoke hoặc all.
- Xuất cả TestNG report và Extent Report lên GitHub Actions Artifacts (kể cả khi test fail).
- Có step thông báo Pass/Fail rõ ràng.
```

### 4.2. Giải thích từng thành phần trong `.github/workflows/selenium-ci.yml`
1. **`on:` (`push`, `pull_request`, `workflow_dispatch`):** Tự động chạy CI khi có commit/PR vào `main`/`master`, đồng thời cho phép người dùng bấm *Run workflow* chọn `test_group` (`smoke` hoặc `all`) và `browser` (`chrome` hoặc `firefox`).
2. **`jobs.build-and-test.strategy.matrix`:** Cấu hình ma trận trình duyệt chạy trên `ubuntu-latest` (`fail-fast: false`).
3. **`actions/checkout@v4`:** Tải toàn bộ mã nguồn từ GitHub repository vào runner.
4. **`actions/setup-java@v4` (với `cache: 'maven'`):** Cài đặt JDK 17 (Temurin) và tự động cache thư mục `~/.m2/repository` giúp các lần chạy sau nhanh hơn.
5. **`browser-actions/setup-chrome@v1`:** Đảm bảo Google Chrome tương thích sẵn sàng cho Selenium chạy ở chế độ `--headless=new`.
6. **`mvn -B package -DskipTests`:** Kiểm tra biên dịch toàn bộ project và đóng gói file `.war` trước khi chạy test.
7. **`Run JUnit 5 & Selenium Tests`:** Thực thi `mvn -B test -Dgroups=smoke ...` khi chọn `smoke`, hoặc toàn bộ test khi chọn `all`, truyền `-Dheadless=true -DmockServer=true` để Selenium chạy với `EmbeddedMockServer` mà không cần SQL Server.
8. **`Generate Native TestNG Suite Report` (`if: always()`):** Chạy profile `-Ptestng-suite` để sinh đầy đủ `emailable-report.html` và `index.html` của TestNG.
9. **`actions/upload-artifact@v4` (`if: always()`):** Upload thư mục `target/surefire-reports/` và `target/extent-reports/` lên tab Artifacts của GitHub Actions dù test Pass hay Fail.
10. **`Notify CI Result` (`if: success()` / `if: failure()`):** In thông báo tổng kết rõ ràng trên console log của Actions.

---

## Giai đoạn 5: Tối Ưu & Review Code (AI Đề Xuất + Quyết Định Của Sinh Viên)

| STT | Đề xuất cải tiến từ AI Review | Quyết định của bạn | Lý do chi tiết |
|---|---|---|---|
| 1 | Refactor `JpaUtil` sang khởi tạo lười (Lazy Init) để tránh kết nối DB khi class mới được load trong test. | **Chấp nhận & Đã áp dụng** | Giải quyết triệt để lỗi `ExceptionInInitializerError` khi mock `JpaUtil` trong JUnit 5, đồng thời giữ nguyên hành vi thread-safe trên Tomcat. |
| 2 | Chuẩn hóa `pom.xml` (bỏ `<sourceDirectory>src</sourceDirectory>`, dùng `testng-engine` để `mvn test -Dgroups=smoke` chạy đồng thời cả JUnit 5 `@Tag("smoke")` và TestNG `groups="smoke"`). | **Chấp nhận & Đã áp dụng** | Đảm bảo chỉ cần 1 lệnh Maven chuẩn trong CI/CD là chạy được cả hai framework test và lọc đúng group `smoke`. |
| 3 | Bổ sung `EmbeddedMockServer` bật qua `-DmockServer=true` để Selenium chạy xanh trên GitHub Actions không cần SQL Server. | **Chấp nhận & Đã áp dụng** | Khi chạy local bảo vệ với Tomcat + SQL Server chỉ cần `-DmockServer=false`; khi push GitHub Actions CI tự động chạy Chrome Headless thật qua `EmbeddedMockServer`. |
| 4 | Không hard-code mật khẩu SQL Server thật trong `src/main/resources/META-INF/persistence.xml` khi đưa lên GitHub public. | **Ghi nhận (Khuyến nghị bảo mật)** | Giữ nguyên cấu trúc hiện tại để Y1 chạy ngay trên máy cá nhân, nhưng ghi chú trong `README.md` nên đổi sang biến môi trường / file cấu hình riêng nếu repo để Public. |
| 5 | Thêm `ThreadLocal<WebDriver>` và `ConcurrentHashMap` trong mock server để hỗ trợ `parallel="classes"` trong `testng.xml`. | **Chấp nhận & Đã áp dụng** | Tránh xung đột phiên trình duyệt giữa các luồng TestNG khi bật chạy song song `thread-count="2"`. |
| 6 | Tách thêm `TourSearchPage` và `TourSearchFlowTest` cho luồng tìm kiếm/lọc tour từ Trang chủ (`/home` -> `/tours`). | **Chấp nhận & Đã áp dụng** | Mở rộng phạm vi Selenium UI lên 4 test class (27 kịch bản TestNG, gồm Data-Driven 9 dòng CSV và CRUD Khuyến mãi đầy đủ cả negative validation). |
| 7 | Bổ sung fallback an toàn trong `DriverFactory` nếu `WebDriverManager` chạy offline + xử lý thực tế lỗi JUnit 5 `@CsvSource` escaped comma. | **Chấp nhận & Đã áp dụng** | Đảm bảo 106/106 JUnit 5 executions chạy xanh hoàn toàn và Selenium tương thích cả Chrome/Edge với Selenium Manager. |

---

## Giai đoạn 3 (Bổ sung thực tế): Debug lỗi JUnit 5 `@CsvSource` và truy cập `protected` khi chạy test

- **Log lỗi thực tế:**
  ```text
  [2] Nguyen Van A, abc, ... -> Wanted: "Tên đăng nhập gồm 4–40 ký tự: chữ\"
  Actual: "Tên đăng nhập gồm 4–40 ký tự: chữ, số, dấu chấm hoặc gạch dưới."
  error: doGet(HttpServletRequest,HttpServletResponse) has protected access in HomeServlet
  ```
- **Phân tích từ AI & Khắc phục:**
  1. JUnit 5 `@CsvSource` dùng dấu nháy đơn `'...'` để bọc chuỗi chứa dấu phẩy `,` chứ không thoát bằng `\,`. Đã đổi sang `'Tên đăng nhập gồm 4–40 ký tự: chữ, số, dấu chấm hoặc gạch dưới.'`.
  2. Các lớp test cần đặt đúng package tương ứng với Servlet (`com.TravelBooking.servlet` / `com.TravelBooking.admin.servlet`) để gọi trực tiếp phương thức `protected doGet/doPost`. Sau khi sửa, toàn bộ **106/106 JUnit 5 executions đều PASS**.

### Lỗi 4 (Thực tế khi chạy Eclipse & Selenium): Mockito `MockMaker`, chờ reload `TourSearchPage` và padding SĐT `RegisterFlowTest`
- **Log lỗi thực tế:**
  ```text
  java.lang.IllegalStateException: Could not initialize plugin: interface org.mockito.plugins.MockMaker
  java.lang.AssertionError: Danh sách chưa sắp xếp giá tăng dần tại vị trí 3 expected [true] but found [false]
  org.openqa.selenium.TimeoutException: Expected condition failed: waiting for url to contain "/verify-registration"
  ```
- **Phân tích từ AI & Cách sửa đã áp dụng:**
  1. **Mockito `MockMaker` trên JDK 17:** Bổ sung `-javaagent:${settings.localRepository}/net/bytebuddy/byte-buddy-agent/1.15.10/byte-buddy-agent-1.15.10.jar` vào `maven-surefire-plugin` (`pom.xml`) và Eclipse VM arguments -> **106/106 JUnit 5 PASS**.
  2. **`TourSearchPage.filterTours`:** Chụp phần tử cũ `WebElement oldHeading = waitVisible(RESULT_HEADING);` trước khi bấm submit rồi chờ `wait.until(ExpectedConditions.stalenessOf(oldHeading));` để đảm bảo trang mới `?sort=price-asc` tải xong trước khi đọc giá tour.
  3. **`RegisterFlowTest`:** Đổi `String.valueOf(System.currentTimeMillis() % 100000)` sang `String.format("%05d", System.currentTimeMillis() % 100000)` để SĐT `"09091" + unique` luôn đủ 10 chữ số, hết flaky -> **27/27 Selenium UI PASS (133/133 toàn dự án)**.
