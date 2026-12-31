# 2026-12-31: Guardrail hooks (protected paths, more pattern checks)

## Summary
From the guardrail review: the "never modify" list was honor-system and the pattern hook checked few rules.

## Files changed
- `.claude/hooks/protect-paths.sh` + `.claude/settings.json` (new PreToolUse Edit|Write hook): blocks `vendordeps/`, `.wpilib/`,
  `WPILib-License.md`, `LimelightHelpers.java`, `TunerConstants.java` (exit 2). Override for the 2027 upgrade or a Tuner X
  regeneration: start the session with `ALLOW_PROTECTED_EDIT=1`.
- `.claude/hooks/check-frc-patterns.sh`: new warnings for nonzero kI, `verboseLogging = true`, `kNoPersistParameters`, and a
  `*HardwareRev/CTRE` class with no current limit. Still warn-only.

## Testing done
Ran both hooks by hand on synthetic inputs: blocked TunerConstants and vendordeps, allowed Config, override worked; a bad file
tripped all four new warnings and a good file none. Ran the pattern hook over all existing Java: only warning is
`verboseLogging = true` in six swerve/vision files (SwerveOrbit/Teleop/ToHeading/ToPose commands, LimelightSubsystem,
SwerveSubsystem). **Not tested live:** hooks load at session start, so the PreToolUse hook has not yet fired inside Claude Code.

## Not done
- JDK 25 changes to CI/devcontainer/verify.sh: deferred to the 2027 upgrade branch. `main` builds on JDK 17 and Gradle 8.11 and
  would break on 25. The checklist covers it.
- Shell writes (`sed -i`, redirects) still bypass the Edit/Write hooks.
- The six `verboseLogging = true` files are swerve/vision (ask-first areas); flip to false in a PR you approve.

## Notes for next session
Confirm the PreToolUse hook blocks a TunerConstants edit in a fresh session.
