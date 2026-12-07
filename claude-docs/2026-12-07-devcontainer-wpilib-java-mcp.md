# Session: Devcontainer startup fixes (WPILib extension, Gradle JDK, MCP venv)

**Date**: 2026-12-07
**Duration**: ~20 minutes

## Summary

Opening the devcontainer showed "Can't use Java 25.0.5.1 and Gradle 8.11 to import Gradle project"
and "Gradle: Build Error". The WPILib extension was also out of date, and the MCP servers in `.mcp.json`
failed to start. These were three separate problems; all are now fixed in the devcontainer config.

## Problems and fixes

1. **WPILib extension was 2023.0.0.** The VS Code marketplace copy of `wpilibsuite.vscode-wpilib`
   is never updated; WPILib ships current versions as a `.vsix` on GitHub releases (and in the
   installer). Removed it from `extensions` and added `install-wpilib-extension.sh` (postAttachCommand)
   to install `v2026.2.1` from GitHub. It runs as postAttach because it needs the `code` CLI, which
   exists only after VS Code attaches.
2. **Gradle import ran on Java 25.** The base image's Machine settings set
   `java.import.gradle.java.home` to `/usr/local/sdkman/candidates/java/current`, which does not exist
   in `java:1-17-bookworm`. The Java extension then used its bundled JDK 25, which Gradle 8.11 rejects.
   `devcontainer.json` now sets it to `/usr/lib/jvm/msopenjdk-current` (JDK 17). The command-line
   `./gradlew build` was never affected; it uses `JAVA_HOME`.
3. **MCP servers: `./.mcp-server/venv/bin/python` missing.** Nothing ran `.mcp-server/setup.sh`, and
   the image only has `python3-minimal` (no `venv`, no `json`). Added `install-python.sh` to
   postCreateCommand: it installs `python3 python3-venv` and runs `setup.sh`. The image's Yarn apt repo
   has an expired GPG key that breaks `apt-get update`, so the script deletes `yarn.list` first.

4. **Claude Code and GitHub logins lost on every rebuild.** Both live in the container's home
   directory, which a rebuild recreates. Added per-container named volumes
   (`claude-config-${devcontainerId}` → `~/.claude`, `gh-config-${devcontainerId}` → `~/.config/gh`)
   and `CLAUDE_CONFIG_DIR=/home/vscode/.claude` so `.claude.json` lives inside the volume too. This
   keeps the "no host credentials" rule: the volumes start empty and are only written by logging in
   inside the container. `.claude/statusline.sh` now reads `.claude.json` from `CLAUDE_CONFIG_DIR`
   when it's set.

## Changes Made

### Files Created
- `.devcontainer/install-wpilib-extension.sh` - installs the WPILib extension `.vsix` (version pinned
  to match GradleRIO)
- `.devcontainer/install-python.sh` - full Python + venv, then builds `.mcp-server/venv`

### Files Modified
- `.devcontainer/devcontainer.json` - dropped marketplace WPILib extension, added
  `java.import.gradle.java.home`, added `install-python.sh` to postCreate, added postAttachCommand,
  added login volumes + `CLAUDE_CONFIG_DIR`, chown of the new volumes, reworded the credentials comment
- `.claude/statusline.sh` - finds `.claude.json` / `.credentials.json` via `CLAUDE_CONFIG_DIR`

## Testing Done

- [x] Ran both scripts in the live container: WPILib 2026.2.1 installed, `.mcp-server/venv` built,
      `import mcp, ntcore` works
- [x] Fixed the live container's Machine settings to JDK 17 by hand
- [x] Status line tested with and without `CLAUDE_CONFIG_DIR`
- [ ] Full container rebuild not done in this session. After the first rebuild with the volumes, log
      in to Claude and `gh` once more; later rebuilds should keep both logins

## Notes for Next Session

- At the 2027 upgrade, bump `WPILIB_VERSION` in `install-wpilib-extension.sh` along with GradleRIO.
- The WPILib extension may warn that it can't find a WPILib install (`~/wpilib/2026`); this is expected
  in the container, since deploy and the sim GUI tools run from the host.
