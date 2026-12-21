package org.drunkengoddessreflux.dgr.match;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A single DGR match. Server-authoritative: all match state lives here.
 *
 * <p>Pure Java (no Bukkit dependency) for testability.</p>
 *
 * <p>Milestone 2 covers player registration, states, lifecycle, join/leave.
 * Cup selection/resolution (Milestone 3) is intentionally not implemented here
 * while AD-4.5 (three-cup vs player-count) remains unresolved.</p>
 */
public class Match {

    /**
     * AD-4.3: elimination threshold is 200. Reaching or exceeding 200 causes
     * immediate elimination.
     */
    public static final int INTOXICATION_ELIMINATION_THRESHOLD = 200;

    private final String matchId;
    private final Map<UUID, Player> players;
    private MatchState state;

    public Match(String matchId) {
        this.matchId = matchId;
        this.players = new HashMap<>();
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
     * of being removed, to preserve round history.</p>
     *
     * @return true if the player was present and handled, false otherwise.
     */
    public synchronized boolean leavePlayer(UUID uuid) {
        Player player = players.get(uuid);
        if (player == null) {
            return false;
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

    public void setState(MatchState state) {
        this.state = state;
    }

    @Override
    public String toString() {
        return "Match{id='" + matchId + "', state=" + state + ", players=" + players.size() + "}";
    }
}
