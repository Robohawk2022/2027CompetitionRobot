#!/usr/bin/env bash
# Gives the container a full Python with venv, then builds .mcp-server/venv so the
# frc-docs and frc-networktables MCP servers in .mcp.json can start.
#
# The java base image has only python3-minimal (no venv, not even json). Its Yarn apt repo
# has an expired signing key that makes `apt-get update` fail, and we don't use Yarn, so
# that repo is removed first.
#
# Also installs poppler-utils (pdftotext), which the kickoff skills use to turn the game manual
# PDF into searchable text (game/manual.txt).
set -euo pipefail

if ! python3 -m venv --help &> /dev/null || ! command -v pdftotext &> /dev/null; then
    sudo rm -f /etc/apt/sources.list.d/yarn.list
    sudo apt-get update -qq
    sudo apt-get install -y -qq python3 python3-venv poppler-utils
fi

bash .mcp-server/setup.sh
