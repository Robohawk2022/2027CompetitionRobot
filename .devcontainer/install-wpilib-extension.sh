#!/usr/bin/env bash
# Installs the WPILib VS Code extension from its GitHub release.
#
# The VS Code marketplace copy of wpilibsuite.vscode-wpilib is stuck at 2023.0.0; WPILib ships
# current versions only as a .vsix (normally bundled in the WPILib installer). Keep
# WPILIB_VERSION in step with the GradleRIO version in build.gradle.
#
# Runs as postAttachCommand because it needs the `code` CLI, which only exists once VS Code
# has attached. Skips the download when the right version is already installed.
set -euo pipefail

WPILIB_VERSION=2026.2.1

if ! command -v code &> /dev/null; then
    echo "WPILib extension: 'code' CLI not available (not attached from VS Code?), skipping"
    exit 0
fi

if code --list-extensions --show-versions | grep -qx "wpilibsuite.vscode-wpilib@${WPILIB_VERSION}"; then
    echo "WPILib extension ${WPILIB_VERSION} already installed"
    exit 0
fi

tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
vsix="$tmp/vscode-wpilib-${WPILIB_VERSION}.vsix"
curl -fsSL -o "$vsix" \
    "https://github.com/wpilibsuite/vscode-wpilib/releases/download/v${WPILIB_VERSION}/vscode-wpilib-${WPILIB_VERSION}.vsix"
code --install-extension "$vsix" --force
echo "WPILib extension ${WPILIB_VERSION} installed. Reload the window if WPILib commands are missing."
