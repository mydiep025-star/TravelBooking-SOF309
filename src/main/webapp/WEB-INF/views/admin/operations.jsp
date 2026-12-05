<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${section == 'tours' ? 'Quản lý tour' : 'Đơn đặt tour'} | TravelBooking Admin</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/admin-dashboard.css?v=20260810-2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/admin-operations.css?v=20260810-1">
</head>
<body>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<aside class="sidebar">
    <a class="admin-brand" href="${ctx}/admin/dashboard"><span><i class="fa-solid fa-plane-departure"></i></span><div><strong>TravelBooking</strong><small>ADMIN CONSOLE</small></div></a>
    <span class="nav-label">MENU QUẢN TRỊ</span>
    <nav>
        <a href="${ctx}/admin/dashboard"><i class="fa-solid fa-table-cells-large"></i><span>Tổng quan</span></a>
        <a class="${section == 'tours' ? 'active' : ''}" href="${ctx}/admin/tours"><i class="fa-solid fa-route"></i><span>Quản lý tour</span></a>
        <a class="${section == 'bookings' ? 'active' : ''}" href="${ctx}/admin/bookings"><i class="fa-solid fa-receipt"></i><span>Đơn đặt tour</span></a>
        <a href="${ctx}/admin/accounts"><i class="fa-solid fa-user-lock"></i><span>Tài khoản</span></a>
        <a href="${ctx}/admin/customers"><i class="fa-solid fa-users"></i><span>Khách hàng</span></a>
        <a href="${ctx}/admin/employees"><i class="fa-solid fa-user-tie"></i><span>Nhân viên</span></a>
        <a href="${ctx}/admin/promotions"><i class="fa-solid fa-tags"></i><span>Khuyến mãi</span></a>
        <a href="${ctx}/admin/statistics"><i class="fa-solid fa-chart-line"></i><span>Thống kê</span></a>
        <a href="${ctx}/admin/permissions"><i class="fa-solid fa-shield-halved"></i><span>Phân quyền</span></a>
    </nav>
</aside>

