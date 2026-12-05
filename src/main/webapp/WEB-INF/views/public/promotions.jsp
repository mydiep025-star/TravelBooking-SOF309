<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Khuyến mãi du lịch | TravelBooking</title>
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

        .hero { padding:56px 24px; text-align:center; color:#fff; background:linear-gradient(125deg,rgba(12,34,64,.92),rgba(29,79,134,.84)), url("${pageContext.request.contextPath}/assets/images/phuquoc.jpg") center/cover no-repeat; }
        .hero span { display:inline-block; padding:5px 14px; border-radius:999px; background:rgba(255,94,98,.2); border:1px solid rgba(255,94,98,.5); color:#fecdd3; font-size:11.5px; font-weight:800; letter-spacing:.08em; }
        .hero h1 { margin:14px 0 10px; font-size:clamp(28px,4vw,40px); font-weight:800; }
        .hero p { max-width:620px; margin:auto; color:#dbeafe; font-size:15px; }

        main { width:min(1200px, calc(100% - 40px)); margin:40px auto 64px; flex:1; }
        .promo-grid { display:grid; grid-template-columns:repeat(auto-fill, minmax(340px, 1fr)); gap:24px; }
        .promo-card { background:#fff; border:1px solid var(--line); border-radius:20px; overflow:hidden; box-shadow:0 12px 30px rgba(18,50,91,.07); display:flex; flex-direction:column; transition:transform .2s, box-shadow .2s; }
        .promo-card:hover { transform:translateY(-4px); box-shadow:0 18px 40px rgba(18,50,91,.12); }
        .promo-top { padding:22px 24px; background:linear-gradient(135deg,var(--navy),var(--blue)); color:#fff; display:flex; justify-content:space-between; align-items:center; gap:12px; }
        .promo-discount { font-size:32px; font-weight:800; line-height:1; color:#fff; }
        .promo-discount small { display:block; font-size:11px; font-weight:700; color:#bae6fd; margin-bottom:4px; }
        .status-badge { padding:5px 12px; border-radius:999px; font-size:11.5px; font-weight:800; }
        .status-active { background:#d1fae5; color:#065f46; }
        .status-upcoming { background:#dbeafe; color:#1e40af; }
        .status-expired { background:#fee2e2; color:#991b1b; }
        .promo-body { padding:22px 24px; display:flex; flex-direction:column; gap:14px; flex:1; }
        .promo-body h2 { font-size:18px; color:var(--navy); line-height:1.4; }
        .promo-dates { display:grid; gap:7px; font-size:13.5px; color:var(--muted); padding:12px 14px; background:#f8fafc; border-radius:12px; border:1px dashed var(--line); }
        .promo-dates i { color:var(--blue); width:18px; }
        .promo-btn { margin-top:auto; display:inline-flex; align-items:center; justify-content:center; gap:8px; height:44px; border-radius:12px; background:var(--coral); color:#fff; font-size:14px; font-weight:700; transition:opacity .2s; }
        .promo-btn:hover { opacity:.92; }
        .promo-btn.disabled { background:#cbd5e1; color:#475569; pointer-events:none; }
        .empty { text-align:center; padding:60px 24px; background:#fff; border-radius:20px; border:1px solid var(--line); }

        footer { background:var(--navy-dark); color:#cbd5e1; padding:32px 24px; text-align:center; font-size:13.5px; }
        @media(max-width:900px) { .menu-toggle { display:block; } .nav-content { display:none; position:absolute; top:72px; left:16px; right:16px; flex-direction:column; align-items:stretch; padding:16px; background:var(--navy-dark); border-radius:14px; } .nav-content.open { display:flex; } .nav-menu { flex-direction:column; gap:8px; } .nav-menu a.active::after { display:none; } }
    </style>
</head>
<body>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<jsp:useBean id="now" class="java.util.Date"/>

<header class="site-header">
    <nav class="navbar">
        <a class="logo" href="${ctx}/home"><i class="fa-solid fa-plane-departure"></i> TravelBooking</a>
        <button class="menu-toggle" type="button" aria-label="Mở menu"><i class="fa-solid fa-bars"></i></button>
        <div class="nav-content">
            <ul class="nav-menu">
                <li><a href="${ctx}/home">Trang chủ</a></li>
                <li><a href="${ctx}/tours">Danh sách tour</a></li>
                <li><a class="active" href="${ctx}/promotions">Khuyến mãi</a></li>
                <li><a href="${ctx}/contact">Liên hệ</a></li>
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
    <span><i class="fa-solid fa-tags"></i> ƯU ĐÃI ĐỘC QUYỀN</span>
    <h1>Chương Trình Khuyến Mãi Du Lịch</h1>
    <p>Săn ngay các ưu đãi hấp dẫn theo mùa để tiết kiệm chi phí cho hành trình tiếp theo cùng TravelBooking.</p>
</section>

<main>
    <c:choose>
        <c:when test="${not empty promotions}">
            <div class="promo-grid">
                <c:forEach var="p" items="${promotions}">
                    <article class="promo-card">
                        <div class="promo-top">
                            <div class="promo-discount">
                                <small>GIẢM ĐẾN</small>
                                ${p.discountPercent}%
                            </div>
                            <c:choose>
                                <c:when test="${p.endDate lt now}">
                                    <span class="status-badge status-expired">Đã kết thúc</span>
                                </c:when>
                                <c:when test="${p.startDate gt now}">
                                    <span class="status-badge status-upcoming">Sắp diễn ra</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="status-badge status-active">Đang áp dụng</span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <div class="promo-body">
                            <h2><c:out value="${p.promotionName}"/></h2>
                            <div class="promo-dates">
                                <span><i class="fa-regular fa-calendar-check"></i> Từ ngày: <strong><fmt:formatDate value="${p.startDate}" pattern="dd/MM/yyyy"/></strong></span>
                                <span><i class="fa-regular fa-calendar-xmark"></i> Đến ngày: <strong><fmt:formatDate value="${p.endDate}" pattern="dd/MM/yyyy"/></strong></span>
                            </div>
                            <c:choose>
                                <c:when test="${p.endDate lt now}">
                                    <span class="promo-btn disabled">Chương trình đã kết thúc</span>
                                </c:when>
                                <c:otherwise>
                                    <a class="promo-btn" href="${ctx}/tours"><i class="fa-solid fa-compass"></i> Chọn tour áp dụng ngay</a>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </article>
                </c:forEach>
            </div>
        </c:when>
        <c:otherwise>
            <div class="empty">
                <h3>Hiện chưa có chương trình khuyến mãi nào</h3>
                <p>Vui lòng quay lại sau hoặc xem các tour đang mở bán.</p>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<footer>&copy; 2026 TravelBooking System. Khám phá thế giới cùng chúng tôi.</footer>
<script>const mt=document.querySelector('.menu-toggle'),nc=document.querySelector('.nav-content');if(mt&&nc)mt.onclick=()=>nc.classList.toggle('open');</script>
</body>
</html>
