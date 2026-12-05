# TravelBooking - Test Plan & Bộ Test Case Chi Tiết (Y2)

## 1. Test Plan Ngắn Gọn

### 1.1. Thông tin chung
- **Tên dự án:** TravelBooking (Hệ thống đặt tour du lịch trực tuyến - Java Servlet/JSP + JPA/Hibernate + SQL Server)
- **Mục tiêu kiểm thử:** Đảm bảo các chức năng nghiệp vụ cốt lõi (Xác thực, Đăng ký OTP, Tìm kiếm & Xem chi tiết tour, Đặt tour & Thanh toán, Quản trị Khuyến mãi/Tour/Phân quyền) hoạt động chính xác theo Business Rules, xử lý ngoại lệ an toàn, không lỗi bảo mật CSRF/phân quyền.
- **Phạm vi kiểm thử (Scope):**
  - **Unit / Controller Test (JUnit 5 + Mockito - 16 test classes, 91 Test Cases / 106 lượt chạy PASS):** `PasswordUtil`, `CsrfUtil`, `CookieUtil`, `VerificationTokenUtil`, `AuthorizationFilter`, `AuthenticationFilter`, `LoginServlet`, `LogoutServlet`, `RegisterServlet`, `RegistrationVerificationServlet`, `ForgotPasswordServlet`, `BookingCheckoutServlet`, `TourSearchServlet`, `TourDetailServlet`, `HomeServlet`, `PromotionsServlet`, `ContactServlet`, `AdminLoginServlet`, `AdminAccountServlet`, `AdminPromotionServlet`, `AdminOperationsServlet`.
  - **UI Automation Test (Selenium WebDriver + TestNG + Page Object Model - 4 test classes, 27 kịch bản):** Luồng Đăng ký (`/register`), Đăng nhập Data-Driven (`/login` với 9 dòng CSV & `/admin-login`), Tìm kiếm & Lọc Tour (`/home` -> `/tours`), CRUD & Validation Khuyến mãi (`/admin/promotions`).
- **Kỹ thuật thiết kế Test Case:**
  1. **Phân vùng tương đương (Equivalence Partitioning):** Phân chia input hợp lệ / không hợp lệ cho Email, SĐT, Username, Mật khẩu, Ngân sách lọc tour (`under-3m`, `3m-5m`, `above-5m`).
  2. **Phân tích giá trị biên (Boundary Value Analysis):** Độ dài Họ tên (2–100), Username (4–40), Password (8–72), Mức giảm giá Khuyến mãi (0, 1, 100, 101), Số chỗ đặt (`quantity` vs `availableSeats`), Tour ID (`<= 0`).
  3. **Bảng quyết định (Decision Table):** Kiểm tra tổ hợp điều kiện Đăng nhập (Username đúng/sai × Password đúng/sai × Remember Me), Phân quyền (Chưa login / Customer / Admin × URL `/admin/*` / `/customer/*`).
  4. **Chuyển đổi trạng thái (State Transition):** Luồng Đăng ký -> Gửi OTP -> Xác thực OTP -> Login; Luồng Đặt tour -> Lock `PESSIMISTIC_WRITE` -> Trừ chỗ -> Tạo `Booking`/`Payment`.
- **Tiêu chí hoàn thành (Exit Criteria):**
  - 100% Test Case nhóm `smoke` Pass trên Local và GitHub Actions CI.
  - Không còn lỗi blocker ở các luồng Authentication, Authorization, Booking Transaction và Admin CRUD.
  - Xuất đầy đủ TestNG Report (`target/surefire-reports/`) và Extent Report (`target/extent-reports/ExtentReport.html`).

---

## 2. Bộ Business Rules (Trích xuất làm ngữ cảnh RAG từ Source Code)

