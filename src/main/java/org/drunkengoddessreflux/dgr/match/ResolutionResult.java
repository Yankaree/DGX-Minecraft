package org.drunkengoddessreflux.dgr.match;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Outcome of a single simultaneous round resolution.
 *
 * <p>All values are computed from a snapshot before any live state is mutated
 * (AD-4.4 snapshot-based calculation).</p>
 */
public class ResolutionResult {

    private final Map<UUID, Integer> finalIntoxication; // player -> new intoxication
    private final Set<UUID> eliminatedPlayers;
    private final Set<UUID> drinkingPlayers; // players who selected a cup this round
    private final boolean matchContinues;

    public ResolutionResult(Map<UUID, Integer> finalIntoxication,
                            Set<UUID> eliminatedPlayers,
                            Set<UUID> drinkingPlayers,
                            boolean matchContinues) {
        this.finalIntoxication = Collections.unmodifiableMap(
            new HashMap<>(finalIntoxication));
        this.eliminatedPlayers = Collections.unmodifiableSet(
            new HashSet<>(eliminatedPlayers));
        this.drinkingPlayers = Collections.unmodifiableSet(
            new HashSet<>(drinkingPlayers));
        this.matchContinues = matchContinues;
    }

    /**
     * @return unmodifiable map of player -> intoxication after this round.
     */
    public Map<UUID, Integer> getFinalIntoxication() {
        return finalIntoxication;
    }

    /**
     * @return unmodifiable set of players eliminated by this round.
     */
    public Set<UUID> getEliminatedPlayers() {
        return eliminatedPlayers;
    }

    /**
     * @return whether the match continues to the next round.
     */
    public boolean isMatchContinues() {
        return matchContinues;
    }

    /**
     * @return unmodifiable set of players who selected a cup and drank this round
     *         (i.e., whose intoxication was based on a cup value).
     */
    public Set<UUID> getAffectedPlayers() {
        return drinkingPlayers;
    }

    @Override
    public String toString() {
        return "ResolutionResult{eliminated=" + eliminatedPlayers.size()
                + ", continues=" + matchContinues + "}";
    }
}
