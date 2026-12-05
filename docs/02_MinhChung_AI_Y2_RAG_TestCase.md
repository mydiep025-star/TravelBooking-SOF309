# Minh Chứng Sử Dụng Gen AI + Kỹ Thuật RAG (Y2 & Y6 - Giai Đoạn 1)

## 1. Kiến thức Business Rules cung cấp cho RAG (Retrieval Context)

Để AI không bị "ảo giác" (hallucinate) ra các trường dữ liệu hoặc thông báo lỗi không có thật trong dự án `TravelBooking`, các đoạn mã nguồn thực tế từ các Servlet/Util đã được trích xuất làm **Knowledge Base (ngữ cảnh RAG)**:

- **`LoginServlet.java`:** Trường `username`, `password`, `remember` (`"true"`). Nếu rỗng báo `"Vui lòng nhập tên đăng nhập và mật khẩu."`; sai thông tin báo `"Tên đăng nhập hoặc mật khẩu không đúng."`; thành công reset session, lưu `Account` vào `session("user")`, tạo cookie `rememberUser` 7 ngày nếu `remember=true` và redirect `/home`.
- **`RegisterServlet.java`:** Trường `fullName` (2–100 ký tự), `username` (`^[A-Za-z0-9._]{4,40}$`), `phone` (`^0\d{9}$`), `email` (`<= 100`, regex email), `password` (8–72 ký tự, có cả chữ và số), `confirmPassword` (phải khớp `password`), `acceptTerms` (`"true"`). Kiểm tra trùng `username`/`email` qua `AccountDAO`, gửi OTP 6 số qua `MailService` và redirect `/verify-registration`.
- **`BookingCheckoutServlet.java`:** Kiểm tra session `user` (chưa login redirect `/login?required=booking`), `CsrfUtil.isValid(request)` (sai trả 403), `paymentMethod` thuộc `vnpay|momo|banking|cash`, khóa `LockModeType.PESSIMISTIC_WRITE`, kiểm tra `availableSeats >= quantity`, trừ chỗ và persist `Booking`, `BookingDetail`, `Payment`.
- **`AdminPromotionServlet.java` & `AdminOperationsServlet.java`:** Bảo vệ bởi `AuthorizationFilter` (chỉ role `Admin` vào `/admin/*`, sai trả 403) và `CsrfUtil`. Promotion: `discountPercent` trong `[1, 100]`, tên không trùng, `endDate >= startDate`, không xóa được nếu đang nằm trong `TourPromotion`. Tour: `returnDate >= departureDate`, `duration >= 1`, `price >= 0`, `availableSeats >= 0`.

---

## 2. Prompt Đã Sử Dụng (Role + RAG Context + Format + Constraint)

```text
[ROLE]
Bạn là Senior QA Automation Engineer chuyên về Java Servlet/JSP và JUnit 5 / Selenium.

[CONTEXT - RAG BUSINESS RULES CỦA DỰ ÁN TRAVELBOOKING]
Dưới đây là đặc tả trích xuất từ mã nguồn các Servlet:
1. LoginServlet (/login): nhận username, password, remember. Kiểm tra rỗng -> báo "Vui lòng nhập tên đăng nhập và mật khẩu.". Sai credentials -> "Tên đăng nhập hoặc mật khẩu không đúng.". Đúng + remember=true -> cookie rememberUser 7 ngày, redirect /home.
2. RegisterServlet (/register): fullName (2..100), username (^[A-Za-z0-9._]{4,40}$), phone (^0\d{9}$), email (<=100), password (8..72 có chữ và số), confirmPassword khớp, acceptTerms="true". Trùng username/email -> báo lỗi. Hợp lệ -> gửi OTP 6 số, redirect /verify-registration.
3. BookingCheckoutServlet (/booking, /checkout): cần đăng nhập, POST cần CSRF token, paymentMethod in {vnpay, momo, banking, cash}, khóa PESSIMISTIC_WRITE, trừ availableSeats.
4. AdminPromotionServlet (/admin/promotions): cần role Admin + CSRF token, discountPercent 1..100, endDate >= startDate, không xóa khi đang gắn tour.

[TASK & CONSTRAINT]
- Áp dụng kỹ thuật Phân vùng tương đương (EP), Giá trị biên (BVA) và Bảng quyết định (Decision Table).
- Sinh Test Plan ngắn gọn và danh sách Test Case chi tiết cho các Servlet trên.
- Format output dạng bảng Markdown gồm: TC_ID, Module, Kỹ thuật, Dữ liệu test, Kết quả mong đợi.
- KHÔNG tự bịa ra tên tham số ngoài Context đã cung cấp.
```

