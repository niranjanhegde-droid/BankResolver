package com.bankresolve;
import static org.junit.jupiter.api.Assertions.*;
import com.bankresolve.util.TokenUtil;
import org.junit.jupiter.api.Test;
public class TokenUtilTest {
    @Test void tokensAreUniqueAndLong() { assertNotEquals(TokenUtil.newToken(), TokenUtil.newToken()); assertTrue(TokenUtil.newToken().length() >= 40); }
    @Test void hashIsDeterministic64Hex() { String h = TokenUtil.sha256("abc"); assertEquals(h, TokenUtil.sha256("abc")); assertEquals(64, h.length()); assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", h); }
}
