#!/usr/bin/env bash
# Installs Claude Code with Anthropic's native installer (no Node required in the image).
# Skips the download when claude is already present, so re-running setup is cheap.
#
# No Claude login is copied into this container. Each person runs `claude` and logs in
# with their own account; that login stays inside their own container.
set -euo pipefail

if [[ -x "$HOME/.local/bin/claude" ]]; then
    echo "claude already installed: $("$HOME/.local/bin/claude" --version 2>/dev/null || echo unknown)"
    echo "Run 'claude' and log in with YOUR OWN account if you haven't yet."
    exit 0
fi

curl -fsSL https://claude.ai/install.sh | bash
"$HOME/.local/bin/claude" --version
echo "Claude Code installed. Run 'claude' and log in with YOUR OWN account."
