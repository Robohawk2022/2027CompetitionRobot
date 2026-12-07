---
name: field-setup
description: Set up the 2027 field in code - load the 2027 AprilTag layout, map tags to field elements, fill in the game-specific region of Field.java (alliance-aware scoring/loading poses, zone checks), implement isTagObscuredFromPose for vision rejection, and add unit tests. Use once the 2027 game and AprilTag layout are published.
argument-hint: "[optional: path to a 2027 AprilTag layout JSON]"
---

# Field Setup $ARGUMENTS

Goal: every command that needs a field location gets it from `frc.robot.util.Field`, correct for
both alliances, and the Limelight pipeline rejects impossible tag sightings.

Read `src/main/java/frc/robot/util/Field.java` first: layout loading, tag lookups,
`isOutsideField`, and the empty `Game-specific locations` region with notes on what 2026 had there.

## 1. Get the 2027 tag layout

In order of preference:
1. **WPILib built-in.** After the 2027 upgrade, check `AprilTagFields` for a 2027 entry and whether
   `kDefaultField` points to it. Field.java uses `kDefaultField`. To list tags, find the JSON in the
   apriltag jar: `find ~/.gradle -name 'apriltag-java-*.jar'`, then `unzip -l` / `unzip -p` the
   `2027-*.json`.
2. **JSON from FIRST/WPILib** (given as argument or downloaded): put it in
   `src/main/deploy/apriltags/2027-field.json` and load it with
   `new AprilTagFieldLayout(Filesystem.getDeployDirectory().toPath().resolve(...))` in
   `Field.initialize()`. Keep the `kDefaultField` path as the fallback.
3. Neither available → stop; say what's missing. Don't hand-type tag poses from drawings unless
   the user explicitly asks (and then mark them `// TODO verify against official layout`).

If the manual mentions field-vendor differences (as in 2025), keep `setFieldLayout()` usable for both.

## 2. Map tags to field elements

Make a table (tag ID → element, alliance, facing direction, height) from the layout plus the field
section of `game/manual.txt` (and `game/analysis.md` if it exists). Put it in the Javadoc of the
game-specific region; it's the reference everyone will need.

**Field symmetry: decide it explicitly.** From the manual's field drawings, determine whether the red
side is a **mirror** (flip across the center line) or a **rotation** (180° about center) of blue.
This decides how every blue pose converts to red, and it must match PathPlanner's flipping. Write it
in a comment and implement **one** helper used everywhere (e.g. `Field.toAlliance(Pose2d bluePose)`).

## 3. Fill in the game-specific region

- Named locations the auto/teleop code needs: scoring spots, loading/intake spots, endgame
  location, start positions. Derive them from tag poses + offsets when possible (robust to field
  variation) rather than hard numbers.
- Alliance-aware accessors using `Util.isRedAlliance()`, **computed once and cached** (tag lookup
  is slow the first time; no allocation per loop).
- Zone predicates the strategy needs (`isInAllianceZone(pose)`, etc.).
- Units: meters/radians inside, consistent with the rest of `Field`.

## 4. Vision rejection: `isTagObscuredFromPose(tagId, pose)`

Return true when a field element would block the line of sight, i.e. when the estimated pose is on
the side of the field where the tag's face can't be seen (simplest form: the tag's facing
direction points away from the robot). Keep it conservative: a false "obscured" throws away good
data, which is worse than letting the existing filters handle a borderline case.

## 5. Tests and verification

- Add `src/test/java/frc/robot/util/FieldTest.java`: tag count matches the layout; every named
  location is inside the field; blue and red versions are symmetric under the chosen symmetry;
  `isTagObscuredFromPose` is false directly in front of a tag and true directly behind it.
- `./gradlew build` (runs the tests).
- `./gradlew simulateJava -Probot=VisionSimTestbot` (headless + MCP if available): teleport near
  several tags and confirm estimates are accepted in front and rejected from behind.
- Log the session; record the symmetry decision in the log's notes.
