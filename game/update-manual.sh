#!/usr/bin/env bash
# Turns the game manual PDF into searchable text plus a rule index.
#
#   game/manual.pdf      the official PDF (git-ignored; download it from FIRST)
#   game/manual.txt      text version (committed, so `git diff` shows what each Team Update changed)
#   game/rules-index.txt one line per rule: "<RULE-ID> <line number in manual.txt> <rule text start>"
#   game/sections-index.txt one line per section heading: "<line number> <section number> <title>"
#
# pdftotext keeps text and tables but drops figures (field drawings, tag maps, dimension callouts).
# For those, read the PDF pages directly.
#
# Run from anywhere: bash game/update-manual.sh [path/to/manual.pdf]
set -euo pipefail

dir="$(cd "$(dirname "$0")" && pwd)"
pdf="${1:-$dir/manual.pdf}"

if [[ ! -f "$pdf" ]]; then
    echo "No manual PDF at $pdf. Download it from FIRST and save it as game/manual.pdf." >&2
    exit 1
fi
if ! command -v pdftotext &> /dev/null; then
    echo "pdftotext missing; run: bash .devcontainer/install-python.sh" >&2
    exit 1
fi
[[ "$pdf" == "$dir/manual.pdf" ]] || cp "$pdf" "$dir/manual.pdf"

pdftotext -layout "$dir/manual.pdf" "$dir/manual.txt"

# rule IDs look like G401, R105, H201, E301, T202 (letter(s) + 3 digits) at the start of a line,
# optionally followed by "*" (violation-severity marker) and/or " *Title*"
grep -nE '^\s*[A-Z]{1,2}[0-9]{3}\b' "$dir/manual.txt" \
    | sed -E 's/^([0-9]+):\s*([A-Z]{1,2}[0-9]{3})\s*(.*)$/\2 \1 \3/' \
    | cut -c1-160 > "$dir/rules-index.txt"

# section headings in the body (not the table of contents, whose lines end in dot leaders + page)
grep -nE '^\s*[0-9]{1,2}(\.[0-9]{1,2}){0,2}\s+[A-Z][A-Za-z0-9&,/()’'"'"' -]+\s*$' "$dir/manual.txt" \
    | sed -E 's/^([0-9]+):\s*([0-9.]+)\s+(.*[^ ])\s*$/\1 \2 \3/' > "$dir/sections-index.txt"

pages=$(pdfinfo "$dir/manual.pdf" 2>/dev/null | awk '/^Pages:/ {print $2}')
echo "manual.txt: $(wc -l < "$dir/manual.txt") lines from ${pages:-?} pages"
echo "rules-index.txt: $(wc -l < "$dir/rules-index.txt") rules"
echo "sections-index.txt: $(wc -l < "$dir/sections-index.txt") sections"
grep -m3 -iE 'team update|revision|version|rev\.? [0-9]' "$dir/manual.txt" || echo "(no version line found; note the download date in game/README.md)"
