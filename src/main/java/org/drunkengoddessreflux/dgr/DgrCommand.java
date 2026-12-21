package org.drunkengoddessreflux.dgr;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.drunkengoddessreflux.dgr.match.Match;
import org.drunkengoddessreflux.dgr.match.MatchManager;
import org.drunkengoddessreflux.dgr.match.MatchState;

/**
 * Command entry point for DGR matches.
 *
 * <ul>
 *   <li>{@code /dgr join} — join the current match</li>
 *   <li>{@code /dgr leave} — leave the current match</li>
 *   <li>{@code /dgr start} — start the match (operators only)</li>
 *   <li>{@code /dgr status} — show match status</li>
 *   <li>{@code /dgr cup &lt;id&gt;} — select one of your own cups</li>
 * </ul>
 *
 * <p>All gameplay state is server-authoritative (Accepted Decision 4.2); the
 * command layer only translates player input into match operations.</p>
 */
public class DgrCommand implements CommandExecutor, TabCompleter, Listener {

    private final DgrPlugin plugin;

    public DgrCommand(DgrPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        player.setScoreboard(plugin.getScoreboardManager().getScoreboard());
        event.setJoinMessage(ChatColor.GRAY + player.getName() + " joined the server.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "DGR commands must be run by a player.");
            return true;
        }
        Player player = (Player) sender;
        MatchManager manager = plugin.getMatchManager();
        String matchId = plugin.getCurrentMatchId();
        Match match = manager.getMatch(matchId);

        if (args.length == 0) {
            sender.sendMessage(ChatColor.YELLOW + "DGR usage: /dgr join|leave|start|status|cup <id>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "join":
                return handleJoin(player, manager, matchId, match);
            case "leave":
                return handleLeave(player, manager, match);
            case "start":
                return handleStart(player, manager, matchId, match);
            case "status":
                return handleStatus(sender, match);
            case "cup":
                return handleCup(player, match, args);
            default:
                sender.sendMessage(ChatColor.YELLOW + "DGR usage: /dgr join|leave|start|status|cup <id>");
                return true;
        }
    }

    private boolean handleJoin(Player player, MatchManager manager, String matchId, Match match) {
        if (match == null) {
            match = manager.createMatch(matchId);
            plugin.setCurrentMatch(match);
        }
        if (match.hasPlayer(player.getUniqueId())) {
            player.sendMessage(ChatColor.YELLOW + "You are already in the match.");
            return true;
        }
        if (match.joinPlayer(player.getUniqueId(), player.getName())) {
            player.sendMessage(ChatColor.GREEN + "Joined the DGR match.");
            plugin.getScoreboardManager().refresh(match);
        } else {
            player.sendMessage(ChatColor.RED + "Could not join the match (it may already be in progress).");
        }
        return true;
    }

    private boolean handleLeave(Player player, MatchManager manager, Match match) {
        if (match == null || !match.hasPlayer(player.getUniqueId())) {
            player.sendMessage(ChatColor.YELLOW + "You are not in a match.");
            return true;
        }
        match.leavePlayer(player.getUniqueId());
        player.sendMessage(ChatColor.GREEN + "Left the DGR match.");
        plugin.getScoreboardManager().refresh(match);
        return true;
    }

    private boolean handleStart(Player player, MatchManager manager, String matchId, Match match) {
        if (!player.isOp()) {
            player.sendMessage(ChatColor.RED + "Only operators can start a match.");
            return true;
        }
        if (match == null) {
            match = manager.createMatch(matchId);
            plugin.setCurrentMatch(match);
        }
        if (match.getState() != MatchState.WAITING) {
            player.sendMessage(ChatColor.RED + "The match is not in the waiting state.");
            return true;
        }
        if (match.getPlayerCount() < 1) {
            player.sendMessage(ChatColor.RED + "Need at least one player to start.");
            return true;
        }
        if (match.startMatch()) {
            // startMatch() already generates cups for all players.
            player.sendMessage(ChatColor.GREEN + "Match started. Select a cup with /dgr cup <id>.");
            plugin.getScoreboardManager().refresh(match);
        } else {
            player.sendMessage(ChatColor.RED + "Could not start the match.");
        }
        return true;
    }

    private boolean handleStatus(CommandSender sender, Match match) {
        if (match == null) {
            sender.sendMessage(ChatColor.YELLOW + "No active DGR match.");
            return true;
        }
        sender.sendMessage(ChatColor.GOLD + "=== DGR Match ===");
        sender.sendMessage(ChatColor.GRAY + "State: " + match.getState());
        sender.sendMessage(ChatColor.GRAY + "Players: " + match.getPlayerCount());
        sender.sendMessage(ChatColor.GRAY + "Active: " + match.countActivePlayers());
        sender.sendMessage(ChatColor.GRAY + "Eliminated: " + match.countEliminatedPlayers());
        sender.sendMessage(ChatColor.GRAY + "Cups: " + match.cupCount());
        return true;
    }

    private boolean handleCup(Player player, Match match, String[] args) {
        if (match == null) {
            player.sendMessage(ChatColor.YELLOW + "No active DGR match.");
            return true;
        }
        if (match.getState() != MatchState.SELECTING) {
            player.sendMessage(ChatColor.RED + "Cup selection is not open.");
            return true;
        }
        if (args.length < 2) {
            player.sendMessage(ChatColor.YELLOW + "Usage: /dgr cup <id> (select one of your own cups)");
            return true;
        }
        int cupId;
        try {
            cupId = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            player.sendMessage(ChatColor.RED + "Invalid cup id.");
            return true;
        }
        if (match.selectCup(player.getUniqueId(), cupId)) {
            player.sendMessage(ChatColor.GREEN + "Selected cup " + cupId + ".");
            plugin.getScoreboardManager().refresh(match);
        } else {
            player.sendMessage(ChatColor.RED + "Could not select cup " + cupId
                    + " (not your cup, already selected, or invalid).");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            completions.add("join");
            completions.add("leave");
            completions.add("start");
            completions.add("status");
            completions.add("cup");
        } else if (args.length == 2 && "cup".equalsIgnoreCase(args[0]) && sender instanceof Player) {
            MatchManager manager = plugin.getMatchManager();
            String matchId = plugin.getCurrentMatchId();
            Match match = manager.getMatch(matchId);
            if (match != null) {
                for (Integer cupId : match.getCupsForPlayer(((Player) sender).getUniqueId()).keySet()) {
                    completions.add(String.valueOf(cupId));
                }
            }
        }
        return completions;
    }
}
