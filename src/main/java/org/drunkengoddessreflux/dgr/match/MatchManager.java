package org.drunkengoddessreflux.dgr.match;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry of active DGR matches. Server-authoritative.
 *
 * <p>Pure Java (no Bukkit dependency) for testability.</p>
 */
public class MatchManager {

    private final Map<String, Match> matches;

    public MatchManager() {
        this.matches = new ConcurrentHashMap<>();
    }

    /**
     * Create a new match, or return the existing one if the id is already used.
     */
    public Match createMatch(String matchId) {
        Match existing = matches.get(matchId);
        if (existing != null) {
            return existing;
        }
        Match match = new Match(matchId);
        matches.put(matchId, match);
        return match;
    }

    public Match getMatch(String matchId) {
        return matches.get(matchId);
    }

    public boolean removeMatch(String matchId) {
        return matches.remove(matchId) != null;
    }

    public Map<String, Match> getMatches() {
        return Collections.unmodifiableMap(matches);
    }

    public int getMatchCount() {
        return matches.size();
    }

    public boolean hasMatch(String matchId) {
        return matches.containsKey(matchId);
    }
}
