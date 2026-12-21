# Model Routing — OpenCode Multi-Agent Architecture

**Project:** Drunken Goddess Reflux (DGR) Minecraft PaperMC Plugin  
**Based on:** docs/autonomy/ENVIRONMENT_AUDIT.md, OPENCODE_CAPABILITIES.md  
**CLI version:** opencode v2.6.6  
**Date:** 2026-12-21  

---

## 1. Verified model availability

`opencode models` lists models across providers. Observed (non-exhaustive):

| Provider | Example models |
|----------|----------------|
| nvidia/nvidia | nemotron-3.5-super-vl-120b-a12b (current), nemotron-3.5-lightning-30b-a3b, nemotron-3-ultra-550b-a55b |
| nvidia/poolside | laguna-xs-2.1 |
| nvidia/qwen | qwen4-35b-a3b |
| nvidia/stepfun-ai | step-5-preview |
| nvidia/thinkingmachines | inkling-2-mini, inkling-2-small |
| nvidia/z-ai | glm-5.3-flash |
| opencode/* | nemotron-3.5-super-vl-free, nemotron-3.5-lightning-free, deepseek-v4.1-flash-free, flint-v1.1-free, etc. |

**Current model:** `nvidia/nvidia/nemotron-3.5-super-vl-120b-a12b` (the model serving this session).

**Not verified:** Provider authentication for non-GitHub models. `opencode auth` confirms GitHub only; nvidia/opencode provider auth status not checked. Model routing must not assume provider credentials exist.

---

## 2. Model-routing policy

Route by task requirement, using verified-available models only. Do not hardcode unavailable model IDs. Avoid expensive models for simple repetitive tasks.

| Task | Desired model characteristics | Suggested routing |
|------|------------------------------|-------------------|
| Research | Strong reasoning, source analysis, citation | High-reasoning model (e.g., nemotron-3.5-super-vl-120b-a12b or qwen4-35b-a3b) |
| Architecture | Strong reasoning, system design | High-reasoning model |
| Coding | Reliable code generation, Java 21, PaperMC API | Reliable code-gen model (e.g., nemotron-3.5-lightning-30b-a3b) |
| QA | Debugging, test reasoning, invariant validation | Strong reasoning model |
| Review | Independent critical reasoning, assumption-challenging | High-reasoning model (different from Developer where possible) |
| Documentation | Good technical writing | Balanced model |
| Simple repetitive | Low cost, fast | Free/lightweight model (e.g., opencode/* free variants) |

---

## 3. Constraints

- Do not assume a provider is configured merely because OpenCode supports it.
- Do not hardcode unavailable model IDs.
- Verify provider auth before routing tasks to a specific provider model.
- If a model/provider is unavailable, fall back to the currently verified model (`nemotron-3.5-super-vl-120b-a12b`) and record the fallback.

---

## 4. Review needed

Re-run `opencode debug agents` (full output, not truncated) and verify per-provider model auth before finalizing this policy. Update this file when the full agent list and provider auth are confirmed.
