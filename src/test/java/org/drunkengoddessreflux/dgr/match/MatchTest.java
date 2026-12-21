package org.drunkengoddessreflux.dgr.match;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Match}. Pure Java — no Bukkit server required.
 *
 * <p>Covers AD-4.3 intoxication boundaries (199 / 200 / &gt;200), simultaneous
 * elimination, spectator isolation, and match lifecycle.</p>
 */
class MatchTest {

    private UUID newUuid() {
        return UUID.randomUUID();
    }

    @Test
    void joinAndLeaveWhileWaiting() {
        Match match = new Match("m1");
        UUID alice = newUuid();
        assertTrue(match.joinPlayer(alice, "Alice"));
        assertTrue(match.hasPlayer(alice));
        assertEquals(1, match.getPlayerCount());
        assertTrue(match.leavePlayer(alice));
        assertFalse(match.hasPlayer(alice));
        assertEquals(0, match.getPlayerCount());
    }

    @Test
    void joinPlayerTracksCorrectly() {
        Match match = new Match("m1");
        UUID alice = newUuid();
        assertTrue(match.joinPlayer(alice, "Alice"));
        assertTrue(match.hasPlayer(alice));
        assertEquals(1, match.getPlayerCount());
        assertEquals("Alice", match.getPlayer(alice).getName());
        assertEquals(MatchState.WAITING, match.getState());
    }

    @Test
    void duplicateJoinRejected() {
        Match match = new Match("m1");
        UUID alice = newUuid();
        assertTrue(match.joinPlayer(alice, "Alice"));
        assertFalse(match.joinPlayer(alice, "Alice2"));
        assertEquals(1, match.getPlayerCount());
    }

    @Test
    void leaveWhileWaitingRemovesPlayer() {
        Match match = new Match("m1");
        UUID alice = newUuid();
        match.joinPlayer(alice, "Alice");
        assertTrue(match.leavePlayer(alice));
        assertFalse(match.hasPlayer(alice));
        assertEquals(0, match.getPlayerCount());
    }

    @Test
    void leaveUnknownPlayerRejected() {
        Match match = new Match("m1");
        assertFalse(match.leavePlayer(newUuid()));
    }

    @Test
    void startMatchTransitionsToSelecting() {
        Match match = new Match("m1");
        match.joinPlayer(newUuid(), "Alice");
        assertTrue(match.startMatch());
        assertEquals(MatchState.SELECTING, match.getState());
    }

    @Test
    void startMatchRejectsWhenNotWaiting() {
        Match match = new Match("m1");
        match.joinPlayer(newUuid(), "Alice");
        match.startMatch();
        assertFalse(match.startMatch()); // already SELECTING
    }

    @Test
    void startMatchRejectsWhenNoPlayers() {
        Match match = new Match("m1");
        assertFalse(match.startMatch());
    }

    @Test
    void intoxication199NotEliminated() {
        Match match = new Match("m1");
        UUID alice = newUuid();
        match.joinPlayer(alice, "Alice");
        assertFalse(match.addIntoxication(alice, 199));
        assertEquals(199, match.getPlayer(alice).getIntoxication());
        assertFalse(match.getPlayer(alice).isEliminated());
        assertEquals(PlayerState.ACTIVE, match.getPlayer(alice).getState());
    }

    @Test
    void intoxication200Eliminated() {
        Match match = new Match("m1");
        UUID alice = newUuid();
        match.joinPlayer(alice, "Alice");
        assertTrue(match.addIntoxication(alice, 200));
        assertEquals(200, match.getPlayer(alice).getIntoxication());
        assertTrue(match.getPlayer(alice).isEliminated());
        assertEquals(PlayerState.ELIMINATED, match.getPlayer(alice).getState());
    }

    @Test
    void intoxicationAbove200Eliminated() {
        Match match = new Match("m1");
        UUID alice = newUuid();
        match.joinPlayer(alice, "Alice");
        assertTrue(match.addIntoxication(alice, 250));
        assertEquals(250, match.getPlayer(alice).getIntoxication());
        assertTrue(match.getPlayer(alice).isEliminated());
    }

    @Test
    void simultaneousEliminationBothPlayers() {
        Match match = new Match("m1");
        UUID a = newUuid();
        UUID b = newUuid();
        match.joinPlayer(a, "A");
        match.joinPlayer(b, "B");
        match.addIntoxication(a, 199);
        match.addIntoxication(b, 199);

        // Both reach exactly 200 in the same round; order must not matter.
        boolean aElim = match.addIntoxication(a, 1);
        boolean bElim = match.addIntoxication(b, 1);

        assertTrue(aElim);
        assertTrue(bElim);
        assertTrue(match.getPlayer(a).isEliminated());
        assertTrue(match.getPlayer(b).isEliminated());
        assertEquals(2, match.countEliminatedPlayers());
        assertEquals(0, match.countActivePlayers());
    }

    @Test
    void eliminatedPlayerCannotGainMoreIntoxication() {
        Match match = new Match("m1");
        UUID alice = newUuid();
        match.joinPlayer(alice, "Alice");
        match.addIntoxication(alice, 200); // eliminated
        assertFalse(match.addIntoxication(alice, 50));
        assertEquals(200, match.getPlayer(alice).getIntoxication());
    }

    @Test
    void toSpectatorRequiresEliminated() {
        Match match = new Match("m1");
        UUID alice = newUuid();
        match.joinPlayer(alice, "Alice");
        assertFalse(match.toSpectator(alice)); // not eliminated yet
        match.addIntoxication(alice, 200);
        assertTrue(match.toSpectator(alice));
        assertEquals(PlayerState.SPECTATOR, match.getPlayer(alice).getState());
        assertTrue(match.getPlayer(alice).isEliminated());
    }

    @Test
    void leaveDuringResolvingTransitionsToSpectator() {
        Match match = new Match("m1");
        UUID alice = newUuid();
        match.joinPlayer(alice, "Alice");
        match.startMatch();
        match.setState(MatchState.RESOLVING);
        assertTrue(match.leavePlayer(alice));
        assertEquals(PlayerState.SPECTATOR, match.getPlayer(alice).getState());
        assertTrue(match.hasPlayer(alice)); // record preserved
    }

    @Test
    void countActiveAndEliminated() {
        Match match = new Match("m1");
        UUID a = newUuid();
        UUID b = newUuid();
        UUID c = newUuid();
        match.joinPlayer(a, "A");
        match.joinPlayer(b, "B");
        match.joinPlayer(c, "C");
        assertEquals(3, match.countActivePlayers());
        match.addIntoxication(a, 200);
        assertEquals(2, match.countActivePlayers());
        assertEquals(1, match.countEliminatedPlayers());
    }
}
