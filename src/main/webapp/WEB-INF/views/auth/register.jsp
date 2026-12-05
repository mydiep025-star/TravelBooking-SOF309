<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="description" content="Đăng ký tài khoản thành viên TravelBooking.">
    <title>Đăng ký | TravelBooking</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/auth/auth.css?v=20261130-1">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/auth/register.css?v=20261130-1">
</head>
<body>
<main class="auth-page register-page">
    <section class="auth-card register-card" aria-labelledby="register-title">
        <aside class="auth-hero register-hero">
            <a class="brand" href="${pageContext.request.contextPath}/home.jsp">
                <span class="brand-icon"><i class="fa-solid fa-plane-departure"></i></span>
                TravelBooking
            </a>
            <div class="hero-content">
                <span class="eyebrow">Thành viên TravelBooking</span>
                <h1>Mở ra hành trình mới của bạn.</h1>
                <p>Tạo tài khoản miễn phí để đặt tour nhanh hơn, quản lý chuyến đi và nhận ưu đãi riêng.</p>
                <ul class="benefit-list">
                    <li><i class="fa-solid fa-gift"></i> Voucher dành riêng cho thành viên</li>
                    <li><i class="fa-solid fa-clock-rotate-left"></i> Theo dõi toàn bộ lịch sử đặt tour</li>
                    <li><i class="fa-solid fa-shield-halved"></i> Mật khẩu được mã hóa an toàn</li>
                </ul>
            </div>
            <p class="copyright">&copy; 2026 TravelBooking. Đi xa hơn, trải nghiệm nhiều hơn.</p>
        </aside>

        <div class="auth-form-side register-form-side">
            <div class="form-wrap register-form-wrap">
                <a class="mobile-brand" href="${pageContext.request.contextPath}/home.jsp">
                    <i class="fa-solid fa-plane-departure"></i> TravelBooking
                </a>
                <header class="form-header compact-header">
                    <span class="form-kicker">Tạo tài khoản miễn phí</span>
                    <h2 id="register-title">Đăng ký thành viên</h2>
                    <p>Điền thông tin để bắt đầu hành trình cùng chúng tôi.</p>
                </header>

                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-error" role="alert">
                        <i class="fa-solid fa-circle-exclamation"></i>
                        <span><c:out value="${errorMessage}"/></span>
                    </div>
                </c:if>

                <form action="${pageContext.request.contextPath}/register" method="post" id="registerForm">
                    <div class="field-grid">
                        <div class="form-group">
                            <label for="fullName">Họ và tên</label>
                            <div class="input-box">
                                <i class="fa-regular fa-user input-icon"></i>
                                <input id="fullName" name="fullName" type="text"
                                       value="<c:out value='${fullName}'/>"
                                       placeholder="Nguyễn Văn A" maxlength="100"
                                       autocomplete="name" required autofocus>
                            </div>
                        </div>
                        <div class="form-group">
                            <label for="phone">Số điện thoại</label>
                            <div class="input-box">
                                <i class="fa-solid fa-phone input-icon"></i>
                                <input id="phone" name="phone" type="tel"
                                       value="<c:out value='${phone}'/>"
                                       placeholder="0909123456" inputmode="numeric"
                                       maxlength="10" autocomplete="tel" required>
                            </div>
                        </div>
                    </div>

                    <div class="form-group">
                        <label for="email">Địa chỉ email</label>
                        <div class="input-box">
                            <i class="fa-regular fa-envelope input-icon"></i>
                            <input id="email" name="email" type="email"
                                   value="<c:out value='${email}'/>"
                                   placeholder="name@example.com" maxlength="100"
                                   autocomplete="email" required>
                        </div>
                    </div>

                    <div class="form-group">
                        <label for="username">Tên đăng nhập</label>
                        <div class="input-box">
                            <i class="fa-solid fa-at input-icon"></i>
                            <input id="username" name="username" type="text"
                                   value="<c:out value='${username}'/>"
                                   placeholder="Từ 4 đến 40 ký tự" minlength="4"
                                   maxlength="40" pattern="[A-Za-z0-9._]+"
                                   autocomplete="username" required>
                        </div>
                    </div>

                    <div class="field-grid">
                        <div class="form-group">
                            <label for="password">Mật khẩu</label>
                            <div class="input-box">
                                <i class="fa-solid fa-lock input-icon"></i>
                                <input id="password" name="password" type="password"
                                       placeholder="Tối thiểu 8 ký tự" minlength="8"
                                       maxlength="72" autocomplete="new-password" required>
                            </div>
                        </div>
                        <div class="form-group">
                            <label for="confirmPassword">Xác nhận mật khẩu</label>
                            <div class="input-box">
                                <i class="fa-solid fa-lock input-icon"></i>
                                <input id="confirmPassword" name="confirmPassword"
                                       type="password" placeholder="Nhập lại mật khẩu"
                                       minlength="8" maxlength="72"
                                       autocomplete="new-password" required>
                            </div>
                        </div>
                    </div>

                    <div class="password-meter" aria-live="polite">
                        <span></span><span></span><span></span><span></span>
                        <small id="passwordHint">Mật khẩu cần chứa chữ và số.</small>
                    </div>

                    <label class="remember-option terms-option">
                        <input type="checkbox" name="acceptTerms" value="true" required>
                        <span>Tôi đồng ý với điều khoản sử dụng và chính sách bảo mật.</span>
                    </label>

                    <button class="submit-button register-button" type="submit">
                        <span>Tạo tài khoản</span><i class="fa-solid fa-user-plus"></i>
                    </button>
                </form>

                <p class="register-link">Đã có tài khoản? <a href="${pageContext.request.contextPath}/login">Đăng nhập ngay</a></p>
            </div>
        </div>
    </section>
</main>
<script src="${pageContext.request.contextPath}/assets/js/register.js"></script>
</body>
</html>
