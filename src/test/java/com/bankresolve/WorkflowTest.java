package com.bankresolve;
import static org.junit.jupiter.api.Assertions.*;
import com.bankresolve.service.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
public class WorkflowTest {
    private final ComplaintPriorityService p = new ComplaintPriorityService();
    @Test void unauthorizedIsCritical() { assertEquals("CRITICAL", p.suggest("Unauthorized Transactions", null, "")); }
    @Test void highValueIsHigh() { assertEquals("HIGH", p.suggest("UPI", new BigDecimal("60000"), "failed")); }
    @Test void generalIsLow() { assertEquals("LOW", p.suggest("Other", null, "need info")); }
    @Test void slaHours() { assertEquals(2, p.slaHours("CRITICAL")); assertEquals(48, p.slaHours("LOW")); }
    @Test void transitions() { assertTrue(StatusWorkflow.canTransition("OPEN", "ASSIGNED")); assertFalse(StatusWorkflow.canTransition("OPEN", "CLOSED")); assertTrue(StatusWorkflow.canTransition("RESOLVED", "REOPENED")); }
}
