package com.TravelBooking.utils;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

public class MailService {

    private final String username = setting("SMTP_USERNAME", "smtp.username");
    private final String password = setting("SMTP_PASSWORD", "smtp.password");
    private final String host = setting("SMTP_HOST", "smtp.host", "smtp.gmail.com");
    private final String port = setting("SMTP_PORT", "smtp.port", "587");
    private final String fromName = setting(
            "SMTP_FROM_NAME", "smtp.fromName", "TravelBooking");

    public boolean isConfigured() {
        return !username.isBlank() && !password.isBlank();
    }

    public void sendPasswordResetOtp(String recipient, String otp)
            throws MessagingException, UnsupportedEncodingException {
        if (!isConfigured()) {
            throw new IllegalStateException(
                    "SMTP_USERNAME và SMTP_PASSWORD chưa được cấu hình.");
        }

        Properties properties = new Properties();
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.starttls.required", "true");
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", port);
        properties.put("mail.smtp.connectiontimeout", "10000");
        properties.put("mail.smtp.timeout", "10000");
        properties.put("mail.smtp.writetimeout", "10000");

        Session session = Session.getInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(
                username, fromName, StandardCharsets.UTF_8.name()));
        message.setRecipients(Message.RecipientType.TO,
                InternetAddress.parse(recipient, false));
        message.setSubject("Mã xác minh đặt lại mật khẩu TravelBooking",
                StandardCharsets.UTF_8.name());
        message.setContent(buildHtml(otp), "text/html; charset=UTF-8");
        Transport.send(message);
    }

    public void sendRegistrationOtp(String recipient, String displayName, String otp)
            throws MessagingException, UnsupportedEncodingException {
        if (!isConfigured()) {
            throw new IllegalStateException(
                    "SMTP_USERNAME và SMTP_PASSWORD chưa được cấu hình.");
        }
        Session session = createSession(mailProperties());
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(
                username, fromName, StandardCharsets.UTF_8.name()));
        message.setRecipients(Message.RecipientType.TO,
                InternetAddress.parse(recipient, false));
        message.setSubject("Mã OTP xác thực tài khoản TravelBooking",
                StandardCharsets.UTF_8.name());
        message.setContent(buildRegistrationOtpHtml(displayName, otp),
                "text/html; charset=UTF-8");
        Transport.send(message);
    }

    public void sendGoogleAccountConfirmation(
            String recipient, String displayName, String confirmationUrl)
            throws MessagingException, UnsupportedEncodingException {
        if (!isConfigured()) {
            throw new IllegalStateException(
                    "SMTP_USERNAME và SMTP_PASSWORD chưa được cấu hình.");
        }

        Properties properties = mailProperties();
        Session session = createSession(properties);
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(
                username, fromName, StandardCharsets.UTF_8.name()));
        message.setRecipients(Message.RecipientType.TO,
                InternetAddress.parse(recipient, false));
        message.setSubject("Xác nhận tài khoản Google - TravelBooking",
                StandardCharsets.UTF_8.name());
        message.setContent(buildConfirmationHtml(displayName, confirmationUrl),
                "text/html; charset=UTF-8");
        Transport.send(message);
    }

    private Properties mailProperties() {
        Properties properties = new Properties();
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.starttls.required", "true");
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", port);
        properties.put("mail.smtp.connectiontimeout", "10000");
        properties.put("mail.smtp.timeout", "10000");
        properties.put("mail.smtp.writetimeout", "10000");
        return properties;
    }

    private Session createSession(Properties properties) {
        return Session.getInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
    }

    private String buildHtml(String otp) {
        return "<div style=\"font-family:Arial,sans-serif;max-width:560px;"
                + "margin:auto;padding:28px;border:1px solid #e2e8f0;"
                + "border-radius:14px\">"
                + "<h2 style=\"color:#12325b;margin-top:0\">TravelBooking</h2>"
                + "<p>Bạn vừa yêu cầu đặt lại mật khẩu.</p>"
                + "<p>Mã xác minh của bạn là:</p>"
                + "<div style=\"font-size:32px;font-weight:700;letter-spacing:8px;"
                + "color:#12325b;background:#f3f6fa;padding:18px;"
                + "text-align:center;border-radius:10px\">" + otp + "</div>"
                + "<p style=\"color:#667085\">Mã có hiệu lực trong 10 phút. "
                + "Không cung cấp mã này cho bất kỳ ai.</p>"
                + "<p style=\"color:#98a2b3;font-size:12px\">Nếu bạn không yêu cầu, "
                + "hãy bỏ qua email này.</p></div>";
    }

    private String buildConfirmationHtml(String displayName, String url) {
        String safeName = escapeHtml(displayName == null ? "bạn" : displayName);
        String safeUrl = escapeHtml(url);
        return "<div style=\"font-family:Arial,sans-serif;max-width:560px;"
                + "margin:auto;padding:30px;border:1px solid #e2e8f0;border-radius:14px\">"
                + "<h2 style=\"color:#12325b;margin-top:0\">TravelBooking</h2>"
                + "<p>Xin chào <strong>" + safeName + "</strong>,</p>"
                + "<p>Bạn vừa đăng nhập TravelBooking bằng Google. Hãy xác nhận "
                + "đây là tài khoản của bạn bằng nút bên dưới.</p>"
                + "<p style=\"margin:28px 0;text-align:center\"><a href=\"" + safeUrl
                + "\" style=\"display:inline-block;padding:14px 24px;color:#fff;"
                + "background:#12325b;border-radius:9px;text-decoration:none;font-weight:bold\">"
                + "Xác nhận tài khoản</a></p>"
                + "<p style=\"color:#667085\">Liên kết có hiệu lực trong 15 phút "
                + "và chỉ sử dụng được một lần.</p>"
                + "<p style=\"color:#98a2b3;font-size:12px\">Nếu không thực hiện yêu cầu này, "
                + "bạn có thể bỏ qua email.</p></div>";
    }

    private String buildRegistrationOtpHtml(String displayName, String otp) {
        String safeName = escapeHtml(displayName == null ? "bạn" : displayName);
        return "<div style=\"font-family:Arial,sans-serif;max-width:560px;"
                + "margin:auto;padding:30px;border:1px solid #e2e8f0;border-radius:14px\">"
                + "<h2 style=\"color:#12325b;margin-top:0\">TravelBooking</h2>"
                + "<p>Xin chào <strong>" + safeName + "</strong>,</p>"
                + "<p>Dùng mã OTP sau để xác thực và hoàn tất đăng ký tài khoản:</p>"
                + "<div style=\"font-size:32px;font-weight:700;letter-spacing:8px;"
                + "color:#12325b;background:#f3f6fa;padding:18px;text-align:center;"
                + "border-radius:10px\">" + otp + "</div>"
                + "<p style=\"color:#667085\">Mã có hiệu lực trong 10 phút. "
                + "Không chia sẻ mã này với bất kỳ ai.</p>"
                + "<p style=\"color:#98a2b3;font-size:12px\">Nếu bạn không đăng ký, "
                + "hãy bỏ qua email này.</p></div>";
    }

    private static String escapeHtml(String value) {
        return value.replace("&", "&amp;").replace("\"", "&quot;")
                .replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String setting(String environmentName, String propertyName) {
        return setting(environmentName, propertyName, "");
    }

    private static String setting(
            String environmentName, String propertyName, String defaultValue) {
        String value = System.getenv(environmentName);
        if (value == null || value.isBlank()) {
            value = System.getProperty(propertyName);
        }
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }
}
