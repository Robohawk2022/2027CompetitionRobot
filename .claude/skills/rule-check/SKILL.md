---
name: rule-check
description: Answer "is this legal?" and other FRC game-rule questions for the 2027 game by quoting the game manual (game/manual.txt) with rule numbers - robot design limits, extension, game piece control, contact, auto/endgame rules. Use whenever a question depends on what the game manual allows.
argument-hint: <rules question, e.g. "can our intake extend 18 inches past the bumpers?">
---

# Rule Check: $ARGUMENTS

Answer from the **2027 manual only**. Never answer from memory of past games; rules change every
year and an outdated answer can cost a match or an inspection.

## 1. Make sure the manual is there

- `game/manual.txt` and `game/rules-index.txt` must exist. If they don't but `game/manual.pdf`
  does, run `bash game/update-manual.sh`. If there's no manual, stop: say it can't be checked yet
  and how to add it (`game/README.md`).
- Note the manual version (top of `manual.txt`, or the line in `game/README.md`).

## 2. Find every rule that bears on the question

- Pull the key nouns from the question and remember the manual SHOUTS defined terms
  (`ROBOT`, `BUMPERS`, `FRAME PERIMETER`, `EXTENSION`, `CONTROL`, `SCORED`, `AUTO`, `TELEOP`).
- Search both: `grep -n -i '<term>' game/manual.txt` and `grep -i '<term>' game/rules-index.txt`.
- Rule sections: **R** robot construction, **G** gameplay, **H** human/team, **E/T/I** event and
  tournament, **Q** referee interaction. Index lines are `<ID> <line> <start of text>`; a rule
  can appear more than once (cross-references), so read the line that starts the rule's own text.
- `game/sections-index.txt` lists section headings with line numbers (field dimensions, scoring
  criteria, and definitions often live in sections, not in numbered rules).
- If the answer depends on a figure (field drawing, extension diagram), Read the PDF page
  (`game/manual.pdf`, `pages`); figures are not in `manual.txt`.
- Read each candidate rule **in full**, with its blue-box examples/notes, plus the **definitions**
  of every capitalized term it uses (glossary/definitions section). Check `game/rulings.md` for an
  earlier answer or an official Q&A answer on the same point.

## 3. Answer in this format

```
**Verdict:** Legal | Illegal | Legal with conditions | Not addressed by the manual
**Manual:** <version/date>

**Rules:**
> **R104** <exact quoted text of the part that decides it>
> **G303** <...>

**Why:** 2-4 sentences connecting the rule text to the question. Name the defined terms that matter.

**Design / strategy impact:** what this means for the robot or match plan (e.g. "keep the intake
inside 12 in. of the FRAME PERIMETER, plan a retract interlock in code").

**Penalty if violated:** (G-rules) foul / tech foul / card, as the rule states.

**Q&A?** If the text is ambiguous, a one-paragraph question in official Q&A style, quoting the rule.
```

Rules for the answer:
- **Quote, don't paraphrase**, for the deciding text. Exact rule numbers.
- If rules conflict or interpretation is a judgment call, say so plainly and give the
  conservative reading as the default for design decisions.
- If it implies a software safeguard (extension limit, auto-only behavior, endgame-only climb),
  point at it: those become soft limits or interlocks in the subsystem.

## 4. Record it

Append a dated entry to `game/rulings.md` (create it if missing): question, verdict, rule IDs,
manual version. Later Team Updates can then be checked against every past ruling.
