package org.drunkengoddessreflux.dgr.match;

import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.Collections;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for per-player cup integration (Milestone 3, revised per AD-4.5 Option C).
 * Pure Java — no Bukkit server required.
 *
 * <p>Covers AD-4.4 (revised): exactly three cups per player, values 0-6 distinct within
 * a player's set, only owner can select, one cup per player, release on leave.</p>
 */
class MatchCupTest {

    private Match newMatch() {
        return new Match("m-cup", new Random(123));
    }

    @Test
    void generateCupsCreatesThreeCupsPerPlayer() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        UUID bob = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.joinPlayer(bob, "Bob");
        match.startMatch(); // startMatch calls generateCups

        assertEquals(3, match.cupCountForPlayer(alice));
        assertEquals(3, match.cupCountForPlayer(bob));
        assertEquals(6, match.cupCount());
        assertEquals(0, match.countSelectedCups());
    }

    @Test
    void cupValuesDistinctWithinPlayer() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.startMatch();

        Set<Integer> values = match.getCupsForPlayer(alice).values().stream()
            .map(Cup::getValue)
            .collect(Collectors.toSet());
        assertEquals(3, values.size(), "three cups must have distinct values");
        for (int v : values) {
            assertTrue(v >= 0 && v <= 6, "value out of range: " + v);
        }
    }

    @Test
    void cupIdsAreGloballyUnique() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        UUID bob = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.joinPlayer(bob, "Bob");
        match.startMatch();

        Set<Integer> allIds = match.getCups().keySet();
        assertEquals(6, allIds.size());
        // No overlap between players' cup IDs
        Set<Integer> aliceIds = match.getCupsForPlayer(alice).keySet();
        Set<Integer> bobIds = match.getCupsForPlayer(bob).keySet();
        assertTrue(Collections.disjoint(aliceIds, bobIds));
    }

    @Test
    void selectCupOnlyOwner() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        UUID bob = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.joinPlayer(bob, "Bob");
        match.startMatch();

        Integer aliceCup0 = match.getCupsForPlayer(alice).keySet().iterator().next();
        Integer bobCup0 = match.getCupsForPlayer(bob).keySet().iterator().next();

        // Alice selects her own cup
        assertTrue(match.selectCup(alice, aliceCup0));
        // Bob cannot select Alice's cup
        assertFalse(match.selectCup(bob, aliceCup0));
    }

    @Test
    void oneCupPerPlayer() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.startMatch();

        Set<Integer> aliceCups = match.getCupsForPlayer(alice).keySet();
        Integer first = aliceCups.iterator().next();
        Integer second = null;
        for (Integer id : aliceCups) {
            if (!id.equals(first)) {
                second = id;
                break;
            }
        }

        assertTrue(match.selectCup(alice, first));
        // Alice cannot select a second cup
        assertFalse(match.selectCup(alice, second));
        assertEquals(1, match.countSelectedCups());
        assertEquals(1, match.selectedCupCountForPlayer(alice));
    }

    @Test
    void selectCupRejectsUnknownPlayer() {
        Match match = newMatch();
        match.startMatch(); // but no players, so no cups
        assertFalse(match.selectCup(UUID.randomUUID(), 0));
    }

    @Test
    void selectCupRejectsEliminatedPlayer() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.startMatch();

        // Select a cup first (while active)
        Set<Integer> aliceCups = match.getCupsForPlayer(alice).keySet();
        assertFalse(aliceCups.isEmpty());
        Integer firstCup = aliceCups.iterator().next();
        assertTrue(match.selectCup(alice, firstCup));

        // Now eliminate
        match.addIntoxication(alice, 200);
        assertTrue(match.getPlayer(alice).isEliminated());

        // Eliminated player cannot select another cup
        Integer anotherCup = null;
        for (Integer id : aliceCups) {
            if (!id.equals(firstCup)) {
                anotherCup = id;
                break;
            }
        }
        if (anotherCup != null) {
            assertFalse(match.selectCup(alice, anotherCup));
        }
        // Cannot re-select same cup
        assertFalse(match.selectCup(alice, firstCup));
    }

    @Test
    void selectCupRejectsUnknownOrOtherPlayerCup() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        UUID bob = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.joinPlayer(bob, "Bob");
        match.startMatch();

        assertFalse(match.selectCup(alice, 999)); // unknown cup
        // Alice tries to select Bob's cup
        Set<Integer> bobCups = match.getCupsForPlayer(bob).keySet();
        if (!bobCups.isEmpty()) {
            assertFalse(match.selectCup(alice, bobCups.iterator().next()));
        }
    }

    @Test
    void deselectCupFreesIt() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.startMatch();

        Set<Integer> aliceCups = match.getCupsForPlayer(alice).keySet();
        Integer cupId = aliceCups.iterator().next();
        assertTrue(match.selectCup(alice, cupId));
        assertEquals(1, match.countSelectedCups());

        assertTrue(match.deselectCup(alice));
        assertEquals(0, match.countSelectedCups());
        assertNull(match.getPlayer(alice).getSelectedCupId());
        assertEquals(PlayerState.ACTIVE, match.getPlayer(alice).getState());
    }

    @Test
    void leavePlayerRemovesCups() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.startMatch();

        assertEquals(3, match.cupCountForPlayer(alice));
        assertEquals(3, match.cupCount());

        match.leavePlayer(alice);
        assertEquals(0, match.cupCountForPlayer(alice));
        assertEquals(0, match.cupCount());
    }

    @Test
    void generateCupsClearsSelections() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.startMatch();

        Set<Integer> aliceCups = match.getCupsForPlayer(alice).keySet();
        Integer cupId = aliceCups.iterator().next();
        match.selectCup(alice, cupId);
        assertEquals(1, match.countSelectedCups());

        match.generateCups();
        assertEquals(0, match.countSelectedCups());
        assertNull(match.getPlayer(alice).getSelectedCupId());
        assertEquals(3, match.cupCountForPlayer(alice));
    }

    // Helper removed; test verifies cupCount == 0 directly.
    // (anyAliceCupId removed — not needed after asserting cupCount == 0)
}
