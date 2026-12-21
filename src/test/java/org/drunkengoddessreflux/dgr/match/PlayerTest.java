package org.drunkengoddessreflux.dgr.match;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Player}. Pure Java — no Bukkit server required.
 */
class PlayerTest {

    @Test
    void initialIntoxicationIsZero() {
        // AD-4.3: every player begins at intoxication 0
        Player p = new Player(UUID.randomUUID(), "Alice");
        assertEquals(0, p.getIntoxication());
        assertEquals(PlayerState.ACTIVE, p.getState());
        assertNull(p.getSelectedCupId());
        assertFalse(p.isEliminated());
        assertTrue(p.isActive());
    }

    @Test
    void addIntoxicationIncreasesValue() {
        Player p = new Player(UUID.randomUUID(), "Bob");
        p.addIntoxication(50);
        assertEquals(50, p.getIntoxication());
        assertFalse(p.isEliminated());
    }

    @Test
    void selectCupSetsState() {
        Player p = new Player(UUID.randomUUID(), "Carol");
        p.selectCup(2);
        assertEquals(Integer.valueOf(2), p.getSelectedCupId());
        assertEquals(PlayerState.SELECTED, p.getState());
        assertTrue(p.isSelected());
        assertFalse(p.isActive());
    }

    @Test
    void clearSelectionReturnsToActive() {
        Player p = new Player(UUID.randomUUID(), "Dan");
        p.selectCup(1);
        p.clearSelection();
        assertNull(p.getSelectedCupId());
        assertEquals(PlayerState.ACTIVE, p.getState());
    }

    @Test
    void setIntoxicationRejectsNegative() {
        Player p = new Player(UUID.randomUUID(), "Eve");
        assertThrows(IllegalArgumentException.class, () -> p.setIntoxication(-1));
        assertThrows(IllegalArgumentException.class, () -> p.addIntoxication(-5));
    }

    @Test
    void equalsByUuid() {
        UUID uuid = UUID.randomUUID();
        Player a = new Player(uuid, "A");
        Player b = new Player(uuid, "B");
        Player c = new Player(UUID.randomUUID(), "C");
        assertEquals(a, b);
        assertNotEquals(a, c);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
