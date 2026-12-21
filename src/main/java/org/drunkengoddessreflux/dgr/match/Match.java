package org.drunkengoddessreflux.dgr.match;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * A single DGR match. Server-authoritative: all match state lives here.
 *
 * <p>Pure Java (no Bukkit dependency) for testability.</p>
 *
 * <p>Milestone 2 covers player registration, states, lifecycle, join/leave.
 * Milestone 3 adds cup generation/reservation (AD-4.4). The three-cup vs.
 * player-count conflict (AD-4.5) remains unresolved; this implementation
 * enforces exactly three cups with exclusive reservation, and behaves
 * correctly when the number of eligible players is &lt;= 3. The &gt; 3 player
 * case is intentionally not worked around without explicit approval.</p>
 */
public class Match {

    /**
     * AD-4.3: elimination threshold is 200. Reaching or exceeding 200 causes
     * immediate elimination.
     */
    public static final int INTOXICATION_ELIMINATION_THRESHOLD = 200;

    /** AD-4.4: exactly three shared cups per round. */
    public static final int CUP_COUNT = 3;
    public static final int CUP_VALUE_MIN = 0;
    public static final int CUP_VALUE_MAX = 6;

    private final String matchId;
    private final Map<UUID, Player> players;
    private final Map<Integer, Cup> cups;
    private MatchState state;
    private final Random random;

    public Match(String matchId) {
        this(matchId, new Random());
    }

    /**
     * Package-private constructor allowing deterministic {@link Random}
     * injection for tests.
     */
    Match(String matchId, Random random) {
        this.matchId = matchId;
        this.random = random;
        this.players = new HashMap<>();
        this.cups = new HashMap<>();
        this.state = MatchState.WAITING;
    }

    public String getMatchId() {
        return matchId;
    }

    public MatchState getState() {
        return state;
    }

    public int getPlayerCount() {
        return players.size();
    }

    public Map<UUID, Player> getPlayers() {
        return Collections.unmodifiableMap(players);
    }

    public Player getPlayer(UUID uuid) {
        return players.get(uuid);
    }

    public boolean hasPlayer(UUID uuid) {
        return players.containsKey(uuid);
    }

    /**
     * Generate three cups with random integer values 0-6 inclusive.
     * Only allowed while WAITING or SELECTING (before resolution).
     * Clears any existing cups and reservations.
     */
    public synchronized void generateCups() {
        if (state == MatchState.RESOLVING || state == MatchState.ENDED) {
            return;
        }
        cups.clear();
        for (int i = 0; i < CUP_COUNT; i++) {
            int value = CUP_VALUE_MIN + random.nextInt(CUP_VALUE_MAX - CUP_VALUE_MIN + 1);
            cups.put(i, new Cup(i, value));
        }
        // Release all player reservations when cups are regenerated
        for (Player p : players.values()) {
            p.clearSelection();
        }
    }

    public Map<Integer, Cup> getCups() {
        return Collections.unmodifiableMap(cups);
    }

    public Cup getCup(int cupId) {
        return cups.get(cupId);
    }

    public boolean hasCup(int cupId) {
        return cups.containsKey(cupId);
    }

    public int cupCount() {
        return cups.size();
    }

    /**
     * Add a player to the match. Only allowed while {@link MatchState#WAITING}.
     *
     * @return true if the player was added, false if the match is not WAITING
     *         or the player is already present.
     */
    public synchronized boolean joinPlayer(UUID uuid, String name) {
        if (state != MatchState.WAITING) {
            return false;
        }
        if (players.containsKey(uuid)) {
            return false;
        }
        players.put(uuid, new Player(uuid, name));
        return true;
    }

    /**
     * Remove a player from the match.
     *
     * <p>During WAITING or SELECTING the player is removed from the record.
     * During RESOLVING or ENDED the player is transitioned to spectator instead
     * of being removed, to preserve round history. Any cup reserved by the
     * player is released.</p>
     *
     * @return true if the player was present and handled, false otherwise.
     */
    public synchronized boolean leavePlayer(UUID uuid) {
        Player player = players.get(uuid);
        if (player == null) {
            return false;
        }
        // Release any cup this player reserved
        Integer cupId = player.getSelectedCupId();
        if (cupId != null) {
            Cup cup = cups.get(cupId);
            if (cup != null && cup.getReservedBy() != null && cup.getReservedBy().equals(uuid)) {
                cup.release();
            }
        }
        if (state == MatchState.RESOLVING || state == MatchState.ENDED) {
            player.setState(PlayerState.SPECTATOR);
            return true;
        }
        players.remove(uuid);
        return true;
    }

