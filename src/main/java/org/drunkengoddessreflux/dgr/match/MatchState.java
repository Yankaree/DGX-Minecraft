package org.drunkengoddessreflux.dgr.match;

/**
 * Lifecycle state of a DGR match.
 *
 * <ul>
 *   <li>{@link #WAITING} — players are joining; no gameplay yet.</li>
 *   <li>{@link #SELECTING} — cup selection phase (15-second deadline).</li>
 *   <li>{@link #RESOLVING} — simultaneous snapshot-based resolution in progress.</li>
 *   <li>{@link #ENDED} — match is over (victory condition evaluated).</li>
 * </ul>
 */
public enum MatchState {
    WAITING,
    SELECTING,
    RESOLVING,
    ENDED
}
