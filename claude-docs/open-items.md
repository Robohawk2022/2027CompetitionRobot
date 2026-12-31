# Open Items

Living tracker for everything still to do. **Update it in every session**: tick items off (move to Done with the date),
add new ones, keep it short. Do not delete it. Owner is `Kevin` unless noted. Last updated: 2026-12-31.

Legend: `[ ]` open · `[x]` done · **(you)** needs the user's hands or approval · **(rules)** can't be checked until the manual is in `game/`.

---

## 1. Before kickoff (Saturday, January 9, 2027)

### Pull requests and branches
- [x] **PR #14** merged 2026-12-31: controls/power, Java systems, AI/perception review agents.
  - [x] Acceptance test run 2026-12-31 on `dryrun/practice-arm`: controls reproduced all four earlier blockers plus four new ones; Java found
        different issues (no tests, placeholder ID wired, never-ending `moveToCommand`, untestable `Timer`); AI correctly reported nothing in its lane.
        Caveat: reviewers read templates that already contain the new rules, so this proves enforcement, not unprompted discovery. See
        `claude-docs/2026-12-31-agent-acceptance-test-and-clamp-fix.md`.
- [x] **PR #15** merged 2026-12-31: protected-path hook + extra pattern checks.
  - [ ] Now that it is merged, in a fresh session confirm an edit to `TunerConstants.java` is blocked (hook not yet seen firing live).
