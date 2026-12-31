# Open Items

Living tracker for everything still to do. **Update it in every session**: tick items off (move to Done with the date),
add new ones, keep it short. Do not delete it. Owner is `Kevin` unless noted. Last updated: 2026-12-31.

Legend: `[ ]` open · `[x]` done · **(you)** needs the user's hands or approval · **(rules)** can't be checked until the manual is in `game/`.

---

## 1. Before kickoff (Saturday, January 9, 2027)

### Pull requests and branches
- [x] **PR #14** merged 2026-12-31: controls/power, Java systems, AI/perception review agents.
  - [ ] Acceptance test: run all three agents on `dryrun/practice-arm`. Controls should reproduce the four blockers from the
        dry run; the others should find different things. If findings overlap heavily, fold back into `frc-reviewer`.
- [x] **PR #15** merged 2026-12-31: protected-path hook + extra pattern checks.
  - [ ] Now that it is merged, in a fresh session confirm an edit to `TunerConstants.java` is blocked (hook not yet seen firing live).
- [ ] **PR #16** (open): `/new-subsystem` fixes, `frc-patterns` alignment, REV SPARK template, dry-run log + index lines. Merge **(you)**.
- [ ] Dry-run log is in PR #16 with its index line. After #16 merges, delete `dryrun/practice-arm` (local and remote) **(you)**. The branch is never merged (placeholder CAN ID, reviewer said BLOCK).
- [ ] **PR #17** (open): `verboseLogging` off in six swerve/vision files. Sim-check the dashboard keys the drive team uses, then merge **(you)**.
- [ ] Merge this tracker's PR (index line is included).

### Tooling and rehearsal
- [ ] **`frc-networktables` MCP server:** root cause found (venv resolved `mcp` 2.3.0, which removed the decorator API); fix in **PR #18**
      (pin `mcp<2`; local venv already reinstalled and verified with a stdio client). After merge, restart Claude Code and confirm it connects **(you)**.
- [ ] **Kickoff rehearsal:** put any PDF at `game/manual.pdf`, run `bash game/update-manual.sh`, check `manual.txt` and the two
      index files, then run `/game-analysis` and `/rule-check` on it. The script has never run on a real manual.
- [ ] **Rehearsal upgrade branch** on the 2027 alpha toolchain. The WPILib importer must be run by the user **(you)**; then follow
      `systemcore-upgrade-checklist.md`. Goal: learn how long it takes and decide in-place vs clean start.

### Communication
- [ ] Send the reply to Ed's email **(you)**; schedule the show-and-tell (kickoff flow, per-change hooks and reviewers, pit tools,
      PracticeArm dry run). Merge the skill fixes first so the demo shows the latest version.

---

## 2. Decisions pending

| Decision | Recommendation so far | Needs |
|---|---|---|
| Upgrade in place vs fresh 2027 skeleton | In place on a branch, time-boxed to ~a weekend, else copy `util/`, `Config`, skills, docs | Rehearsal branch result |
| Commands v3 | Teaching/testbot only; competition code stays v2 | Team discussion |
| QuestNav vs Limelight | Add QuestNav as another pose source through `submitVisionEstimate`; keep Limelight until proven | Game reveal, **(rules)** legality of the Quest |
| AdvantageKit | Decide separately from the upgrade; we have our own wpilog, `PowerLog`, `XxxHardware` pattern | Team discussion |
| Auto program picker (DigitBoard has no MXP port) | Dashboard chooser as fallback; confirm opmodes can act as a persistent selector | Check 2027 docs |
| Kraken/CTRE hardware template | None exists in `frc-patterns`; write one when first Kraken mechanism is built | First CTRE mechanism |

---

## 3. At kickoff (January 9)

1. [ ] Download the manual to `game/manual.pdf`; `bash game/update-manual.sh`; commit `manual.txt` + the two indexes; update the
       "Manual version" line in `game/README.md`.
2. [ ] `/game-analysis` -> `game/analysis.md` (draft for the strategy meeting).
3. [ ] `ai-perception-engineer` feasibility table: candidate feature, seconds saved per cycle, hardware, legality, fallback, recommend/skip.
4. [ ] `/rule-check` every "is this legal?" question during the meeting (logged in `game/rulings.md`).
5. [ ] When WPILib publishes the 2027 AprilTag layout: `/field-setup` (fills the `Field.java` TODO at line ~179, and
       `Field.isTagObscuredFromPose()`, which returns false today).
