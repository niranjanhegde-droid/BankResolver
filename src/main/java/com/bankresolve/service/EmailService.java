package com.bankresolve.service;
import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;
/** Optional SMTP e-mail. Configure with -Dbr.mail.host=... (or env BR_MAIL_HOST); without it the app simply works without e-mail. */
public final class EmailService {
    private EmailService() {}
    private static String cfg(String prop, String env) { String v = System.getProperty(prop); if (v == null || v.isBlank()) v = System.getenv(env); return v == null || v.isBlank() ? null : v; }
    public static boolean configured() { return cfg("br.mail.host", "BR_MAIL_HOST") != null; }
    public static void send(String to, String subject, String body) throws MessagingException {
        String host = cfg("br.mail.host", "BR_MAIL_HOST"), user = cfg("br.mail.user", "BR_MAIL_USER"), pass = cfg("br.mail.pass", "BR_MAIL_PASS");
        String port = cfg("br.mail.port", "BR_MAIL_PORT"), from = cfg("br.mail.from", "BR_MAIL_FROM");
        Properties p = new Properties();
        p.put("mail.smtp.host", host); p.put("mail.smtp.port", port == null ? "587" : port); p.put("mail.smtp.starttls.enable", "true");
        p.put("mail.smtp.connectiontimeout", "8000"); p.put("mail.smtp.timeout", "8000"); p.put("mail.smtp.auth", user != null ? "true" : "false");
        Session s = user == null ? Session.getInstance(p) : Session.getInstance(p, new Authenticator() { @Override protected PasswordAuthentication getPasswordAuthentication() { return new PasswordAuthentication(user, pass); } });
        MimeMessage m = new MimeMessage(s);
        m.setFrom(new InternetAddress(from != null ? from : (user != null ? user : "noreply@bankresolve.local")));
        m.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to, false));
        m.setSubject(subject, "UTF-8"); m.setText(body, "UTF-8");
        Transport.send(m);
    }
}