1. **PasswordUtil:** Mã hóa PBKDF2WithHmacSHA256 (`210,000` iterations, salt 16 bytes, key 256-bit), format `pbkdf2_sha256$210000$<salt>$<hash>`. Hỗ trợ tương thích mật khẩu plaintext cũ khi `login()` thành công sẽ tự động re-hash.
2. **LoginServlet (`/login`):**
   - Nếu session đã có `user` -> redirect `/home`.
   - `username` hoặc `password` rỗng -> báo lỗi `"Vui lòng nhập tên đăng nhập và mật khẩu."`.
   - Sai thông tin hoặc `status = false` -> báo lỗi `"Tên đăng nhập hoặc mật khẩu không đúng."`.
   - Tick `remember=true` -> tạo HTTP-only cookie `rememberUser` sống 7 ngày.
3. **RegisterServlet (`/register`):**
   - `fullName`: 2–100 ký tự.
   - `username`: regex `^[A-Za-z0-9._]{4,40}$`, không trùng trong DB.
   - `phone`: đúng 10 chữ số, bắt đầu bằng `0` (`^0\d{9}$`).
   - `email`: độ dài `<= 100`, đúng định dạng email, không trùng trong DB.
   - `password`: 8–72 ký tự, bắt buộc chứa cả chữ cái và chữ số; phải khớp `confirmPassword`.
   - `acceptTerms`: bắt buộc `"true"`.
   - Thành công -> sinh OTP 6 chữ số, gửi email, lưu `RegistrationChallenge` vào session và redirect `/verify-registration`.
4. **BookingCheckoutServlet (`/booking`, `/checkout`):**
   - Chưa đăng nhập -> redirect `/login?required=booking`.
   - `doGet`: tour không tồn tại / bị ẩn (`status = false`) / hết chỗ (`availableSeats <= 0`) -> forward `booking-fail.jsp`. Nếu hợp lệ, `quantity` được giới hạn `Math.min(quantity, availableSeats)`, `totalAmount = price * quantity`.
   - `doPost`: kiểm tra `CsrfUtil.isValid(request)` (sai trả 403), `paymentMethod` thuộc `vnpay|momo|banking|cash`, khóa bi quan `LockModeType.PESSIMISTIC_WRITE`, trừ `availableSeats`, tạo `Booking`, `BookingDetail`, `Payment` trong transaction.
5. **TourSearchServlet (`/tours`) & TourDetailServlet (`/tour-detail`):**
   - Budget: `under-3m` (`<= 3,000,000`), `3m-5m` (`3,000,000..5,000,000`), `above-5m` (`>= 5,000,000`). Page size = 9, `page` bị clamp trong `[1, totalPages]`.
   - `TourDetailServlet`: `id <= 0` hoặc không phải số -> 400; không tìm thấy tour active -> 404.
6. **AdminPromotionServlet (`/admin/promotions`) & AdminOperationsServlet (`/admin/tours`):**
   - Bắt buộc CSRF token hợp lệ (sai trả 403).
   - Promotion: `discountPercent` trong `[1, 100]`, tên không trùng, `endDate >= startDate`; không cho xóa nếu đang gắn trong `TourPromotion`.
   - Tour: `returnDate >= departureDate`, `duration >= 1`, `price >= 0`, `availableSeats >= 0`; không cho xóa nếu đã có `BookingDetail`.
7. **AuthorizationFilter:** Bảo vệ `/admin/*`, `/employee/*`, `/customer/*`. Chưa login -> redirect `/admin-login` (nếu vào `/admin/*`) hoặc `/login`; sai role -> HTTP 403.

---

## 3. Danh Sách Test Case Chi Tiết (Cập nhật sau thực thi Y3 & Y4)

### 3.1. Nhóm JUnit 5 Unit & Controller Test (`src/test/java` — 106/106 executions PASS)

