package org.drunkengoddessreflux.dgr.match;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link MatchManager}. Pure Java — no Bukkit server required.
 */
class MatchManagerTest {

    @Test
    void createAndGetMatch() {
        MatchManager mgr = new MatchManager();
        Match m = mgr.createMatch("m1");
        assertNotNull(m);
        assertEquals("m1", mgr.getMatch("m1").getMatchId());
        assertEquals(1, mgr.getMatchCount());
        assertTrue(mgr.hasMatch("m1"));
    }

    @Test
    void duplicateCreateReturnsExisting() {
        MatchManager mgr = new MatchManager();
        Match m1 = mgr.createMatch("m1");
        Match m2 = mgr.createMatch("m1");
        assertSame(m1, m2);
        assertEquals(1, mgr.getMatchCount());
    }

    @Test
    void removeMatch() {
        MatchManager mgr = new MatchManager();
        mgr.createMatch("m1");
        assertTrue(mgr.removeMatch("m1"));
        assertFalse(mgr.hasMatch("m1"));
        assertEquals(0, mgr.getMatchCount());
        assertFalse(mgr.removeMatch("m1")); // already gone
    }

    @Test
    void getUnknownMatchReturnsNull() {
        MatchManager mgr = new MatchManager();
        assertNull(mgr.getMatch("nonexistent"));
    }
}
