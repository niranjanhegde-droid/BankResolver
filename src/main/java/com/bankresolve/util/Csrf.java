package com.bankresolve.util;
import jakarta.servlet.http.*;
import java.security.SecureRandom;
import java.util.Base64;
public final class Csrf {
    private Csrf() {}
    public static String token(HttpSession s) {
        String t = (String) s.getAttribute("csrf");
        if (t == null) { byte[] b = new byte[24]; new SecureRandom().nextBytes(b); t = Base64.getUrlEncoder().withoutPadding().encodeToString(b); s.setAttribute("csrf", t); }
        return t;
    }
    public static boolean valid(HttpServletRequest r) {
        HttpSession s = r.getSession(false); String p = r.getParameter("csrf");
        return s != null && p != null && p.equals(s.getAttribute("csrf"));
    }
}