| TC ID | Module / Servlet | Kỹ thuật | Test Scenario | Test Data | Expected Result | Mapping Method (JUnit 5) | Group | Status |
|---|---|---|---|---|---|---|---|---|
| TC_PASS_01 | PasswordUtil | Equivalence | Hash tạo chuỗi chuẩn PBKDF2 | `"Secret@123"` | Bắt đầu `pbkdf2_sha256$210000$`, gồm 4 phần | `PasswordUtilTest#shouldGenerateValidPbkdf2HashFormat` | smoke | Pass |
| TC_PASS_02 | PasswordUtil | Equivalence | Hai lần hash cùng password cho salt khác nhau | `"Pass1234"` | `hash1 != hash2`, đều verify `true` | `PasswordUtilTest#shouldGenerateDifferentHashesForSamePassword` | smoke | Pass |
| TC_PASS_03 | PasswordUtil | Equivalence | Verify đúng các mật khẩu mạnh/dài | `Abc12345`, `TravelBooking@2026!` | Trả về `true` | `PasswordUtilTest#shouldVerifyMatchingPasswords` | regression | Pass |
| TC_PASS_04 | PasswordUtil | Equivalence | Verify sai mật khẩu / khác hoa thường | `Pass1234` vs `pass1234` | Trả về `false` | `PasswordUtilTest#shouldRejectNonMatchingPasswords` | regression | Pass |
| TC_PASS_05 | PasswordUtil | Boundary/Error | Đầu vào `null` hoặc chuỗi hash sai cấu trúc | `null`, `"pbkdf2_sha256$invalid"` | Trả về `false`, không văng lỗi | `PasswordUtilTest#shouldHandleNullAndMalformedStoredHashSafely` | regression | Pass |
| TC_PASS_06 | PasswordUtil | Compatibility | Verify mật khẩu plaintext cũ | `"legacy123"` vs `"legacy123"` | Trả về `true` | `PasswordUtilTest#shouldSupportLegacyPlaintextVerification` | regression | Pass |
| TC_PASS_07 | PasswordUtil | Error Guessing | Hash tham số `null` | `null` | Ném `NullPointerException` | `PasswordUtilTest#shouldThrowWhenHashingNullPassword` | regression | Pass |
| TC_CSRF_01 | CsrfUtil | State | Sinh và tái sử dụng CSRF token trong 1 session | 2 lần gọi `CsrfUtil.token()` | `token1.equals(token2)` | `CsrfUtilTest#shouldGenerateAndReuseCsrfTokenPerSession` | smoke | Pass |
| TC_CSRF_02 | CsrfUtil | Decision Table | Hợp lệ khi token request khớp session | `csrfToken = token` | `isValid` trả về `true` | `CsrfUtilTest#shouldValidateMatchingToken` | smoke | Pass |
| TC_CSRF_03 | CsrfUtil | Decision Table | Từ chối token null/sai/chưa có trong session | `"tampered-token"`, `null` | `isValid` trả về `false` | `CsrfUtilTest#shouldRejectMissingOrMismatchedToken` | regression | Pass |
| TC_AUTHZ_01 | AuthorizationFilter | Decision Table | Chưa login vào `/admin/tours` | `session = null` | Redirect `/admin-login` | `AuthorizationFilterTest#shouldRedirectUnauthenticatedAdminRequestToAdminLogin` | smoke | Pass |
| TC_AUTHZ_02 | AuthorizationFilter | Decision Table | Chưa login vào `/customer/profile` | `user = null` | Redirect `/login` | `AuthorizationFilterTest#shouldRedirectUnauthenticatedCustomerRequestToLogin` | smoke | Pass |
| TC_AUTHZ_03 | AuthorizationFilter | Decision Table | Role `Customer` truy cập `/admin/promotions` | `role = Customer` | Trả về HTTP 403 | `AuthorizationFilterTest#shouldReturn403WhenCustomerAccessesAdminRoute` | smoke | Pass |
| TC_AUTHZ_04 | AuthorizationFilter | Decision Table | Role `Admin` truy cập `/admin/promotions` | `role = Admin` | Gọi `chain.doFilter()` | `AuthorizationFilterTest#shouldAllowAdminAccessToAdminRoute` | smoke | Pass |
| TC_LOGIN_01 | LoginServlet | State | Đã có user trong session gọi `doGet` | `session.user != null` | Redirect `/home` | `LoginServletTest#shouldRedirectToHomeWhenAlreadyLoggedIn` | smoke | Pass |
| TC_LOGIN_02 | LoginServlet | State | `doGet` có cookie `rememberUser` và `registered=success` | `cookie=nguyenvana` | Forward `login.jsp` kèm banner thành công | `LoginServletTest#shouldForwardWithRememberedUserAndSuccessBanner` | regression | Pass |
| TC_LOGIN_03 | LoginServlet | Boundary | `doPost` username toàn khoảng trắng | `"   "`, `"12345678"` | Forward kèm lỗi nhập thiếu | `LoginServletTest#shouldShowErrorWhenUsernameOrPasswordIsEmpty` | smoke | Pass |
| TC_LOGIN_04 | LoginServlet | Decision Table | `doPost` sai thông tin đăng nhập | `"wronguser"`, `"WrongPass1"` | Forward kèm lỗi sai tài khoản | `LoginServletTest#shouldShowErrorWhenCredentialsAreInvalid` | smoke | Pass |
| TC_LOGIN_05 | LoginServlet | Decision Table | `doPost` đúng tài khoản + `remember=true` | `"traveler01"`, `"ValidPass1"` | Tạo cookie 7 ngày, redirect `/home` | `LoginServletTest#shouldLoginSuccessfullyWithRememberCookie` | smoke | Pass |
| TC_LOGIN_06 | LoginServlet | State | `doPost` tài khoản plaintext cũ | `password="plainPass1"` | Re-hash PBKDF2 & gọi `dao.update()` | `LoginServletTest#shouldUpgradePlaintextPasswordOnSuccessfulLogin` | regression | Pass |
| TC_REG_01..07 | RegisterServlet | BVA + EP | Các input sai: tên 1 ký tự, user 3 ký tự, SĐT đầu 1, email sai, pass không có số, confirm lệch, chưa tick điều khoản | Xem `@CsvSource` trong `RegisterServletTest` | Forward `register.jsp` với thông báo lỗi đúng rule | `RegisterServletTest#shouldRejectInvalidRegistrationInputs` | regression | Pass |
| TC_REG_08 | RegisterServlet | Equivalence | Username đã tồn tại trong DB | `"nguyenvana.01"` | Báo lỗi `"Tên đăng nhập đã được sử dụng."` | `RegisterServletTest#shouldRejectDuplicateUsername` | smoke | Pass |
| TC_REG_09 | RegisterServlet | State | Đăng ký hợp lệ gửi OTP 6 số | Dữ liệu hợp lệ đủ 7 trường | Gửi mail OTP, lưu session, redirect `/verify-registration` | `RegisterServletTest#shouldSendOtpAndRedirectOnValidRegistration` | smoke | Pass |
| TC_REG_10 | RegisterServlet | Error Handling | Lỗi SMTP khi gửi OTP | `MailService` ném `RuntimeException` | Báo lỗi thân thiện `"Không thể gửi mã OTP..."` | `RegisterServletTest#shouldShowFriendlyErrorWhenMailFails` | regression | Pass |
| TC_BOOK_01 | BookingCheckoutServlet | State | `doGet` khi chưa đăng nhập | `session = null` | Redirect `/login?required=booking` | `BookingCheckoutServletTest#shouldRedirectToLoginWhenNotSignedIn` | smoke | Pass |
| TC_BOOK_02 | BookingCheckoutServlet | Boundary | `doGet` đặt `quantity=10` khi chỉ còn 3 chỗ | `availableSeats=3, quantity=10` | Cap `quantity=3`, `totalAmount=7,500,000` | `BookingCheckoutServletTest#shouldCalculateTotalAmountAndCapQuantityOnDoGet` | smoke | Pass |
| TC_BOOK_03 | BookingCheckoutServlet | Security | `doPost` sai CSRF token | `csrfToken="fake-token"` | Trả về HTTP 403 Forbidden | `BookingCheckoutServletTest#shouldReturn403WhenCsrfInvalid` | regression | Pass |
| TC_BOOK_04 | BookingCheckoutServlet | Transaction | `doPost` không đủ chỗ | `availableSeats=1, quantity=4` | Rollback transaction, forward `booking-fail.jsp` | `BookingCheckoutServletTest#shouldRollbackWhenSeatsInsufficient` | regression | Pass |
| TC_BOOK_05 | BookingCheckoutServlet | State | `doPost` thanh toán thành công qua MoMo | `tourId=5, qty=2, seats=5` | Còn 3 chỗ, persist Booking/Detail/Payment, forward `booking-successess.jsp` | `BookingCheckoutServletTest#shouldCompleteBookingAndDeductSeats` | smoke | Pass |
| TC_TOUR_01 | TourSearchServlet | EP + BVA | Lọc `budget=under-3m`, `page=5` vượt `totalPages=1` | `keyword="Đà Lạt"`, `budget="under-3m"` | Query `maxPrice=3,000,000`, `currentPage=1` | `TourSearchAndDetailServletTest#shouldFilterByBudgetAndPaginateInTourSearch` | smoke | Pass |
| TC_TOUR_02 | TourDetailServlet | Boundary | ID âm (`id=-5`) | `id="-5"` | Trả HTTP 400 Bad Request | `TourSearchAndDetailServletTest#shouldReturn400WhenTourIdInvalid` | smoke | Pass |
| TC_TOUR_03 | TourDetailServlet | Equivalence | ID không tồn tại (`id=999`) | `id="999"` | Trả HTTP 404 Not Found | `TourSearchAndDetailServletTest#shouldReturn404WhenTourNotFound` | regression | Pass |
| TC_PROMO_01 | AdminPromotionServlet | Boundary | Mức giảm ngoài biên (`150%`) | `discountPercent=150` | Rollback, báo lỗi `"Mức giảm phải từ 1 đến 100%"` | `AdminPromotionAndOperationsServletTest#shouldRejectInvalidDiscountPercent` | smoke | Pass |
| TC_PROMO_02 | AdminPromotionServlet | Equivalence | Tạo khuyến mãi hợp lệ | `20%`, `2026-09-01..2026-09-30` | `em.persist()`, commit, notice thành công | `AdminPromotionAndOperationsServletTest#shouldCreateValidPromotion` | smoke | Pass |
| TC_PROMO_03 | AdminPromotionServlet | Constraint | Xóa khuyến mãi đang áp dụng cho tour | `TourPromotion` count = 2 | Rollback, không gọi `em.remove()` | `AdminPromotionAndOperationsServletTest#shouldPreventDeletingUsedPromotion` | regression | Pass |
| TC_ADMIN_TOUR_01 | AdminOperationsServlet | Boundary | Ngày về trước ngày khởi hành | `dep=2026-10-15, ret=2026-10-10` | Rollback, báo lỗi `"Ngày về phải sau ngày khởi hành"` | `AdminPromotionAndOperationsServletTest#shouldRejectTourWhenReturnDateBeforeDepartureDate` | regression | Pass |
| TC_PROMO_04 | AdminPromotionServlet | Boundary | 4 mức giảm ngoài biên (`0, -1, 101, 200`) | `discountPercent = 0, -1, 101, 200` | Rollback transaction, báo lỗi `1..100%` | `AdminPromotionAndOperationsServletTest#shouldRejectOutOfRangeDiscountBoundaries` | regression | Pass |
| TC_PROMO_05 | AdminPromotionServlet | Equivalence | Trùng tên khuyến mãi | `"Uu dai he"` | Rollback, báo `"Tên khuyến mãi đã tồn tại"` | `AdminPromotionAndOperationsServletTest#shouldRejectDuplicatePromotionName` | regression | Pass |
| TC_PROMO_06 | AdminPromotionServlet | Boundary | `endDate < startDate` | `2026-12-20 .. 2026-12-10` | Rollback, báo lỗi ngày kết thúc | `AdminPromotionAndOperationsServletTest#shouldRejectPromotionWhenEndDateBeforeStartDate` | regression | Pass |
| TC_PROMO_07 | AdminPromotionServlet | State/Security | Xóa KM chưa dùng & CSRF sai | `id=20; csrf=tampered` | Xóa thành công; CSRF sai trả 403 | `AdminPromotionAndOperationsServletTest#shouldDeleteUnusedPromotionAndRejectBadCsrf` | regression | Pass |
| TC_ADMIN_TOUR_02 | AdminOperationsServlet | Equivalence | Tạo Tour hợp lệ | `"Tour Phu Quoc 4N3D"`, 25 chỗ | Persist Tour & commit | `AdminPromotionAndOperationsServletTest#shouldCreateValidTour` | smoke | Pass |
| TC_ADMIN_TOUR_03 | AdminOperationsServlet | Constraint | Chặn xóa tour có booking & đổi status booking | `tourId=3; bookingId=8 -> Confirmed` | Từ chối xóa tour; cập nhật `Confirmed` | `AdminPromotionAndOperationsServletTest#shouldPreventDeletingBookedTourAndValidateBookingStatus` | regression | Pass |
| TC_BOOK_06..09 | BookingCheckoutServlet | State/Boundary | Tour hết chỗ ở `doGet`, payment `crypto`, thiếu Customer, `quantity=-2` | `seats=0`, `"crypto"`, `cust=null`, `qty=-2` | Forward `booking-fail.jsp` / rollback | `BookingCheckoutServletTest` (4 methods mới) | regression | Pass |
| TC_TOUR_04..07 | TourSearch & Detail | EP/Boundary | Ngân sách `3m-5m`, `above-5m`, sort, `id="abc"` (400), chi tiết `id=7` + liên quan | `3m-5m`, `above-5m`, `"abc"`, `id=7` | Set đúng khoảng giá / trả 400 / forward detail | `TourSearchAndDetailServletTest` (4 methods mới) | smoke/reg | Pass |
| TC_FP_01..09 | ForgotPasswordServlet | State/Security | Gửi OTP quên MK, cooldown 60s, nhập sai OTP 5 lần, đổi MK PBKDF2 | `minh@example.com`, OTP 6 số, `NewPass@123` | Gửi OTP, khóa sau 5 lần, hash PBKDF2 | `ForgotPasswordServletTest` (9 methods) | smoke/reg | Pass |
| TC_OTP_01..07 | RegistrationVerificationServlet | State/TX | Redirect thiếu challenge, verify OTP tạo Account+Customer, sai 5 lần, resend | `otp="654321"`, `action="resend"` | Persist Account+Customer / xóa challenge khi sai >=5 | `RegistrationVerificationServletTest` (7 methods) | smoke/reg | Pass |
| TC_LOGOUT_01..03 | LogoutServlet | State | Đăng xuất hủy session, xóa cookie `rememberUser`, redirect customer/admin | `destination=null / admin`, `GET` | `MaxAge=0`, redirect `/login` hoặc `/admin-login` | `LogoutServletTest` (3 methods) | smoke/reg | Pass |
| TC_ALOGIN_01..04 | AdminLoginServlet | Security/State | Từ chối Customer vào `/admin-login`, chấp nhận Admin session 30p, input rỗng | `cus01`, `admin / Admin@123`, blank | Từ chối Customer; redirect `/admin/dashboard` | `AdminLoginServletTest` (4 methods) | smoke/reg | Pass |
| TC_ACCT_01..07 | AdminAccountServlet | Security/CRUD | Phân trang, CSRF 403, tạo mới PBKDF2, pass `<8`, chặn tự xóa/TK gắn Customer, toggle | `newcustomer`, `1234567`, `id=1`, `id=5` | Kiểm soát đầy đủ CRUD & khóa tài khoản | `AdminAccountServletTest` (7 methods) | smoke/reg | Pass |
| TC_AUTHF_01..03 | AuthenticationFilter | Decision Table | Chưa login `/admin/*` -> `/admin-login`, `/customer/*` -> `/login`, đã login cho qua | `session=null`, `user=null`, `user!=null` | Redirect đúng luồng bảo vệ | `AuthenticationFilterTest` (3 methods) | smoke/reg | Pass |
| TC_PUB_01..04 | Home, Promotions, Contact | State/EP | Tải 3 tour nổi bật, tải KM, Contact thiếu field vs hợp lệ | `maxResults=3`, `Lê Minh Tuấn` | Forward view kèm dữ liệu & thông báo | `PublicServletsTest` (4 methods) | smoke/reg | Pass |
| TC_UTIL_01..06 | Cookie & VerificationTokenUtil | Security/State | `addCookie` HttpOnly, đọc/xóa cookie, sinh token URL-safe, SHA-256 64 hex | `rememberUser`, `rawToken` | Token >=40 ký tự URL-safe, hash 64 hex | `CookieAndVerificationTokenUtilTest` (6 methods) | smoke/reg | Pass |

