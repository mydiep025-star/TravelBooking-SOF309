# TravelBooking - Assignment Kiểm Thử Nâng Cao Cùng AI (Java)

Dự án **TravelBooking** (Java 17, Servlet/JSP, JPA/Hibernate, SQL Server) đã được tích hợp đầy đủ **JUnit 5 + Mockito**, **TestNG + Selenium WebDriver (Page Object Model)**, **Extent Reports**, **GitHub Actions CI/CD**, **Test Plan / Test Case (RAG)** và **Minh chứng AI**.

---

## Cấu trúc thư mục dự án

```text
TravelBooking_Assignment/
├── .github/workflows/
│   └── selenium-ci.yml                  # Y5: GitHub Actions CI/CD (push/PR, smoke, upload Artifacts)
├── docs/
│   ├── 01_TestPlan_va_TestCases.md         # Y2: Test Plan ngắn gọn + 118+ Test Case chi tiết
│   ├── 02_MinhChung_AI_Y2_RAG_TestCase.md    # Y2 + Y6: Minh chứng Gen AI + kỹ thuật RAG
│   ├── 03_MinhChung_AI_Y6_TongHop.md         # Y6: Minh chứng AI (POM, Debug stack trace, CI YAML, Code Review)
│   ├── TravelBooking_UseCases_TestCases_PS49550.xlsx # File Excel Use Case & Test Case tổng hợp
│   └── BaoCao_Assignment_KiemThuNangCao_PS49550_DiepHuynhNhuMy.docx # Báo cáo Word hoàn chỉnh
├── src/
│   ├── main/                                 # Y1: Mã nguồn Web App TravelBooking
│   └── test/
│       ├── java/com/TravelBooking/
│       │   ├── admin/servlet/                # Y3: AdminAccount, AdminLogin, AdminPromotion, AdminOperations Tests
│       │   ├── filter/                       # Y3: AuthenticationFilter & AuthorizationFilter Tests
│       │   ├── servlet/                      # Y3: Login, Logout, Register, OTP, ForgotPassword, Booking, TourSearch, Public Tests
│       │   ├── utils/                        # Y3: PasswordUtil, CsrfUtil, CookieUtil, VerificationTokenUtil Tests
│       │   └── selenium/                     # Y4: Selenium + TestNG + Page Object Model + Extent Report
│       │       ├── base/                     # DriverFactory, BaseSeleniumTest, EmbeddedMockServer
│       │       ├── listeners/                # ExtentReportListener
│       │       ├── pages/                    # BasePage, RegisterPage, LoginPage, AdminLoginPage, AdminPromotionPage, TourSearchPage
│       │       └── tests/                    # RegisterFlowTest, LoginFlowTest, PromotionCrudTest, TourSearchFlowTest
│       └── resources/testdata/
│           └── login_data.csv                # Dữ liệu Data-Driven Testing (9 kịch bản) cho LoginFlowTest
├── pom.xml                              # Cấu hình Maven, JUnit 5, Mockito, TestNG, Selenium, ExtentReports
└── testng.xml                           # TestNG Suite hỗ trợ parallel="classes" & ExtentReportListener
```

---

## Hướng dẫn chạy từng yêu cầu (Y1 – Y6)

### 1. Y1 – Build & chạy ứng dụng TravelBooking
1. Đảm bảo đã cài **JDK 17**, **Maven 3.9+**, **SQL Server** (database `TravelBookingDB` cấu hình tại `src/main/resources/META-INF/persistence.xml`) và **Apache Tomcat 8.5/9**.
2. Build file WAR:
   ```bash
   mvn clean package -DskipTests
   ```
3. Deploy `target/TravelBooking-0.0.1-SNAPSHOT.war` lên Tomcat với context path `/TravelBooking` (truy cập `http://localhost:8080/TravelBooking/home`).

