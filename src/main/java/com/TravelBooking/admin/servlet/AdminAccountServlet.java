package com.TravelBooking.admin.servlet;

import java.io.IOException;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.TravelBooking.entity.Account;
import com.TravelBooking.entity.Role;
import com.TravelBooking.utils.CsrfUtil;
import com.TravelBooking.utils.JpaUtil;
import com.TravelBooking.utils.PasswordUtil;

@WebServlet("/admin/accounts")
public class AdminAccountServlet extends HttpServlet {
    private static final long serialVersionUID=1L;

    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        String keyword=text(req.getParameter("keyword"));int page=positive(req.getParameter("page"),1);int pageSize=10;EntityManager em=JpaUtil.getEntityManager();
        try{String condition=" WHERE :k='' OR LOWER(a.username) LIKE :q OR LOWER(a.email) LIKE :q";long totalItems=em.createQuery("SELECT COUNT(a) FROM Account a"+condition,Long.class).setParameter("k",keyword).setParameter("q","%"+keyword.toLowerCase()+"%").getSingleResult();int totalPages=Math.max(1,(int)Math.ceil((double)totalItems/pageSize));if(page>totalPages)page=totalPages;List<Account> items=em.createQuery("SELECT a FROM Account a LEFT JOIN FETCH a.role"+condition+" ORDER BY a.accountID DESC",Account.class).setParameter("k",keyword).setParameter("q","%"+keyword.toLowerCase()+"%").setFirstResult((page-1)*pageSize).setMaxResults(pageSize).getResultList();req.setAttribute("items",items);req.setAttribute("totalItems",totalItems);req.setAttribute("currentPage",page);req.setAttribute("totalPages",totalPages);req.setAttribute("pageSize",pageSize);req.setAttribute("roles",em.createQuery("SELECT r FROM Role r ORDER BY r.roleName",Role.class).getResultList());req.setAttribute("keyword",keyword);req.setAttribute("csrfToken",CsrfUtil.token(req));Integer editId=number(req.getParameter("edit"));if(editId!=null)req.setAttribute("editAccount",em.find(Account.class,editId));req.setAttribute("openForm","create".equals(req.getParameter("action"))||editId!=null);req.getRequestDispatcher("/WEB-INF/views/admin/accounts.jsp").forward(req,resp);}finally{em.close();}
    }

    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws IOException{
        if(!CsrfUtil.isValid(req)){resp.sendError(403,"Phiên làm việc không hợp lệ");return;}EntityManager em=JpaUtil.getEntityManager();EntityTransaction tx=em.getTransaction();
        try{tx.begin();String action=text(req.getParameter("action"));Integer id=number(req.getParameter("id"));if("delete".equals(action))delete(req,em,id);else if("toggle".equals(action))toggle(em,id);else save(req,em,id);tx.commit();req.getSession().setAttribute("accountSuccess","Cập nhật tài khoản thành công.");}
        catch(Exception e){if(tx.isActive())tx.rollback();req.getSession().setAttribute("accountError","Không thể cập nhật: "+rootMessage(e));}finally{em.close();}resp.sendRedirect(req.getContextPath()+"/admin/accounts");
    }
    private void save(HttpServletRequest r,EntityManager em,Integer id){Account a=id==null?new Account():em.find(Account.class,id);if(a==null)throw new IllegalArgumentException("Không tìm thấy tài khoản");String username=required(r,"username"),email=required(r,"email"),password=text(r.getParameter("password"));Long duplicate=em.createQuery("SELECT COUNT(x) FROM Account x WHERE (LOWER(x.username)=:u OR LOWER(x.email)=:m) AND (:id IS NULL OR x.accountID<>:id)",Long.class).setParameter("u",username.toLowerCase()).setParameter("m",email.toLowerCase()).setParameter("id",id).getSingleResult();if(duplicate>0)throw new IllegalArgumentException("Tên đăng nhập hoặc email đã tồn tại");Integer roleId=number(r.getParameter("roleId"));Role role=roleId==null?null:em.find(Role.class,roleId);if(role==null)throw new IllegalArgumentException("Vui lòng chọn vai trò");if(id==null&&password.length()<8)throw new IllegalArgumentException("Mật khẩu phải có ít nhất 8 ký tự");if(!password.isEmpty()){if(password.length()<8)throw new IllegalArgumentException("Mật khẩu phải có ít nhất 8 ký tự");a.setPassword(PasswordUtil.hash(password));}a.setUsername(username);a.setEmail(email);a.setRole(role);a.setStatus(r.getParameter("status")!=null);a.setEmailVerified(r.getParameter("emailVerified")!=null);if(id==null)em.persist(a);}
    private void delete(HttpServletRequest r,EntityManager em,Integer id){Account a=em.find(Account.class,id);if(a==null)throw new IllegalArgumentException("Không tìm thấy tài khoản");Account current=(Account)r.getSession().getAttribute("user");if(current!=null&&id.equals(current.getAccountID()))throw new IllegalArgumentException("Không thể xóa tài khoản đang đăng nhập");if(a.getCustomer()!=null||a.getEmployee()!=null)throw new IllegalArgumentException("Tài khoản đã liên kết hồ sơ, hãy khóa thay vì xóa");em.remove(a);}
    private void toggle(EntityManager em,Integer id){Account a=em.find(Account.class,id);if(a==null)throw new IllegalArgumentException("Không tìm thấy tài khoản");a.setStatus(!Boolean.TRUE.equals(a.getStatus()));}
    private static String rootMessage(Throwable e){Throwable x=e;while(x.getCause()!=null)x=x.getCause();return x.getMessage()==null?e.getClass().getSimpleName():x.getMessage();}private static String text(String s){return s==null?"":s.trim();}private static Integer number(String s){try{return text(s).isEmpty()?null:Integer.valueOf(s);}catch(Exception e){throw new IllegalArgumentException("ID không hợp lệ");}}private static int positive(String s,int fallback){try{int value=Integer.parseInt(text(s));return value>0?value:fallback;}catch(Exception e){return fallback;}}private static String required(HttpServletRequest r,String n){String v=text(r.getParameter(n));if(v.isEmpty())throw new IllegalArgumentException("Vui lòng nhập đầy đủ thông tin");return v;}
}
