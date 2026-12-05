<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Thanh toán thất bại | TravelBooking</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/booking/payment.css?v=20261130-1">
</head>
<body class="result-page fail-bg">
<main class="result-card failure">
    <div class="result-icon"><i class="fa-solid fa-xmark"></i></div>
    <span class="result-tag">THANH TOÁN CHƯA HOÀN TẤT</span>
    <h1>Không thể hoàn tất đặt tour</h1>
    <p><c:out value="${errorMessage}"/></p>

    <div class="failure-note">
        <i class="fa-solid fa-circle-info"></i>
        <div>
            <strong>Gợi ý xử lý nhanh</strong>
            <small>Kiểm tra lại số chỗ còn trống của tour, làm mới trang để cập nhật phiên đăng nhập hoặc thử chọn phương thức thanh toán khác.</small>
        </div>
    </div>

    <div class="result-actions">
        <c:if test="${not empty tourId}">
            <a href="${pageContext.request.contextPath}/booking?tourId=${tourId}&quantity=1">
                <i class="fa-solid fa-rotate-right"></i> Thử thanh toán lại
            </a>
        </c:if>
        <a class="secondary" href="${pageContext.request.contextPath}/tours">
            <i class="fa-solid fa-arrow-left"></i> Quay lại danh sách tour
        </a>
    </div>
</main>
</body>
</html>