<main class="dashboard operations">
    <header class="operations-head">
        <div>
            <span class="eyebrow">TRUNG TÂM VẬN HÀNH</span>
            <h1>${section == 'tours' ? 'Quản lý tour du lịch' : 'Quản lý đơn đặt tour'}</h1>
            <p>${section == 'tours' ? 'Quản lý hành trình, lịch khởi hành, giá bán và số chỗ còn lại.' : 'Theo dõi thanh toán và xử lý trạng thái đơn đặt của khách hàng.'}</p>
        </div>
        <c:if test="${section == 'tours'}">
            <button class="primary add-button" type="button" onclick="openTour()"><i class="fa-solid fa-plus"></i> Thêm tour mới</button>
        </c:if>
    </header>

    <c:if test="${not empty sessionScope.operationSuccess}"><div class="notice success"><i class="fa-solid fa-circle-check"></i><c:out value="${sessionScope.operationSuccess}"/></div><c:remove var="operationSuccess" scope="session"/></c:if>
    <c:if test="${not empty sessionScope.operationError}"><div class="notice error"><i class="fa-solid fa-circle-exclamation"></i><c:out value="${sessionScope.operationError}"/></div><c:remove var="operationError" scope="session"/></c:if>

    <section class="summary-strip">
        <div class="summary-icon"><i class="fa-solid ${section == 'tours' ? 'fa-map-location-dot' : 'fa-clipboard-check'}"></i></div>
        <div><small>${section == 'tours' ? 'TOUR TRONG KẾT QUẢ' : 'ĐƠN TRONG KẾT QUẢ'}</small><strong>${items.size()}</strong></div>
        <div class="summary-copy"><strong>${section == 'tours' ? 'Danh mục hành trình' : 'Trung tâm xử lý booking'}</strong><span>${section == 'tours' ? 'Dữ liệu tour được cập nhật trực tiếp tại đây.' : 'Thay đổi trạng thái và bấm Lưu để cập nhật.'}</span></div>
    </section>

    <form class="filters" method="get">
        <div class="search-field"><i class="fa-solid fa-magnifying-glass"></i><input name="keyword" value="<c:out value='${keyword}'/>" placeholder="${section == 'tours' ? 'Tìm tên tour, điểm đến...' : 'Tìm tên khách hàng...'}"></div>
        <c:if test="${section == 'tours'}"><select name="categoryId" aria-label="Loại tour"><option value="">Tất cả loại tour</option><c:forEach var="c" items="${categories}"><option value="${c.categoryID}" ${selectedCategory == c.categoryID ? 'selected' : ''}><c:out value="${c.categoryName}"/></option></c:forEach></select></c:if>
        <select name="status" aria-label="Trạng thái"><option value="">Tất cả trạng thái</option><c:choose><c:when test="${section == 'tours'}"><option value="active" ${selectedStatus == 'active' ? 'selected' : ''}>Đang hiển thị</option><option value="hidden" ${selectedStatus == 'hidden' ? 'selected' : ''}>Đang ẩn</option></c:when><c:otherwise><option value="Pending" ${selectedStatus == 'Pending' ? 'selected' : ''}>Chờ xác nhận</option><option value="Confirmed" ${selectedStatus == 'Confirmed' ? 'selected' : ''}>Đã xác nhận</option><option value="Completed" ${selectedStatus == 'Completed' ? 'selected' : ''}>Hoàn thành</option><option value="Cancelled" ${selectedStatus == 'Cancelled' ? 'selected' : ''}>Đã hủy</option></c:otherwise></c:choose></select>
        <button type="submit"><i class="fa-solid fa-filter"></i> Lọc dữ liệu</button>
        <a class="reset-filter" href="${ctx}/admin/${section}"><i class="fa-solid fa-rotate-left"></i> Đặt lại</a>
    </form>

    <section class="data-card">
        <div class="card-title"><div><strong>Danh sách ${section == 'tours' ? 'tour' : 'đơn đặt tour'}</strong><span>Dữ liệu được cập nhật theo bộ lọc hiện tại</span></div><span class="result-count">${items.size()} kết quả</span></div>
        <div class="table-wrap">
            <table>
                <c:choose>
                    <c:when test="${section == 'tours'}">
                        <thead><tr><th>Thông tin tour</th><th>Loại tour</th><th>Lịch trình</th><th>Giá tour</th><th>Số chỗ</th><th>Trạng thái</th><th class="text-right">Thao tác</th></tr></thead>
                        <tbody><c:forEach var="x" items="${items}"><tr>
                            <td><div class="tour-cell"><div class="tour-thumb"><c:choose><c:when test="${not empty x.image}"><img src="<c:out value='${x.image}'/>" alt=""></c:when><c:otherwise><i class="fa-solid fa-mountain-sun"></i></c:otherwise></c:choose></div><div><strong><c:out value="${x.tourName}"/></strong><small><i class="fa-solid fa-location-dot"></i> <c:out value="${x.departureLocation}"/> → <c:out value="${x.destination}"/></small></div></div></td>
                            <td><span class="badge blue"><c:out value="${x.category.categoryName}"/></span></td>
                            <td><strong><fmt:formatDate value="${x.departureDate}" pattern="dd/MM/yyyy"/></strong><small><i class="fa-regular fa-clock"></i> ${x.duration} ngày</small></td>
                            <td><strong class="price"><fmt:formatNumber value="${x.price}" groupingUsed="true"/> ₫</strong></td>
                            <td><span class="seat-count"><i class="fa-solid fa-chair"></i> ${x.availableSeats}</span></td>
                            <td><span class="badge ${x.status == false ? 'red' : 'green'}"><i class="fa-solid fa-circle"></i> ${x.status == false ? 'Đang ẩn' : 'Hiển thị'}</span></td>
                            <td><div class="actions">
                                <button type="button" class="edit" title="Sửa tour" onclick="editTour(this)" data-id="${x.tourID}" data-name="<c:out value='${x.tourName}'/>" data-from="<c:out value='${x.departureLocation}'/>" data-destination="<c:out value='${x.destination}'/>" data-duration="${x.duration}" data-price="${x.price}" data-seats="${x.availableSeats}" data-departure="${x.departureDate}" data-return="${x.returnDate}" data-image="<c:out value='${x.image}'/>" data-description="<c:out value='${x.description}'/>" data-category="${x.category.categoryID}" data-status="${x.status}"><i class="fa-solid fa-pen"></i></button>
                                <form method="post"><input type="hidden" name="csrfToken" value="${csrfToken}"><input type="hidden" name="id" value="${x.tourID}"><input type="hidden" name="action" value="toggle"><button type="submit" title="Ẩn/hiện tour"><i class="fa-solid ${x.status == false ? 'fa-eye' : 'fa-eye-slash'}"></i></button></form>
                                <form method="post" onsubmit="return confirm('Bạn chắc chắn muốn xóa tour này?')"><input type="hidden" name="csrfToken" value="${csrfToken}"><input type="hidden" name="id" value="${x.tourID}"><input type="hidden" name="action" value="delete"><button type="submit" class="danger" title="Xóa tour"><i class="fa-solid fa-trash"></i></button></form>
                            </div></td>
                        </tr></c:forEach></tbody>
                    </c:when>
                    <c:otherwise>
                        <thead><tr><th>Mã đơn</th><th>Khách hàng</th><th>Ngày đặt</th><th>Tổng thanh toán</th><th>Thanh toán</th><th>Cập nhật trạng thái</th></tr></thead>
                        <tbody><c:forEach var="x" items="${items}"><tr>
                            <td><span class="booking-id">#${x.bookingID}</span></td>
                            <td><div class="customer-cell"><span><i class="fa-solid fa-user"></i></span><div><strong><c:out value="${x.customer.fullName}"/></strong><small><c:out value="${x.customer.account.email}"/></small></div></div></td>
                            <td><strong><fmt:formatDate value="${x.bookingDate}" pattern="dd/MM/yyyy"/></strong><small><fmt:formatDate value="${x.bookingDate}" pattern="HH:mm"/></small></td>
                            <td><strong class="price"><fmt:formatNumber value="${x.totalAmount}" groupingUsed="true"/> ₫</strong></td>
                            <td><c:choose><c:when test="${not empty x.payment}"><span class="badge blue"><c:out value="${x.payment.paymentStatus}"/></span><small><c:out value="${x.payment.paymentMethod}"/></small></c:when><c:otherwise><span class="badge neutral">Chưa thanh toán</span></c:otherwise></c:choose></td>
                            <td><form class="status-form" method="post"><input type="hidden" name="csrfToken" value="${csrfToken}"><input type="hidden" name="id" value="${x.bookingID}"><select name="status"><option value="Pending" ${x.status == 'Pending' ? 'selected' : ''}>Chờ xác nhận</option><option value="Confirmed" ${x.status == 'Confirmed' ? 'selected' : ''}>Đã xác nhận</option><option value="Completed" ${x.status == 'Completed' ? 'selected' : ''}>Hoàn thành</option><option value="Cancelled" ${x.status == 'Cancelled' ? 'selected' : ''}>Đã hủy</option></select><button type="submit"><i class="fa-solid fa-check"></i> Lưu</button></form></td>
                        </tr></c:forEach></tbody>
                    </c:otherwise>
                </c:choose>
            </table>
            <c:if test="${empty items}"><div class="empty"><span><i class="fa-solid fa-inbox"></i></span><strong>Chưa có dữ liệu phù hợp</strong><p>Hãy thử thay đổi từ khóa hoặc bộ lọc.</p></div></c:if>
        </div>
    </section>

    <c:if test="${totalPages > 1}"><nav class="pagination" aria-label="Phân trang"><a class="${currentPage == 1 ? 'disabled' : ''}" href="?page=${currentPage - 1}&keyword=${keyword}&status=${selectedStatus}${section == 'tours' ? '&categoryId='.concat(selectedCategory) : ''}"><i class="fa-solid fa-chevron-left"></i> Trước</a><div><c:forEach begin="1" end="${totalPages}" var="p"><a class="${p == currentPage ? 'active' : ''}" href="?page=${p}&keyword=${keyword}&status=${selectedStatus}${section == 'tours' ? '&categoryId='.concat(selectedCategory) : ''}">${p}</a></c:forEach></div><a class="${currentPage == totalPages ? 'disabled' : ''}" href="?page=${currentPage + 1}&keyword=${keyword}&status=${selectedStatus}${section == 'tours' ? '&categoryId='.concat(selectedCategory) : ''}">Sau <i class="fa-solid fa-chevron-right"></i></a></nav></c:if>

    <c:if test="${section == 'tours'}"><div class="modal" id="tourModal" role="dialog" aria-modal="true"><div class="modal-box tour-editor"><button class="close" type="button" onclick="closeTour()" aria-label="Đóng">×</button><div class="modal-heading"><span><i class="fa-solid fa-route"></i></span><div><small>THÔNG TIN HÀNH TRÌNH</small><h2 id="tourTitle">Thêm tour mới</h2><p>Nhập đầy đủ dữ liệu trước khi lưu.</p></div></div><form method="post" id="tourForm"><input type="hidden" name="csrfToken" value="${csrfToken}"><input type="hidden" name="action" value="save"><input type="hidden" name="id"><div class="grid"><label class="full">Tên tour <em>*</em><input name="tourName" required></label><label>Điểm khởi hành <em>*</em><input name="departureLocation" required></label><label>Điểm đến <em>*</em><input name="destination" required></label><label>Loại tour<select name="categoryId"><option value="">-- Chọn loại --</option><c:forEach var="c" items="${categories}"><option value="${c.categoryID}"><c:out value="${c.categoryName}"/></option></c:forEach></select></label><label>Hoặc tạo loại mới<input name="newCategory" placeholder="Ví dụ: Tour sinh thái"></label><label>Ngày khởi hành <em>*</em><input type="date" name="departureDate" required></label><label>Ngày trở về <em>*</em><input type="date" name="returnDate" required></label><label>Thời lượng (ngày) <em>*</em><input type="number" name="duration" min="1" required></label><label>Số chỗ <em>*</em><input type="number" name="availableSeats" min="0" required></label><label>Giá tour (VNĐ) <em>*</em><input type="number" name="price" min="0" required></label><label>Đường dẫn ảnh<input name="image" placeholder="https://..."></label><label class="full">Mô tả<textarea name="description" placeholder="Giới thiệu điểm nổi bật của tour..."></textarea></label><label class="check full"><input type="checkbox" name="status" checked><span>Hiển thị tour trên website</span></label></div><div class="modal-actions"><button type="button" class="secondary" onclick="closeTour()">Hủy</button><button type="submit" class="primary"><i class="fa-solid fa-floppy-disk"></i> Lưu tour</button></div></form></div></div></c:if>
