<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:if test="${empty requestScope.homeDataLoaded}">
    <c:redirect url="/home" context="${pageContext.request.contextPath}"/>
</c:if>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Trang Chủ - TravelBooking System</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">

    <style>
        :root {
            --navy: #12325b;
            --navy-dark: #0c2240;
            --blue: #1d4f86;
            --coral: #ff5e62;
            --ink: #0f172a;
            --muted: #64748b;
            --line: #e2e8f0;
            --bg: #f1f5f9;
        }
        * { box-sizing: border-box; margin: 0; padding: 0; font-family: 'Plus Jakarta Sans', sans-serif; -webkit-font-smoothing: antialiased; }
        body { background-color: var(--bg); color: var(--ink); font-size: 16px; line-height: 1.55; }
        button, input, select, textarea { font-family: inherit; }
        a { text-decoration: none; color: inherit; }

        /* HEADER */
        .site-header { position: sticky; z-index: 1000; top: 0; width: 100%; color: #fff; background: linear-gradient(90deg, var(--navy-dark), var(--navy)); box-shadow: 0 6px 20px rgba(9,29,51,.22); }
        .site-header .navbar { width: min(1240px, 100%); height: 72px; display: flex; align-items: center; justify-content: space-between; position: relative; margin: auto; padding: 0 28px; }
        .site-header .logo { display: inline-flex; align-items: center; gap: 9px; color: #fff; font-size: 21px; font-weight: 800; white-space: nowrap; }
        .site-header .logo i { color: #fff; }
        .site-header .nav-content, .site-header .nav-menu, .site-header .account-actions { display: flex; align-items: center; }
        .site-header .nav-content { gap: 32px; margin-left: auto; }
        .site-header .nav-menu { gap: 26px; list-style: none; }
        .site-header .nav-menu a { position: relative; color: #dbe7f3; font-size: 14.5px; font-weight: 600; transition: color .2s; }
        .site-header .nav-menu a:hover, .site-header .nav-menu a.active { color: #fff; }
        .site-header .nav-menu a.active::after { content: ""; position: absolute; right: 0; bottom: -10px; left: 0; height: 3px; border-radius: 3px; background: var(--coral); }
        .site-header .auth-button, .site-header .account-actions button { padding: 8px 15px; color: #fff; background: var(--coral); border: 0; border-radius: 10px; font-size: 13.5px; font-weight: 700; cursor: pointer; }
        .site-header .account-actions { gap: 12px; font-size: 14px; font-weight: 700; }
        .site-header .account-actions > span { display: inline-flex; align-items: center; gap: 7px; padding: 6px 12px; background: rgba(255,255,255,.1); border-radius: 999px; max-width: 190px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
        .site-header .account-actions button { background: transparent; border: 1px solid rgba(255,255,255,.35); }
        .site-header .menu-toggle { display: none; width: 42px; height: 42px; color: #fff; background: rgba(255,255,255,.12); border: 1px solid rgba(255,255,255,.25); border-radius: 10px; cursor: pointer; }

        /* HERO BANNER */
        .hero-banner {
            position: relative;
            width: 100%;
            min-height: 500px;
            background:
                linear-gradient(125deg, rgba(12, 34, 64, 0.86), rgba(29, 79, 134, 0.62)),
                url('${pageContext.request.contextPath}/assets/images/halong.jpg') center/cover no-repeat;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            color: #ffffff;
            text-align: center;
            padding: 54px 20px;
        }
        .hero-kicker {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            padding: 6px 14px;
            margin-bottom: 16px;
            border-radius: 999px;
            background: rgba(255, 255, 255, 0.14);
            backdrop-filter: blur(8px);
            border: 1px solid rgba(255, 255, 255, 0.24);
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.06em;
            color: #e0f2fe;
        }
        .hero-banner h1 { font-size: clamp(28px, 4vw, 44px); font-weight: 800; margin-bottom: 12px; letter-spacing: -0.02em; max-width: 820px; }
        .hero-sub { font-size: 15.5px; color: #dbeafe; margin-bottom: 32px; max-width: 620px; }

        .search-box {
            background: rgba(255, 255, 255, 0.96);
            backdrop-filter: blur(12px);
            padding: 20px 24px;
            border-radius: 18px;
            box-shadow: 0 20px 45px rgba(9, 24, 44, 0.28);
            display: flex;
            align-items: center;
            gap: 16px;
            max-width: 1040px;
            width: 100%;
        }
        .search-item { flex: 1; text-align: left; }
        .search-item label { display: flex; align-items: center; gap: 7px; font-size: 12.5px; font-weight: 800; color: var(--navy); margin-bottom: 7px; }
        .search-item label i { color: var(--coral); }
        .search-item select, .search-item input {
            width: 100%; height: 44px; border: 1px solid var(--line); background: #f8fafc;
            border-radius: 10px; padding: 0 13px; outline: none; font-size: 14px; color: var(--ink);
        }
        .search-item input:focus, .search-item select:focus { background: #fff; border-color: var(--blue); box-shadow: 0 0 0 3px rgba(29,79,134,.1); }
        .btn-search {
            height: 46px; padding: 0 28px; border: 0; border-radius: 12px;
            background: linear-gradient(135deg, var(--coral), #ff416c); color: #fff;
            font-size: 15px; font-weight: 800; cursor: pointer; align-self: flex-end;
            display: inline-flex; align-items: center; gap: 8px;
            box-shadow: 0 10px 20px rgba(255, 65, 108, 0.28); transition: transform .15s;
        }
        .btn-search:hover { transform: translateY(-1px); }

        /* MAIN CONTAINER */
        .container { width: min(1220px, calc(100% - 40px)); margin: 54px auto 70px; }
        .section-head { display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 24px; gap: 16px; }
        .section-title { display: flex; align-items: center; gap: 12px; font-size: 24px; font-weight: 800; color: var(--navy); letter-spacing: -0.02em; }
        .section-title::before { content: ''; width: 5px; height: 26px; background: linear-gradient(var(--coral), var(--navy)); border-radius: 4px; }
        .section-link { font-size: 14px; font-weight: 700; color: var(--blue); display: inline-flex; align-items: center; gap: 6px; }
        .section-link:hover { text-decoration: underline; }

        /* TOUR CARDS GRID */
        .tour-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(350px, 1fr)); gap: 24px; margin-bottom: 64px; }
        .tour-card { background: #fff; border-radius: 18px; border: 1px solid var(--line); overflow: hidden; box-shadow: 0 10px 26px rgba(18,50,91,.06); transition: transform .2s, box-shadow .2s; position: relative; display: flex; flex-direction: column; }
        .tour-card:hover { transform: translateY(-5px); box-shadow: 0 18px 38px rgba(18,50,91,.13); }
        .tour-media { position: relative; height: 215px; overflow: hidden; }
        .tour-img { width: 100%; height: 100%; object-fit: cover; transition: transform .4s; }
        .tour-card:hover .tour-img { transform: scale(1.05); }
        .badge-hot { position: absolute; top: 14px; left: 14px; background: linear-gradient(135deg, var(--coral), #ff416c); color: #fff; padding: 5px 12px; border-radius: 999px; font-size: 11.5px; font-weight: 800; box-shadow: 0 4px 12px rgba(0,0,0,.2); }
        .badge-cat { position: absolute; bottom: 12px; left: 14px; background: rgba(12, 34, 64, 0.85); backdrop-filter: blur(4px); color: #fff; padding: 4px 11px; border-radius: 999px; font-size: 11.5px; font-weight: 700; }
        .tour-body { padding: 20px 22px; display: flex; flex-direction: column; flex: 1; }
        .tour-code { font-size: 11px; font-weight: 800; color: var(--muted); letter-spacing: .06em; margin-bottom: 5px; }
        .tour-title { font-size: 17.5px; font-weight: 800; color: var(--navy); margin-bottom: 12px; line-height: 1.4; min-height: 48px; }
        .tour-meta { display: grid; grid-template-columns: 1fr 1fr; gap: 7px 12px; font-size: 12.5px; color: var(--muted); margin-bottom: 16px; }
        .tour-meta span { display: flex; align-items: center; gap: 6px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
        .tour-meta i { color: var(--blue); }
        .tour-footer { margin-top: auto; display: flex; align-items: center; justify-content: space-between; border-top: 1px dashed var(--line); padding-top: 14px; }
        .price-label { font-size: 11.5px; color: var(--muted); }
        .price-val { font-size: 20px; font-weight: 800; color: var(--coral); }
        .btn-detail { background: var(--navy); color: #fff; padding: 10px 16px; border-radius: 10px; font-size: 13.5px; font-weight: 700; display: inline-flex; align-items: center; gap: 6px; transition: background .2s; }
        .btn-detail:hover { background: var(--blue); }

        /* DESTINATIONS GRID */
        .dest-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; margin-bottom: 64px; }
        .dest-card { position: relative; height: 230px; border-radius: 18px; overflow: hidden; box-shadow: 0 10px 24px rgba(18,50,91,.1); display: block; }
        .dest-card img { width: 100%; height: 100%; object-fit: cover; transition: transform .35s; }
        .dest-card::after { content: ""; position: absolute; inset: 0; background: linear-gradient(to top, rgba(12,34,64,.82), transparent 55%); }
        .dest-card:hover img { transform: scale(1.08); }
        .dest-info { position: absolute; bottom: 18px; left: 18px; right: 18px; z-index: 2; color: #fff; }
        .dest-name { font-size: 22px; font-weight: 800; }
        .dest-sub { font-size: 12px; color: #dbeafe; margin-top: 2px; }

        /* PROMO BANNER */
        .promo-banner { background: linear-gradient(115deg, #0c2240 0%, #1d4f86 100%); border-radius: 20px; padding: 38px 42px; color: #fff; display: flex; align-items: center; justify-content: space-between; gap: 24px; margin-bottom: 64px; box-shadow: 0 16px 36px rgba(18,50,91,.18); }
        .promo-text h2 { font-size: 26px; font-weight: 800; margin-bottom: 8px; display: flex; align-items: center; gap: 12px; }
        .promo-text h2 i { color: #fbbf24; }
        .promo-text p { font-size: 15px; color: #dbeafe; }
        .btn-promo { background: linear-gradient(135deg, var(--coral), #ff416c); color: #fff; padding: 14px 28px; border-radius: 12px; font-size: 15.5px; font-weight: 800; white-space: nowrap; box-shadow: 0 10px 22px rgba(255,65,108,.3); }

        /* FEATURES */
        .features-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 24px; margin-bottom: 20px; }
        .feature-box { background: #fff; border: 1px solid var(--line); border-radius: 18px; padding: 34px 26px; text-align: center; box-shadow: 0 8px 24px rgba(18,50,91,.05); }
        .feature-icon { width: 64px; height: 64px; margin: 0 auto 18px; display: grid; place-items: center; border-radius: 18px; background: #eff6ff; color: var(--blue); font-size: 26px; }
        .feature-box h3 { font-size: 18px; font-weight: 800; color: var(--navy); margin-bottom: 10px; }
        .feature-box p { font-size: 13.5px; color: var(--muted); line-height: 1.65; }

        /* FOOTER */
        footer { background: var(--navy-dark); color: #fff; padding: 54px 0 28px; margin-top: 40px; }
        .footer-container { width: min(1220px, calc(100% - 40px)); margin: 0 auto 36px; display: grid; grid-template-columns: 2fr 1fr 1fr 1.4fr; gap: 36px; }
        .footer-col h4 { font-size: 16px; font-weight: 800; margin-bottom: 16px; }
        .footer-col p, .footer-col li { font-size: 13.5px; color: #cbd5e1; line-height: 1.9; list-style: none; }
        .footer-col a:hover { color: #fff; text-decoration: underline; }
        .footer-bottom { text-align: center; border-top: 1px solid rgba(255,255,255,.1); padding-top: 20px; font-size: 13px; color: #94a3b8; }

        @media (max-width: 980px) {
            .site-header .menu-toggle { display: block; }
            .site-header .nav-content { position: absolute; top: 72px; right: 16px; left: 16px; display: none; flex-direction: column; align-items: stretch; gap: 12px; padding: 16px; background: var(--navy-dark); border-radius: 14px; }
            .site-header .nav-content.open { display: flex; }
            .site-header .nav-menu { flex-direction: column; gap: 8px; }
            .site-header .nav-menu a.active::after { display: none; }
            .search-box { flex-direction: column; align-items: stretch; }
            .btn-search { width: 100%; justify-content: center; }
            .dest-grid { grid-template-columns: repeat(2, 1fr); }
            .features-grid, .footer-container { grid-template-columns: 1fr; }
            .promo-banner { flex-direction: column; text-align: center; }
        }
        @media (max-width: 560px) {
            .tour-grid, .dest-grid { grid-template-columns: 1fr; }
        }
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
                    <li><a class="active" href="${ctx}/home">Trang chủ</a></li>
                    <li><a href="${ctx}/tours">Danh sách tour</a></li>
                    <li><a href="${ctx}/promotions">Khuyến mãi</a></li>
                    <li><a href="${ctx}/contact">Liên hệ</a></li>
                </ul>
                <c:choose>
                    <c:when test="${not empty sessionScope.user}">
                        <div class="account-actions">
                            <span title="${sessionScope.user.username}"><i class="fa-regular fa-circle-user"></i> <c:out value="${sessionScope.user.username}"/></span>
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

    <section class="hero-banner">
        <span class="hero-kicker"><i class="fa-solid fa-compass"></i> TRẢI NGHIỆM DU LỊCH TRỌN VẸN</span>
        <h1>Khám Phá Những Hành Trình Tuyệt Vời Cùng Chúng Tôi</h1>
        <p class="hero-sub">Hơn 15+ hành trình trong nước và quốc tế được thiết kế chỉn chu, giữ chỗ tức thì và thanh toán an toàn.</p>

        <form action="${ctx}/tours/search" method="GET" class="search-box">
            <div class="search-item">
                <label><i class="fa-solid fa-location-dot"></i> Điểm đến</label>
                <input type="text" name="destination" placeholder="Bạn muốn đi đâu? (Đà Lạt, Phú Quốc...)" />
            </div>

            <div class="search-item">
                <label><i class="fa-solid fa-list"></i> Loại tour</label>
                <select name="category">
                    <option value="">Tất cả loại hình</option>
                    <c:forEach var="cat" items="${categories}">
                        <option value="${cat.categoryID}"><c:out value="${cat.categoryName}"/></option>
                    </c:forEach>
                </select>
            </div>

            <div class="search-item">
                <label><i class="fa-solid fa-wallet"></i> Ngân sách</label>
                <select name="budget">
                    <option value="">Mọi mức giá</option>
                    <option value="under-3m">Dưới 3 triệu</option>
                    <option value="3m-5m">Từ 3 - 5 triệu</option>
                    <option value="above-5m">Trên 5 triệu</option>
                </select>
            </div>

            <button type="submit" class="btn-search"><i class="fa-solid fa-magnifying-glass"></i> Tìm Kiếm</button>
        </form>
    </section>

    <div class="container">
        <div class="section-head">
            <h2 class="section-title">CÁC TOUR NỔI BẬT</h2>
            <a class="section-link" href="${ctx}/tours">Xem tất cả tour <i class="fa-solid fa-arrow-right"></i></a>
        </div>

        <div class="tour-grid">
            <c:forEach var="tour" items="${featuredTours}" varStatus="status">
                <article class="tour-card">
                    <div class="tour-media">
                        <c:if test="${status.first}"><span class="badge-hot"><i class="fa-solid fa-fire"></i> Nổi bật</span></c:if>
                        <span class="badge-cat"><c:out value="${empty tour.category ? 'Tour du lịch' : tour.category.categoryName}"/></span>
                        <c:choose>
                            <c:when test="${not empty tour.image}">
                                <img src="<c:out value='${tour.image}'/>" class="tour-img"
                                     alt="<c:out value='${tour.tourName}'/>"
                                     onerror="this.onerror=null;this.src='${ctx}/assets/images/halong.jpg';">
                            </c:when>
                            <c:otherwise>
                                <img src="${ctx}/assets/images/halong.jpg" class="tour-img" alt="<c:out value='${tour.tourName}'/>">
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div class="tour-body">
                        <small class="tour-code">#TOUR-${tour.tourID}</small>
                        <h3 class="tour-title"><a href="${ctx}/tour-detail?id=${tour.tourID}"><c:out value="${tour.tourName}"/></a></h3>
                        <div class="tour-meta">
                            <span><i class="fa-solid fa-location-dot"></i> <c:out value="${tour.departureLocation}"/> → <c:out value="${tour.destination}"/></span>
                            <span><i class="fa-regular fa-clock"></i> ${tour.duration} ngày</span>
                            <span><i class="fa-regular fa-calendar"></i> <fmt:formatDate value="${tour.departureDate}" pattern="dd/MM/yyyy"/></span>
                            <span><i class="fa-solid fa-chair"></i> Còn ${tour.availableSeats} chỗ</span>
                        </div>
                        <div class="tour-footer">
                            <div>
                                <div class="price-label">Giá chỉ từ</div>
                                <div class="price-val"><fmt:formatNumber value="${tour.price}" type="number" groupingUsed="true"/> đ</div>
                            </div>
                            <a href="${ctx}/tour-detail?id=${tour.tourID}" class="btn-detail">Xem chi tiết <i class="fa-solid fa-arrow-right"></i></a>
                        </div>
                    </div>
                </article>
            </c:forEach>
            <c:if test="${empty featuredTours}">
                <p class="empty-tours">Hiện chưa có tour đang mở bán.</p>
            </c:if>
        </div>

        <div class="section-head">
            <h2 class="section-title">ĐỊA ĐIỂM YÊU THÍCH</h2>
        </div>
        <div class="dest-grid">
            <a class="dest-card" href="${ctx}/tours?keyword=%C4%90%C3%A0%20N%E1%BA%B5ng">
                <img src="${ctx}/assets/images/danang.jpg" alt="Đà Nẵng">
                <div class="dest-info"><div class="dest-name">Đà Nẵng</div><div class="dest-sub">Cầu Vàng &amp; Phố cổ</div></div>
            </a>
            <a class="dest-card" href="${ctx}/tours?keyword=Ph%C3%BA%20Qu%E1%BB%91c">
                <img src="${ctx}/assets/images/phuquoc.jpg" alt="Phú Quốc">
                <div class="dest-info"><div class="dest-name">Phú Quốc</div><div class="dest-sub">Thiên đường biển đảo</div></div>
            </a>
            <a class="dest-card" href="${ctx}/tours?keyword=%C4%90%C3%A0%20L%E1%BA%A1t">
                <img src="${ctx}/assets/images/dalat.jpg" alt="Đà Lạt">
                <div class="dest-info"><div class="dest-name">Đà Lạt</div><div class="dest-sub">Thành phố ngàn hoa</div></div>
            </a>
            <a class="dest-card" href="${ctx}/tours?keyword=H%E1%BA%A1%20Long">
                <img src="${ctx}/assets/images/halong.jpg" alt="Hạ Long">
                <div class="dest-info"><div class="dest-name">Hạ Long</div><div class="dest-sub">Kỳ quan thiên nhiên</div></div>
            </a>
        </div>

        <div class="promo-banner">
            <div class="promo-text">
                <h2><i class="fa-solid fa-gift"></i> Ưu Đãi Mùa Du Lịch - Giảm Đến 30%</h2>
                <p>Khám phá các chương trình khuyến mãi đang áp dụng và đăng ký thành viên để nhận ưu đãi riêng.</p>
            </div>
            <a href="${ctx}/promotions" class="btn-promo">Xem Khuyến Mãi</a>
        </div>

        <div class="section-head">
            <h2 class="section-title">TẠI SAO CHỌN CHÚNG TÔI</h2>
        </div>
        <div class="features-grid">
            <div class="feature-box">
                <div class="feature-icon"><i class="fa-solid fa-shield-halved"></i></div>
                <h3>Đảm Bảo Giá Tốt Nhất</h3>
                <p>Cam kết mức giá minh bạch, không phí ẩn cùng nhiều chương trình khuyến mãi hấp dẫn hàng tuần.</p>
            </div>
            <div class="feature-box">
                <div class="feature-icon"><i class="fa-solid fa-headset"></i></div>
                <h3>Hỗ Trợ Khách Hàng 24/7</h3>
                <p>Đội ngũ chuyên viên tư vấn nhiệt tình, sẵn sàng hỗ trợ lịch trình và thay đổi thông tin mọi lúc.</p>
            </div>
            <div class="feature-box">
                <div class="feature-icon"><i class="fa-solid fa-credit-card"></i></div>
                <h3>Thanh Toán An Toàn</h3>
                <p>Tích hợp đa dạng cổng thanh toán VNPay, MoMo, chuyển khoản 24/7 và xuất hóa đơn điện tử tức thì.</p>
            </div>
        </div>
    </div>

    <footer>
        <div class="footer-container">
            <div class="footer-col">
                <div class="logo" style="margin-bottom: 14px; font-size: 20px; font-weight: 800;">
                    <i class="fa-solid fa-plane-departure" style="color: #fff; margin-right: 9px;"></i> TravelBooking
                </div>
                <p>Hệ thống đặt tour du lịch trực tuyến uy tín, mang đến những hành trình trải nghiệm trọn vẹn cho mọi khách hàng.</p>
            </div>

            <div class="footer-col">
                <h4>Khám Phá</h4>
                <ul>
                    <li><a href="${ctx}/home">Trang chủ</a></li>
                    <li><a href="${ctx}/tours">Danh sách tour</a></li>
                    <li><a href="${ctx}/promotions">Khuyến mãi</a></li>
                </ul>
            </div>

            <div class="footer-col">
                <h4>Tài Khoản</h4>
                <ul>
                    <li><a href="${ctx}/login">Đăng nhập khách hàng</a></li>
                    <li><a href="${ctx}/register">Đăng ký thành viên</a></li>
                    <li><a href="${ctx}/admin-login">Khu vực Quản trị</a></li>
                </ul>
            </div>

            <div class="footer-col">
                <h4>Liên Hệ</h4>
                <p><i class="fa-solid fa-phone"></i> 1900 1234</p>
                <p><i class="fa-solid fa-envelope"></i> support@travelbooking.com</p>
                <p><i class="fa-solid fa-location-dot"></i> TP. Hồ Chí Minh, Việt Nam</p>
            </div>
        </div>

        <div class="footer-bottom">
            &copy; 2026 TravelBooking System. Khám phá thế giới cùng chúng tôi.
        </div>
    </footer>

<script>const menuToggle=document.querySelector('.menu-toggle'),navContent=document.querySelector('.nav-content');if(menuToggle&&navContent)menuToggle.onclick=()=>navContent.classList.toggle('open');</script>
</body>
</html>
