package com.TravelBooking.admin.servlet;

import java.io.IOException;
import java.text.SimpleDateFormat;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.TravelBooking.entity.Promotion;
import com.TravelBooking.utils.CsrfUtil;
import com.TravelBooking.utils.JpaUtil;

@WebServlet("/admin/promotions")
public class AdminPromotionServlet extends HttpServlet {
    private static final long serialVersionUID=1L;
    private static final SimpleDateFormat DATE=new SimpleDateFormat("yyyy-MM-dd");
    static{DATE.setLenient(false);}

    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        String keyword=text(req.getParameter("keyword"));Integer editId=number(req.getParameter("edit"));int page=positive(req.getParameter("page")),pageSize=10;EntityManager em=JpaUtil.getEntityManager();
        try{String where=" WHERE :k='' OR LOWER(p.promotionName) LIKE :q";long total=em.createQuery("SELECT COUNT(p) FROM Promotion p"+where,Long.class).setParameter("k",keyword).setParameter("q","%"+keyword.toLowerCase()+"%").getSingleResult();int totalPages=Math.max(1,(int)Math.ceil(total/(double)pageSize));page=Math.min(page,totalPages);req.setAttribute("items",em.createQuery("SELECT p FROM Promotion p"+where+" ORDER BY p.startDate DESC",Promotion.class).setParameter("k",keyword).setParameter("q","%"+keyword.toLowerCase()+"%").setFirstResult((page-1)*pageSize).setMaxResults(pageSize).getResultList());req.setAttribute("keyword",keyword);req.setAttribute("currentPage",page);req.setAttribute("totalPages",totalPages);req.setAttribute("totalItems",total);req.setAttribute("pageSize",pageSize);req.setAttribute("csrfToken",CsrfUtil.token(req));if(editId!=null)req.setAttribute("editing",em.find(Promotion.class,editId));req.setAttribute("openForm","create".equals(req.getParameter("action"))||editId!=null);req.getRequestDispatcher("/WEB-INF/views/admin/promotions.jsp").forward(req,resp);}finally{em.close();}
    }

    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws IOException{
        if(!CsrfUtil.isValid(req)){resp.sendError(403,"Phiên làm việc không hợp lệ");return;}EntityManager em=JpaUtil.getEntityManager();EntityTransaction tx=em.getTransaction();
        try{tx.begin();Integer id=number(req.getParameter("id"));String action=text(req.getParameter("action"));if("delete".equals(action))delete(em,id);else save(req,em,id);tx.commit();req.getSession().setAttribute("promotionSuccess","Cập nhật khuyến mãi thành công.");}
        catch(Exception e){if(tx.isActive())tx.rollback();req.getSession().setAttribute("promotionError","Không thể cập nhật: "+rootMessage(e));}finally{em.close();}resp.sendRedirect(req.getContextPath()+"/admin/promotions");
    }
    private void save(HttpServletRequest r,EntityManager em,Integer id)throws Exception{Promotion p=id==null?new Promotion():em.find(Promotion.class,id);if(p==null)throw new IllegalArgumentException("Không tìm thấy khuyến mãi");String name=required(r,"promotionName");Integer discount=number(r.getParameter("discountPercent"));if(discount==null||discount<1||discount>100)throw new IllegalArgumentException("Mức giảm phải từ 1 đến 100%");Long duplicate=id==null?em.createQuery("SELECT COUNT(x) FROM Promotion x WHERE LOWER(x.promotionName)=:n",Long.class).setParameter("n",name.toLowerCase()).getSingleResult():em.createQuery("SELECT COUNT(x) FROM Promotion x WHERE LOWER(x.promotionName)=:n AND x.promotionID<>:id",Long.class).setParameter("n",name.toLowerCase()).setParameter("id",id).getSingleResult();if(duplicate>0)throw new IllegalArgumentException("Tên khuyến mãi đã tồn tại");p.setPromotionName(name);p.setDiscountPercent(discount);p.setStartDate(DATE.parse(required(r,"startDate")));p.setEndDate(DATE.parse(required(r,"endDate")));if(p.getEndDate().before(p.getStartDate()))throw new IllegalArgumentException("Ngày kết thúc phải sau hoặc bằng ngày bắt đầu");if(id==null)em.persist(p);}
    private void delete(EntityManager em,Integer id){Promotion p=em.find(Promotion.class,id);if(p==null)throw new IllegalArgumentException("Không tìm thấy khuyến mãi");Long used=em.createQuery("SELECT COUNT(tp) FROM TourPromotion tp WHERE tp.promotion.promotionID=:id",Long.class).setParameter("id",id).getSingleResult();if(used>0)throw new IllegalArgumentException("Khuyến mãi đang được áp dụng cho tour, không thể xóa");em.remove(p);}
    private static int positive(String s){try{return Math.max(1,Integer.parseInt(text(s)));}catch(Exception e){return 1;}}private static String text(String s){return s==null?"":s.trim();}private static Integer number(String s){try{return text(s).isEmpty()?null:Integer.valueOf(s);}catch(Exception e){throw new IllegalArgumentException("Dữ liệu số không hợp lệ");}}private static String required(HttpServletRequest r,String n){String v=text(r.getParameter(n));if(v.isEmpty())throw new IllegalArgumentException("Vui lòng nhập đầy đủ thông tin");return v;}private static String rootMessage(Throwable e){Throwable x=e;while(x.getCause()!=null)x=x.getCause();return x.getMessage()==null?e.getClass().getSimpleName():x.getMessage();}
}
