<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Tổng quan | TravelBooking Admin</title>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/admin-dashboard.css?v=20260810-2">
</head>
<body>
<aside class="sidebar">
    <a class="admin-brand" href="${pageContext.request.contextPath}/admin/dashboard"><span><i class="fa-solid fa-plane-departure"></i></span><div><strong>TravelBooking</strong><small>ADMIN CONSOLE</small></div></a>
    <span class="nav-label">MENU QUẢN TRỊ</span>
    <nav>
        <a class="active" href="${pageContext.request.contextPath}/admin/dashboard"><i class="fa-solid fa-table-cells-large"></i><span>Tổng quan</span></a>
        <a href="${pageContext.request.contextPath}/admin/tours"><i class="fa-solid fa-route"></i><span>Quản lý tour</span></a>
        <a href="${pageContext.request.contextPath}/admin/bookings"><i class="fa-solid fa-receipt"></i><span>Đơn đặt tour</span></a>
        <a href="${pageContext.request.contextPath}/admin/accounts"><i class="fa-solid fa-user-lock"></i><span>Tài khoản</span></a>
        <a href="${pageContext.request.contextPath}/admin/customers"><i class="fa-solid fa-users"></i><span>Khách hàng</span></a>
        <a href="${pageContext.request.contextPath}/admin/employees"><i class="fa-solid fa-user-tie"></i><span>Nhân viên</span></a>
        <a href="${pageContext.request.contextPath}/admin/promotions"><i class="fa-solid fa-tags"></i><span>Khuyến mãi</span></a>
        <a href="${pageContext.request.contextPath}/admin/statistics"><i class="fa-solid fa-chart-line"></i><span>Thống kê</span></a>
        <a href="${pageContext.request.contextPath}/admin/permissions"><i class="fa-solid fa-shield-halved"></i><span>Phân quyền</span></a>
    </nav>
    <div class="sidebar-footer"><div class="sidebar-user"><span><i class="fa-solid fa-user-shield"></i></span><div><strong><c:out value="${sessionScope.user.username}"/></strong><small>Quản trị viên</small></div></div><form action="${pageContext.request.contextPath}/logout" method="post"><input type="hidden" name="destination" value="admin"><button title="Đăng xuất" type="submit"><i class="fa-solid fa-right-from-bracket"></i></button></form></div>
</aside>
<main class="dashboard">
    <header class="topbar"><div><span class="eyebrow">BẢNG ĐIỀU KHIỂN</span><h1>Xin chào, <c:out value="${sessionScope.user.username}"/>!</h1><p>Đây là tổng quan hoạt động của TravelBooking hôm nay.</p></div><div class="topbar-actions"><span class="system-online"><i></i> Hệ thống ổn định</span><div class="admin-profile"><i class="fa-solid fa-user-shield"></i><div><strong><c:out value="${sessionScope.user.username}"/></strong><small>Quản trị viên</small></div></div></div></header>

    <section class="welcome"><div><span>TRUNG TÂM VẬN HÀNH</span><h2>Mọi hành trình trong tầm kiểm soát</h2><p>Theo dõi dữ liệu, quản lý tour và vận hành hệ thống tập trung.</p><a href="${pageContext.request.contextPath}/admin/tours"><i class="fa-solid fa-route"></i> Quản lý tour ngay</a></div><div class="hero-art"><i class="fa-solid fa-plane"></i><span></span></div></section>

    <section class="stats">
        <article><span class="icon blue"><i class="fa-solid fa-user-group"></i></span><div><small>Tổng tài khoản</small><strong>${accountCount}</strong><em>Người dùng hệ thống</em></div></article>
        <article><span class="icon green"><i class="fa-solid fa-users"></i></span><div><small>Khách hàng</small><strong>${customerCount}</strong><em>Hồ sơ khách hàng</em></div></article>
        <article><span class="icon orange"><i class="fa-solid fa-map-location-dot"></i></span><div><small>Tour du lịch</small><strong>${tourCount}</strong><em>Tour đang quản lý</em></div></article>
        <article><span class="icon red"><i class="fa-solid fa-suitcase-rolling"></i></span><div><small>Đơn đặt tour</small><strong>${bookingCount}</strong><em>Tổng lượt đặt</em></div></article>
    </section>

    <section class="dashboard-grid">
        <article class="panel quick-panel"><div class="panel-heading"><div><span>THAO TÁC NHANH</span><h3>Bắt đầu công việc</h3></div><i class="fa-solid fa-bolt"></i></div><div class="quick-actions"><a href="${pageContext.request.contextPath}/admin/tours?action=create"><i class="fa-solid fa-plus"></i><span><strong>Thêm tour mới</strong><small>Tạo hành trình mới</small></span><i class="fa-solid fa-chevron-right"></i></a><a href="${pageContext.request.contextPath}/admin/tours"><i class="fa-solid fa-list-check"></i><span><strong>Danh sách tour</strong><small>Cập nhật nội dung tour</small></span><i class="fa-solid fa-chevron-right"></i></a><a href="${pageContext.request.contextPath}/admin/bookings"><i class="fa-solid fa-receipt"></i><span><strong>Kiểm tra đơn đặt</strong><small>Xử lý booking mới</small></span><i class="fa-solid fa-chevron-right"></i></a></div></article>
        <article class="panel status-panel"><div class="panel-heading"><div><span>TRẠNG THÁI</span><h3>Hoạt động hệ thống</h3></div><i class="fa-solid fa-server"></i></div><div class="status-list"><div><span><i class="fa-solid fa-database"></i>Cơ sở dữ liệu</span><strong class="ok">Hoạt động</strong></div><div><span><i class="fa-solid fa-shield-halved"></i>Bảo mật truy cập</span><strong class="ok">An toàn</strong></div><div><span><i class="fa-solid fa-clock"></i>Phiên quản trị</span><strong>30 phút</strong></div></div></article>
    </section>
</main>
</body>
</html>