6. [ ] Game subsystems and bindings in `RobotContainer` (TODOs there) once the design is chosen; ask before choosing buttons.

---

## 4. 2027 upgrade work (after the rehearsal; see `systemcore-upgrade-checklist.md`)

- [ ] JDK 25 in `build.gradle`, `.github/workflows/build.yml`, `.devcontainer`, `verify.sh` (all agree; `main` is on 17 today). Deploy gate needs SystemCore task names.
- [ ] Rewrite `Dash.Adapter` for the Telemetry API; add pose logging; replace `Util.poseLoggingPrefix` (publishes to NT directly) and
      `Dash.putSendable` (used for `Mechanism2d`).
- [ ] Swap `Config.pref(...)` to the Tunable API (keep the `DoubleSupplier` signature); add a "tunable PID" helper next to `PIDFConfig`.
- [ ] Regenerate `TunerConstants` in Tuner X; replace `LimelightHelpers` with the vendor's 2027 file. (Start with `ALLOW_PROTECTED_EDIT=1`
      once PR #15 is merged.)
- [ ] `edu.wpi.first` -> `org.wpilib` renames, including hooks and skills that mention old package names.
- [ ] Re-check every vendor library (alpha in December) before adopting.
- [ ] `/match-debug` uses the roboRIO 6.8 V brownout figure: replace with the SystemCore value; review `PowerLog` too.
- [ ] Decide the DigitBoard replacement (see Decisions).

---

## 4b. Testing (see "Testing Tiers" in `CLAUDE.md`)

- [ ] Backfill tier 1 unit tests before the upgrade branch: `Field`, swerve helper math, vision pose-rejection logic, `Config`/`Dash` seams
      (only `TrapezoidTest` and `UtilTest` exist today).
- [ ] CI cost control (matters only if the repo goes private; public repos have unlimited standard-runner minutes): Gradle cache is on;
      add path filters so docs-only PRs skip the Java build, cancel superseded runs, keep slow tests out of PR CI.
- [ ] Split tests when the suite passes ~3 minutes: fast JUnit on PRs, slow/long suite nightly or on `main` only.
- [ ] Decide about a self-hosted runner (free minutes, fast, but never for untrusted fork PRs) if we go private or the suite grows large.
- [ ] Mechanism first-power checklist template (the controls reviewer already emits one).
- [ ] Run `/sim-test` on the swerve testbot now that the MCP server is fixed (restart Claude Code first).
- [ ] Sim-check the dashboard keys after the `verboseLogging` change (PR #17 test plan).

---

## 5. Known gaps and risks (accepted for now)

- Edit/Write hooks do not cover shell writes (`sed -i`, redirects); run the hooks by hand on shell-written files.
- Reviewer agents are read-only with no shell: callers pass the changed file list. `frc-reviewer` and `sim-verifier` still have Bash.
- Admin-bypass merge (`gh pr merge --admin`) is pre-approved in `settings.local.json` and skips the code-owner review. Used only on an explicit "merge the PR".
- **Unverified on hardware:** that REV `getWarnings().hasReset` clears after `clearFaults()` (the template's reset handling returns NaN until it does).
- Nothing here has been run on a real robot; everything is build + sim only.
- **(rules)** Anything game-legal (extension, size, contact, compute/communication devices) is unchecked until the manual is in `game/`.

---

## Done (newest first)

- 2026-12-31: PRs #14 and #15 merged. PRs #16 (skill fixes + dry-run log), #17 (verboseLogging), #18 (MCP pin) opened. git now uses `gh` for
  github.com credentials in this clone (stops the account prompts).
- 2026-12-31: PR #14 (review agents) and PR #15 (guardrail hooks) opened; `/new-subsystem` fixes, `frc-patterns` alignment and
  REV template pushed on `fix/new-subsystem-skill`; reply email to Ed drafted.
- 2026-12-08: PracticeArm dry run (reviewer verdict BLOCK for real hardware); `Dash` SystemCore prep (#12); PowerLog fix (#11);
  dead Limelight classes removed (#13).
- Earlier: scaffold, swerve + Limelight, devcontainer, deploy gate, status line, kickoff skills, workflow skills, senior-engineer config.
