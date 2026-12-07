# 2027 Game

Everything about the 2027 game lives here, so Claude's kickoff skills and the team read the same source.

| File | What | Committed? |
|---|---|---|
| `manual.pdf` | Official game manual from FIRST | No (git-ignored; each person downloads it) |
| `manual.txt` | Text version made by `update-manual.sh` | Yes: `git diff` shows what each Team Update changed |
| `rules-index.txt` | One line per rule ID with its line in `manual.txt` | Yes |
| `sections-index.txt` | One line per section heading with its line in `manual.txt` | Yes |
| `analysis.md` | Game analysis from `/game-analysis` | Yes |
| `rulings.md` | Log of `/rule-check` answers and Q&A questions/answers | Yes |

## Manual version

- Current: _not yet released (kickoff Saturday, January 9, 2027)_
- Update this line (version/date) every time you replace the PDF.

## Kickoff day (January 9, 2027)

1. Watch the reveal. Download the game manual PDF to `game/manual.pdf`.
2. `bash game/update-manual.sh`, then commit `manual.txt` and the two index files.
3. In Claude: `/game-analysis` → `game/analysis.md`, a draft for the team's strategy meeting.
4. During the meeting: `/rule-check <question>` for any "is this legal?" question.
5. When WPILib publishes the 2027 AprilTag layout: `/field-setup`.

## Team Updates

FIRST publishes manual changes as Team Updates during the season. Replace `manual.pdf`, re-run
`update-manual.sh`, and commit; then ask Claude to re-check `rulings.md` and `analysis.md` against the
diff (`git diff -- game/manual.txt`).
