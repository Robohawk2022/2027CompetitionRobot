#!/usr/bin/env bash
# Checks that the devcontainer can build and test the robot code.
# Run from the repo root (postCreateCommand does this). Exits non-zero on any failure.
set -euo pipefail

EXPECTED_JAVA_MAJOR=17

actual=$(java -version 2>&1 | head -1 | sed -E 's/.*version "([0-9]+).*/\1/')
if [[ "$actual" != "$EXPECTED_JAVA_MAJOR" ]]; then
    echo "ERROR: expected JDK $EXPECTED_JAVA_MAJOR, found JDK '$actual'" >&2
    exit 1
fi
echo "JDK $actual OK"

chmod +x ./gradlew
# build also runs the unit tests
./gradlew build --console=plain
echo "verify: build and tests passed"