</main>
<script>
const modal = document.getElementById('tourModal');
const tourForm = document.getElementById('tourForm');
function openTour(){if(!modal||!tourForm)return;tourForm.reset();tourForm.elements.id.value='';document.getElementById('tourTitle').textContent='Thêm tour mới';modal.classList.add('show');document.body.classList.add('modal-open')}
function closeTour(){if(!modal)return;modal.classList.remove('show');document.body.classList.remove('modal-open')}
function editTour(button){openTour();const d=button.dataset;document.getElementById('tourTitle').textContent='Chỉnh sửa tour';tourForm.elements.id.value=d.id;tourForm.elements.tourName.value=d.name;tourForm.elements.departureLocation.value=d.from;tourForm.elements.destination.value=d.destination;tourForm.elements.duration.value=d.duration;tourForm.elements.price.value=d.price;tourForm.elements.availableSeats.value=d.seats;tourForm.elements.departureDate.value=d.departure;tourForm.elements.returnDate.value=d.return;tourForm.elements.image.value=d.image;tourForm.elements.description.value=d.description;tourForm.elements.categoryId.value=d.category;tourForm.elements.status.checked=d.status==='true'}
if(modal)modal.addEventListener('click',e=>{if(e.target===modal)closeTour()});
document.addEventListener('keydown',e=>{if(e.key==='Escape')closeTour()});
</script>
</body>
</html>
