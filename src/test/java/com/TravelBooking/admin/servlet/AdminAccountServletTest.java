package com.TravelBooking.admin.servlet;

import com.TravelBooking.entity.Account;
import com.TravelBooking.entity.Customer;
import com.TravelBooking.entity.Role;
import com.TravelBooking.utils.JpaUtil;
import com.TravelBooking.utils.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.TypedQuery;
import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("Unit Test - AdminAccountServlet")
class AdminAccountServletTest {

    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private EntityManager em;
    private EntityTransaction tx;
    private RequestDispatcher accountsDispatcher;

    @BeforeEach
    void setUp() {
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        em = mock(EntityManager.class);
        tx = mock(EntityTransaction.class);
        accountsDispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("/TravelBooking");
        when(request.getSession()).thenReturn(session);
        when(request.getSession(true)).thenReturn(session);
        when(session.getAttribute("adminCsrfToken")).thenReturn("csrf-acc");
        when(request.getParameter("csrfToken")).thenReturn("csrf-acc");
        when(request.getRequestDispatcher("/WEB-INF/views/admin/accounts.jsp")).thenReturn(accountsDispatcher);
        when(em.getTransaction()).thenReturn(tx);
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_ACCT_01: doGet tải danh sách tài khoản phân trang và cấp CSRF token")
    void shouldLoadPagedAccountsOnDoGet() throws Exception {
        when(request.getParameter("keyword")).thenReturn("admin");
        when(request.getParameter("page")).thenReturn("2");

        @SuppressWarnings("unchecked")
        TypedQuery<Long> countQ = mock(TypedQuery.class);
        @SuppressWarnings("unchecked")
        TypedQuery<Account> itemsQ = mock(TypedQuery.class);
        @SuppressWarnings("unchecked")
        TypedQuery<Role> roleQ = mock(TypedQuery.class);

        when(em.createQuery(startsWith("SELECT COUNT(a)"), eq(Long.class))).thenReturn(countQ);
        when(countQ.setParameter(anyString(), any())).thenReturn(countQ);
        when(countQ.getSingleResult()).thenReturn(1L);

        when(em.createQuery(startsWith("SELECT a FROM Account"), eq(Account.class))).thenReturn(itemsQ);
        when(itemsQ.setParameter(anyString(), any())).thenReturn(itemsQ);
        when(itemsQ.setFirstResult(anyInt())).thenReturn(itemsQ);
        when(itemsQ.setMaxResults(anyInt())).thenReturn(itemsQ);
        when(itemsQ.getResultList()).thenReturn(List.of(Account.builder().accountID(1).username("admin").build()));

        when(em.createQuery(startsWith("SELECT r FROM Role"), eq(Role.class))).thenReturn(roleQ);
        when(roleQ.getResultList()).thenReturn(Collections.emptyList());

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            new AdminAccountServlet().doGet(request, response);
        }

        verify(request).setAttribute("currentPage", 1);
        verify(request).setAttribute("csrfToken", "csrf-acc");
        verify(accountsDispatcher).forward(request, response);
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_ACCT_02: doPost trả 403 Forbidden khi CSRF token không khớp")
    void shouldReturn403WhenCsrfInvalid() throws Exception {
        when(request.getParameter("csrfToken")).thenReturn("bad-token");

        new AdminAccountServlet().doPost(request, response);

        verify(response).sendError(403, "Phiên làm việc không hợp lệ");
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_ACCT_03: Tạo tài khoản mới hợp lệ mã hóa mật khẩu bằng PBKDF2")
    void shouldCreateNewAccountWithHashedPassword() throws Exception {
        Role role = Role.builder().roleID(2).roleName("Customer").build();
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("username")).thenReturn("newcustomer");
        when(request.getParameter("email")).thenReturn("newcus@example.com");
        when(request.getParameter("password")).thenReturn("StrongPass1");
        when(request.getParameter("roleId")).thenReturn("2");
        when(request.getParameter("status")).thenReturn("on");
        when(request.getParameter("emailVerified")).thenReturn("on");
        when(em.find(Role.class, 2)).thenReturn(role);

        @SuppressWarnings("unchecked")
        TypedQuery<Long> dupQ = mock(TypedQuery.class);
        when(em.createQuery(contains("SELECT COUNT(x) FROM Account"), eq(Long.class))).thenReturn(dupQ);
        when(dupQ.setParameter(anyString(), any())).thenReturn(dupQ);
        when(dupQ.getSingleResult()).thenReturn(0L);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            new AdminAccountServlet().doPost(request, response);
        }

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(em).persist(captor.capture());
        assertTrue(PasswordUtil.isHashed(captor.getValue().getPassword()));
        verify(tx).commit();
        verify(session).setAttribute("accountSuccess", "Cập nhật tài khoản thành công.");
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_ACCT_04: Từ chối tạo tài khoản khi mật khẩu dưới 8 ký tự")
    void shouldRejectShortPasswordOnCreate() throws Exception {
        Role role = Role.builder().roleID(2).roleName("Customer").build();
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("username")).thenReturn("shortpw");
        when(request.getParameter("email")).thenReturn("short@example.com");
        when(request.getParameter("password")).thenReturn("1234567");
        when(request.getParameter("roleId")).thenReturn("2");
        when(em.find(Role.class, 2)).thenReturn(role);
        when(tx.isActive()).thenReturn(true);

        @SuppressWarnings("unchecked")
        TypedQuery<Long> dupQ = mock(TypedQuery.class);
        when(em.createQuery(contains("SELECT COUNT(x) FROM Account"), eq(Long.class))).thenReturn(dupQ);
        when(dupQ.setParameter(anyString(), any())).thenReturn(dupQ);
        when(dupQ.getSingleResult()).thenReturn(0L);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            new AdminAccountServlet().doPost(request, response);
        }

