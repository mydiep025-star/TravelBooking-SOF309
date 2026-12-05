<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Thanh toán tour | TravelBooking</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/booking/payment.css?v=20261130-1">
</head>
<body>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<header class="site-header">
    <nav class="navbar">
        <a class="logo" href="${ctx}/home"><i class="fa-solid fa-plane-departure"></i> TravelBooking</a>
        <button class="menu-toggle" type="button" aria-label="Mở menu"><i class="fa-solid fa-bars"></i></button>
        <div class="nav-content">
            <ul class="nav-menu">
                <li><a href="${ctx}/home">Trang chủ</a></li>
                <li><a class="active" href="${ctx}/tours">Danh sách tour</a></li>
                <li><a href="${ctx}/promotions">Khuyến mãi</a></li>
                <li><a href="${ctx}/contact">Liên hệ</a></li>
            </ul>
            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                    <div class="account-actions">
                        <span title="${sessionScope.user.username}">
                            <i class="fa-regular fa-circle-user"></i>
                            <c:out value="${sessionScope.user.username}"/>
                        </span>
                        <form action="${ctx}/logout" method="post">
                            <button type="submit"><i class="fa-solid fa-right-from-bracket"></i> Đăng xuất</button>
                        </form>
                    </div>
                </c:when>
                <c:otherwise>
                    <a class="auth-button" href="${ctx}/login"><i class="fa-regular fa-user"></i> Đăng nhập</a>
                </c:otherwise>
            </c:choose>
        </div>
    </nav>
</header>