- [x] **PR #16** merged 2026-12-31: `/new-subsystem` fixes, `frc-patterns` alignment, REV SPARK template, dry-run log + index lines.
- [x] Dry-run log and index line are on `main` (#16).
- [x] `dryrun/practice-arm` deleted (local and remote) 2026-12-31 after the acceptance test. The branch is never merged (placeholder CAN ID, reviewer said BLOCK).
- [x] **PR #17** merged 2026-12-31: `verboseLogging` off in six swerve/vision files.
  - [ ] Sim-check the dashboard keys the drive team uses (PR test plan item, not yet done).
- [x] Tracker merged (#19) with its `CLAUDE.md` index line.

### Tooling and rehearsal
- [ ] **`frc-networktables` MCP server:** root cause found (venv resolved `mcp` 2.3.0, which removed the decorator API); fix in **PR #18**
      (pin `mcp<2`; local venv reinstalled and verified with a stdio client). **PR #18 merged 2026-12-31.** Restart Claude Code and confirm it connects **(you)**.
- [x] **Kickoff rehearsal** done 2026-12-31 on a fictional stand-in manual (script, `/game-analysis`, `/rule-check` all worked; see
      `claude-docs/2026-12-31-kickoff-rehearsal.md`). Still unproven on the **real** manual's layout: check the rule count in `rules-index.txt`
      against the PDF on Jan 9 and be ready to adjust the two regexes in `game/update-manual.sh`.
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

## 4a. Found by the agent acceptance test (2026-12-31)

- [x] `Util.clampVolts` passed NaN through (`MathUtil.clamp`); now returns 0 for NaN. Tests added. (PR with this tracker update.)
- [x] `Trapezoid.isFinishedAt` was inverted and its test pinned the bug; fixed with tests.
- [ ] Fold two new lessons into `/new-subsystem` and the `frc-patterns` templates: (1) homing/stall timing must be testable without the
      wall clock (tick count or injected time supplier, not `Timer`); (2) any command that waits on `atGoal()` must also end when the
      mechanism is unhomed or faulted.
- [ ] Other NaN paths: `Util` clamps other than volts, preference reads feeding motors. Audit when the first mechanism lands.
- [ ] Reviewer claims about 2027 APIs (SparkMax constructor takes a CAN bus; some `wpilibj` imports move) are **unverified**; confirm against
      the 2027 docs during the rehearsal upgrade.

---

## 4b. Testing (see "Testing Tiers" in `CLAUDE.md`)

- [ ] Backfill tier 1 unit tests before the upgrade branch: `Field`, swerve helper math, vision pose-rejection logic, `Config`/`Dash` seams
      (only `TrapezoidTest` and `UtilTest` exist today).
- [ ] **CI and test scaling: planned in section 4c (planned only, not started, waiting for the user's go).**
- [ ] Mechanism first-power checklist template (the controls reviewer already emits one).
- [ ] Run `/sim-test` on the swerve testbot now that the MCP server is fixed (restart Claude Code first).
- [ ] Sim-check the dashboard keys after the `verboseLogging` change (PR #17 test plan).

---

## 4c. CI and test scaling plan (PLANNED ONLY: nothing here is started; do not implement until the user says go)

Why: tests will grow to thousands. CI must stay fast, cheap and out of the way of development. Today: public repo (unlimited standard-runner
minutes), one `build` job (~60 s) running `./gradlew build` then `./gradlew test` and uploading results, `build` is a required check on `main`.
If the repo goes private: Free plan = 2,000 Linux min/month (verify on the org billing page; Windows 2x, macOS 10x). Open question: stay public?

**Principles**
- Only tier 1 (build + fast JVM unit tests) runs on every PR and gates a merge. Anything slower runs off the PR path.
- A PR's feedback target is under 3 minutes. A suite past that gets split (Phase 2), not tolerated.
- Cost control must never remove a safety check: docs-only skips are allowed, Java/build/CI changes always run everything.
- The required check name (`build`) must keep reporting on every PR, or merges block; path filtering is done *inside* the workflow, not by
  skipping the whole workflow.

**Phase 0: measure first (cheap, do before changing anything)**
- Record per-step timings and test count from a few recent runs (checkout, JDK, Gradle setup, compile, test). Add a Gradle `--scan`-free
  timing summary to the log. Find out whether compile or tests dominate.
- Decide with the user: repo public or private going into competition season. This sets how much Phase 1 matters.
- Define "fast test" in writing: JVM only, no WPILib sim, no sleeps/wall-clock, no network, under ~1 s each; and "slow test" (tier 2 style).

**Phase 1: cheap savings (about ten lines in `build.yml`)**
- `concurrency` group per ref with `cancel-in-progress` for PRs, so superseded pushes stop burning minutes.
- Path-aware work inside the single `build` job: if only `*.md`, `claude-docs/`, `game/`, `.claude/` changed, report success without the Gradle
  build (a changed-files check step), otherwise run everything. Anything in `src/`, `build.gradle`, `vendordeps/`, `.github/`, `.devcontainer/` forces the full run.
- Keep Gradle cache on (already); confirm the build cache (`org.gradle.caching`) and configuration cache work with the WPILib plugin before enabling.
- Keep uploading test results; consider a short retention.

**Phase 2: split the suite (trigger: PR CI exceeds ~3 minutes, or ~500+ tests)**
- JUnit tags: `@Tag("slow")` excluded from the default `test` task; a `slowTest` task runs them.
- PR CI: default fast tests only. Nightly schedule + push to `main`: full suite including `slowTest`; a failure opens an issue or notifies, it does not block unrelated PRs.
- Parallel test execution (`maxParallelForks`, JUnit parallel) only after confirming tests share no static state (`Config` prefs, NT instances).
- Failing-test policy: flaky tests are fixed or quarantined (tagged, moved to nightly) within one day; never retried blindly.

**Phase 3: heavier options (only if Phase 1-2 are not enough)**
- Self-hosted runner for free minutes and speed. Security rule: never run untrusted fork PRs on it; ephemeral and isolated; decision needs the user.
- Headless sim (`sim-verifier` style) on a schedule or on demand, not per PR.
- Matrix by module or test group once there are natural groups (swerve, vision, mechanisms).

**Interfaces and safety**
- The `build` required check and the rulesets on `main` stay unchanged; any workflow change goes through a PR and is tested on a branch.
- The deploy gate and `/pit-check` still run the full build and tests locally before anything goes on a robot, regardless of CI shortcuts.
- Doc/CI changes only; no robot code is touched by this plan.

**Verify (when implemented)**
- Open a docs-only PR (should finish in seconds and report `build` green), a Java PR (full run), and a PR touching `.github/` (full run).
- Push twice quickly to confirm the first run is cancelled. Compare minutes per PR before and after.

**Open questions for the user:** repo public or private? acceptable PR feedback time? who gets notified on a nightly failure?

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

- 2026-12-31: PRs #14 to #20 merged (review agents, guardrail hooks, skill fixes + dry-run log, verboseLogging, MCP pin, tracker, testing tiers). git now uses `gh` for
  github.com credentials in this clone (stops the account prompts).
- 2026-12-31: PR #14 (review agents) and PR #15 (guardrail hooks) opened; `/new-subsystem` fixes, `frc-patterns` alignment and
  REV template pushed on `fix/new-subsystem-skill`; reply email to Ed drafted.
- 2026-12-08: PracticeArm dry run (reviewer verdict BLOCK for real hardware); `Dash` SystemCore prep (#12); PowerLog fix (#11);
  dead Limelight classes removed (#13).
- Earlier: scaffold, swerve + Limelight, devcontainer, deploy gate, status line, kickoff skills, workflow skills, senior-engineer config.