        verify(tx).rollback();
        verify(session).setAttribute(eq("accountError"), contains("ít nhất 8 ký tự"));
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_ACCT_05: Không cho phép tự xóa tài khoản quản trị đang đăng nhập")
    void shouldPreventSelfDeletion() throws Exception {
        Account current = Account.builder().accountID(1).username("admin").build();
        when(session.getAttribute("user")).thenReturn(current);
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("1");
        when(em.find(Account.class, 1)).thenReturn(current);
        when(tx.isActive()).thenReturn(true);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            new AdminAccountServlet().doPost(request, response);
        }

        verify(tx).rollback();
        verify(em, never()).remove(any());
        verify(session).setAttribute(eq("accountError"), contains("đang đăng nhập"));
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_ACCT_06: Không cho xóa tài khoản đã liên kết hồ sơ Customer")
    void shouldPreventDeletingAccountWithLinkedCustomer() throws Exception {
        Account current = Account.builder().accountID(1).build();
        Account target = Account.builder().accountID(5).customer(new Customer()).build();
        when(session.getAttribute("user")).thenReturn(current);
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("5");
        when(em.find(Account.class, 5)).thenReturn(target);
        when(tx.isActive()).thenReturn(true);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            new AdminAccountServlet().doPost(request, response);
        }

        verify(tx).rollback();
        verify(session).setAttribute(eq("accountError"), contains("đã liên kết hồ sơ"));
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_ACCT_07: Toggle khóa/mở khóa trạng thái tài khoản thành công")
    void shouldToggleAccountStatus() throws Exception {
        Account target = Account.builder().accountID(8).status(true).build();
        when(request.getParameter("action")).thenReturn("toggle");
        when(request.getParameter("id")).thenReturn("8");
        when(em.find(Account.class, 8)).thenReturn(target);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            new AdminAccountServlet().doPost(request, response);
        }

        assertFalse(target.getStatus());
        verify(tx).commit();
        verify(session).setAttribute("accountSuccess", "Cập nhật tài khoản thành công.");
    }
}
