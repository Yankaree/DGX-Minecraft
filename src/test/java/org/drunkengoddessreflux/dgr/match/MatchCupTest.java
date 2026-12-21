package org.drunkengoddessreflux.dgr.match;

import java.util.Random;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Additional unit tests for {@link Match} cup integration (Milestone 3).
 * Pure Java — no Bukkit server required.
 *
 * <p>Covers AD-4.4: exactly three cups, values 0-6, exclusive reservation,
 * one cup per player, release on leave.</p>
 */
class MatchCupTest {

    private Match newMatch() {
        return new Match("m-cup", new Random(123));
    }

    @Test
    void generateCupsCreatesExactlyThree() {
        Match match = newMatch();
        match.joinPlayer(UUID.randomUUID(), "Alice");
        match.generateCups();
        assertEquals(3, match.cupCount());
        assertEquals(3, match.getCups().size());
        assertEquals(0, match.countReservedCups());
        assertEquals(3, match.countAvailableCups());
    }

    @Test
    void cupValuesAreWithinRange() {
        Match match = newMatch();
        match.joinPlayer(UUID.randomUUID(), "Alice");
        match.generateCups();
        for (Cup c : match.getCups().values()) {
            assertTrue(c.getValue() >= 0 && c.getValue() <= 6,
                "cup " + c.getCupId() + " value=" + c.getValue());
        }
    }

    @Test
    void cupIdsAreZeroOneTwo() {
        Match match = newMatch();
        match.joinPlayer(UUID.randomUUID(), "Alice");
        match.generateCups();
        assertTrue(match.hasCup(0));
        assertTrue(match.hasCup(1));
        assertTrue(match.hasCup(2));
        assertFalse(match.hasCup(3));
    }

    @Test
    void reserveCupExclusive() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        UUID bob = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.joinPlayer(bob, "Bob");
        match.generateCups();

        assertTrue(match.reserveCup(alice, 0));
        // Same cup cannot be reserved by another player
        assertFalse(match.reserveCup(bob, 0));
        // Bob can reserve a different cup
        assertTrue(match.reserveCup(bob, 1));
        assertEquals(2, match.countReservedCups());
        assertEquals(1, match.countAvailableCups());
    }

    @Test
    void oneCupPerPlayer() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.generateCups();

        assertTrue(match.reserveCup(alice, 0));
        // Alice cannot reserve a second cup
        assertFalse(match.reserveCup(alice, 1));
        assertEquals(1, match.countReservedCups());
    }

    @Test
    void reserveCupRejectsUnknownPlayer() {
        Match match = newMatch();
        match.generateCups();
        assertFalse(match.reserveCup(UUID.randomUUID(), 0));
    }

    @Test
    void reserveCupRejectsEliminatedPlayer() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.generateCups();
        match.addIntoxication(alice, 200); // eliminated
        assertFalse(match.reserveCup(alice, 0));
    }

    @Test
    void reserveCupRejectsUnknownOrUnavailableCup() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.generateCups();
        assertFalse(match.reserveCup(alice, 99)); // unknown cup
        match.reserveCup(alice, 0);
        // Another player can't take cup 0
        UUID bob = UUID.randomUUID();
        match.joinPlayer(bob, "Bob");
        assertFalse(match.reserveCup(bob, 0));
    }

    @Test
    void releaseCupFreesIt() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.generateCups();
        match.reserveCup(alice, 0);
        assertEquals(1, match.countReservedCups());

        assertTrue(match.releaseCup(alice));
        assertEquals(0, match.countReservedCups());
        assertEquals(3, match.countAvailableCups());
        assertNull(match.getPlayer(alice).getSelectedCupId());
        assertEquals(PlayerState.ACTIVE, match.getPlayer(alice).getState());
    }

    @Test
    void leavePlayerReleasesCup() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.generateCups();
        match.reserveCup(alice, 0);
        assertEquals(1, match.countReservedCups());

        match.leavePlayer(alice);
        assertEquals(0, match.countReservedCups());
        assertEquals(3, match.countAvailableCups());
    }

    @Test
    void generateCupsClearsReservations() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.generateCups();
        match.reserveCup(alice, 0);
        assertEquals(1, match.countReservedCups());

        match.generateCups();
        assertEquals(0, match.countReservedCups());
        assertNull(match.getPlayer(alice).getSelectedCupId());
    }

    @Test
    void cupValueHiddenButServerAccessible() {
        Match match = newMatch();
        match.joinPlayer(UUID.randomUUID(), "Alice");
        match.generateCups();
        // The server can read values (used at resolution), but they are
        // not exposed to players through this API beyond getValue() which
        // is server-side only.
        for (Cup c : match.getCups().values()) {
            int v = c.getValue();
            assertTrue(v >= 0 && v <= 6);
        }
    }
}
