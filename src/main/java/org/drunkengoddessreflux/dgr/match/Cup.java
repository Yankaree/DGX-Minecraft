package org.drunkengoddessreflux.dgr.match;

import java.util.Objects;
import java.util.UUID;

/**
 * A shared cup in a DGR round.
 *
 * <p>AD-4.4: exactly three cups per round; each has a random integer value 0-6,
 * inclusive; each cup reservable by one player only; value hidden before
 * resolution (not exposed to clients via scoreboard, GUI, lore, packets, or
 * other unintended information).</p>
 *
 * <p>{@link #getValue()} is server-side only and is used during snapshot-based
 * resolution. It must not be exposed to players.</p>
 */
public class Cup {

    private final int cupId;
    private final int value; // 0-6, hidden until resolution
    private UUID reservedBy; // null = available

    public Cup(int cupId, int value) {
        if (cupId < 0) {
            throw new IllegalArgumentException("cupId cannot be negative");
        }
        if (value < 0 || value > 6) {
            throw new IllegalArgumentException("cup value must be 0-6 inclusive");
        }
        this.cupId = cupId;
        this.value = value;
        this.reservedBy = null;
    }

    public int getCupId() {
        return cupId;
    }

    /**
     * @return the cup's value. Server-side only — do not expose to players.
     */
    public int getValue() {
        return value;
    }

    public UUID getReservedBy() {
        return reservedBy;
    }

    public boolean isReserved() {
        return reservedBy != null;
    }

    public boolean isAvailable() {
        return reservedBy == null;
    }

    /**
     * Reserve this cup for a player.
     *
     * @return true if reserved successfully, false if already reserved.
     */
    public synchronized boolean reserve(UUID playerId) {
        if (playerId == null) {
            throw new IllegalArgumentException("playerId cannot be null");
        }
        if (reservedBy != null) {
            return false;
        }
        this.reservedBy = playerId;
        return true;
    }

    public synchronized void release() {
        this.reservedBy = null;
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
        return "Cup{id=" + cupId + ", value=" + value + ", reservedBy=" + reservedBy + "}";
    }
}
