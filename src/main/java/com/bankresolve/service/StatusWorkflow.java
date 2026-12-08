package com.bankresolve.service;
import java.util.*;
public final class StatusWorkflow {
    private static final Map<String, Set<String>> NEXT = new HashMap<>();
    static {
        NEXT.put("OPEN", Set.of("ASSIGNED", "ESCALATED"));
        NEXT.put("ASSIGNED", Set.of("IN_PROGRESS", "ESCALATED"));
        NEXT.put("IN_PROGRESS", Set.of("WAITING_FOR_CUSTOMER", "ESCALATED", "RESOLVED"));
        NEXT.put("WAITING_FOR_CUSTOMER", Set.of("IN_PROGRESS", "ESCALATED"));
        NEXT.put("ESCALATED", Set.of("IN_PROGRESS", "RESOLVED"));
        NEXT.put("RESOLVED", Set.of("CLOSED", "REOPENED"));
        NEXT.put("REOPENED", Set.of("ASSIGNED", "IN_PROGRESS", "ESCALATED"));
        NEXT.put("CLOSED", Set.of());
    }
    private StatusWorkflow() {}
    public static boolean canTransition(String from, String to) { return NEXT.getOrDefault(from, Set.of()).contains(to); }
}
