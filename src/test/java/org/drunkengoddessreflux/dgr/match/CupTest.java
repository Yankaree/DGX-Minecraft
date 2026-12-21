package org.drunkengoddessreflux.dgr.match;

import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Cup} (per-player ownership). Pure Java — no Bukkit server required.
 *
 * <p>Covers AD-4.4 (revised per AD-4.5 Option C): value range 0-6, only owner can select,
 * select once only.</p>
 */
class CupTest {

    @Test
    void cupRejectsOutOfRangeValue() {
        assertThrows(IllegalArgumentException.class, () -> new Cup(0, UUID.randomUUID(), -1));
        assertThrows(IllegalArgumentException.class, () -> new Cup(0, UUID.randomUUID(), 7));
    }

    @Test
    void cupRejectsNegativeId() {
        assertThrows(IllegalArgumentException.class, () -> new Cup(-1, UUID.randomUUID(), 3));
    }

    @Test
    void cupRejectsNullOwner() {
        assertThrows(IllegalArgumentException.class, () -> new Cup(0, null, 3));
    }

    @Test
    void selectAndDeselect() {
        Cup cup = new Cup(1, UUID.randomUUID(), 4);
        UUID owner = cup.getOwnerId();
        UUID other = UUID.randomUUID();

        assertTrue(cup.isAvailable());
        assertFalse(cup.isSelected());

        // Non-owner cannot select
        assertFalse(cup.select(other));
        assertTrue(cup.isAvailable());

        // Owner selects
        assertTrue(cup.select(owner));
        assertTrue(cup.isSelected());
        assertFalse(cup.isAvailable());
        assertEquals(owner, cup.getSelectedBy());

        // Cannot select again
        assertFalse(cup.select(owner));

        cup.deselect();
        assertTrue(cup.isAvailable());
        assertNull(cup.getSelectedBy());
    }

    @Test
    void selectRejectsNullPlayer() {
        Cup cup = new Cup(0, UUID.randomUUID(), 2);
        assertThrows(IllegalArgumentException.class, () -> cup.select(null));
    }

    @Test
    void equalityById() {
        UUID owner = UUID.randomUUID();
        Cup a = new Cup(2, owner, 5);
        Cup b = new Cup(2, owner, 1); // different value, same id
        Cup c = new Cup(3, owner, 5);
        assertEquals(a, b);
        assertNotEquals(a, c);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
