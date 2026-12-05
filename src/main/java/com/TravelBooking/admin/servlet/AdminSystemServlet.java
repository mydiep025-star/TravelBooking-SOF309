package com.TravelBooking.admin.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.TravelBooking.entity.Account;
import com.TravelBooking.entity.Customer;
import com.TravelBooking.entity.Employee;
import com.TravelBooking.entity.Promotion;
import com.TravelBooking.entity.Role;
import com.TravelBooking.utils.CsrfUtil;
import com.TravelBooking.utils.JpaUtil;

@WebServlet(urlPatterns={"/admin/statistics","/admin/permissions"})
public class AdminSystemServlet extends HttpServlet {
    private static final long serialVersionUID=1L;
    private static final SimpleDateFormat DATE=new SimpleDateFormat("yyyy-MM-dd");

    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        String section=section(req),keyword=text(req.getParameter("keyword"));int page=positive(req.getParameter("page")),pageSize=10;EntityManager em=JpaUtil.getEntityManager();
        try{req.setAttribute("section",section);req.setAttribute("keyword",keyword);req.setAttribute("csrfToken",CsrfUtil.token(req));req.setAttribute("roles",em.createQuery("SELECT r FROM Role r ORDER BY r.roleName",Role.class).getResultList());
            switch(section){
            case "accounts":case "permissions":String where=" WHERE :k='' OR LOWER(a.username) LIKE :q OR LOWER(a.email) LIKE :q";long total=em.createQuery("SELECT COUNT(a) FROM Account a"+where,Long.class).setParameter("k",keyword).setParameter("q","%"+keyword.toLowerCase()+"%").getSingleResult();int totalPages=Math.max(1,(int)Math.ceil(total/(double)pageSize));page=Math.min(page,totalPages);req.setAttribute("items",em.createQuery("SELECT a FROM Account a LEFT JOIN FETCH a.role"+where+" ORDER BY a.accountID DESC",Account.class).setParameter("k",keyword).setParameter("q","%"+keyword.toLowerCase()+"%").setFirstResult((page-1)*pageSize).setMaxResults(pageSize).getResultList());req.setAttribute("currentPage",page);req.setAttribute("totalPages",totalPages);req.setAttribute("totalItems",total);req.setAttribute("pageSize",pageSize);break;
            case "customers":req.setAttribute("items",em.createQuery("SELECT c FROM Customer c LEFT JOIN FETCH c.account a WHERE :k='' OR LOWER(c.fullName) LIKE :q OR LOWER(a.email) LIKE :q ORDER BY c.customerID DESC",Customer.class).setParameter("k",keyword).setParameter("q","%"+keyword.toLowerCase()+"%").getResultList());break;
            case "employees":req.setAttribute("items",em.createQuery("SELECT e FROM Employee e LEFT JOIN FETCH e.account a WHERE :k='' OR LOWER(e.fullName) LIKE :q OR LOWER(e.position) LIKE :q ORDER BY e.employeeID DESC",Employee.class).setParameter("k",keyword).setParameter("q","%"+keyword.toLowerCase()+"%").getResultList());req.setAttribute("availableAccounts",em.createQuery("SELECT a FROM Account a WHERE a.employee IS NULL ORDER BY a.username",Account.class).getResultList());break;
            case "promotions":req.setAttribute("items",em.createQuery("SELECT p FROM Promotion p ORDER BY p.startDate DESC",Promotion.class).getResultList());break;
            case "statistics":statistics(req,em);break;default:break;}
            req.getRequestDispatcher("/WEB-INF/views/admin/system-management.jsp").forward(req,resp);
        }finally{em.close();}
    }

    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws IOException{
        String section=section(req);if(!CsrfUtil.isValid(req)){resp.sendError(403,"Phiên làm việc không hợp lệ");return;}EntityManager em=JpaUtil.getEntityManager();EntityTransaction tx=em.getTransaction();
        try{tx.begin();String action=text(req.getParameter("action"));Integer id=number(req.getParameter("id"));
            if("accounts".equals(section)||"permissions".equals(section))account(req,em,id,action);
            else if("customers".equals(section))customer(req,em,id,action);
            else if("employees".equals(section))employee(req,em,id,action);
            else if("promotions".equals(section))promotion(req,em,id,action);
            tx.commit();req.getSession().setAttribute("adminSuccess","Cập nhật dữ liệu thành công.");
        }catch(Exception e){if(tx.isActive())tx.rollback();req.getSession().setAttribute("adminError","Không thể cập nhật: "+e.getMessage());}finally{em.close();}
        resp.sendRedirect(req.getContextPath()+"/admin/"+section);
    }

    private void account(HttpServletRequest r,EntityManager em,Integer id,String action){Account a=em.find(Account.class,id);if(a==null)throw new IllegalArgumentException("Không tìm thấy tài khoản");if("toggle".equals(action)){a.setStatus(!Boolean.TRUE.equals(a.getStatus()));return;}Integer roleId=number(r.getParameter("roleId"));Role role=roleId==null?null:em.find(Role.class,roleId);if(role==null)throw new IllegalArgumentException("Vai trò không hợp lệ");a.setRole(role);}
    private void customer(HttpServletRequest r,EntityManager em,Integer id,String action)throws Exception{Customer c=em.find(Customer.class,id);if(c==null)throw new IllegalArgumentException("Không tìm thấy khách hàng");if("delete".equals(action)){if(c.getBookings()!=null&&!c.getBookings().isEmpty())throw new IllegalArgumentException("Khách hàng đã có booking, không thể xóa");em.remove(c);return;}c.setFullName(required(r,"fullName"));c.setPhone(text(r.getParameter("phone")));c.setAddress(text(r.getParameter("address")));String dob=text(r.getParameter("dateOfBirth"));if(!dob.isEmpty())c.setDateOfBirth(DATE.parse(dob));}
    private void employee(HttpServletRequest r,EntityManager em,Integer id,String action){Employee e=id==null?new Employee():em.find(Employee.class,id);if("delete".equals(action)){if(e!=null)em.remove(e);return;}e.setFullName(required(r,"fullName"));e.setPhone(text(r.getParameter("phone")));e.setAddress(text(r.getParameter("address")));e.setPosition(required(r,"position"));Integer accountId=number(r.getParameter("accountId"));if(accountId!=null)e.setAccount(em.find(Account.class,accountId));if(id==null)em.persist(e);}
    private void promotion(HttpServletRequest r,EntityManager em,Integer id,String action)throws Exception{Promotion p=id==null?new Promotion():em.find(Promotion.class,id);if("delete".equals(action)){if(p!=null)em.remove(p);return;}p.setPromotionName(required(r,"promotionName"));p.setDiscountPercent(number(r.getParameter("discountPercent")));p.setStartDate(DATE.parse(required(r,"startDate")));p.setEndDate(DATE.parse(required(r,"endDate")));if(p.getDiscountPercent()==null||p.getDiscountPercent()<1||p.getDiscountPercent()>100)throw new IllegalArgumentException("Mức giảm phải từ 1 đến 100%");if(p.getEndDate().before(p.getStartDate()))throw new IllegalArgumentException("Ngày kết thúc phải sau ngày bắt đầu");if(id==null)em.persist(p);}
    private void statistics(HttpServletRequest r,EntityManager em){r.setAttribute("accountCount",count(em,"Account"));r.setAttribute("customerCount",count(em,"Customer"));r.setAttribute("employeeCount",count(em,"Employee"));r.setAttribute("tourCount",count(em,"Tour"));r.setAttribute("bookingCount",count(em,"Booking"));r.setAttribute("revenue",em.createQuery("SELECT COALESCE(SUM(b.totalAmount),0) FROM Booking b WHERE LOWER(b.status) IN ('confirmed','completed','đã xác nhận','hoàn thành')",BigDecimal.class).getSingleResult());r.setAttribute("bookingStats",em.createQuery("SELECT COALESCE(b.status,'Chưa xác định'),COUNT(b) FROM Booking b GROUP BY b.status ORDER BY COUNT(b) DESC",Object[].class).getResultList());r.setAttribute("tourStats",em.createQuery("SELECT t.tourName,COUNT(d),COALESCE(SUM(d.quantity),0) FROM BookingDetail d JOIN d.tour t GROUP BY t.tourID,t.tourName ORDER BY COUNT(d) DESC",Object[].class).setMaxResults(10).getResultList());}
    private long count(EntityManager em,String e){return em.createQuery("SELECT COUNT(x) FROM "+e+" x",Long.class).getSingleResult();}
    private String section(HttpServletRequest r){String p=r.getServletPath();return p.substring(p.lastIndexOf('/')+1);}private static int positive(String s){try{return Math.max(1,Integer.parseInt(text(s)));}catch(Exception e){return 1;}}private static String text(String s){return s==null?"":s.trim();}private static Integer number(String s){try{return text(s).isEmpty()?null:Integer.valueOf(s);}catch(Exception e){throw new IllegalArgumentException("Dữ liệu số không hợp lệ");}}private static String required(HttpServletRequest r,String n){String v=text(r.getParameter(n));if(v.isEmpty())throw new IllegalArgumentException("Vui lòng nhập đầy đủ thông tin");return v;}
}
