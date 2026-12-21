package org.drunkengoddessreflux.dgr.match;

import java.util.Objects;
import java.util.UUID;

/**
 * A cup belonging to a specific player in a DGR round.
 *
 * <p>AD-4.4 (revised per AD-4.5 Option C): each player has exactly three cups of
 * their own (not shared). Each cup has a random integer value 0-6 inclusive.
 * The three values belonging to the same player are distinct. Only the owner
 * may select their cup. The cup value is hidden before resolution
 * (server-side only).</p>
 */
public class Cup {

    private final int cupId;      // globally unique within the match
    private final UUID ownerId;   // player who owns this cup
    private final int value;      // 0-6
    private UUID selectedBy;      // null = not selected yet; the player who selected it

    public Cup(int cupId, UUID ownerId, int value) {
        if (cupId < 0) {
            throw new IllegalArgumentException("cupId cannot be negative");
        }
        if (ownerId == null) {
            throw new IllegalArgumentException("ownerId cannot be null");
        }
        if (value < 0 || value > 6) {
            throw new IllegalArgumentException("cup value must be 0-6 inclusive");
        }
        this.cupId = cupId;
        this.ownerId = ownerId;
        this.value = value;
        this.selectedBy = null;
    }

    public int getCupId() {
        return cupId;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    /**
     * @return the cup's value. Server-side only — do not expose to players.
     */
    public int getValue() {
        return value;
    }

    public UUID getSelectedBy() {
        return selectedBy;
    }

    public boolean isSelected() {
        return selectedBy != null;
    }

    public boolean isAvailable() {
        return selectedBy == null;
    }

    /**
     * Select this cup for a player.
     *
     * <p>Only the owner may select their own cup, and only once.</p>
     *
     * @return true if selected successfully, false if already selected or player is not the owner.
     */
    public synchronized boolean select(UUID playerId) {
        if (playerId == null) {
            throw new IllegalArgumentException("playerId cannot be null");
        }
        if (!ownerId.equals(playerId)) {
            return false;
        }
        if (selectedBy != null) {
            return false;
        }
        this.selectedBy = playerId;
        return true;
    }

    public synchronized void deselect() {
        this.selectedBy = null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cup)) {
            return false;
        }
        Cup cup = (Cup) o;
        return cupId == cup.cupId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(cupId);
    }

    @Override
    public String toString() {
        return "Cup{id=" + cupId + ", owner=" + ownerId + ", value=" + value + ", selectedBy=" + selectedBy + "}";
    }
}
