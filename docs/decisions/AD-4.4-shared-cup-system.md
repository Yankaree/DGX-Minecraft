# Decision AD-4.4 — Shared Cup System

**Decision ID:** AD-4.4  
**Status:** Accepted (from master directive)  
**Context:** Each round needs a shared cup mechanism adapted from the original 3-glass duel.  
**Decision:**
- Each round contains exactly THREE shared cups.
- Each cup has a randomly generated integer value from 0 through 6, inclusive.
- Each cup can be reserved by only one player.
- Cup value is hidden before resolution (no reveal via scoreboard, GUI, lore, packets, or other unintended info).
- Each eligible player must select exactly one cup.
- Selection lasts 15 seconds; cannot be changed after confirmation.
- On deadline expiry, server auto-selects an available cup for unselected eligible players.
- All drinking results resolve simultaneously in one logical server-side resolution using snapshot-based calculation:
  1. Snapshot state; 2. Calculate outcomes without mutating live state; 3. Commit results; 4. Process eliminations; 5. Evaluate victory; 6. Begin next round.
- Player processing order must never affect gameplay outcomes.
**Rationale:** Faithfully adapts the 3-glass mystery-cup mechanic while keeping all state server-authoritative and hidden.
**Consequences:** Interacts with unresolved AD-4.5 (three-cup vs. player-count) when >3 eligible players exist.
