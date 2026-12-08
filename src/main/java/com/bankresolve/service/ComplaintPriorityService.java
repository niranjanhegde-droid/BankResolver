package com.bankresolve.service;
import java.math.BigDecimal;
/** Deterministic rule engine (not AI). Thresholds are demo values. */
public class ComplaintPriorityService {
    public static final BigDecimal HIGH_VALUE = new BigDecimal("50000");
    public String suggest(String category, BigDecimal amount, String text) {
        String t = text == null ? "" : text.toLowerCase();
        if ("Unauthorized Transactions".equals(category) || t.contains("unauthori") || t.contains("fraud") || t.contains("not done by me")) return "CRITICAL";
        if (amount != null && amount.compareTo(HIGH_VALUE) >= 0) return "HIGH";
        if (t.contains("pending") || t.contains("debited") || t.contains("deducted") || (amount != null && amount.signum() > 0)) return "MEDIUM";
        return "LOW";
    }
    public int slaHours(String priority) {
        switch (priority) { case "CRITICAL": return 2; case "HIGH": return 8; case "MEDIUM": return 24; default: return 48; }
    }
}
