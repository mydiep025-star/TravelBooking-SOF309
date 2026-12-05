<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="description" content="Đăng nhập TravelBooking để quản lý hành trình và nhận ưu đãi.">
    <title>Đăng nhập | TravelBooking</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/auth/auth.css?v=20261130-1">
</head>
<body>
<main class="auth-page">
    <section class="auth-card" aria-labelledby="login-title">
        <aside class="auth-hero">
            <a class="brand" href="${pageContext.request.contextPath}/home.jsp">
                <span class="brand-icon"><i class="fa-solid fa-plane-departure"></i></span>
                TravelBooking
            </a>
            <div class="hero-content">
                <span class="eyebrow">Hành trình của bạn bắt đầu tại đây</span>
                <h1>Sẵn sàng cho chuyến đi tiếp theo?</h1>
                <p>Đăng nhập để quản lý lịch trình, nhận ưu đãi thành viên và đặt tour nhanh chóng.</p>
                <ul class="benefit-list">
                    <li><i class="fa-solid fa-circle-check"></i> Quản lý lịch trình mọi lúc, mọi nơi</li>
                    <li><i class="fa-solid fa-circle-check"></i> Tích điểm và nhận voucher độc quyền</li>
                    <li><i class="fa-solid fa-circle-check"></i> Thông tin tài khoản được bảo mật</li>
                </ul>
            </div>
            <p class="copyright">&copy; 2026 TravelBooking. Khám phá thế giới theo cách của bạn.</p>
        </aside>

        <div class="auth-form-side">
            <div class="form-wrap">
                <a class="mobile-brand" href="${pageContext.request.contextPath}/home.jsp">
                    <i class="fa-solid fa-plane-departure"></i> TravelBooking
                </a>
                <header class="form-header">
                    <span class="form-kicker">Chào mừng trở lại</span>
                    <h2 id="login-title">Đăng nhập tài khoản</h2>
                    <p>Vui lòng nhập thông tin để tiếp tục.</p>
                </header>

                <c:if test="${not empty error}">
                    <div class="alert alert-error" role="alert">
                        <i class="fa-solid fa-circle-exclamation"></i>
                        <span><c:out value="${error}"/></span>
                    </div>
                </c:if>
                <c:if test="${not empty successMessage}">
                    <div class="alert alert-success" role="status">
                        <i class="fa-solid fa-circle-check"></i>
                        <span><c:out value="${successMessage}"/></span>
                    </div>
                </c:if>

                <form action="${pageContext.request.contextPath}/login" method="post">
                    <div class="form-group">
                        <label for="username">Tên đăng nhập hoặc email</label>
                        <div class="input-box">
                            <i class="fa-regular fa-user input-icon"></i>
                            <input id="username" name="username" type="text"
                                   value="<c:out value='${username}'/>"
                                   placeholder="Nhập tên đăng nhập hoặc email"
                                   autocomplete="username" maxlength="100" required autofocus>
                        </div>
                    </div>
                    <div class="form-group">
                        <div class="label-row">
                            <label for="password">Mật khẩu</label>
                            <a href="${pageContext.request.contextPath}/forgot-password">Quên mật khẩu?</a>
                        </div>
                        <div class="input-box">
                            <i class="fa-solid fa-lock input-icon"></i>
                            <input id="password" name="password" type="password"
                                   placeholder="Nhập mật khẩu" autocomplete="current-password"
                                   minlength="6" required>
                            <button class="password-toggle" type="button" aria-label="Hiện mật khẩu" aria-pressed="false">
                                <i class="fa-regular fa-eye"></i>
                            </button>
                        </div>
                    </div>
                    <label class="remember-option">
                        <input type="checkbox" name="remember" value="true" ${remembered ? 'checked' : ''}>
                        <span>Ghi nhớ tên đăng nhập trong 7 ngày</span>
                    </label>
                    <button class="submit-button" type="submit">
                        <span>Đăng nhập</span><i class="fa-solid fa-arrow-right"></i>
                    </button>
                </form>

                <div class="social-divider"><span>Hoặc</span></div>
                <a class="google-button"
                   href="${pageContext.request.contextPath}/oauth2/google">
                    <svg viewBox="0 0 24 24" aria-hidden="true">
                        <path fill="#4285F4" d="M21.6 12.23c0-.71-.06-1.4-.18-2.07H12v3.92h5.38a4.6 4.6 0 0 1-2 3.02v2.54h3.24c1.9-1.75 2.98-4.33 2.98-7.41z"/>
                        <path fill="#34A853" d="M12 22c2.7 0 4.98-.9 6.63-2.36l-3.24-2.54c-.9.6-2.05.96-3.39.96-2.61 0-4.82-1.76-5.61-4.13H3.04v2.62A10 10 0 0 0 12 22z"/>
                        <path fill="#FBBC05" d="M6.39 13.93A6.02 6.02 0 0 1 6.08 12c0-.67.12-1.32.31-1.93V7.45H3.04A10 10 0 0 0 2 12c0 1.61.39 3.14 1.04 4.55l3.35-2.62z"/>
                        <path fill="#EA4335" d="M12 5.94c1.47 0 2.79.51 3.83 1.5l2.87-2.88A9.64 9.64 0 0 0 12 2a10 10 0 0 0-8.96 5.45l3.35 2.62C7.18 7.7 9.39 5.94 12 5.94z"/>
                    </svg>
                    <span>Đăng nhập bằng Google</span>
                </a>

                <p class="register-link">Chưa có tài khoản? <a href="${pageContext.request.contextPath}/register">Đăng ký miễn phí</a></p>
                <div class="secure-note"><i class="fa-solid fa-shield-halved"></i> Kết nối an toàn và bảo mật thông tin</div>
            </div>
        </div>
    </section>
</main>
<script src="${pageContext.request.contextPath}/assets/js/login.js"></script>
</body>
</html>
