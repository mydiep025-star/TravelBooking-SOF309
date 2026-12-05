<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="robots" content="noindex,nofollow">
    <title>Đăng nhập quản trị | TravelBooking</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/auth/auth.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/admin-login.css?v=20260810-2">
</head>
<body>
<main class="admin-login-page">
    <section class="admin-login-shell" aria-labelledby="admin-login-title">
        <aside class="admin-login-visual">
            <a class="admin-login-brand" href="${pageContext.request.contextPath}/home.jsp">
                <span><i class="fa-solid fa-plane-departure"></i></span>
                <div><strong>TravelBooking</strong><small>ADMIN CONSOLE</small></div>
            </a>
            <div class="visual-copy">
                <span class="visual-kicker"><i class="fa-solid fa-shield-halved"></i> Không gian quản trị</span>
                <h2>Điều hành hành trình.<br>Kiến tạo trải nghiệm.</h2>
                <p>Quản lý tour, khách hàng và hoạt động kinh doanh trên một hệ thống tập trung.</p>
            </div>
            <div class="security-note"><i class="fa-solid fa-lock"></i><span><strong>Kết nối an toàn</strong><small>Dữ liệu quản trị được bảo vệ</small></span></div>
        </aside>

        <div class="admin-login-content">
            <header>
                <span class="form-kicker">TRAVELBOOKING ADMIN</span>
                <h1 id="admin-login-title">Chào mừng trở lại</h1>
                <p>Đăng nhập bằng tài khoản quản trị để tiếp tục.</p>
            </header>

            <c:if test="${not empty errorMessage}"><div class="alert alert-error" role="alert"><i class="fa-solid fa-circle-exclamation"></i><span><c:out value="${errorMessage}"/></span></div></c:if>
            <c:if test="${not empty successMessage}"><div class="alert alert-success" role="status"><i class="fa-solid fa-circle-check"></i><span><c:out value="${successMessage}"/></span></div></c:if>

            <form action="${pageContext.request.contextPath}/admin-login" method="post">
                <div class="form-group">
                    <label for="identity">Tên đăng nhập hoặc email</label>
                    <div class="input-box"><i class="fa-regular fa-user input-icon"></i><input id="identity" name="identity" type="text" value="<c:out value='${identity}'/>" placeholder="Nhập tài khoản quản trị" autocomplete="username" maxlength="100" required autofocus></div>
                </div>
                <div class="form-group">
                    <label for="password">Mật khẩu</label>
                    <div class="input-box"><i class="fa-solid fa-lock input-icon"></i><input id="password" name="password" type="password" placeholder="Nhập mật khẩu" autocomplete="current-password" required><button class="password-toggle" type="button" aria-label="Hiện mật khẩu" aria-pressed="false"><i class="fa-regular fa-eye"></i></button></div>
                </div>
                <button class="submit-button" type="submit"><span>Đăng nhập quản trị</span><i class="fa-solid fa-arrow-right"></i></button>
            </form>
            <a class="back-to-site" href="${pageContext.request.contextPath}/home.jsp"><i class="fa-solid fa-arrow-left"></i> Quay lại trang khách hàng</a>
            <p class="admin-security"><i class="fa-solid fa-shield-halved"></i> Phiên quản trị tự hết hạn sau 30 phút</p>
        </div>
    </section>
</main>
<script src="${pageContext.request.contextPath}/assets/js/login.js"></script>
</body>
</html>
