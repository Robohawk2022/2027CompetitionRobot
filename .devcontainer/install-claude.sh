#!/usr/bin/env bash
# Installs Claude Code with Anthropic's native installer (no Node required in the image).
# Skips the download when claude is already present, so re-running setup is cheap.
set -euo pipefail

if [[ -x "$HOME/.local/bin/claude" ]]; then
    echo "claude already installed: $("$HOME/.local/bin/claude" --version 2>/dev/null || echo unknown)"
    exit 0
fi

curl -fsSL https://claude.ai/install.sh | bash
"$HOME/.local/bin/claude" --version
