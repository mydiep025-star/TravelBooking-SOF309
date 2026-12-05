package com.TravelBooking.servlet;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.TravelBooking.dao.AccountDAO;
import com.TravelBooking.dao.AccountDAOImpl;
import com.TravelBooking.entity.Account;
import com.TravelBooking.entity.Customer;
import com.TravelBooking.entity.Role;
import com.TravelBooking.utils.GoogleOAuthConfig;
import com.TravelBooking.utils.JpaUtil;
import com.TravelBooking.utils.MailService;
import com.TravelBooking.utils.PasswordUtil;
import com.TravelBooking.utils.VerificationTokenUtil;
import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

@WebServlet("/oauth2/google/callback")
public class GoogleCallbackServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final long STATE_LIFETIME = 10 * 60 * 1000L;
    private static final Gson GSON = new Gson();
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();
    private final AccountDAO accountDAO = new AccountDAOImpl();
    private final MailService mailService = new MailService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String expectedState = session == null ? null
                : (String) session.getAttribute("googleOAuthState");
        Long createdAt = session == null ? null
                : (Long) session.getAttribute("googleOAuthCreatedAt");
        if (session != null) {
            session.removeAttribute("googleOAuthState");
            session.removeAttribute("googleOAuthCreatedAt");
        }

        String state = request.getParameter("state");
        if (expectedState == null || state == null || createdAt == null
                || System.currentTimeMillis() - createdAt > STATE_LIFETIME
                || !secureEquals(expectedState, state)) {
            showError(request, response, "Phiên đăng nhập Google không hợp lệ hoặc đã hết hạn.");
            return;
        }
        if (request.getParameter("error") != null) {
            showError(request, response, "Bạn đã hủy đăng nhập bằng Google.");
            return;
        }

        try {
            String code = request.getParameter("code");
            if (code == null || code.isBlank()) {
                throw new IOException("Missing authorization code");
            }
            String accessToken = exchangeCode(code, GoogleLoginServlet.callbackUrl(request));
            GoogleProfile profile = fetchProfile(accessToken);
            if (profile.email == null || !profile.emailVerified) {
                showError(request, response, "Email Google chưa được xác minh.");
                return;
            }

            String email = profile.email.trim().toLowerCase();
            Account account = accountDAO.findByEmail(email);
            if (account == null) {
                account = createAccount(profile, email);
            }
            if (!Boolean.TRUE.equals(account.getStatus())) {
                showError(request, response, "Tài khoản liên kết đang bị khóa.");
                return;
            }

            if (!Boolean.TRUE.equals(account.getEmailVerified())) {
                sendConfirmation(request, account, profile.name);
                response.sendRedirect(request.getContextPath()
                        + "/login?googleVerification=sent");
                return;
            }

            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            request.getSession(true).setAttribute("user", account);
        response.sendRedirect(request.getContextPath() + "/home");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            showError(request, response, "Đăng nhập Google bị gián đoạn. Vui lòng thử lại.");
        } catch (Exception e) {
            getServletContext().log("Google login failed", e);
            showError(request, response, "Không thể đăng nhập bằng Google lúc này.");
        }
    }

    private String exchangeCode(String code, String callback)
            throws IOException, InterruptedException {
        String body = "code=" + GoogleLoginServlet.encode(code)
                + "&client_id=" + GoogleLoginServlet.encode(GoogleOAuthConfig.clientId())
                + "&client_secret=" + GoogleLoginServlet.encode(GoogleOAuthConfig.clientSecret())
                + "&redirect_uri=" + GoogleLoginServlet.encode(callback)
                + "&grant_type=authorization_code";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GoogleOAuthConfig.TOKEN_ENDPOINT))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Token endpoint returned " + response.statusCode());
        }
        TokenResponse token = GSON.fromJson(response.body(), TokenResponse.class);
        if (token == null || token.accessToken == null) {
            throw new IOException("Invalid token response");
        }
        return token.accessToken;
    }

    private GoogleProfile fetchProfile(String token)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GoogleOAuthConfig.USERINFO_ENDPOINT))
                .timeout(Duration.ofSeconds(15))
                .header("Authorization", "Bearer " + token).GET().build();
        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("UserInfo endpoint returned " + response.statusCode());
        }
        GoogleProfile profile = GSON.fromJson(response.body(), GoogleProfile.class);
        if (profile == null || profile.subject == null) {
            throw new IOException("Invalid Google profile");
        }
        return profile;
    }

    private Account createAccount(GoogleProfile profile, String email) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            Role role = em.createQuery(
                    "SELECT r FROM Role r WHERE LOWER(r.roleName) = 'customer'",
                    Role.class).getResultStream().findFirst().orElse(null);
            if (role == null) {
                role = Role.builder().roleName("Customer").build();
                em.persist(role);
            }
            String username = uniqueUsername(email, profile.subject);
            Account account = Account.builder()
                    .username(username).email(email)
                    .password(PasswordUtil.hash(UUID.randomUUID().toString()))
                    .status(true).emailVerified(false).role(role).build();
            em.persist(account);
            em.persist(Customer.builder()
                    .fullName(profile.name == null || profile.name.isBlank()
                            ? username : profile.name)
                    .account(account).build());
            transaction.commit();
            return account;
        } catch (RuntimeException e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    private void sendConfirmation(HttpServletRequest request, Account account,
                                  String displayName) throws Exception {
        if (!mailService.isConfigured()) {
            throw new IllegalStateException("SMTP is not configured");
        }
        String rawToken = VerificationTokenUtil.generate();
        account.setVerificationTokenHash(VerificationTokenUtil.hash(rawToken));
        account.setVerificationTokenExpiry(
                System.currentTimeMillis() + 15 * 60 * 1000L);
        accountDAO.update(account);

        String confirmationUrl = request.getScheme() + "://"
                + request.getServerName()
                + (isDefaultPort(request) ? "" : ":" + request.getServerPort())
                + request.getContextPath() + "/verify-google-account?id="
                + account.getAccountID() + "&token="
                + GoogleLoginServlet.encode(rawToken);
        mailService.sendGoogleAccountConfirmation(
                account.getEmail(), displayName, confirmationUrl);
    }

    private static boolean isDefaultPort(HttpServletRequest request) {
        return ("http".equalsIgnoreCase(request.getScheme())
                && request.getServerPort() == 80)
                || ("https".equalsIgnoreCase(request.getScheme())
                && request.getServerPort() == 443);
    }

    private String uniqueUsername(String email, String subject) {
        String base = email.substring(0, email.indexOf('@'))
                .replaceAll("[^A-Za-z0-9._]", "");
        if (base.length() < 4) {
            base = "google_" + base;
        }
        base = base.substring(0, Math.min(base.length(), 35));
        if (accountDAO.findByUsername(base) == null) {
            return base;
        }
        String suffix = subject.substring(Math.max(0, subject.length() - 8));
        String candidate = base + "_" + suffix;
        int number = 1;
        while (accountDAO.findByUsername(candidate) != null) {
            candidate = base + "_" + suffix + "_" + number++;
        }
        return candidate.substring(0, Math.min(candidate.length(), 50));
    }

    private void showError(HttpServletRequest request, HttpServletResponse response,
                           String message) throws ServletException, IOException {
        request.setAttribute("error", message);
        request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
    }

    private static boolean secureEquals(String first, String second) {
        return java.security.MessageDigest.isEqual(
                first.getBytes(StandardCharsets.UTF_8),
                second.getBytes(StandardCharsets.UTF_8));
    }

    private static final class TokenResponse {
        @SerializedName("access_token")
        private String accessToken;
    }

    private static final class GoogleProfile {
        @SerializedName("sub")
        private String subject;
        private String email;
        @SerializedName("email_verified")
        private boolean emailVerified;
        private String name;
    }
}
