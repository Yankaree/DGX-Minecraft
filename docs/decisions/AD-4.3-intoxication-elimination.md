# Decision AD-4.3 — Intoxication & Elimination

**Decision ID:** AD-4.3  
**Status:** Accepted (from master directive)  
**Context:** Multiplayer Minecraft adaptation needs an intoxication model and elimination rule.  
**Decision:**
- Every player begins at intoxication 0.
- Elimination threshold = 200.
- Reaching or exceeding 200 causes immediate elimination.
- Scoreboard displays each active player's intoxication.
- Eliminated players transition to spectator mode.
- Spectators cannot participate in active gameplay.
**Rationale:** Provides a clear, server-authoritative elimination condition suitable for multiplayer; differs from the original game's per-duel cap + lives model (an explicit adaptation).
**Consequences:** Original per-duel intoxication cap and Candle/lives system are not ported as-is; they remain research items for possible future adaptation.
