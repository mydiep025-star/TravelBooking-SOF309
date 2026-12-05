<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Quên mật khẩu | TravelBooking</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/auth/auth.css?v=20261130-1">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/auth/forgot-password.css?v=20261130-1">
</head>
<body>
<main class="auth-page">
    <section class="auth-card" aria-labelledby="forgot-title">
        <aside class="auth-hero reset-hero">
            <a class="brand" href="${pageContext.request.contextPath}/home.jsp">
                <span class="brand-icon"><i class="fa-solid fa-plane-departure"></i></span>
                TravelBooking
            </a>
            <div class="hero-content">
                <span class="eyebrow">Khôi phục tài khoản an toàn</span>
                <h1>Quên mật khẩu? Đừng lo lắng.</h1>
                <p>Chúng tôi sẽ gửi mã xác minh đến email đã đăng ký để bạn nhanh chóng truy cập lại tài khoản.</p>
                <ul class="benefit-list">
                    <li><i class="fa-solid fa-shield-halved"></i> OTP chỉ có hiệu lực trong 10 phút</li>
                    <li><i class="fa-solid fa-envelope-circle-check"></i> Xác minh qua email đã đăng ký</li>
                    <li><i class="fa-solid fa-key"></i> Thiết lập mật khẩu mới an toàn</li>
                </ul>
            </div>
            <p class="copyright">&copy; 2026 TravelBooking. Bảo vệ hành trình của bạn.</p>
        </aside>

        <div class="auth-form-side">
            <div class="form-wrap">
                <a class="mobile-brand" href="${pageContext.request.contextPath}/home.jsp">
                    <i class="fa-solid fa-plane-departure"></i> TravelBooking
                </a>

                <div class="step-indicator" aria-label="Tiến trình khôi phục mật khẩu">
                    <span class="step ${otpStep ? 'done' : 'active'}">1</span>
                    <span class="step-line ${otpStep ? 'active' : ''}"></span>
                    <span class="step ${otpStep ? 'active' : ''}">2</span>
                </div>

                <header class="form-header">
                    <span class="form-kicker">${otpStep ? 'Bước 2/2' : 'Bước 1/2'}</span>
                    <h2 id="forgot-title">${otpStep ? 'Nhập mã xác minh' : 'Tìm tài khoản của bạn'}</h2>
                    <p>
                        <c:choose>
                            <c:when test="${otpStep}">
                                Mã OTP đã được gửi tới <strong><c:out value="${maskedEmail}"/></strong>.
                            </c:when>
                            <c:otherwise>Nhập email đã dùng để đăng ký tài khoản.</c:otherwise>
                        </c:choose>
                    </p>
                </header>

                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-error" role="alert">
                        <i class="fa-solid fa-circle-exclamation"></i>
                        <span><c:out value="${errorMessage}"/></span>
                    </div>
                </c:if>
                <c:if test="${not empty successMessage}">
                    <div class="alert alert-success" role="status">
                        <i class="fa-solid fa-circle-check"></i>
                        <span><c:out value="${successMessage}"/></span>
                    </div>
                </c:if>

                <c:choose>
                    <c:when test="${otpStep}">
                        <form action="${pageContext.request.contextPath}/forgot-password" method="post">
                            <input type="hidden" name="action" value="reset-password">
                            <div class="form-group">
                                <label for="otp">Mã OTP gồm 6 chữ số</label>
                                <input class="otp-code" id="otp" name="otp" type="text"
                                       inputmode="numeric" autocomplete="one-time-code"
                                       pattern="[0-9]{6}" maxlength="6" placeholder="000000" required autofocus>
                            </div>
                            <div class="form-group">
                                <label for="password">Mật khẩu mới</label>
                                <div class="input-box">
                                    <i class="fa-solid fa-lock input-icon"></i>
                                    <input id="password" name="newPassword" type="password"
                                           placeholder="Từ 6 đến 72 ký tự"
                                           minlength="6" maxlength="72"
                                           autocomplete="new-password" required>
                                    <button class="password-toggle" type="button"
                                            aria-label="Hiện mật khẩu" aria-pressed="false">
                                        <i class="fa-regular fa-eye"></i>
                                    </button>
                                </div>
                            </div>
                            <div class="form-group">
                                <label for="confirmPassword">Xác nhận mật khẩu mới</label>
                                <div class="input-box">
                                    <i class="fa-solid fa-lock input-icon"></i>
                                    <input id="confirmPassword" name="confirmPassword" type="password"
                                           placeholder="Nhập lại mật khẩu mới"
                                           minlength="6" maxlength="72"
                                           autocomplete="new-password" required>
                                </div>
                            </div>
                            <button class="submit-button" type="submit">
                                <span>Đặt lại mật khẩu</span><i class="fa-solid fa-arrow-right"></i>
                            </button>
                        </form>

                        <form action="${pageContext.request.contextPath}/forgot-password"
                              method="post" class="secondary-action">
                            <input type="hidden" name="action" value="start-over">
                            <button type="submit">Dùng email khác</button>
                        </form>
                    </c:when>
                    <c:otherwise>
                        <form action="${pageContext.request.contextPath}/forgot-password" method="post">
                            <input type="hidden" name="action" value="send-otp">
                            <div class="form-group">
                                <label for="email">Địa chỉ email</label>
                                <div class="input-box">
                                    <i class="fa-regular fa-envelope input-icon"></i>
                                    <input id="email" name="email" type="email"
                                           value="<c:out value='${email}'/>"
                                           placeholder="name@example.com"
                                           autocomplete="email" maxlength="254" required autofocus>
                                </div>
                            </div>
                            <button class="submit-button" type="submit">
                                <span>Gửi mã xác minh</span><i class="fa-solid fa-paper-plane"></i>
                            </button>
                        </form>
                    </c:otherwise>
                </c:choose>

                <a class="back-login" href="${pageContext.request.contextPath}/login">
                    <i class="fa-solid fa-arrow-left"></i> Quay lại đăng nhập
                </a>
                <div class="secure-note"><i class="fa-solid fa-shield-halved"></i> Không chia sẻ mã OTP với bất kỳ ai</div>
            </div>
        </div>
    </section>
</main>
<script src="${pageContext.request.contextPath}/assets/js/login.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/forgot-password.js"></script>
</body>
</html>
