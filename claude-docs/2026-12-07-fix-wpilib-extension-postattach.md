# Session: Fix postAttachCommand exit 127 (WPILib extension install)

**Date**: 2026-12-07
**Duration**: ~10 minutes

## Summary

The first full rebuild after the devcontainer fixes showed "postAttachCommand from devcontainer.json
failed with exit code 127" with "code or code-insiders is not installed" printed twice. The WPILib
extension was not installed.

## Cause

During postAttachCommand, VS Code's real `code` CLI (`.../bin/remote-cli/code`) is not on PATH. The
base image ships a stub at `/usr/local/bin/code` that looks for another `code` on PATH, finds none,
prints "code or code-insiders is not installed" and exits 127. So `command -v code` passed, the
`--list-extensions` check failed, and `code --install-extension` killed the script under `set -e`.

## Fix

`.devcontainer/install-wpilib-extension.sh` now calls the VS Code server's own `code-server` binary
(newest one under `/vscode/vscode-server/bin/linux-<arch>/*/bin/` or `~/.vscode-server/bin/`), which
supports `--list-extensions` and `--install-extension` without a client connection. It also never exits
non-zero: download/install failures print a re-run hint and exit 0, so the attach is never marked failed.

## Changes Made

### Files Modified
- `.devcontainer/install-wpilib-extension.sh` - use `code-server` instead of `code`; never fail
- `.devcontainer/devcontainer.json` - updated postAttachCommand comment

## Testing Done

- [x] Ran the script with `env -i PATH=/usr/local/bin:/usr/bin:/bin` (no remote-cli, like postAttach):
      installed WPILib 2026.2.1; second run reported "already installed"
- [ ] Full rebuild not repeated in this session

## Notes for Next Session

- `claude: command not found` in the very first terminal after a rebuild just means the terminal opened
  before postCreateCommand finished installing Claude Code. Open a new terminal once setup is done.