---

## 3. Phiên Bản AI Sinh Ra (Raw Output Ban Đầu)

### Test Plan (AI đề xuất ban đầu)
- Phạm vi: Kiểm thử chức năng Login, Register, Booking, Promotion.
- Công cụ: JUnit 5 cho Unit Test và Selenium cho UI.

### Test Case AI sinh ra (trích yếu)

| TC_ID | Module | Kỹ thuật | Dữ liệu test | Kết quả mong đợi |
|---|---|---|---|---|
| TC01 | LoginServlet | Decision Table | `username=""`, `password=""` | Báo lỗi thiếu thông tin |
| TC02 | LoginServlet | Decision Table | `username="user1"`, `password="wrong"` | Báo lỗi sai mật khẩu |
| TC03 | LoginServlet | Decision Table | `username="user1"`, `password="12345678"`, `remember="true"` | Đăng nhập thành công, redirect `/home` |
| TC04 | RegisterServlet | EP | `phone="12345"` | Báo lỗi số điện thoại không hợp lệ |
| TC05 | RegisterServlet | EP | `password="abcdefg"` | Báo lỗi mật khẩu yếu |
| TC06 | RegisterServlet | EP | Đầy đủ hợp lệ | Gửi OTP và chuyển sang `/verify-registration` |
| TC07 | BookingCheckoutServlet | EP | Chưa đăng nhập | Chuyển hướng về trang login |
| TC08 | BookingCheckoutServlet | BVA | Đặt số lượng lớn hơn số chỗ còn lại | Báo lỗi không đủ chỗ |
| TC09 | AdminPromotionServlet | BVA | `discountPercent = 0` hoặc `101` | Báo lỗi mức giảm |
| TC10 | AdminPromotionServlet | Constraint | Xóa khuyến mãi đang dùng | Không cho xóa |

---

## 4. Phiên Bản Bạn Review & Chỉnh Sửa (Final Version trong `01_TestPlan_va_TestCases.md`)

Sau khi đối chiếu trực tiếp với mã nguồn `TravelBooking`, các điểm **thiếu sót và cần chỉnh sửa** từ bản AI sinh ra đã được hoàn thiện thành bộ **36 Unit/Controller Test Case + 8 UI Selenium Test Case** ở file `docs/01_TestPlan_va_TestCases.md`:

1. **Bổ sung Test Case bảo mật & phân quyền bị AI bỏ sót:**
   - Thêm bộ `TC_PASS_01..07` cho `PasswordUtil` (PBKDF2 210,000 vòng lặp, salt ngẫu nhiên, tương thích legacy plaintext khi `LoginServlet` tự nâng cấp hash).
   - Thêm bộ `TC_CSRF_01..03` và `TC_BOOK_03` kiểm tra `CsrfUtil.isValid()` trả HTTP `403 Forbidden`.
   - Thêm bộ `TC_AUTHZ_01..04` kiểm tra `AuthorizationFilter` phân biệt `/admin/*` (redirect `/admin-login` hoặc 403 với Customer) và `/customer/*`.
2. **Làm rõ giá trị biên (BVA) và thông báo lỗi chính xác theo code:**
   - Ở `TC04` của AI chỉ thử `phone="12345"`, chưa thử biên đúng 10 số nhưng không bắt đầu bằng `0` (`"1234567890"`). Đã bổ sung vào `RegisterServletTest` (`@CsvSource`).
   - Ở `TC05` của AI chỉ thử `password="abcdefg"` (7 ký tự), chưa tách riêng trường hợp đủ 8 ký tự nhưng thiếu chữ số (`"OnlyLetters"`).
   - Ở `BookingCheckoutServlet` `doGet`, AI không phát hiện logic `Math.min(quantity, tour.getAvailableSeats())` -> đã bổ sung `TC_BOOK_02` kiểm tra `quantity=10` khi `availableSeats=3` bị giới hạn về `3`.
3. **Bổ sung thêm module `TourSearchServlet`, `TourDetailServlet`, `AdminOperationsServlet`:**
   - Bổ sung `TC_TOUR_01..03` (lọc `under-3m`, clamp page, HTTP 400/404) và `TC_ADMIN_TOUR_01` (`returnDate < departureDate`).
4. **Gắn nhãn `Group` (`smoke` / `regression`) và mapping 1-1 tới tên hàm test thực tế** để tích hợp trực tiếp vào Y3, Y4, Y5.
