#!/usr/bin/env bash
set -euo pipefail

if [ $# -lt 1 ]; then
    echo "Usage: ./build-version.sh <1.21.11 | 26.1.2>"
    exit 1
fi

VERSION="$1"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "=========================================="
echo " Building cnclient for Minecraft ${VERSION}"
echo "=========================================="

# 1. Switch version
"$SCRIPT_DIR/switch-version.sh" "$VERSION"

# 2. Setup Java if environment variables exist
if [ "$VERSION" = "1.21.11" ]; then
    if [ -n "${JAVA_21_HOME:-}" ]; then
        export JAVA_HOME="$JAVA_21_HOME"
    elif [ -n "${JAVA_HOME_21_X64:-}" ]; then
        export JAVA_HOME="$JAVA_HOME_21_X64"
    fi
elif [ "$VERSION" = "26.1.2" ]; then
    if [ -n "${JAVA_25_HOME:-}" ]; then
        export JAVA_HOME="$JAVA_25_HOME"
    elif [ -n "${JAVA_HOME_25_X64:-}" ]; then
        export JAVA_HOME="$JAVA_HOME_25_X64"
    fi
fi

if [ -n "${JAVA_HOME:-}" ]; then
    echo "Using JAVA_HOME=${JAVA_HOME}"
    export PATH="${JAVA_HOME}/bin:${PATH}"
fi

# 3. Gradle build
chmod +x "$SCRIPT_DIR/gradlew"
"$SCRIPT_DIR/gradlew" build -x test --no-daemon

# 4. Copy to release directory
mkdir -p "$SCRIPT_DIR/release"
if [ "$VERSION" = "1.21.11" ]; then
    cp "$SCRIPT_DIR/build/libs/cnclient-fabric-2.4.5-1.21.11.jar" "$SCRIPT_DIR/release/"
    echo "[✔] Built: $SCRIPT_DIR/release/cnclient-fabric-2.4.5-1.21.11.jar"
else
    cp "$SCRIPT_DIR/build/libs/cnclient-fabric-2.4.5.jar" "$SCRIPT_DIR/release/"
    echo "[✔] Built: $SCRIPT_DIR/release/cnclient-fabric-2.4.5.jar"
fi