    /**
     * Start the match. Transitions {@link MatchState#WAITING} ->
     * {@link MatchState#SELECTING}. Requires at least one player.
     *
     * @return true if started, false if not WAITING or no players.
     */
    public synchronized boolean startMatch() {
        if (state != MatchState.WAITING) {
            return false;
        }
        if (players.isEmpty()) {
            return false;
        }
        state = MatchState.SELECTING;
        return true;
    }

    /**
     * Reserve a cup for a player.
     *
     * <p>Rules: the player must exist, not be eliminated, and not already have
     * reserved a cup (one cup per player per round, AD-4.4). The cup must
     * exist and be available (exclusive reservation, AD-4.4).</p>
     *
     * @return true if reserved successfully, false otherwise.
     */
    public synchronized boolean reserveCup(UUID playerId, int cupId) {
        Player player = players.get(playerId);
        if (player == null) {
            return false;
        }
        if (player.isEliminated()) {
            return false;
        }
        if (player.getSelectedCupId() != null) {
            return false; // already reserved a cup
        }
        Cup cup = cups.get(cupId);
        if (cup == null || !cup.isAvailable()) {
            return false;
        }
        if (!cup.reserve(playerId)) {
            return false;
        }
        player.selectCup(cupId);
        return true;
    }

    /**
     * Release a player's cup reservation, returning them to ACTIVE.
     */
    public synchronized boolean releaseCup(UUID playerId) {
        Player player = players.get(playerId);
        if (player == null) {
            return false;
        }
        Integer cupId = player.getSelectedCupId();
        if (cupId == null) {
            return false;
        }
        Cup cup = cups.get(cupId);
        if (cup != null && cup.getReservedBy() != null && cup.getReservedBy().equals(playerId)) {
            cup.release();
        }
        player.clearSelection();
        return true;
    }

    /**
     * Apply intoxication to a player.
     *
     * @return true if the player was eliminated by this change
     *         (intoxication &gt;= 200), false otherwise.
     */
    public synchronized boolean addIntoxication(UUID uuid, int amount) {
        Player player = players.get(uuid);
        if (player == null) {
            return false;
        }
        if (player.isEliminated()) {
            return false;
        }
        player.addIntoxication(amount);
        if (player.getIntoxication() >= INTOXICATION_ELIMINATION_THRESHOLD) {
            eliminatePlayer(uuid);
            return true;
        }
        return false;
    }

    /**
     * Eliminate a player and mark them as {@link PlayerState#ELIMINATED}.
     */
    public synchronized boolean eliminatePlayer(UUID uuid) {
        Player player = players.get(uuid);
        if (player == null) {
            return false;
        }
        if (player.getState() == PlayerState.ELIMINATED
                || player.getState() == PlayerState.SPECTATOR) {
            return false;
        }
        player.setState(PlayerState.ELIMINATED);
        return true;
    }

    /**
     * Transition an eliminated player to spectator (cannot participate).
     */
    public synchronized boolean toSpectator(UUID uuid) {
        Player player = players.get(uuid);
        if (player == null) {
            return false;
        }
        if (player.getState() != PlayerState.ELIMINATED) {
            return false;
        }
        player.setState(PlayerState.SPECTATOR);
        return true;
    }

    /**
     * Count players who are ACTIVE or SELECTED (i.e., not eliminated/spectator).
     */
    public int countActivePlayers() {
        int count = 0;
        for (Player p : players.values()) {
            if (p.getState() == PlayerState.ACTIVE || p.getState() == PlayerState.SELECTED) {
                count++;
            }
        }
        return count;
    }

    /**
     * Count players who are ELIMINATED or SPECTATOR.
     */
    public int countEliminatedPlayers() {
        int count = 0;
        for (Player p : players.values()) {
            if (p.getState() == PlayerState.ELIMINATED || p.getState() == PlayerState.SPECTATOR) {
                count++;
            }
        }
        return count;
    }

    /**
     * Count cups that are currently reserved.
     */
    public int countReservedCups() {
        int count = 0;
        for (Cup c : cups.values()) {
            if (c.isReserved()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Count cups that are still available.
     */
    public int countAvailableCups() {
        int count = 0;
        for (Cup c : cups.values()) {
            if (c.isAvailable()) {
                count++;
            }
        }
        return count;
    }

    public void setState(MatchState state) {
        this.state = state;
    }

    @Override
    public String toString() {
        return "Match{id='" + matchId + "', state=" + state
                + ", players=" + players.size() + ", cups=" + cups.size() + "}";
    }
}
