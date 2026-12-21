package org.drunkengoddessreflux.dgr.match;

import java.util.Objects;
import java.util.UUID;

/**
 * Represents a participant in a DGR match.
 *
 * <p>Pure Java (no Bukkit dependency) so it can be unit tested in isolation.
 * All intoxication and state mutations happen here; the server is authoritative.</p>
 */
public class Player {

    private final UUID uuid;
    private final String name;
    private int intoxication;
    private PlayerState state;
    private Integer selectedCupId; // null = no cup selected yet

    public Player(UUID uuid, String name) {
        this.uuid = Objects.requireNonNull(uuid, "uuid");
        this.name = Objects.requireNonNull(name, "name");
        // AD-4.3: every player begins at intoxication 0
        this.intoxication = 0;
        this.state = PlayerState.ACTIVE;
        this.selectedCupId = null;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public int getIntoxication() {
        return intoxication;
    }

    public PlayerState getState() {
        return state;
    }

    public Integer getSelectedCupId() {
        return selectedCupId;
    }

    public void setIntoxication(int intoxication) {
        if (intoxication < 0) {
            throw new IllegalArgumentException("intoxication cannot be negative");
        }
        this.intoxication = intoxication;
    }

    public void addIntoxication(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("amount cannot be negative");
        }
        this.intoxication += amount;
    }

    public void setState(PlayerState state) {
        this.state = Objects.requireNonNull(state, "state");
    }

    public void selectCup(int cupId) {
        this.selectedCupId = cupId;
        this.state = PlayerState.SELECTED;
    }

    public void clearSelection() {
        this.selectedCupId = null;
        this.state = PlayerState.ACTIVE;
    }

    public boolean isEliminated() {
        return state == PlayerState.ELIMINATED || state == PlayerState.SPECTATOR;
    }

    public boolean isActive() {
        return state == PlayerState.ACTIVE;
    }

    public boolean isSelected() {
        return state == PlayerState.SELECTED;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Player)) {
            return false;
        }
        Player player = (Player) o;
        return uuid.equals(player.uuid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uuid);
    }

    @Override
    public String toString() {
        return "Player{name='" + name + "', intoxication=" + intoxication + ", state=" + state + "}";
    }
}
