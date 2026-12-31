# 2026-12-31: Kickoff rehearsal on a stand-in manual

## Summary
Built a 2-page fictional "stand-in" manual PDF (rule IDs in the real format, a scoring table, an AUTO/TELEOP/ENDGAME timeline, deliberate gaps) and ran
the kickoff pipeline end to end on a throwaway branch (`rehearsal/kickoff-standin`, deleted, never pushed): `update-manual.sh`, `/game-analysis`,
`/rule-check`. Nothing from the stand-in is in the repo. The PDF generator and outputs are not committed (they lived in the session scratchpad).

## What worked
- `update-manual.sh`: all 16 rules indexed, all 7 body sections indexed, table of contents correctly skipped, version line found.
- `/game-analysis`: cited rule IDs for every constraint, labeled estimates, showed the cycle arithmetic, and **flagged the manual's gaps instead of inventing
  facts** (R104 pointing at bumper rules that don't exist, no ranking points, no weight, no foul values, no field dimensions, hang scoring vs G205 ambiguity).
  It also turned R103 (hold limit 3) and G205 (hang only in ENDGAME) into concrete software interlocks.
- `/rule-check`: quoted rule text, noticed that "CONTROL" (R103) is never defined, gave the conservative design reading, drafted Q&A questions, and created
  `game/rulings.md`.

## What this does not prove
- The stand-in follows the layout the script expects. The real manual may use two columns, figures, bold/angle-bracket rule markup, or a different table of
  contents style. On Jan 9: compare the rule count in `rules-index.txt` with the PDF; the fix is likely the two regexes in `game/update-manual.sh`.
- PDF figures (field map, AprilTag layout, dimensions) were not exercised: the stand-in had none.
- The "N of M" page footer the skill mentions: the stand-in used "Page N of M"; the real footer format is unknown.

## Files changed
`claude-docs/open-items.md`, `CLAUDE.md` index, this log. No code.

## Notes for next session
- Real run on Jan 9 follows `game/README.md`; the rehearsal found no skill bugs, so no skill changes were made.
- Save the real manual version in `game/README.md` ("Current:" line) when it lands.
