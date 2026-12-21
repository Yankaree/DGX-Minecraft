package org.drunkengoddessreflux.dgr;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.drunkengoddessreflux.dgr.match.Match;
import org.drunkengoddessreflux.dgr.match.MatchManager;

/**
 * Main entry point for the Drunken Goddess Reflux PaperMC plugin.
 *
 * <p>Milestone 1–5: plugin initialization, logging, lifecycle, match core,
 * shared cups, simultaneous resolution, and multiplayer presentation
 * (scoreboard + commands). All gameplay state is server-authoritative per
 * Accepted Decision 4.2.</p>
 */
public class DgrPlugin extends JavaPlugin implements Listener {

    public static final String PLUGIN_NAME = "DGR";

    private static DgrPlugin instance;
    private Logger logger;

    private MatchManager matchManager;
    private ScoreboardManager scoreboardManager;
    private String currentMatchId = "default";

    @Override
    public void onEnable() {
        instance = this;
        this.logger = LoggerFactory.getLogger("DGR");
        saveDefaultConfig();

        // Match core (Milestones 2–4).
        this.matchManager = new MatchManager();
        Match match = matchManager.createMatch(currentMatchId);

        // Multiplayer presentation (Milestone 5).
        this.scoreboardManager = new ScoreboardManager(this);
        this.scoreboardManager.setup();

        // Register /dgr command and events.
        getCommand("dgr").setExecutor(new DgrCommand(this));
        getServer().getPluginManager().registerEvents(new DgrCommand(this), this);
        getServer().getPluginManager().registerEvents(this, this);

        logger.info("{} enabled (version {})", PLUGIN_NAME, getDescription().getVersion());
    }

    @Override
    public void onDisable() {
        logger.info("{} disabled", PLUGIN_NAME);
        instance = null;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        player.setScoreboard(scoreboardManager.getScoreboard());
        event.setJoinMessage(ChatColor.GRAY + player.getName() + " joined the server.");
    }

    public static DgrPlugin getInstance() {
        return instance;
    }

    public Logger getPluginLogger() {
        return logger;
    }

    public MatchManager getMatchManager() {
        return matchManager;
    }

    public ScoreboardManager getScoreboardManager() {
        return scoreboardManager;
    }

    public String getCurrentMatchId() {
        return currentMatchId;
    }

    public void setCurrentMatch(Match match) {
        this.currentMatchId = match.getMatchId();
    }
}
