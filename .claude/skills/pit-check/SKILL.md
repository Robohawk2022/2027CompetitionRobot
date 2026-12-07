---
name: pit-check
description: Pre-event / pre-match software readiness check - build and tests, what is deployed (deploy gate), config and safety review of the code, preference drift, logging enabled, vendor/firmware/version notes, and a go/no-go checklist for the drive team. Use before a competition, before deploying at an event, when someone changed code in the pits, or when asked "are we ready?".
argument-hint: "[event | match | deploy]: default is a full check"
---

# Pit Check $ARGUMENTS

A competition-day gate. Be strict and fast: report **GO / NO-GO** with the specific blockers.
Never mark an item OK that you didn't verify; mark it `UNVERIFIED (needs robot)` instead.

## A. Code state (you verify these)

Run and report:
```bash
git status -sb && git log -1 --oneline && git fetch -q && git rev-list --left-right --count origin/main...HEAD
./gradlew build            # compiles and runs unit tests
```
| Check | NO-GO if |
|---|---|
| Branch / commit | not `main`, or ahead/behind `origin/main` (unreviewed or stale code) |
| Working tree | uncommitted changes (then it's a **pit deploy**: ask who reviewed it and why; the deploy gate records `-PpitReviewer` / `-PpitNote`) |
| Build + tests | fail |
| `Robot.java` data logging | `DataLogManager.start()`, `DriverStation.startDataLog`, `CommandLogger.enable()`, `DeployInfo.report()` missing |
| `PowerLog.start()/update()` | commented out: **flag it** (battery/brownout/CAN history is how brownouts get diagnosed; enable unless it's known to break on this controller) |
| Leftover debug | `verboseLogging = true`, `Logging/VerboseEnabled?` defaults on, `System.out.println` in loops, `TODO`/`FIXME` in code changed since the last event |

## B. Safety scan of what's in the repo (`grep`/read, don't assume)

- Every motor class sets a **current limit** (`CURRENT_LIMIT`/equivalent in `*HardwareRev|CTRE`).
- `Util.clampVolts` before every `applyVolts` (the pattern hook warns on missing ones).
- Soft limits / homing for every position mechanism; extension limits match the rules
  (`game/rulings.md`, `/rule-check`).
- Every command in every auto has a timeout; auto is wrapped with the AUTO time limit.
- Default auto exists and is safe (fallback).
- No hardcoded IPs/credentials; no stale CAN IDs (each ID unique; compare `RobotContainer` constants
  with the wiring/CAN ID table if the team keeps one in `claude-docs/`).

## C. Config drift (the usual cause of "it worked yesterday")

Preferences persist on the robot and **override the committed defaults**. If the sim/MCP or dashboard
is reachable, `list_preferences` and compare to the defaults in `Config.java`; list every difference
and ask whether each is intentional (tuning in progress) or stale. After a deliberate tuning change,
the committed default and the robot's saved value should agree.

## D. Deploy record

After any deploy, the dashboard shows `DeployInfo/Commit`, `DeployInfo/PitDeploy?`. Confirm the commit on the robot
equals the commit you reviewed, on **every robot** (competition and practice). A pit deploy of
unreviewed code must be reviewed on GitHub before the next event day ends.

## E. Needs a human at the robot (list, mark UNVERIFIED unless the user confirms each)

- [ ] Battery charged and tested; spare ready (resting ≥ 12.4 V)
- [ ] Radio configured for the event (`claude-docs/radio-guide.md`), robot connects, no CAN errors
- [ ] Firmware current and matching: motor controllers, PDP/PDH, radio, **SystemCore image**; vendor
      libraries match the deployed firmware (CTRE/REV)
- [ ] Swerve: modules zeroed, drive straight 10 ft, spin in place; gyro zeroed; vision sees tags
- [ ] Each mechanism homes and hits each preset; limits stop it; nothing binds
- [ ] E-stop / disable tested; controllers recognized in the right ports
- [ ] Auto selector shows the intended auto and a visible fallback
- [ ] Dashboard layout loads; `.wpilog` being written (and a USB stick present if the team uses one)
- [ ] Bumpers, wiring, battery strap, and anything flexed or loosened since the last match

## Report

```
GO / NO-GO: <verdict>
Blockers: <numbered, each with the evidence and the fix>
Warnings: <non-blocking>
Verified by me: <list>    UNVERIFIED (needs robot): <list>
```
If this is after pit changes, ask what changed and re-run only the affected sections plus A and D.