<main class="booking-shell">
    <div class="steps" aria-label="Tiến trình đặt tour">
        <span class="done"><b><i class="fa-solid fa-check"></i></b> Chọn tour</span>
        <i class="step-line done"></i>
        <span class="active"><b>2</b> Thanh toán</span>
        <i class="step-line"></i>
        <span><b>3</b> Hoàn tất</span>
    </div>

    <div class="page-head">
        <div class="title">
            <span><i class="fa-solid fa-shield-halved"></i> THANH TOÁN AN TOÀN</span>
            <h1>Xác nhận &amp; Thanh toán tour</h1>
            <p>Kiểm tra kỹ thông tin hành khách và chọn phương thức thanh toán phù hợp.</p>
        </div>
        <div class="trust-pill">
            <i class="fa-solid fa-bolt"></i> Giữ chỗ tức thì &amp; xác nhận vé ngay
        </div>
    </div>

    <form class="checkout" id="checkoutForm" action="${ctx}/checkout" method="post">
        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <input type="hidden" name="tourId" value="${tour.tourID}">
        <input type="hidden" id="unitPrice" value="${tour.price}">

        <section class="checkout-main">
            <article class="card-box">
                <div class="card-head">
                    <h2><i class="fa-regular fa-address-card"></i> Thông tin liên hệ</h2>
                    <span class="badge-soft"><i class="fa-solid fa-circle-check"></i> Đã xác thực tài khoản</span>
                </div>
                <div class="contact-grid">
                    <label>
                        Họ và tên khách hàng
                        <div class="field-wrap">
                            <i class="fa-regular fa-user"></i>
                            <input value="<c:out value='${customer.fullName}'/>" readonly>
                        </div>
                    </label>
                    <label>
                        Số điện thoại
                        <div class="field-wrap">
                            <i class="fa-solid fa-phone"></i>
                            <input value="<c:out value='${customer.phone}'/>" readonly>
                        </div>
                    </label>
                    <label class="full">
                        Email nhận vé điện tử &amp; hóa đơn
                        <div class="field-wrap">
                            <i class="fa-regular fa-envelope"></i>
                            <input value="<c:out value='${sessionScope.user.email}'/>" readonly>
                        </div>
                    </label>
                </div>
            </article>

            <article class="card-box">
                <div class="card-head">
                    <h2><i class="fa-solid fa-users"></i> Số lượng hành khách</h2>
                    <span class="badge-soft badge-warn">
                        <i class="fa-solid fa-chair"></i> Còn ${tour.availableSeats} chỗ trống
                    </span>
                </div>
                <div class="quantity-box">
                    <div class="quantity-info">
                        <strong>Số lượng khách tham gia</strong>
                        <small>Áp dụng đồng giá <fmt:formatNumber value="${tour.price}" type="number"/> đ / khách</small>
                    </div>
                    <div class="quantity-controls">
                        <button type="button" id="btnMinus" data-step="-1" aria-label="Giảm số lượng">−</button>
                        <input id="quantity" name="quantity" type="number" min="1" max="${tour.availableSeats}" value="${quantity}" readonly>
                        <button type="button" id="btnPlus" data-step="1" aria-label="Tăng số lượng">+</button>
                    </div>
                </div>
            </article>

            <article class="card-box">
                <div class="card-head">
                    <h2><i class="fa-regular fa-credit-card"></i> Phương thức thanh toán</h2>
                    <span class="badge-soft"><i class="fa-solid fa-lock"></i> Mã hóa TLS</span>
                </div>
                <div class="methods">
                    <label class="method-card">
                        <input type="radio" name="paymentMethod" value="vnpay" checked>
                        <span class="method-icon blue"><i class="fa-solid fa-building-columns"></i></span>
                        <span class="method-text">
                            <strong>VNPay QR / Thẻ</strong>
                            <small>ATM nội địa, Visa, MasterCard</small>
                        </span>
                        <span class="method-check"><i class="fa-solid fa-check"></i></span>
                    </label>
                    <label class="method-card">
                        <input type="radio" name="paymentMethod" value="momo">
                        <span class="method-icon pink"><i class="fa-solid fa-wallet"></i></span>
                        <span class="method-text">
                            <strong>Ví điện tử MoMo</strong>
                            <small>Quét mã nhanh trên ứng dụng MoMo</small>
                        </span>
                        <span class="method-check"><i class="fa-solid fa-check"></i></span>
                    </label>
                    <label class="method-card">
                        <input type="radio" name="paymentMethod" value="banking">
                        <span class="method-icon green"><i class="fa-solid fa-money-bill-transfer"></i></span>
                        <span class="method-text">
                            <strong>Chuyển khoản 24/7</strong>
                            <small>VietQR qua ngân hàng nội địa</small>
                        </span>
                        <span class="method-check"><i class="fa-solid fa-check"></i></span>
                    </label>
                    <label class="method-card">
                        <input type="radio" name="paymentMethod" value="cash">
                        <span class="method-icon orange"><i class="fa-solid fa-hand-holding-dollar"></i></span>
                        <span class="method-text">
                            <strong>Tại văn phòng</strong>
                            <small>Thanh toán trực tiếp tại quầy</small>
                        </span>
                        <span class="method-check"><i class="fa-solid fa-check"></i></span>
                    </label>
                </div>
                <div class="method-tip" id="methodTip">
                    <i class="fa-solid fa-circle-info"></i>
                    <span>Hỗ trợ hơn 40 ngân hàng nội địa và thẻ quốc tế qua cổng VNPay.</span>
                </div>
            </article>

            <div class="guarantee-strip">
                <div class="guarantee-item"><i class="fa-solid fa-circle-check"></i> Không thu phí ẩn</div>
                <div class="guarantee-item"><i class="fa-solid fa-calendar-check"></i> Hỗ trợ dời lịch trước 48h</div>
                <div class="guarantee-item"><i class="fa-solid fa-headset"></i> Tư vấn viên 24/7</div>
            </div>
        </section>

        <aside class="summary">
            <div class="summary-media">
                <img src="<c:out value='${empty tour.image ? "https://images.unsplash.com/photo-1528127269322-539801943592?q=80&w=800" : tour.image}'/>" alt="<c:out value='${tour.tourName}'/>">
                <div class="summary-badges">
                    <span>#TOUR-${tour.tourID}</span>
                    <span><i class="fa-regular fa-clock"></i> ${tour.duration} ngày</span>
                </div>
            </div>
            <div class="summary-body">
                <h2><c:out value="${tour.tourName}"/></h2>
                <ul class="tour-meta">
                    <li><i class="fa-solid fa-plane-departure"></i> Khởi hành từ: <strong><c:out value="${tour.departureLocation}"/></strong></li>
                    <li><i class="fa-solid fa-location-dot"></i> Điểm đến: <strong><c:out value="${tour.destination}"/></strong></li>
                    <li><i class="fa-regular fa-calendar"></i> Ngày đi: <strong><fmt:formatDate value="${tour.departureDate}" pattern="dd/MM/yyyy"/></strong></li>
                </ul>

                <div class="price-row">
                    <span>Đơn giá / khách</span>
                    <strong><fmt:formatNumber value="${tour.price}" type="number"/> đ</strong>
                </div>
                <div class="price-row">
                    <span>Số lượng khách</span>
                    <strong><span id="quantityText">${quantity}</span> khách</strong>
                </div>
                <div class="price-row">
                    <span>Phí dịch vụ &amp; xuất vé</span>
                    <span class="free-tag">Miễn phí</span>
                </div>

                <div class="total-box">
                    <span>Tổng thanh toán</span>
                    <strong id="totalText"><fmt:formatNumber value="${totalAmount}" type="number"/> đ</strong>
                </div>

                <button class="pay-btn" id="paySubmitBtn" type="submit">
                    <i class="fa-solid fa-lock"></i>
                    <span>Xác nhận thanh toán</span>
                </button>
                <p class="secure-caption">
                    <i class="fa-solid fa-shield-halved"></i> Giao dịch được bảo vệ bởi CSRF &amp; khóa chỗ an toàn
                </p>
            </div>
        </aside>
    </form>
