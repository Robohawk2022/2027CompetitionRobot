#!/usr/bin/env bash
# Installs the WPILib VS Code extension from its GitHub release.
#
# The VS Code marketplace copy of wpilibsuite.vscode-wpilib is stuck at 2023.0.0; WPILib ships
# current versions only as a .vsix (normally bundled in the WPILib installer). Keep
# WPILIB_VERSION in step with the GradleRIO version in build.gradle.
#
# Runs as postAttachCommand, after VS Code has put its server in the container. It calls the
# server's own `code-server` binary, NOT `code`: during postAttach the real `code` CLI (remote-cli)
# is not on PATH, so `code` resolves to the base image's /usr/local/bin/code stub, which prints
# "code or code-insiders is not installed" and exits 127.
#
# Never fails the attach: a missing extension is an inconvenience, not a reason to show an error.
set -uo pipefail

WPILIB_VERSION=2026.2.1

case "$(uname -m)" in
    aarch64|arm64) arch=arm64 ;;
    *) arch=x64 ;;
esac

# The VS Code server lives in /vscode/vscode-server (Dev Containers volume) or ~/.vscode-server.
# Old versions pile up there, so take the most recently installed one for this architecture.
server=$(ls -td /vscode/vscode-server/bin/linux-"$arch"/*/bin/code-server \
                ~/.vscode-server/bin/*/bin/code-server 2>/dev/null | head -1)
if [[ -z "$server" ]]; then
    echo "WPILib extension: VS Code server not found, skipping"
    exit 0
fi

if "$server" --list-extensions --show-versions 2>/dev/null \
        | grep -qx "wpilibsuite.vscode-wpilib@${WPILIB_VERSION}"; then
    echo "WPILib extension ${WPILIB_VERSION} already installed"
    exit 0
fi

tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
vsix="$tmp/vscode-wpilib-${WPILIB_VERSION}.vsix"
if ! curl -fsSL -o "$vsix" \
        "https://github.com/wpilibsuite/vscode-wpilib/releases/download/v${WPILIB_VERSION}/vscode-wpilib-${WPILIB_VERSION}.vsix"; then
    echo "WPILib extension: download failed, skipping (re-run: bash .devcontainer/install-wpilib-extension.sh)"
    exit 0
fi
if ! "$server" --install-extension "$vsix" --force; then
    echo "WPILib extension: install failed, skipping (re-run: bash .devcontainer/install-wpilib-extension.sh)"
    exit 0
fi
echo "WPILib extension ${WPILIB_VERSION} installed. Reload the window (Developer: Reload Window) to activate it."
