package com.bankresolve.controller;
import com.bankresolve.dao.*;
import com.bankresolve.service.EmailService;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.util.Map;
import java.util.concurrent.*;
/** Background jobs (plain Java scheduling, no paid service): SLA checks + escalation every 60 s, e-mail dispatch every 30 s (only if SMTP is configured). State lives in MySQL, so restarts lose nothing. */
@WebListener
public class SlaScheduler implements ServletContextListener {
    private ScheduledExecutorService ex;
    @Override public void contextInitialized(ServletContextEvent e) {
        ex = Executors.newScheduledThreadPool(2, r -> { Thread t = new Thread(r, "bankresolve-jobs"); t.setDaemon(true); return t; });
        ex.scheduleAtFixedRate(() -> { try { new AdminDAO().markBreaches(); new SlaDAO().run(); } catch (Exception ignored) { } }, 5, 60, TimeUnit.SECONDS);
        ex.scheduleAtFixedRate(this::sendPendingEmails, 15, 30, TimeUnit.SECONDS);
    }
    private void sendPendingEmails() {
        if (!EmailService.configured()) return;
        try {
            NotificationDAO d = new NotificationDAO();
            for (Map<String, Object> r : d.pendingEmails()) {
                String to = (String) r.get("email"); int id = ((Number) r.get("notification_id")).intValue();
                try { if (!to.endsWith(".demo")) EmailService.send(to, "BankResolve notification", r.get("message") + "\n\n-- BankResolve (educational simulation)"); d.markEmailed(id); }
                catch (Exception sendFailed) { break; }
            }
        } catch (Exception ignored) { }
    }
    @Override public void contextDestroyed(ServletContextEvent e) { if (ex != null) ex.shutdownNow(); }
}
