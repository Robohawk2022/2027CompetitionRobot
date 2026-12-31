# 2026-12-31: Review roles (controls/power, Java systems, AI/perception)

## Summary
Added three read-only agents on branch `feat/roles-agents` from the guardrail review:
`controls-power-reviewer` (safety veto), `java-systems-reviewer`, `ai-perception-engineer`. `frc-reviewer` is unchanged.
Agents have no Bash tool on purpose (read-only is enforced, not promised); the caller passes the changed file list.

## Files changed
`.claude/agents/{controls-power-reviewer,java-systems-reviewer,ai-perception-engineer}.md`, `CLAUDE.md` (review roles table).

## Testing done
Docs/config only; nothing built. **Not yet run on real code.**

## Open issues / notes for next session
- Acceptance test: run all three on `dryrun/practice-arm`; they should find different problems (controls should reproduce the
  dry run's four blockers). If the findings overlap heavily, merge the roles back into `frc-reviewer`.
- Not included (separate PR if approved): blocking hook for never-touch paths, extra pattern-hook greps (kI, smartCurrentLimit,
  verboseLogging), JDK 25 changes to CI/devcontainer.
- AI role has no code to review until kickoff; its first real job is the feasibility table after `/game-analysis`. Team-side AI (strategy, match review, scouting) stays in this same agent (decided 2026-12-31).
- frc-networktables MCP still failing to connect.
