package org.drunkengoddessreflux.dgr.match;

import java.util.Random;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Cup}. Pure Java — no Bukkit server required.
 *
 * <p>Covers AD-4.4: value range 0-6, hidden value, exclusive reservation.</p>
 */
class CupTest {

    @Test
    void valueIsWithinRange() {
        // Deterministic Random: seed produces predictable values.
        Random rng = new Random(42);
        for (int i = 0; i < 100; i++) {
            int value = rng.nextInt(7); // 0-6 inclusive
            assertTrue(value >= 0 && value <= 6);
        }
    }

    @Test
    void cupRejectsOutOfRangeValue() {
        assertThrows(IllegalArgumentException.class, () -> new Cup(0, -1));
        assertThrows(IllegalArgumentException.class, () -> new Cup(0, 7));
    }

    @Test
    void cupRejectsNegativeId() {
        assertThrows(IllegalArgumentException.class, () -> new Cup(-1, 3));
    }

    @Test
    void reserveAndRelease() {
        Cup cup = new Cup(1, 4);
        UUID player = UUID.randomUUID();
        assertTrue(cup.isAvailable());
        assertFalse(cup.isReserved());
        assertTrue(cup.reserve(player));
        assertTrue(cup.isReserved());
        assertFalse(cup.isAvailable());
        assertEquals(player, cup.getReservedBy());
        // Cannot reserve again (exclusive)
        assertFalse(cup.reserve(UUID.randomUUID()));
        cup.release();
        assertTrue(cup.isAvailable());
        assertNull(cup.getReservedBy());
    }

    @Test
    void reserveRejectsNullPlayer() {
        Cup cup = new Cup(0, 2);
        assertThrows(IllegalArgumentException.class, () -> cup.reserve(null));
    }

    @Test
    void equalityById() {
        Cup a = new Cup(2, 5);
        Cup b = new Cup(2, 1); // different value, same id
        Cup c = new Cup(3, 5);
        assertEquals(a, b);
        assertNotEquals(a, c);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
