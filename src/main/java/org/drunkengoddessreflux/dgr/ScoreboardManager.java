package org.drunkengoddessreflux.dgr;

import org.bukkit.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.DisplaySlot;

import org.drunkengoddessreflux.dgr.match.Match;
import org.drunkengoddessreflux.dgr.match.Player;

/**
 * Manages the in-game scoreboard that displays DGR match status and each
 * active player's intoxication (Accepted Decision 4.3).
 *
 * <p>Pure Bukkit/Paper API — no match logic lives here. The match state is read
 * from {@link MatchManager} / {@link Match} at display time.</p>
 */
public class ScoreboardManager {

    private final DgrPlugin plugin;
    private Scoreboard scoreboard;
    private Objective objective;

    public ScoreboardManager(DgrPlugin plugin) {
        this.plugin = plugin;
    }

    public void setup() {
        this.scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        this.objective = scoreboard.registerNewObjective("dgr-intoxication", "dummy",
            ChatColor.GOLD + "Drunken Goddess Reflux");
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);
    }

    public void refresh(Match match) {
        if (scoreboard == null || objective == null) {
            return;
        }
        // Clear previous entries so the scoreboard reflects current state.
        scoreboard.getEntries().forEach(scoreboard::resetScores);

        // Match status line.
        objective.getScore(ChatColor.GRAY + "Status: " + match.getState()).setScore(100);

        // Elimination threshold line.
        objective.getScore(ChatColor.GRAY + "Eliminate at: " + Match.INTOXICATION_ELIMINATION_THRESHOLD)
            .setScore(99);

        // Player intoxication lines (scoreboard scores are integers).
        int rank = 98;
        for (Player p : match.getPlayers().values()) {
            if (p.isEliminated()) {
                continue; // spectators are not shown on the active scoreboard
            }
            String entry = ChatColor.WHITE + p.getName();
            objective.getScore(entry).setScore(p.getIntoxication());
            rank--;
            if (rank < 1) {
                break; // scoreboard sidebar has limited lines
            }
        }
    }

    public Scoreboard getScoreboard() {
        return scoreboard;
    }

    public void clear() {
        if (scoreboard != null) {
            scoreboard.getEntries().forEach(scoreboard::resetScores);
        }
    }
}
