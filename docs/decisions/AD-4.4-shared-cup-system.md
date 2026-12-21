# Decision AD-4.4 — Per-Player Cup System (RESOLVED via AD-4.5 Option C)

**Decision ID:** AD-4.4  
**Status:** Accepted (revised per AD-4.5 Option C, approved by user)  
**Context:** Original decision specified exactly three SHARED cups per round. AD-4.5 revealed this cannot hold when >3 eligible players exist. User selected Option C: each player has their own 3 cups, eliminating the shared-cup conflict.  
**Decision:**
- Each player has exactly THREE cups of their own (not shared).
- Each cup has a randomly generated integer value from 0 through 6, inclusive.
- The THREE values belonging to the same player must be DISTINCT (no duplicates within a player's set).
- Each cup can be selected/reserved by only its owner player.
- Each eligible player must select exactly ONE of their own 3 cups.
- Cup value is hidden before resolution (no reveal via scoreboard, GUI, lore, packets, or other unintended info).
- Selection lasts 15 seconds; cannot be changed after confirmation.
- On deadline expiry, server auto-selects one of the player's own cups.
- All drinking results resolve simultaneously in one logical server-side resolution using snapshot-based calculation:
  1. Snapshot state; 2. Calculate outcomes without mutating live state; 3. Commit results; 4. Process eliminations; 5. Evaluate victory; 6. Begin next round.
- Player processing order must never affect gameplay outcomes.
**Rationale:** Resolves AD-4.5 conflict by removing cup competition between players; each player's fate depends only on their own cup selection.
**Consequences:** No more shared cups; no more inter-player cup conflict; AD-4.5 is now RESOLVED (Option C).
