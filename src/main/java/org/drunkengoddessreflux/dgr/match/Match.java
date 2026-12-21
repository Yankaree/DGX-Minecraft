package org.drunkengoddessreflux.dgr.match;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/**
 * A single DGR match. Server-authoritative: all match state lives here.
 *
 * <p>Pure Java (no Bukkit dependency) for testability.</p>
 *
 * <p>AD-4.4 (revised per AD-4.5 Option C): each player has exactly three cups of
 * their own (not shared). Cup values are random integers 0-6; the three values
 * belonging to the same player are distinct. Each player selects exactly one of
 * their own cups. Resolution is snapshot-based and simultaneous; player
 * processing order never affects gameplay outcomes.</p>
 */
public class Match {

    /**
     * AD-4.3: elimination threshold is 200. Reaching or exceeding 200 causes
     * immediate elimination.
     */
    public static final int INTOXICATION_ELIMINATION_THRESHOLD = 200;

    /** AD-4.4: exactly three cups per player per round. */
    public static final int CUPS_PER_PLAYER = 3;
    public static final int CUP_VALUE_MIN = 0;
    public static final int CUP_VALUE_MAX = 6;

    private final String matchId;
    private final Map<UUID, Player> players;
    private final Map<Integer, Cup> cups;
    private MatchState state;
    private final Random random;
    private int nextCupId;

    public Match(String matchId) {
        this(matchId, new Random());
    }

