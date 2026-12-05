package com.TravelBooking.admin.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.TravelBooking.entity.Booking;
import com.TravelBooking.entity.Tour;
import com.TravelBooking.entity.TourCategory;
import com.TravelBooking.utils.CsrfUtil;
import com.TravelBooking.utils.JpaUtil;

@WebServlet(urlPatterns={"/admin/tours","/admin/tours/form","/admin/bookings"})
public class AdminOperationsServlet extends HttpServlet{
    private static final long serialVersionUID=1L;
    private static final SimpleDateFormat DATE=new SimpleDateFormat("yyyy-MM-dd");
    static{DATE.setLenient(false);}

    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        if (req.getServletPath().endsWith("/tours/form")) {
            resp.sendRedirect(req.getContextPath()+"/admin/tours?action=create");
            return;
        }
        String section=section(req),keyword=text(req.getParameter("keyword")),status=text(req.getParameter("status"));int page=positive(req.getParameter("page")),pageSize=10;EntityManager em=JpaUtil.getEntityManager();
        try{req.setAttribute("section",section);req.setAttribute("keyword",keyword);req.setAttribute("selectedStatus",status);req.setAttribute("csrfToken",CsrfUtil.token(req));req.setAttribute("openCreate", "tours".equals(section) && "create".equals(req.getParameter("action")));
            long total;
            if("tours".equals(section)){Integer categoryId=number(req.getParameter("categoryId"));String where=" WHERE (:k='' OR LOWER(t.tourName) LIKE :q OR LOWER(t.destination) LIKE :q) AND (:cid IS NULL OR c.categoryID=:cid) AND (:s='' OR (:s='active' AND (t.status=true OR t.status IS NULL)) OR (:s='hidden' AND t.status=false))";total=em.createQuery("SELECT COUNT(t) FROM Tour t LEFT JOIN t.category c"+where,Long.class).setParameter("k",keyword).setParameter("q","%"+keyword.toLowerCase()+"%").setParameter("cid",categoryId).setParameter("s",status).getSingleResult();int totalPages=Math.max(1,(int)Math.ceil(total/(double)pageSize));page=Math.min(page,totalPages);req.setAttribute("items",em.createQuery("SELECT t FROM Tour t LEFT JOIN FETCH t.category c"+where+" ORDER BY t.tourID DESC",Tour.class).setParameter("k",keyword).setParameter("q","%"+keyword.toLowerCase()+"%").setParameter("cid",categoryId).setParameter("s",status).setFirstResult((page-1)*pageSize).setMaxResults(pageSize).getResultList());req.setAttribute("selectedCategory",categoryId);req.setAttribute("categories",em.createQuery("SELECT c FROM TourCategory c ORDER BY c.categoryName",TourCategory.class).getResultList());}
            else{String where=" WHERE (:k='' OR LOWER(c.fullName) LIKE :q) AND (:s='' OR LOWER(b.status)=LOWER(:s))";total=em.createQuery("SELECT COUNT(b) FROM Booking b LEFT JOIN b.customer c"+where,Long.class).setParameter("k",keyword).setParameter("q","%"+keyword.toLowerCase()+"%").setParameter("s",status).getSingleResult();int totalPages=Math.max(1,(int)Math.ceil(total/(double)pageSize));page=Math.min(page,totalPages);req.setAttribute("items",em.createQuery("SELECT DISTINCT b FROM Booking b LEFT JOIN FETCH b.customer c LEFT JOIN FETCH c.account LEFT JOIN FETCH b.payment"+where+" ORDER BY b.bookingDate DESC",Booking.class).setParameter("k",keyword).setParameter("q","%"+keyword.toLowerCase()+"%").setParameter("s",status).setFirstResult((page-1)*pageSize).setMaxResults(pageSize).getResultList());}
            req.setAttribute("currentPage",page);req.setAttribute("totalPages",Math.max(1,(int)Math.ceil(total/(double)pageSize)));req.setAttribute("totalItems",total);req.setAttribute("pageSize",pageSize);
            req.getRequestDispatcher("/WEB-INF/views/admin/operations.jsp").forward(req,resp);
        }finally{em.close();}
    }

    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws IOException{
        String section=section(req);if(!CsrfUtil.isValid(req)){resp.sendError(403,"Phiên làm việc không hợp lệ");return;}EntityManager em=JpaUtil.getEntityManager();EntityTransaction tx=em.getTransaction();
        try{tx.begin();String action=text(req.getParameter("action"));Integer id=number(req.getParameter("id"));if("tours".equals(section))tour(req,em,id,action);else booking(req,em,id);tx.commit();req.getSession().setAttribute("operationSuccess","Cập nhật dữ liệu thành công.");}
        catch(Exception e){if(tx.isActive())tx.rollback();req.getSession().setAttribute("operationError","Không thể cập nhật: "+e.getMessage());}finally{em.close();}resp.sendRedirect(req.getContextPath()+"/admin/"+section);
    }

    private void tour(HttpServletRequest r,EntityManager em,Integer id,String action)throws Exception{
        Tour t=id==null?new Tour():em.find(Tour.class,id);if("delete".equals(action)){if(t==null)throw new IllegalArgumentException("Không tìm thấy tour");if(t.getBookingDetails()!=null&&!t.getBookingDetails().isEmpty())throw new IllegalArgumentException("Tour đã có booking, chỉ có thể ẩn");em.remove(t);return;}if("toggle".equals(action)){if(t==null)throw new IllegalArgumentException("Không tìm thấy tour");t.setStatus(!Boolean.TRUE.equals(t.getStatus()));return;}
        t.setTourName(required(r,"tourName"));t.setDepartureLocation(required(r,"departureLocation"));t.setDestination(required(r,"destination"));t.setDuration(requiredNumber(r,"duration"));t.setPrice(new BigDecimal(required(r,"price")));t.setAvailableSeats(requiredNumber(r,"availableSeats"));t.setDepartureDate(DATE.parse(required(r,"departureDate")));t.setReturnDate(DATE.parse(required(r,"returnDate")));t.setImage(text(r.getParameter("image")));t.setDescription(text(r.getParameter("description")));t.setStatus(r.getParameter("status")!=null);if(t.getReturnDate().before(t.getDepartureDate()))throw new IllegalArgumentException("Ngày về phải sau ngày khởi hành");if(t.getDuration()<1||t.getPrice().signum()<0||t.getAvailableSeats()<0)throw new IllegalArgumentException("Thời lượng, giá hoặc số chỗ không hợp lệ");
        Integer categoryId=number(r.getParameter("categoryId"));String newCategory=text(r.getParameter("newCategory"));TourCategory category=null;if(!newCategory.isEmpty()){List<TourCategory> found=em.createQuery("SELECT c FROM TourCategory c WHERE LOWER(c.categoryName)=:n",TourCategory.class).setParameter("n",newCategory.toLowerCase()).setMaxResults(1).getResultList();if(found.isEmpty()){category=new TourCategory();category.setCategoryName(newCategory);em.persist(category);}else category=found.get(0);}else if(categoryId!=null)category=em.find(TourCategory.class,categoryId);if(category==null)throw new IllegalArgumentException("Vui lòng chọn loại tour");t.setCategory(category);if(id==null)em.persist(t);
    }
    private void booking(HttpServletRequest r,EntityManager em,Integer id){Booking b=em.find(Booking.class,id);if(b==null)throw new IllegalArgumentException("Không tìm thấy đơn đặt tour");String status=required(r,"status");if(!status.matches("Pending|Confirmed|Completed|Cancelled"))throw new IllegalArgumentException("Trạng thái không hợp lệ");b.setStatus(status);}
    private String section(HttpServletRequest r){String p=r.getServletPath();return p.substring(p.lastIndexOf('/')+1);}private static int positive(String s){try{return Math.max(1,Integer.parseInt(text(s)));}catch(Exception e){return 1;}}private static String text(String s){return s==null?"":s.trim();}private static Integer number(String s){try{return text(s).isEmpty()?null:Integer.valueOf(s);}catch(Exception e){throw new IllegalArgumentException("Dữ liệu số không hợp lệ");}}private static Integer requiredNumber(HttpServletRequest r,String n){Integer v=number(r.getParameter(n));if(v==null)throw new IllegalArgumentException("Vui lòng nhập đầy đủ thông tin");return v;}private static String required(HttpServletRequest r,String n){String v=text(r.getParameter(n));if(v.isEmpty())throw new IllegalArgumentException("Vui lòng nhập đầy đủ thông tin");return v;}
}
