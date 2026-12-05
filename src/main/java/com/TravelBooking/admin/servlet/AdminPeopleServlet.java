package com.TravelBooking.admin.servlet;

import java.io.IOException;
import java.text.SimpleDateFormat;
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
import com.TravelBooking.utils.CsrfUtil;
import com.TravelBooking.utils.JpaUtil;

@WebServlet(urlPatterns={"/admin/customers","/admin/employees"})
public class AdminPeopleServlet extends HttpServlet {
    private static final long serialVersionUID=1L;
    private static final SimpleDateFormat DATE=new SimpleDateFormat("yyyy-MM-dd");
    static{DATE.setLenient(false);}

    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        String section=section(req),keyword=text(req.getParameter("keyword"));Integer editId=number(req.getParameter("edit"));int page=positive(req.getParameter("page")),pageSize=10;EntityManager em=JpaUtil.getEntityManager();
        try{req.setAttribute("section",section);req.setAttribute("keyword",keyword);req.setAttribute("csrfToken",CsrfUtil.token(req));req.setAttribute("openForm","create".equals(req.getParameter("action"))||editId!=null);
            long total;
            if("customers".equals(section)){String where=" WHERE :k='' OR LOWER(c.fullName) LIKE :q OR LOWER(a.email) LIKE :q";total=em.createQuery("SELECT COUNT(c) FROM Customer c LEFT JOIN c.account a"+where,Long.class).setParameter("k",keyword).setParameter("q","%"+keyword.toLowerCase()+"%").getSingleResult();page=Math.min(page,Math.max(1,(int)Math.ceil(total/(double)pageSize)));req.setAttribute("items",em.createQuery("SELECT c FROM Customer c LEFT JOIN FETCH c.account a"+where+" ORDER BY c.customerID DESC",Customer.class).setParameter("k",keyword).setParameter("q","%"+keyword.toLowerCase()+"%").setFirstResult((page-1)*pageSize).setMaxResults(pageSize).getResultList());Customer editing=editId==null?null:em.find(Customer.class,editId);req.setAttribute("editing",editing);int current=editing==null||editing.getAccount()==null?-1:editing.getAccount().getAccountID();List<Account> accounts=em.createQuery("SELECT a FROM Account a LEFT JOIN FETCH a.role WHERE a.customer IS NULL OR a.accountID=:current ORDER BY a.username",Account.class).setParameter("current",current).getResultList();req.setAttribute("availableAccounts",accounts);}
            else{String where=" WHERE :k='' OR LOWER(e.fullName) LIKE :q OR LOWER(e.position) LIKE :q";total=em.createQuery("SELECT COUNT(e) FROM Employee e"+where,Long.class).setParameter("k",keyword).setParameter("q","%"+keyword.toLowerCase()+"%").getSingleResult();page=Math.min(page,Math.max(1,(int)Math.ceil(total/(double)pageSize)));req.setAttribute("items",em.createQuery("SELECT e FROM Employee e LEFT JOIN FETCH e.account a"+where+" ORDER BY e.employeeID DESC",Employee.class).setParameter("k",keyword).setParameter("q","%"+keyword.toLowerCase()+"%").setFirstResult((page-1)*pageSize).setMaxResults(pageSize).getResultList());Employee editing=editId==null?null:em.find(Employee.class,editId);req.setAttribute("editing",editing);int current=editing==null||editing.getAccount()==null?-1:editing.getAccount().getAccountID();List<Account> accounts=em.createQuery("SELECT a FROM Account a LEFT JOIN FETCH a.role WHERE a.employee IS NULL OR a.accountID=:current ORDER BY a.username",Account.class).setParameter("current",current).getResultList();req.setAttribute("availableAccounts",accounts);}
            req.setAttribute("currentPage",page);req.setAttribute("totalPages",Math.max(1,(int)Math.ceil(total/(double)pageSize)));req.setAttribute("totalItems",total);req.setAttribute("pageSize",pageSize);
            req.getRequestDispatcher("/WEB-INF/views/admin/people.jsp").forward(req,resp);
        }finally{em.close();}
    }

    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws IOException{
        String section=section(req);if(!CsrfUtil.isValid(req)){resp.sendError(403,"Phiên làm việc không hợp lệ");return;}EntityManager em=JpaUtil.getEntityManager();EntityTransaction tx=em.getTransaction();
        try{tx.begin();Integer id=number(req.getParameter("id"));String action=text(req.getParameter("action"));if("customers".equals(section))customer(req,em,id,action);else employee(req,em,id,action);tx.commit();req.getSession().setAttribute("peopleSuccess","Cập nhật dữ liệu thành công.");}
        catch(Exception e){if(tx.isActive())tx.rollback();req.getSession().setAttribute("peopleError","Không thể cập nhật: "+rootMessage(e));}finally{em.close();}resp.sendRedirect(req.getContextPath()+"/admin/"+section);
    }

    private void customer(HttpServletRequest r,EntityManager em,Integer id,String action)throws Exception{Customer c=id==null?new Customer():em.find(Customer.class,id);if(c==null)throw new IllegalArgumentException("Không tìm thấy khách hàng");if("delete".equals(action)){Long bookings=em.createQuery("SELECT COUNT(b) FROM Booking b WHERE b.customer.customerID=:id",Long.class).setParameter("id",id).getSingleResult();if(bookings>0)throw new IllegalArgumentException("Khách hàng đã có booking, không thể xóa");em.remove(c);return;}c.setFullName(required(r,"fullName"));c.setPhone(text(r.getParameter("phone")));c.setAddress(text(r.getParameter("address")));c.setGender("male".equals(r.getParameter("gender")));String dob=required(r,"dateOfBirth");c.setDateOfBirth(DATE.parse(dob));Integer accountId=requiredNumber(r,"accountId");Account account=em.find(Account.class,accountId);if(account==null)throw new IllegalArgumentException("Tài khoản không tồn tại");if(account.getCustomer()!=null&&!account.getCustomer().getCustomerID().equals(id))throw new IllegalArgumentException("Tài khoản đã gán cho khách hàng khác");c.setAccount(account);if(id==null)em.persist(c);}
    private void employee(HttpServletRequest r,EntityManager em,Integer id,String action){Employee e=id==null?new Employee():em.find(Employee.class,id);if(e==null)throw new IllegalArgumentException("Không tìm thấy nhân viên");if("delete".equals(action)){em.remove(e);return;}e.setFullName(required(r,"fullName"));e.setPhone(text(r.getParameter("phone")));e.setAddress(text(r.getParameter("address")));e.setPosition(required(r,"position"));Integer accountId=requiredNumber(r,"accountId");Account account=em.find(Account.class,accountId);if(account==null)throw new IllegalArgumentException("Tài khoản không tồn tại");if(account.getEmployee()!=null&&!account.getEmployee().getEmployeeID().equals(id))throw new IllegalArgumentException("Tài khoản đã gán cho nhân viên khác");e.setAccount(account);if(id==null)em.persist(e);}
    private String section(HttpServletRequest r){String p=r.getServletPath();return p.substring(p.lastIndexOf('/')+1);}private static int positive(String s){try{return Math.max(1,Integer.parseInt(text(s)));}catch(Exception e){return 1;}}private static String text(String s){return s==null?"":s.trim();}private static Integer number(String s){try{return text(s).isEmpty()?null:Integer.valueOf(s);}catch(Exception e){throw new IllegalArgumentException("ID không hợp lệ");}}private static Integer requiredNumber(HttpServletRequest r,String n){Integer v=number(r.getParameter(n));if(v==null)throw new IllegalArgumentException("Vui lòng chọn tài khoản");return v;}private static String required(HttpServletRequest r,String n){String v=text(r.getParameter(n));if(v.isEmpty())throw new IllegalArgumentException("Vui lòng nhập đầy đủ thông tin");return v;}private static String rootMessage(Throwable e){Throwable x=e;while(x.getCause()!=null)x=x.getCause();return x.getMessage()==null?e.getClass().getSimpleName():x.getMessage();}
}
