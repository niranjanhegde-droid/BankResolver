package com.bankresolve;
import static org.junit.jupiter.api.Assertions.*;
import com.bankresolve.service.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
public class SlaPriorityTest {
    private final ComplaintPriorityService p = new ComplaintPriorityService();
    @Test void thresholdIsInclusive() { assertEquals("HIGH", p.suggest("NEFT", new BigDecimal("50000"), "transfer issue")); }
    @Test void belowThresholdWithAmountIsMedium() { assertEquals("MEDIUM", p.suggest("UPI", new BigDecimal("1200"), "payment failed")); }
    @Test void fraudKeywordIsCritical() { assertEquals("CRITICAL", p.suggest("UPI", null, "This looks like FRAUD")); }
    @Test void pendingTextIsMedium() { assertEquals("MEDIUM", p.suggest("Other", null, "money pending since monday")); }
    @Test void nullTextIsSafe() { assertEquals("LOW", p.suggest("Other", null, null)); }
    @Test void slaHoursMatchDemoValues() { assertEquals(8, p.slaHours("HIGH")); assertEquals(24, p.slaHours("MEDIUM")); }
    @Test void closedHasNoTransitions() { for (String s : new String[]{"OPEN", "ASSIGNED", "IN_PROGRESS", "RESOLVED", "ESCALATED"}) assertFalse(StatusWorkflow.canTransition("CLOSED", s)); }
    @Test void cannotSkipSteps() { assertFalse(StatusWorkflow.canTransition("OPEN", "RESOLVED")); assertFalse(StatusWorkflow.canTransition("ASSIGNED", "CLOSED")); }
    @Test void happyPath() { assertTrue(StatusWorkflow.canTransition("ASSIGNED", "IN_PROGRESS")); assertTrue(StatusWorkflow.canTransition("IN_PROGRESS", "RESOLVED")); assertTrue(StatusWorkflow.canTransition("RESOLVED", "CLOSED")); }
    @Test void unknownStatusRejected() { assertFalse(StatusWorkflow.canTransition("NOPE", "OPEN")); }
}
