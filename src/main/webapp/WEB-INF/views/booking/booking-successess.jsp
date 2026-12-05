<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Thanh toán thành công | TravelBooking</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/booking/payment.css?v=20261130-1">
</head>
<body class="result-page">
<main class="result-card success">
    <div class="result-icon"><i class="fa-solid fa-check"></i></div>
    <span class="result-tag">THANH TOÁN THÀNH CÔNG</span>
    <h1>Đặt tour thành công!</h1>
    <p>Cảm ơn bạn đã lựa chọn TravelBooking. Chỗ của bạn đã được xác nhận và lưu vào hệ thống.</p>

    <section class="receipt">
        <header>
            <strong><i class="fa-solid fa-receipt"></i> Vé điện tử &amp; Hóa đơn đặt tour</strong>
            <b>#BK-${receipt.bookingId}</b>
        </header>
        <dl>
            <div><dt>Khách hàng</dt><dd><c:out value="${receipt.customerName}"/></dd></div>
            <div><dt>Số điện thoại</dt><dd><c:out value="${receipt.phone}"/></dd></div>
            <div><dt>Email xác nhận</dt><dd><c:out value="${receipt.email}"/></dd></div>
            <div><dt>Hành trình</dt><dd><c:out value="${receipt.tourName}"/></dd></div>
            <div><dt>Ngày khởi hành</dt><dd><fmt:formatDate value="${receipt.departureDate}" pattern="dd/MM/yyyy"/></dd></div>
            <div><dt>Số hành khách</dt><dd>${receipt.quantity} khách</dd></div>
            <div><dt>Phương thức thanh toán</dt><dd><c:out value="${receipt.paymentMethod}"/></dd></div>
            <div class="receipt-total"><dt>Tổng thanh toán</dt><dd><fmt:formatNumber value="${receipt.totalAmount}" type="number"/> đ</dd></div>
        </dl>
    </section>

    <div class="result-actions">
        <button type="button" onclick="window.print()"><i class="fa-solid fa-print"></i> In hóa đơn</button>
        <a href="${pageContext.request.contextPath}/tours"><i class="fa-solid fa-compass"></i> Tiếp tục khám phá tour</a>
        <a class="secondary" href="${pageContext.request.contextPath}/home"><i class="fa-solid fa-house"></i> Về trang chủ</a>
    </div>
</main>
</body>
</html>
