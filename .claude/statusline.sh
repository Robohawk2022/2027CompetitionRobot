#!/usr/bin/env bash
# Claude Code status line: subscription | model | GitHub account | branch
# Claude Code pipes session JSON on stdin; see https://code.claude.com/docs/en/statusline
input=$(cat)

model=$(jq -r '.model.display_name // "unknown model"' <<<"$input")
dir=$(jq -r '.workspace.current_dir // .cwd // "."' <<<"$input")

# subscription type only; never print anything else from the credentials file
sub=$(grep -o '"subscriptionType":"[^"]*"' "$HOME/.claude/.credentials.json" 2>/dev/null | cut -d'"' -f4)
[ -z "$sub" ] && sub="no subscription"

# GitHub login from gh if it is installed and logged in, otherwise the git author name
# (cached for 10 minutes, since the status line refreshes often and gh api is a network call)
cache="$HOME/.cache/claude-statusline-gh-user"
if [ -n "$(find "$cache" -mmin -10 2>/dev/null)" ]; then
    gh_user=$(cat "$cache")
elif command -v gh >/dev/null 2>&1 && gh_user=$(gh api user --jq .login 2>/dev/null); then
    mkdir -p "$(dirname "$cache")" && printf '%s' "$gh_user" > "$cache"
fi
if [ -n "$gh_user" ]; then
    account="git: $gh_user"
else
    account="git: not logged in (run gh auth login)"
fi

branch=$(git -C "$dir" branch --show-current 2>/dev/null)
[ -z "$branch" ] && branch="no branch"

printf 'Claude %s | %s | %s | %s' "$sub" "$model" "$account" "$branch"
