package com.TravelBooking.servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.TravelBooking.dao.AccountDAO;
import com.TravelBooking.dao.AccountDAOImpl;
import com.TravelBooking.entity.Account;
import com.TravelBooking.utils.VerificationTokenUtil;

@WebServlet("/verify-google-account")
public class GoogleAccountVerificationServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final AccountDAO accountDAO = new AccountDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer accountId = parseId(request.getParameter("id"));
        String token = request.getParameter("token");
        if (accountId == null || token == null || token.isBlank()) {
            redirectError(request, response);
            return;
        }

        Account account;
        try {
            account = accountDAO.findById(accountId);
        } catch (RuntimeException e) {
            redirectError(request, response);
            return;
        }

        boolean expired = account.getVerificationTokenExpiry() == null
                || account.getVerificationTokenExpiry() < System.currentTimeMillis();
        if (expired || !VerificationTokenUtil.matches(
                token, account.getVerificationTokenHash())) {
            redirectError(request, response);
            return;
        }

        account.setEmailVerified(true);
        account.setVerificationTokenHash(null);
        account.setVerificationTokenExpiry(null);
        account = accountDAO.update(account);

        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        request.getSession(true).setAttribute("user", account);
        response.sendRedirect(request.getContextPath()
                    + "/home?verified=success");
    }

    private static Integer parseId(String value) {
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void redirectError(HttpServletRequest request,
                                      HttpServletResponse response)
            throws IOException {
        response.sendRedirect(request.getContextPath()
                + "/login?googleVerification=invalid");
    }
}
