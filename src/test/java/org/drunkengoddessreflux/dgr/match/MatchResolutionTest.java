package org.drunkengoddessreflux.dgr.match;

import java.util.Random;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for simultaneous round resolution (Milestone 4, revised per AD-4.5 Option C).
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
        match.startMatch(); // generates 3 cups for alice

        Set<Integer> aliceCupIds = match.getCupsForPlayer(alice).keySet();
        Integer cupId = aliceCupIds.iterator().next();
        int cupValue = match.getCup(cupId).getValue();

        assertTrue(match.selectCup(alice, cupId));

        ResolutionResult res = match.resolveRound();
        assertNotNull(res);
        assertTrue(res.isMatchContinues());
        assertEquals(cupValue, match.getPlayer(alice).getIntoxication());
        assertTrue(res.getAffectedPlayers().contains(alice));
    }

    @Test
    void resolutionIsSimultaneousAndOrderIndependent() {
        Match match = newMatch();
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        match.joinPlayer(a, "A");
        match.joinPlayer(b, "B");
        match.startMatch();

        Integer cupA = match.getCupsForPlayer(a).keySet().iterator().next();
        Integer cupB = match.getCupsForPlayer(b).keySet().iterator().next();
        int va = match.getCup(cupA).getValue();
        int vb = match.getCup(cupB).getValue();

        match.selectCup(a, cupA);
        match.selectCup(b, cupB);

        ResolutionResult res = match.resolveRound();

        assertEquals(va, match.getPlayer(a).getIntoxication());
        assertEquals(vb, match.getPlayer(b).getIntoxication());
        assertTrue(res.getAffectedPlayers().contains(a));
        assertTrue(res.getAffectedPlayers().contains(b));
    }

    @Test
    void playerReaching200IsEliminated() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.startMatch();

        int maxValue = match.getCupsForPlayer(alice).values().stream()
            .mapToInt(Cup::getValue).max().orElse(0);
        match.getPlayer(alice).setIntoxication(200 - maxValue);

        Integer strongestCup = match.getCupsForPlayer(alice).entrySet().stream()
            .filter(e -> e.getValue().getValue() == maxValue)
            .map(Map.Entry::getKey)
            .findFirst().orElse(null);
        assertNotNull(strongestCup);
        match.selectCup(alice, strongestCup);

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

        match.getPlayer(a).setIntoxication(194);
        match.getPlayer(b).setIntoxication(194);

        // Select strongest cup for each
        selectStrongest(match, a);
        selectStrongest(match, b);

        ResolutionResult res = match.resolveRound();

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

        match.getPlayer(alice).setIntoxication(100);
        match.getPlayer(bob).setIntoxication(100);

        Integer aliceCup = match.getCupsForPlayer(alice).keySet().iterator().next();
        int cupValue = match.getCup(aliceCup).getValue();
        match.selectCup(alice, aliceCup);
        // Bob does not select.

        ResolutionResult res = match.resolveRound();

        assertEquals(100 + cupValue, match.getPlayer(alice).getIntoxication());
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

        match.addIntoxication(alice, 200); // properly eliminated, no cups generated

        ResolutionResult res = match.resolveRound();
        assertFalse(res.getAffectedPlayers().contains(alice));
        assertEquals(200, match.getPlayer(alice).getIntoxication());
    }

    @Test
    void nextRoundRegeneratesCupsAndClearsSelections() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.startMatch();

        Integer cupId = match.getCupsForPlayer(alice).keySet().iterator().next();
        match.selectCup(alice, cupId);
        assertEquals(1, match.countSelectedCups());

        ResolutionResult res = match.resolveRound();
        assertTrue(res.isMatchContinues());
        assertEquals(MatchState.SELECTING, match.getState());
        assertEquals(0, match.countSelectedCups());
        assertNull(match.getPlayer(alice).getSelectedCupId());
        assertEquals(3, match.cupCountForPlayer(alice));
    }

    @Test
    void matchEndsWhenNoActivePlayers() {
        Match match = newMatch();
        UUID alice = UUID.randomUUID();
        match.joinPlayer(alice, "Alice");
        match.startMatch();

        match.addIntoxication(alice, 200);
        assertEquals(0, match.countActivePlayers());

        ResolutionResult res = match.resolveRound();
        assertFalse(res.isMatchContinues());
        assertEquals(MatchState.ENDED, match.getState());
    }

    // Helper to select the strongest cup for a player
    private void selectStrongest(Match match, UUID playerId) {
        Integer strongest = match.getCupsForPlayer(playerId).entrySet().stream()
            .max(java.util.Comparator.comparingInt(e -> e.getValue().getValue()))
            .map(Map.Entry::getKey)
            .orElse(null);
        if (strongest != null) {
            match.selectCup(playerId, strongest);
        }
    }
}
