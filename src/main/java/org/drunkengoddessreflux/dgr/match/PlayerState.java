package org.drunkengoddessreflux.dgr.match;

/**
 * Participation state of a player within a match.
 *
 * <ul>
 *   <li>{@link #ACTIVE} — eligible to select a cup and drink.</li>
 *   <li>{@link #SELECTED} — has reserved a cup; awaiting resolution.</li>
 *   <li>{@link #ELIMINATED} — reached intoxication threshold; out of the round.</li>
 *   <li>{@link #SPECTATOR} — eliminated and transitioned; cannot participate.</li>
 * </ul>
 */
public enum PlayerState {
    ACTIVE,
    SELECTED,
    ELIMINATED,
    SPECTATOR
}
