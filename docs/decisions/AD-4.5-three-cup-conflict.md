# Decision AD-4.5 — Three-Cup vs. Player-Count Conflict (UNRESOLVED)

**Decision ID:** AD-4.5  
**Status:** UNRESOLVED — awaiting explicit user approval  
**Context:** Three conditions cannot all hold simultaneously when match has >3 eligible players:
1. Exactly three shared cups.
2. Each cup reservable by one player only.
3. Every eligible player must select exactly one cup.  
**Prohibited workarounds (do not implement without approval):**
- Generate extra cups.
- Allow multiple players to reserve the same cup.
- Exclude players.
- Change the mandatory selection rule.
- Alter the three-cup rule.  
**Candidate alternatives (documented, NOT implemented):**
A. Cap eligible players at 3 per match (others wait/spectate).
B. Rotating subsets of 3 per round.
C. Sequential sub-rounds so all players eventually select.
D. Redefine "eligible" to limit to 3 (e.g., first 3 to join).  
**Rationale for leaving open:** Silent reinterpretation would violate accepted rules; the correct resolution is a product/design decision.  
**Action:** Continue implementing unrelated systems (Milestone 2 match core) while this remains open. Do not implement a cup-selection workaround without approval.
