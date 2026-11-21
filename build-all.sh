#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "=========================================="
echo "  CNClient Multi-Version Build Pipeline   "
echo "=========================================="

"$SCRIPT_DIR/build-version.sh" "26.1.2"
"$SCRIPT_DIR/build-version.sh" "1.21.11"

# Restore workspace to 26.1.2 (default)
echo ""
echo "Restoring workspace to 26.1.2 (default)..."
"$SCRIPT_DIR/switch-version.sh" "26.1.2"

echo ""
echo "=========================================="
echo "  ALL BUILDS COMPLETED SUCCESSFULLY!      "
echo "=========================================="
ls -lh "$SCRIPT_DIR/release/"*.jar
