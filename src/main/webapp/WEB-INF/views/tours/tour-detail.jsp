<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
    <title><c:out value="${tour.tourName}"/> | TravelBooking</title>
    <link rel="preconnect" href="https://fonts.googleapis.com"><link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/tours/tour-detail.css?v=20260810-3">
</head>
<body><c:set var="ctx" value="${pageContext.request.contextPath}"/>
<header class="site-header"><nav class="navbar">
    <a class="logo" href="${ctx}/home.jsp"><i class="fa-solid fa-plane-departure"></i> TravelBooking</a>
    <button class="menu-toggle" type="button" aria-label="Mở menu"><i class="fa-solid fa-bars"></i></button>
    <div class="nav-content"><ul class="nav-menu"><li><a href="${ctx}/home.jsp">Trang chủ</a></li><li><a class="active" href="${ctx}/tours">Danh sách tour</a></li><li><a href="${ctx}/promotions">Khuyến mãi</a></li><li><a href="${ctx}/contact">Liên hệ</a></li></ul>
    <c:choose><c:when test="${not empty sessionScope.user}"><div class="account-actions"><span title="${sessionScope.user.username}"><i class="fa-regular fa-circle-user"></i> <c:out value="${sessionScope.user.username}"/></span><form action="${ctx}/logout" method="post"><button><i class="fa-solid fa-right-from-bracket"></i> Đăng xuất</button></form></div></c:when><c:otherwise><a class="auth-button" href="${ctx}/login"><i class="fa-regular fa-user"></i> Đăng nhập</a></c:otherwise></c:choose></div>
</nav></header>