### 2. Y3 & Y4 – Chạy Test tự động (JUnit 5 + Selenium + TestNG)
- **Chạy toàn bộ Unit Test + Selenium (chế độ Mock Server + Headless, không cần bật Tomcat/SQL Server):**
  ```bash
  mvn test
  ```
- **Chỉ chạy nhóm `smoke`:**
  ```bash
  mvn test -Dgroups=smoke
  ```
- **Chạy Selenium đánh trực tiếp vào Tomcat + SQL Server đang chạy thật trên máy (khuyến nghị khi quay/demo bảo vệ):**
  ```bash
  mvn test -Ptestng-suite -DmockServer=false -Dheadless=false -Dapp.baseUrl=http://localhost:8080/TravelBooking -Dtest.user=customer01 -Dtest.pass=Pass1234 -Dadmin.user=admin -Dadmin.pass=Admin@123
  ```
- **Xem báo cáo sau khi chạy:**
  - Extent Report: `target/extent-reports/ExtentReport.html`
  - TestNG Report (khi chạy `-Ptestng-suite` hoặc Run As -> TestNG Suite trên `testng.xml`): `target/surefire-reports/emailable-report.html` và `target/surefire-reports/index.html`

### 3. Y5 – Đưa code lên GitHub & chạy GitHub Actions
```bash
git init
git add .
git commit -m "Complete TravelBooking Assignment Y1-Y6 (JUnit 5, Selenium TestNG, CI/CD)"
git branch -M main
git remote add origin https://github.com/<username>/<repo-name>.git
git push -u origin main
```
Sau khi push, vào tab **Actions** trên GitHub để xem workflow `TravelBooking CI/CD - JUnit, TestNG & Selenium` tự động chạy, hoặc bấm **Run workflow** để chọn chạy `smoke` / `all` và tải **Artifacts** (`travelbooking-test-reports-chrome`).

---

## Đóng gói nộp bài LMS
Nén toàn bộ thư mục `TravelBooking_Assignment` (sau khi chạy `mvn test` để có thêm kết quả/report nếu giảng viên yêu cầu, nhớ xóa thư mục `target/` nếu file zip quá nặng nhưng giữ nguyên `docs/`, `.github/`, `src/`, `pom.xml`, `testng.xml`) và đặt tên đúng quy định:
> `<Tên>_<Mã Môn>_Assignment.zip` (Ví dụ: `My_SOF309_Assignment.zip`)

---

## Gợi ý câu hỏi bảo vệ trước Giảng viên
1. **Tại sao phải dùng `Mockito.mockStatic(JpaUtil.class)` và Lazy Initialization trong `JpaUtil`?** -> Để cô lập tầng Servlet/Business Logic khỏi kết nối SQL Server thật khi chạy Unit Test (Y3) và trên CI/CD (Y5).
2. **Làm sao chạy chung cả JUnit 5 và TestNG trong cùng 1 dự án Maven?** -> Sử dụng `org.junit.support:testng-engine` trên JUnit Platform để lệnh `mvn test -Dgroups=smoke` lọc được cả `@Tag("smoke")` của JUnit 5 và `@Test(groups="smoke")` của TestNG, đồng thời giữ profile `-Ptestng-suite` + `testng.xml` để xuất báo cáo TestNG gốc.
3. **Kỹ thuật RAG trong Y2 khác gì prompt ChatGPT thông thường?** -> Ta trích xuất trực tiếp Business Rules từ code (`RegisterServlet`, `BookingCheckoutServlet`, `AdminPromotionServlet`...) đưa vào Context để AI sinh Test Case bám sát tên field, regex, boundary thật của hệ thống thay vì đoán mò.
4. **Cách tránh Flaky Test trong Selenium (Y4)?** -> Áp dụng Page Object Model (`BasePage`), dùng `WebDriverWait` (Explicit Wait) thay cho `Thread.sleep()`, xử lý `StaleElementReferenceException`, gán `<input type="date">` bằng `JavascriptExecutor` chuẩn ISO `yyyy-MM-dd`, và dùng `Alert` wait khi xóa.