### 3.2. Nhóm Selenium WebDriver UI Automation (`TestNG + POM` — 4 Classes, 27 Kịch Bản — 27/27 PASS)

| TC ID | Trang Web | Kỹ thuật | Kịch bản kiểm thử | Test Data | Expected Result | Mapping Method (TestNG) | Group | Status |
|---|---|---|---|---|---|---|---|---|
| TC_UI_REG_01 | `/register` | State | Đăng ký tài khoản hợp lệ trên UI | `Nguyen Van Test`, SĐT `09091...` | Chuyển URL sang `/verify-registration` | `RegisterFlowTest#testRegisterValidUserRedirectsToOtpVerification` | smoke, auth | Pass |
| TC_UI_REG_02..07 | `/register` | EP + BVA | Mật khẩu lệch, SĐT sai, MK thiếu số, chưa tick điều khoản, trùng username, tên 1 ký tự | `OnlyLetters`, `existinguser`, `fullName=A` | Hiển thị `.alert-error` tương ứng từng rule | `RegisterFlowTest` (6 negative methods) | regression | Pass |
| TC_UI_LOGIN_01 | `/login` | Decision Table | Đăng nhập thành công trên UI | `customer01 / Pass1234` | Điều hướng về `/home` | `LoginFlowTest#testLoginSuccessRedirectsToHome` | smoke, auth | Pass |
| TC_UI_LOGIN_02..10 | `/login` | Data-Driven CSV | Kiểm thử 9 bộ dữ liệu từ `login_data.csv` (hợp lệ, sai user/pass, khóa, rỗng, SQLi, hoa/thường) | `login_data.csv` (9 rows: 1 Pass, 8 Fail) | Chuyển `/home` hoặc hiện `.alert-error` | `LoginFlowTest#testLoginDataDriven` | regression | Pass |
| TC_UI_LOGIN_11..12 | `/admin-login` | Security/State | Admin login sai mật khẩu & Admin login thành công | `fakeadmin` vs `admin / Admin@123` | Báo `.alert-error` hoặc vào `/admin/` | `LoginFlowTest#testAdminLogin*` | smoke/reg | Pass |
| TC_UI_CRUD_01..04 | `/admin/promotions` | E2E CRUD + BVA | Full CRUD; mức giảm 101%; `endDate < startDate`; tìm rỗng + Đặt lại | `KM AutoTest`, `101%`, `2026-12-20..01` | Notice thành công/lỗi đúng rule & Reset | `PromotionCrudTest` (4 methods) | smoke, crud | Pass |
| TC_UI_TOUR_01..04 | `/home -> /tours` | E2E Search/Filter | Tìm từ Hero `/home`, lọc `above-5m`, tìm rỗng + Xóa bộ lọc, sắp xếp `price-asc` | `Đà Lạt`, `under-3m`, `above-5m`, `price-asc` | Kết quả lọc đúng điều kiện & thứ tự giá | `TourSearchFlowTest` (4 methods) | smoke, tours | Pass |

