package com.TravelBooking.filter;

import java.io.IOException;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;

import com.TravelBooking.entity.Account;

@WebFilter(urlPatterns = {
        "/admin/*",
        "/employee/*",
        "/customer/*"
})
public class AuthorizationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Không cần khởi tạo tài nguyên cho bộ lọc này.
    }

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req =
                (HttpServletRequest) request;

        HttpServletResponse resp =
                (HttpServletResponse) response;

        HttpSession session =
                req.getSession(false);

        if(session == null){

            redirectToLogin(req, resp);

            return;
        }

        Account user =
                (Account) session.getAttribute("user");

        if(user == null){

            redirectToLogin(req, resp);

            return;

        }

        String uri = req.getRequestURI();

        String role =
                user.getRole().getRoleName();

        if(uri.contains("/admin/")
                && !"Admin".equalsIgnoreCase(role)){

            resp.sendError(403);

            return;

        }

        if(uri.contains("/employee/")
                && !"Employee".equalsIgnoreCase(role)){

            resp.sendError(403);

            return;

        }

        if(uri.contains("/customer/")
                && !"Customer".equalsIgnoreCase(role)){

            resp.sendError(403);

            return;

        }

        chain.doFilter(request,response);

    }

    @Override
    public void destroy() {
        // Không cần giải phóng tài nguyên cho bộ lọc này.
    }

    private static void redirectToLogin(
            HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String loginPath = request.getRequestURI()
                .startsWith(request.getContextPath() + "/admin/")
                ? "/admin-login" : "/login";
        response.sendRedirect(request.getContextPath() + loginPath);
    }

}
