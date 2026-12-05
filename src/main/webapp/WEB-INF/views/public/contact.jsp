<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Liên hệ &amp; Hỗ trợ | TravelBooking</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <style>
        :root { --navy:#12325b; --navy-dark:#0c2240; --blue:#1d4f86; --coral:#ff5e62; --ink:#0f172a; --muted:#64748b; --line:#e2e8f0; --bg:#f1f5f9; }
        * { box-sizing:border-box; margin:0; padding:0; font-family:"Plus Jakarta Sans",sans-serif; }
        body { background:var(--bg); color:var(--ink); min-height:100vh; display:flex; flex-direction:column; }
        a { text-decoration:none; color:inherit; }
        .site-header { position:sticky; top:0; z-index:1000; background:linear-gradient(90deg,var(--navy-dark),var(--navy)); box-shadow:0 6px 20px rgba(9,29,51,.22); color:#fff; }
        .navbar { width:min(1240px,100%); height:72px; margin:auto; padding:0 28px; display:flex; align-items:center; justify-content:space-between; }
        .logo { display:inline-flex; align-items:center; gap:9px; font-size:21px; font-weight:800; color:#fff; }
        .logo i { color:#fff; }
        .nav-content, .nav-menu, .account-actions { display:flex; align-items:center; }
        .nav-content { gap:32px; }
        .nav-menu { list-style:none; gap:26px; }
        .nav-menu a { position:relative; color:#dbe7f3; font-size:14.5px; font-weight:600; }
        .nav-menu a:hover, .nav-menu a.active { color:#fff; }
        .nav-menu a.active::after { content:""; position:absolute; left:0; right:0; bottom:-10px; height:3px; border-radius:3px; background:var(--coral); }
        .auth-button, .account-actions button { padding:8px 15px; border-radius:10px; border:0; background:var(--coral); color:#fff; font-size:13.5px; font-weight:700; cursor:pointer; }
        .account-actions { gap:12px; font-size:14px; font-weight:700; }
        .account-actions button { background:transparent; border:1px solid rgba(255,255,255,.35); }
        .menu-toggle { display:none; width:42px; height:42px; border-radius:10px; border:1px solid rgba(255,255,255,.25); background:rgba(255,255,255,.12); color:#fff; cursor:pointer; }

        .hero { padding:52px 24px; text-align:center; color:#fff; background:linear-gradient(125deg,rgba(12,34,64,.92),rgba(29,79,134,.84)), url("${pageContext.request.contextPath}/assets/images/dalat.jpg") center/cover no-repeat; }
        .hero span { display:inline-block; padding:5px 14px; border-radius:999px; background:rgba(255,255,255,.14); color:#e0f2fe; font-size:11.5px; font-weight:800; letter-spacing:.08em; }
        .hero h1 { margin:12px 0 8px; font-size:clamp(28px,4vw,38px); font-weight:800; }
        .hero p { max-width:580px; margin:auto; color:#dbeafe; font-size:15px; }

        main { width:min(1160px, calc(100% - 40px)); margin:38px auto 64px; flex:1; display:grid; grid-template-columns:1fr 1.25fr; gap:26px; align-items:start; }
        .info-stack { display:grid; gap:16px; }
        .info-card { background:#fff; border:1px solid var(--line); border-radius:18px; padding:22px; display:flex; gap:16px; align-items:flex-start; box-shadow:0 8px 24px rgba(18,50,91,.06); }
        .info-card i { width:46px; height:46px; flex-shrink:0; display:grid; place-items:center; border-radius:14px; background:#eff6ff; color:var(--blue); font-size:18px; }
        .info-card h3 { font-size:15.5px; color:var(--navy); margin-bottom:4px; }
        .info-card p { font-size:13.5px; color:var(--muted); line-height:1.6; }

        .form-card { background:#fff; border:1px solid var(--line); border-radius:20px; padding:30px; box-shadow:0 14px 36px rgba(18,50,91,.08); }
        .form-card h2 { font-size:21px; color:var(--navy); margin-bottom:6px; }
        .form-card > p { font-size:13.5px; color:var(--muted); margin-bottom:20px; }
        .alert { padding:12px 15px; border-radius:12px; font-size:13.5px; margin-bottom:18px; display:flex; align-items:center; gap:10px; }
        .alert-success { background:#ecfdf5; color:#065f46; border:1px solid #a7f3d0; }
        .alert-error { background:#fef2f2; color:#991b1b; border:1px solid #fecaca; }
        .grid-2 { display:grid; grid-template-columns:1fr 1fr; gap:14px; }
        .field { display:grid; gap:6px; margin-bottom:15px; }
        .field label { font-size:13px; font-weight:700; color:#334155; }
        .field input, .field textarea { width:100%; padding:12px 14px; border:1px solid var(--line); border-radius:12px; background:#f8fafc; font-family:inherit; font-size:14px; outline:none; transition:border .2s, background .2s; }
        .field input:focus, .field textarea:focus { background:#fff; border-color:var(--blue); box-shadow:0 0 0 3px rgba(29,79,134,.1); }
        .submit-btn { width:100%; height:48px; border:0; border-radius:12px; background:linear-gradient(135deg,var(--coral),#ff416c); color:#fff; font-size:15px; font-weight:800; cursor:pointer; display:inline-flex; align-items:center; justify-content:center; gap:8px; }
        .submit-btn:hover { opacity:.94; }

        footer { background:var(--navy-dark); color:#cbd5e1; padding:30px 24px; text-align:center; font-size:13.5px; }
        @media(max-width:900px) { main { grid-template-columns:1fr; } .menu-toggle { display:block; } .nav-content { display:none; position:absolute; top:72px; left:16px; right:16px; flex-direction:column; align-items:stretch; padding:16px; background:var(--navy-dark); border-radius:14px; } .nav-content.open { display:flex; } .nav-menu { flex-direction:column; gap:8px; } .nav-menu a.active::after { display:none; } }
        @media(max-width:560px) { .grid-2 { grid-template-columns:1fr; } }
    </style>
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
                <li><a href="${ctx}/tours">Danh sách tour</a></li>
                <li><a href="${ctx}/promotions">Khuyến mãi</a></li>
                <li><a class="active" href="${ctx}/contact">Liên hệ</a></li>
            </ul>
            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                    <div class="account-actions">
                        <span><i class="fa-regular fa-circle-user"></i> <c:out value="${sessionScope.user.username}"/></span>
                        <form action="${ctx}/logout" method="post"><button type="submit"><i class="fa-solid fa-right-from-bracket"></i> Đăng xuất</button></form>
                    </div>
                </c:when>
                <c:otherwise>
                    <a class="auth-button" href="${ctx}/login"><i class="fa-regular fa-user"></i> Đăng nhập</a>
                </c:otherwise>
            </c:choose>
        </div>
    </nav>
</header>

<section class="hero">
    <span><i class="fa-solid fa-headset"></i> HỖ TRỢ 24/7</span>
    <h1>Liên Hệ TravelBooking</h1>
    <p>Đội ngũ tư vấn viên luôn sẵn sàng giải đáp lịch trình, giá tour đoàn và hỗ trợ đặt chỗ nhanh chóng.</p>
</section>

<main>
    <div class="info-stack">
        <div class="info-card">
            <i class="fa-solid fa-phone-volume"></i>
            <div><h3>Tổng đài tư vấn</h3><p><strong>1900 1234</strong> (07:30 – 22:00 hằng ngày)<br>Hỗ trợ khẩn cấp đoàn đang đi tour 24/7.</p></div>
        </div>
        <div class="info-card">
            <i class="fa-solid fa-envelope-open-text"></i>
            <div><h3>Email hỗ trợ</h3><p><strong>support@travelbooking.com</strong><br>Phản hồi trong vòng 2 giờ làm việc.</p></div>
        </div>
        <div class="info-card">
            <i class="fa-solid fa-location-dot"></i>
            <div><h3>Văn phòng giao dịch</h3><p>Quận 1, TP. Hồ Chí Minh, Việt Nam<br>Nhận thanh toán trực tiếp và xuất hóa đơn VAT.</p></div>
        </div>
    </div>

    <section class="form-card">
        <h2>Gửi yêu cầu tư vấn</h2>
        <p>Để lại thông tin bên dưới, chuyên viên tour sẽ liên hệ lại với bạn.</p>

        <c:if test="${not empty successMessage}">
            <div class="alert alert-success"><i class="fa-solid fa-circle-check"></i><span><c:out value="${successMessage}"/></span></div>
        </c:if>
        <c:if test="${not empty errorMessage}">
            <div class="alert alert-error"><i class="fa-solid fa-circle-exclamation"></i><span><c:out value="${errorMessage}"/></span></div>
        </c:if>

        <form action="${ctx}/contact" method="post">
            <div class="grid-2">
                <div class="field">
                    <label for="fullName">Họ và tên *</label>
                    <input id="fullName" name="fullName" type="text" value="<c:out value='${fullName}'/>" placeholder="Nguyễn Văn An" required>
                </div>
                <div class="field">
                    <label for="phone">Số điện thoại</label>
                    <input id="phone" name="phone" type="tel" value="<c:out value='${phone}'/>" placeholder="0909123456">
                </div>
            </div>
            <div class="field">
                <label for="email">Địa chỉ email *</label>
                <input id="email" name="email" type="email" value="<c:out value='${email}'/>" placeholder="name@example.com" required>
            </div>
            <div class="field">
                <label for="message">Nội dung cần hỗ trợ *</label>
                <textarea id="message" name="message" rows="4" placeholder="Bạn muốn tư vấn tour nào, thời gian dự kiến và số lượng khách?" required><c:out value="${message}"/></textarea>
            </div>
            <button class="submit-btn" type="submit"><i class="fa-solid fa-paper-plane"></i> Gửi yêu cầu tư vấn</button>
        </form>
    </section>
</main>

<footer>&copy; 2026 TravelBooking System. Khám phá thế giới cùng chúng tôi.</footer>
<script>const mt=document.querySelector('.menu-toggle'),nc=document.querySelector('.nav-content');if(mt&&nc)mt.onclick=()=>nc.classList.toggle('open');</script>
</body>
</html>
