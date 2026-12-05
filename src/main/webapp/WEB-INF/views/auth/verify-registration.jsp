<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Xác thực đăng ký | TravelBooking</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/auth/auth.css?v=20261130-1">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/auth/verify-registration.css?v=20261130-1">
</head>
<body>
<main class="auth-page verify-page">
    <section class="auth-card verify-card" aria-labelledby="verify-title">
        <aside class="auth-hero verify-hero">
            <a class="brand" href="${pageContext.request.contextPath}/home.jsp">
                <span class="brand-icon"><i class="fa-solid fa-plane-departure"></i></span>
                <span>TravelBooking</span>
            </a>
            <div class="hero-content">
                <span class="eyebrow">BẢO VỆ TÀI KHOẢN</span>
                <h1>Xác thực email của bạn.</h1>
                <p>Chỉ còn một bước để bắt đầu hành trình cùng TravelBooking.</p>
                <ul class="benefit-list">
                    <li><i class="fa-solid fa-clock"></i> OTP có hiệu lực trong 10 phút</li>
                    <li><i class="fa-solid fa-shield-halved"></i> Tối đa 5 lần nhập mã</li>
                    <li><i class="fa-solid fa-user-check"></i> Tài khoản được bảo vệ an toàn</li>
                </ul>
            </div>
            <p class="copyright">&copy; 2026 TravelBooking. Đi xa hơn, an tâm hơn.</p>
        </aside>

        <div class="auth-form-side verify-form-side">
            <div class="form-wrap">
                <a class="mobile-brand" href="${pageContext.request.contextPath}/home.jsp">
                    <i class="fa-solid fa-plane-departure"></i> TravelBooking
                </a>
                <div class="step-indicator" aria-label="Tiến trình đăng ký">
                    <span class="step done"><i class="fa-solid fa-check"></i></span>
                    <span class="step-line active"></span>
                    <span class="step active">2</span>
                </div>
                <header class="form-header">
                    <span class="form-kicker">BƯỚC 2/2</span>
                    <h2 id="verify-title">Nhập mã xác thực</h2>
                    <p>Chúng tôi đã gửi mã OTP tới</p>
                    <div class="email-chip"><i class="fa-regular fa-envelope"></i><c:out value="${maskedEmail}"/></div>
                </header>

                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-error"><i class="fa-solid fa-circle-exclamation"></i><c:out value="${errorMessage}"/></div>
                </c:if>
                <c:if test="${not empty successMessage}">
                    <div class="alert alert-success"><i class="fa-solid fa-circle-check"></i><c:out value="${successMessage}"/></div>
                </c:if>

                <form action="${pageContext.request.contextPath}/verify-registration" method="post">
                    <input type="hidden" name="action" value="verify">
                    <div class="form-group otp-group">
                        <label for="otp">Mã OTP gồm 6 chữ số</label>
                        <input class="otp-code" id="otp" name="otp" type="text"
                               inputmode="numeric" autocomplete="one-time-code"
                               pattern="[0-9]{6}" maxlength="6" placeholder="000000"
                               aria-describedby="otp-help" required autofocus>
                        <small id="otp-help">Kiểm tra cả hộp thư Spam nếu chưa thấy email.</small>
                    </div>
                    <button class="submit-button" type="submit">
                        <span>Xác thực tài khoản</span><i class="fa-solid fa-arrow-right"></i>
                    </button>
                </form>

                <div class="resend-block">
                    <span>Chưa nhận được mã?</span>
                    <form action="${pageContext.request.contextPath}/verify-registration" method="post">
                        <input type="hidden" name="action" value="resend">
                        <button type="submit"><i class="fa-solid fa-rotate-right"></i> Gửi lại OTP</button>
                    </form>
                </div>
                <a class="back-login" href="${pageContext.request.contextPath}/register">
                    <i class="fa-solid fa-arrow-left"></i> Thay đổi thông tin đăng ký
                </a>
                <div class="secure-note"><i class="fa-solid fa-shield-halved"></i> Không chia sẻ mã OTP với bất kỳ ai</div>
            </div>
        </div>
    </section>
</main>
<script>
document.getElementById('otp').addEventListener('input', function () {
    this.value = this.value.replace(/\D/g, '').slice(0, 6);
});
</script>
</body>
</html>
