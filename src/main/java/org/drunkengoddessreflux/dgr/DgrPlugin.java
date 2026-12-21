package org.drunkengoddessreflux.dgr;

import org.bukkit.plugin.java.JavaPlugin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main entry point for the Drunken Goddess Reflux PaperMC plugin.
 *
 * <p>Milestone 1 (Project Foundation): provides plugin initialization, logging,
 * and lifecycle hooks. Match, cup, and resolution systems are added in later
 * milestones and remain server-authoritative per Accepted Decision 4.2.</p>
 */
public class DgrPlugin extends JavaPlugin {

    public static final String PLUGIN_NAME = "DGR";

    private static DgrPlugin instance;
    private Logger logger;

    @Override
    public void onEnable() {
        instance = this;
        this.logger = LoggerFactory.getLogger("DGR");
        saveDefaultConfig();
        logger.info("{} enabled (version {})", PLUGIN_NAME, getDescription().getVersion());
    }

    @Override
    public void onDisable() {
        logger.info("{} disabled", PLUGIN_NAME);
        instance = null;
    }

    public static DgrPlugin getInstance() {
        return instance;
    }

    public Logger getPluginLogger() {
        return logger;
    }
}