<main><div class="container">
    <nav class="breadcrumb"><a href="${ctx}/home">Trang chủ</a><i class="fa-solid fa-chevron-right"></i><a href="${ctx}/tours">Danh sách tour</a><i class="fa-solid fa-chevron-right"></i><span><c:out value="${tour.tourName}"/></span></nav>
    <section class="tour-heading"><div><span class="category"><i class="fa-solid fa-compass"></i> <c:out value="${empty tour.category ? 'Tour du lịch' : tour.category.categoryName}"/></span><h1><c:out value="${tour.tourName}"/></h1><div class="meta"><span><i class="fa-solid fa-location-dot"></i><c:out value="${tour.departureLocation}"/> → <c:out value="${tour.destination}"/></span><span><i class="fa-regular fa-clock"></i>${tour.duration} ngày</span><span><i class="fa-solid fa-hashtag"></i>TB-${tour.tourID}</span></div></div><a class="back" href="${ctx}/tours"><i class="fa-solid fa-arrow-left"></i> Quay lại danh sách</a></section>

    <section class="hero"><div class="hero-image"><img src="<c:out value='${empty tour.image ? "https://images.unsplash.com/photo-1528127269322-539801943592?q=80&w=1400" : tour.image}'/>" alt="<c:out value='${tour.tourName}'/>"><span><i class="fa-solid fa-location-dot"></i> <c:out value="${tour.destination}"/></span></div><div class="highlights">
        <article><i class="fa-regular fa-calendar-check"></i><div><small>Khởi hành</small><strong><fmt:formatDate value="${tour.departureDate}" pattern="dd/MM/yyyy"/></strong></div></article>
        <article><i class="fa-regular fa-calendar-xmark"></i><div><small>Ngày trở về</small><strong><fmt:formatDate value="${tour.returnDate}" pattern="dd/MM/yyyy"/></strong></div></article>
        <article><i class="fa-solid fa-chair"></i><div><small>Tình trạng chỗ</small><strong class="${tour.availableSeats > 0 ? 'available' : 'sold-out'}">${tour.availableSeats > 0 ? 'Còn chỗ' : 'Hết chỗ'}</strong></div></article>
        <article><i class="fa-solid fa-shield-heart"></i><div><small>Cam kết</small><strong>Hỗ trợ tận tâm</strong></div></article>
    </div></section>

    <div class="layout"><div class="content">
        <section class="panel"><div class="title"><i class="fa-solid fa-circle-info"></i><div><small>KHÁM PHÁ HÀNH TRÌNH</small><h2>Tổng quan chuyến đi</h2></div></div><p class="description"><c:out value="${empty tour.description ? 'Hành trình được TravelBooking thiết kế với lịch trình hợp lý, dịch vụ chu đáo và nhiều trải nghiệm đáng nhớ.' : tour.description}"/></p><div class="route"><div><b><i class="fa-solid fa-plane-departure"></i></b><span><small>Khởi hành từ</small><strong><c:out value="${tour.departureLocation}"/></strong></span></div><i class="fa-solid fa-plane route-plane"></i><div><b class="destination"><i class="fa-solid fa-location-dot"></i></b><span><small>Điểm đến</small><strong><c:out value="${tour.destination}"/></strong></span></div></div></section>
        <section class="panel"><div class="title"><i class="fa-solid fa-route"></i><div><small>LỊCH TRÌNH GỢI Ý</small><h2>Điểm nổi bật của hành trình</h2></div></div><div class="timeline">
            <article><b>01</b><div><small>NGÀY KHỞI HÀNH</small><h3>Bắt đầu từ <c:out value="${tour.departureLocation}"/></h3><p>Tập trung, làm thủ tục và khởi hành. Hướng dẫn viên hỗ trợ đoàn di chuyển đến điểm tham quan.</p></div></article>
            <article><b>02</b><div><small>TRẢI NGHIỆM</small><h3>Khám phá <c:out value="${tour.destination}"/></h3><p>Tham quan các địa điểm nổi bật, thưởng thức ẩm thực địa phương và trải nghiệm theo chương trình.</p></div></article>
            <article><b>03</b><div><small>KẾT THÚC</small><h3>Trở về và lưu giữ kỷ niệm</h3><p>Hoàn tất hoạt động cuối cùng, mua sắm quà lưu niệm và trở về điểm đón ban đầu.</p></div></article>
        </div><p class="notice"><i class="fa-solid fa-circle-exclamation"></i> Lịch trình có thể điều chỉnh theo thời tiết và điều kiện thực tế.</p></section>
        <section class="panel"><div class="title"><i class="fa-solid fa-suitcase-rolling"></i><div><small>THÔNG TIN DỊCH VỤ</small><h2>Quyền lợi trong tour</h2></div></div><div class="services"><div><h3><i class="fa-solid fa-circle-check"></i> Dịch vụ bao gồm</h3><ul><li>Phương tiện di chuyển theo chương trình</li><li>Lưu trú và các bữa ăn theo lịch trình</li><li>Vé tham quan tại các điểm trong tour</li><li>Hướng dẫn viên và bảo hiểm du lịch</li></ul></div><div><h3><i class="fa-solid fa-circle-xmark"></i> Chi phí chưa bao gồm</h3><ul><li>Chi phí cá nhân ngoài chương trình</li><li>Đồ uống và dịch vụ tự chọn</li><li>Phụ thu phòng đơn nếu có</li><li>Các khoản tip tự nguyện</li></ul></div></div></section>
        <section class="panel"><div class="title"><i class="fa-solid fa-clipboard-list"></i><div><small>LƯU Ý TRƯỚC KHI ĐẶT</small><h2>Thông tin quan trọng</h2></div></div><div class="policies"><p><i class="fa-solid fa-id-card"></i><span><strong>Giấy tờ tùy thân</strong>Mang theo CCCD hoặc hộ chiếu còn hiệu lực.</span></p><p><i class="fa-solid fa-clock"></i><span><strong>Thời gian tập trung</strong>Có mặt trước giờ khởi hành ít nhất 30 phút.</span></p><p><i class="fa-solid fa-phone-volume"></i><span><strong>Hỗ trợ khách hàng</strong>Liên hệ khi cần thay đổi thông tin đơn đặt.</span></p></div></section>
    </div>
    <aside>
        <div class="booking-card">
            <span class="booking-kicker">GIÁ TOUR TRỌN GÓI</span>
            <div class="price"><strong><fmt:formatNumber value="${tour.price}" groupingUsed="true"/> ₫</strong><span>/ khách</span></div>
            <div class="booking-info">
                <p><span><i class="fa-regular fa-calendar"></i> Ngày đi</span><strong><fmt:formatDate value="${tour.departureDate}" pattern="dd/MM/yyyy"/></strong></p>
                <p><span><i class="fa-regular fa-clock"></i> Thời lượng</span><strong>${tour.duration} ngày</strong></p>
                <p><span><i class="fa-solid fa-chair"></i> Chỗ còn lại</span><strong class="${tour.availableSeats > 0 ? 'available' : 'sold-out'}">${tour.availableSeats}</strong></p>
            </div>
            <form action="${ctx}/booking" method="get">
                <input type="hidden" name="tourId" value="${tour.tourID}">
                <label for="quantity">Số lượng khách</label>
                <div class="quantity">
                    <button type="button" data-action="minus"><i class="fa-solid fa-minus"></i></button>
                    <c:choose>
                        <c:when test="${tour.availableSeats <= 0}">
                            <input id="quantity" type="number" name="quantity" min="1" max="0" value="1" readonly disabled>
                        </c:when>
                        <c:otherwise>
                            <input id="quantity" type="number" name="quantity" min="1" max="${tour.availableSeats}" value="1" readonly>
                        </c:otherwise>
                    </c:choose>
                    <button type="button" data-action="plus"><i class="fa-solid fa-plus"></i></button>
                </div>
                <div class="total"><span>Tạm tính</span><strong id="total" data-price="${tour.price}"><fmt:formatNumber value="${tour.price}" groupingUsed="true"/> ₫</strong></div>
                <c:choose>
                    <c:when test="${tour.availableSeats <= 0}">
                        <button class="book" type="button" disabled><i class="fa-solid fa-cart-shopping"></i>Tour đã hết chỗ</button>
                    </c:when>
                    <c:otherwise>
                        <button class="book" type="submit"><i class="fa-solid fa-cart-shopping"></i>Đặt tour ngay</button>
                    </c:otherwise>
                </c:choose>
            </form>
            <div class="support"><i class="fa-solid fa-headset"></i><span><small>Cần tư vấn nhanh?</small><strong>1900 1234</strong></span></div>
            <p class="secure"><i class="fa-solid fa-shield-halved"></i> Thông tin đặt tour được bảo mật</p>
        </div>
    </aside></div>

    <section class="related"><div class="related-head"><div><span>GỢI Ý CHO BẠN</span><h2>Các tour liên quan</h2></div><a href="${ctx}/tours">Xem tất cả <i class="fa-solid fa-arrow-right"></i></a></div><div class="related-grid"><c:forEach var="related" items="${relatedTours}"><a class="tour-card" href="${ctx}/tour-detail?id=${related.tourID}"><div class="card-image"><img src="<c:out value='${empty related.image ? "https://images.unsplash.com/photo-1528127269322-539801943592?q=80&w=700" : related.image}'/>" alt=""><span>${related.duration} ngày</span></div><div class="card-body"><small><i class="fa-solid fa-location-dot"></i> <c:out value="${related.destination}"/></small><h3><c:out value="${related.tourName}"/></h3><div><strong><fmt:formatNumber value="${related.price}" groupingUsed="true"/> ₫</strong><span>Chi tiết <i class="fa-solid fa-arrow-right"></i></span></div></div></a></c:forEach><c:if test="${empty relatedTours}"><p class="empty">Chưa có tour liên quan phù hợp.</p></c:if></div></section>
</div></main>
<footer><div><a href="${ctx}/home"><i class="fa-solid fa-plane-departure"></i> TravelBooking</a><p>Đồng hành cùng bạn trên mọi hành trình đáng nhớ.</p><span><i class="fa-solid fa-phone"></i> 1900 1234 &nbsp; <i class="fa-solid fa-envelope"></i> support@travelbooking.com</span></div><small>© 2026 TravelBooking System. Mọi quyền được bảo lưu.</small></footer>
<script>const t=document.querySelector('.menu-toggle'),n=document.querySelector('.nav-content');if(t)t.onclick=()=>n.classList.toggle('open');const q=document.getElementById('quantity'),total=document.getElementById('total');document.querySelectorAll('.quantity button').forEach(b=>b.onclick=()=>{let v=+q.value;b.dataset.action==='plus'?v=Math.min(+q.max,v+1):v=Math.max(1,v-1);q.value=v;total.textContent=(+total.dataset.price*v).toLocaleString('vi-VN')+' ₫'});</script>
</body></html>