</main>

<script>
    const menuToggle = document.querySelector('.menu-toggle');
    const navContent = document.querySelector('.nav-content');
    if (menuToggle && navContent) {
        menuToggle.onclick = () => navContent.classList.toggle('open');
    }

    const qInput = document.getElementById('quantity');
    const minusBtn = document.getElementById('btnMinus');
    const plusBtn = document.getElementById('btnPlus');
    const unitPrice = Number(document.getElementById('unitPrice').value || 0);

    function renderSummary() {
        const val = Number(qInput.value);
        const max = Number(qInput.max);
        document.getElementById('quantityText').textContent = val;
        document.getElementById('totalText').textContent =
            new Intl.NumberFormat('vi-VN').format(unitPrice * val) + ' đ';
        minusBtn.disabled = val <= 1;
        plusBtn.disabled = val >= max;
    }

    document.querySelectorAll('[data-step]').forEach(btn => {
        btn.addEventListener('click', () => {
            const max = Number(qInput.max);
            const next = Math.min(max, Math.max(1, Number(qInput.value) + Number(btn.dataset.step)));
            qInput.value = next;
            renderSummary();
        });
    });
    renderSummary();

    const tipMap = {
        vnpay: 'Hỗ trợ hơn 40 ngân hàng nội địa và thẻ quốc tế qua cổng VNPay.',
        momo: 'Mở ví MoMo xác nhận thanh toán tức thì, nhận mã đặt tour ngay lập tức.',
        banking: 'Chuyển khoản nhanh 24/7 qua mã VietQR với nội dung tự động.',
        cash: 'Giữ chỗ trong 24 giờ và thanh toán trực tiếp tại văn phòng TravelBooking.'
    };
    const tipText = document.querySelector('#methodTip span');
    document.querySelectorAll('input[name="paymentMethod"]').forEach(radio => {
        radio.addEventListener('change', () => {
            if (tipText && tipMap[radio.value]) {
                tipText.textContent = tipMap[radio.value];
            }
        });
    });

    const checkoutForm = document.getElementById('checkoutForm');
    const payBtn = document.getElementById('paySubmitBtn');
    if (checkoutForm && payBtn) {
        checkoutForm.addEventListener('submit', () => {
            payBtn.disabled = true;
            payBtn.innerHTML = '<i class="fa-solid fa-spinner fa-spin"></i><span>Đang xử lý thanh toán...</span>';
        });
    }
</script>
</body>
</html>
