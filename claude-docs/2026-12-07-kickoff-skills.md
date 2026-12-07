# Session: Kickoff skills (phase 2 of kickoff prep)

**Date**: 2026-12-07
**Duration**: ~30 minutes

## Summary

Added the three skills for game reveal day (Saturday, January 9, 2027) and a `game/` folder that
holds the manual as searchable text, so rule questions are answered from quoted rule text.

## Changes Made

### Files Created
- `game/README.md` - what lives in `game/`, kickoff-day steps, Team Update procedure, manual version line
- `game/update-manual.sh` - `pdftotext -layout` the manual into `manual.txt` and build `rules-index.txt`
  (`<RULE-ID> <line> <text start>`)
- `.claude/skills/game-analysis/SKILL.md` - facts → scoring/cycle math → priorities, archetype,
  software plan → open questions; writes `game/analysis.md`
- `.claude/skills/rule-check/SKILL.md` - finds every relevant rule + definitions, answers with
  verdict, quoted rule text, design impact, penalty, and a Q&A draft if ambiguous; logs to `game/rulings.md`
- `.claude/skills/field-setup/SKILL.md` - 2027 tag layout, tag → element table, explicit mirror vs
  rotation symmetry decision, alliance-aware cached locations, `isTagObscuredFromPose`, `FieldTest`

### Files Modified
- `.devcontainer/install-python.sh` - also installs `poppler-utils` (pdftotext)
- `.gitignore` - `game/*.pdf` (the text version is committed so `git diff` shows Team Update changes)
- `CLAUDE.md` - skills table, `game/` in the structure, index line

## Testing Done

- [x] `update-manual.sh` on the 2026 manual (TU22, 166 pages): 6,159 lines, 232 rule entries,
      version line found; e.g. R104 indexed at its own text. (Test run in a scratch dir; nothing committed.)
- Known index noise: a few false positives (e.g. a part number like `AM802`) and duplicate IDs where
  a rule is cross-referenced at the start of a line. The skill tells Claude to read each candidate.
- [ ] Skills themselves not yet exercised; planned dry run with the 2026 manual before kickoff
- No Java changed

## Next

- Dry run before Jan 9: `/rule-check` and `/game-analysis` against the 2026 manual
- Then `/tune`, `/auto`, `/sim-test`, `/pit-check`, `/match-debug`, and the reviewer/sim-verifier agents

## Dry run: `/game-analysis` on the 2026 manual (same day)

Ran the skill on the 2026 manual (TU22) in a scratch folder; output was not committed. It took
about 10 reads of targeted line ranges. Fixes that came out of it:

- `update-manual.sh` also writes `game/sections-index.txt` (132 sections for 2026) for jumping to
  "Scoring", "Robot design", etc. by line number.
- **pdftotext drops figures.** Both skills now say to Read the PDF page for field drawings, the tag
  map, and the symmetry decision. Field symmetry could not be decided from text alone.
- `/game-analysis` now cross-checks field geometry against the robot limits (2026: the 22.25 in trench
  vs the 30 in height rule; L3 climb vs never exceeding 30 in) and maps scoring availability windows
  (2026: hub active/inactive shifts, DCMP/CMP thresholds).
- Removed the 15 s AUTO assumption (2026 AUTO was 20 s).

Headline findings the dry run produced, so the user can judge quality against how 2026 actually played:
fuel volume (hopper × feed rate × active time) decides matches; stockpile during the inactive shift;
shoot from anywhere in the alliance zone; design to fit under the trench; L1 climb always, L3 is a
stretch goal; ENERGIZED is reachable by one robot, TRAVERSAL needs two.
