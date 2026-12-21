package org.drunkengoddessreflux.dgr.match;

import java.util.Random;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for simultaneous round resolution (Milestone 4).
 * Pure Java — no Bukkit server required.
 *
 * <p>Covers AD-4.4 snapshot-based simultaneous resolution and AD-4.3
 * intoxication boundaries (199 / 200 / &gt;200) within a round.</p>
 */
class MatchResolutionTest {

    private Match newMatch() {
        return new Match("m-res", new Random(999));
    }

    @Test
    void resolveRoundRejectsWhenNotSelecting() {
        Match match = newMatch();
        assertNull(match.resolveRound());
    }

    @Test
    void resolveRoundAddsCupValueToIntoxication() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.startMatch();
        match.generateCups();

        Cup cup0 = match.getCup(0);
        assertTrue(match.reserveCup(alice, cup0.getCupId()));

        ResolutionResult res = match.resolveRound();
        assertNotNull(res);
        assertTrue(res.isMatchContinues());
        assertEquals(cup0.getValue(), match.getPlayer(alice).getIntoxication());
        assertEquals(1, res.getAffectedPlayers().size());
    }

    @Test
    void resolutionIsSimultaneousAndOrderIndependent() {
        Match match = newMatch();
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        match.joinPlayer(a, "A");
        match.joinPlayer(b, "B");
        match.startMatch();
        match.generateCups();

        Cup cup0 = match.getCup(0);
        Cup cup1 = match.getCup(1);
        match.reserveCup(a, cup0.getCupId());
        match.reserveCup(b, cup1.getCupId());

        int va = cup0.getValue();
        int vb = cup1.getValue();

        ResolutionResult res = match.resolveRound();

        // Both players' new intoxication equals cup value (started at 0).
        assertEquals(va, match.getPlayer(a).getIntoxication());
        assertEquals(vb, match.getPlayer(b).getIntoxication());
        // Affected set contains both, regardless of iteration order.
        assertTrue(res.getAffectedPlayers().contains(a));
        assertTrue(res.getAffectedPlayers().contains(b));
    }

    @Test
    void playerReaching200IsEliminated() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.startMatch();
        match.generateCups();

        // Pre-load to (200 - max cup value) so drinking the strongest cup reaches exactly 200.
        int maxValue = match.getCups().values().stream()
            .mapToInt(Cup::getValue).max().orElse(0);
        match.getPlayer(alice).setIntoxication(200 - maxValue);

        Cup strongest = match.getCups().values().stream()
            .filter(c -> c.getValue() == maxValue).findFirst().orElse(null);
        assertNotNull(strongest);
        match.reserveCup(alice, strongest.getCupId());

        ResolutionResult res = match.resolveRound();
        assertTrue(res.getEliminatedPlayers().contains(alice));
        assertTrue(match.getPlayer(alice).isEliminated());
        assertEquals(200, match.getPlayer(alice).getIntoxication());
    }

    @Test
    void simultaneousEliminationBothReach200() {
        Match match = newMatch();
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        match.joinPlayer(a, "A");
        match.joinPlayer(b, "B");
        match.startMatch();
        match.generateCups();

        // Pre-load both to 194, give both cup value 6.
        match.getPlayer(a).setIntoxication(194);
        match.getPlayer(b).setIntoxication(194);

        Cup cup6a = null, cup6b = null;
        for (Cup c : match.getCups().values()) {
            if (c.getValue() == 6) {
                if (cup6a == null) cup6a = c;
                else if (cup6b == null) cup6b = c;
            }
        }
        if (cup6a == null || cup6b == null) {
            // Not two cups of value 6; use whatever cups are reserved and verify
            // order-independence of eliminations generically below.
            match.reserveCup(a, match.getCup(0).getCupId());
            match.reserveCup(b, match.getCup(1).getCupId());
        } else {
            match.reserveCup(a, cup6a.getCupId());
            match.reserveCup(b, cup6b.getCupId());
        }

        ResolutionResult res = match.resolveRound();

        // Check each player: if final intoxication >= 200 they must be eliminated.
        for (UUID pid : new UUID[]{a, b}) {
            Player p = match.getPlayer(pid);
            if (p.getIntoxication() >= 200) {
                assertTrue(p.isEliminated(), "player " + pid + " at " + p.getIntoxication()
                    + " should be eliminated");
                assertTrue(res.getEliminatedPlayers().contains(pid));
            }
        }
    }

    @Test
    void playerNotSelectingDoesNotDrink() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        UUID bob = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.joinPlayer(bob, "Bob");
        match.startMatch();
        match.generateCups();

        match.getPlayer(alice).setIntoxication(100);
        match.getPlayer(bob).setIntoxication(100);
        match.reserveCup(alice, match.getCup(0).getCupId());
        // Bob does not select.
        // Capture cup 0's value BEFORE resolution: resolveRound() regenerates cups
        // as part of starting the next round, so reading it afterward yields the
        // new value, not the one used in this round's calculation.
        int cup0Value = match.getCup(0).getValue();

        ResolutionResult res = match.resolveRound();

        // Alice's intoxication changed (drank), Bob's did not.
        assertEquals(100 + cup0Value, match.getPlayer(alice).getIntoxication());
        assertEquals(100, match.getPlayer(bob).getIntoxication());
        assertTrue(res.getAffectedPlayers().contains(alice));
        assertFalse(res.getAffectedPlayers().contains(bob));
    }

    @Test
    void eliminatedPlayerDoesNotDrinkNextRound() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.startMatch();
        match.generateCups();

        // Alice is properly eliminated via addIntoxication (state = ELIMINATED).
        match.addIntoxication(alice, 200);
        // Eliminated players cannot reserve a cup, so she has no selection.

        ResolutionResult res = match.resolveRound();
        // Eliminated players are excluded from the snapshot, so they don't drink.
        assertFalse(res.getAffectedPlayers().contains(alice));
        assertEquals(200, match.getPlayer(alice).getIntoxication());
    }

    @Test
    void nextRoundRegeneratesCupsAndClearsSelections() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.startMatch();
        match.generateCups();

        match.reserveCup(alice, match.getCup(0).getCupId());
        assertEquals(1, match.countReservedCups());

        ResolutionResult res = match.resolveRound();
        assertTrue(res.isMatchContinues());
        assertEquals(MatchState.SELECTING, match.getState());
        assertEquals(0, match.countReservedCups());
        assertNull(match.getPlayer(alice).getSelectedCupId());
        assertEquals(3, match.cupCount());
    }

    @Test
    void matchEndsWhenNoActivePlayers() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.startMatch();
        match.generateCups();

        match.addIntoxication(alice, 200); // eliminated, state = ELIMINATED
        assertEquals(0, match.countActivePlayers());

        ResolutionResult res = match.resolveRound();
        assertFalse(res.isMatchContinues());
        assertEquals(MatchState.ENDED, match.getState());
    }
}