    Match(String matchId, Random random) {
        this.matchId = matchId;
        this.random = random;
        this.players = new HashMap<>();
        this.cups = new HashMap<>();
        this.state = MatchState.WAITING;
        this.nextCupId = 0;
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
     * Generate three cups with distinct random integer values 0-6 for each
     * non-eliminated player. Clears any existing cups and selections.
     * Only allowed while WAITING or SELECTING (before resolution).
     */
    public synchronized void generateCups() {
        if (state == MatchState.RESOLVING || state == MatchState.ENDED) {
            return;
        }
        cups.clear();
        nextCupId = 0;
        for (Player p : players.values()) {
            if (p.isEliminated()) {
                continue; // eliminated players do not receive cups
            }
            // Three distinct values 0-6 for this player.
            Set<Integer> usedValues = new HashSet<>();
            while (usedValues.size() < CUPS_PER_PLAYER) {
                int value = CUP_VALUE_MIN + random.nextInt(CUP_VALUE_MAX - CUP_VALUE_MIN + 1);
                usedValues.add(value);
            }
            for (int value : usedValues) {
                cups.put(nextCupId++, new Cup(nextCupId - 1, p.getUuid(), value));
            }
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
     * Get the cups belonging to a specific player (cupId -> Cup).
     */
    public Map<Integer, Cup> getCupsForPlayer(UUID playerId) {
        Map<Integer, Cup> result = new HashMap<>();
        for (Map.Entry<Integer, Cup> entry : cups.entrySet()) {
            if (entry.getValue().getOwnerId().equals(playerId)) {
                result.put(entry.getKey(), entry.getValue());
            }
        }
        return Collections.unmodifiableMap(result);
    }

    /**
     * Count cups belonging to a specific player.
     */
    public int cupCountForPlayer(UUID playerId) {
        int count = 0;
        for (Cup c : cups.values()) {
            if (c.getOwnerId().equals(playerId)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Count cups selected by a specific player (0 or 1).
     */
    public int selectedCupCountForPlayer(UUID playerId) {
        int count = 0;
        for (Cup c : cups.values()) {
            if (c.getOwnerId().equals(playerId) && c.isSelected()) {
                count++;
            }
        }
        return count;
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
     * <p>During WAITING or SELECTING the player is removed from the record and
     * their cups are removed. During RESOLVING or ENDED the player is
     * transitioned to spectator instead of being removed, to preserve round
     * history.</p>
     *
     * @return true if the player was present and handled, false otherwise.
     */
    public synchronized boolean leavePlayer(UUID uuid) {
        Player player = players.get(uuid);
        if (player == null) {
            return false;
        }
        // Remove this player's cups
        cups.entrySet().removeIf(entry -> entry.getValue().getOwnerId().equals(uuid));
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
        generateCups();
        return true;
    }

    /**
     * Select one of the player's own cups.
     *
     * <p>Rules: the player must exist, not be eliminated, must not have already
     * selected a cup (one cup per player per round), and the cup must exist,
     * belong to this player, and not already be selected.</p>
     *
     * @return true if selected successfully, false otherwise.
     */
    public synchronized boolean selectCup(UUID playerId, int cupId) {
        Player player = players.get(playerId);
        if (player == null) {
            return false;
        }
        if (player.isEliminated()) {
            return false;
        }
        if (player.getSelectedCupId() != null) {
            return false; // already selected a cup
        }
        Cup cup = cups.get(cupId);
        if (cup == null) {
            return false;
        }
        if (!cup.getOwnerId().equals(playerId)) {
            return false; // can only select your own cup
        }
        if (!cup.isAvailable()) {
            return false; // already selected
        }
        if (!cup.select(playerId)) {
            return false;
        }
        player.selectCup(cupId);
        return true;
    }

    /**
     * Deselect a player's cup, returning them to ACTIVE.
     */
    public synchronized boolean deselectCup(UUID playerId) {
        Player player = players.get(playerId);
        if (player == null) {
            return false;
        }
        Integer cupId = player.getSelectedCupId();
        if (cupId == null) {
            return false;
        }
        Cup cup = cups.get(cupId);
        if (cup != null && cup.getSelectedBy() != null && cup.getSelectedBy().equals(playerId)) {
            cup.deselect();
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
     * Count cups that are currently selected.
     */
    public int countSelectedCups() {
        int count = 0;
        for (Cup c : cups.values()) {
            if (c.isSelected()) {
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

    // ========================================================================
    // Simultaneous snapshot-based round resolution (AD-4.4)
    // ========================================================================

    /**
     * Simultaneous round resolution (AD-4.4).
     *
     * <ol>
     *   <li>Snapshot relevant match and player state.</li>
     *   <li>Calculate all outcomes without mutating live state.</li>
     *   <li>Commit calculated results (intoxication + eliminations).</li>
     *   <li>Process eliminations.</li>
     *   <li>Evaluate victory conditions.</li>
     *   <li>Begin the next round if appropriate.</li>
     * </ol>
     *
     * <p>Player processing order never affects gameplay outcomes: every outcome
     * is derived from the snapshot before any live state is committed.</p>
     *
     * <p><b>Victory condition is unresolved</b> (placeholder returns {@code true}
     * whenever at least one active player remains).</p>
     *
     * @return the resolution result, or {@code null} if not in SELECTING state.
     */
    public synchronized ResolutionResult resolveRound() {
        if (state != MatchState.SELECTING) {
            return null;
        }

        // 1. Snapshot relevant match and player state.
        Map<UUID, Integer> snapshotIntoxication = new HashMap<>();
        Map<UUID, Integer> snapshotCupId = new HashMap<>();
        for (Player p : players.values()) {
            if (p.getState() == PlayerState.ACTIVE || p.getState() == PlayerState.SELECTED) {
                snapshotIntoxication.put(p.getUuid(), p.getIntoxication());
                snapshotCupId.put(p.getUuid(), p.getSelectedCupId());
            }
        }

        // 2. Calculate all outcomes without mutating live state.
        Map<UUID, Integer> newIntoxication = new HashMap<>();
        Set<UUID> toEliminate = new HashSet<>();
        Set<UUID> drinkingPlayers = new HashSet<>();
        for (Map.Entry<UUID, Integer> entry : snapshotIntoxication.entrySet()) {
            UUID pid = entry.getKey();
            int current = entry.getValue();
            int newVal = current;
            Integer cupId = snapshotCupId.get(pid);
            if (cupId != null) {
                Cup cup = cups.get(cupId);
                drinkingPlayers.add(pid);
                if (cup != null && cup.getOwnerId().equals(pid)) {
                    newVal = current + cup.getValue();
                }
            }
            newIntoxication.put(pid, newVal);
            if (newVal >= INTOXICATION_ELIMINATION_THRESHOLD) {
                toEliminate.add(pid);
            }
        }

        // 3. Commit calculated results (intoxication).
        for (Map.Entry<UUID, Integer> entry : newIntoxication.entrySet()) {
            players.get(entry.getKey()).setIntoxication(entry.getValue());
        }

        // 4. Process eliminations.
        for (UUID pid : toEliminate) {
            eliminatePlayer(pid);
        }

        // 5. Evaluate victory conditions (placeholder — unresolved).
        boolean continues = evaluateVictory();

        // 6. Begin the next round if appropriate.
        if (continues) {
            state = MatchState.SELECTING;
            generateCups();
        } else {
            state = MatchState.ENDED;
        }

        return new ResolutionResult(newIntoxication, toEliminate, drinkingPlayers, continues);
    }

    /**
     * Victory-condition evaluation.
     *
     * <p><b>Unresolved:</b> the victory condition for N-player multiplayer is not
     * yet specified. This placeholder returns {@code true} (match continues)
     * whenever at least one active player remains.</p>
     *
     * @return {@code true} if the match should continue to the next round.
     */
    protected boolean evaluateVictory() {
        return countActivePlayers() > 0;
    }
}
