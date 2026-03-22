#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ARCHIVE_ROOT="$ROOT_DIR/.cleanup_archive"
TIMESTAMP="$(date +%Y%m%d_%H%M%S)"
DEST="$ARCHIVE_ROOT/$TIMESTAMP"

# Only temporary/local analysis folders are handled here.
# Intentionally does NOT touch ./builds so all old build jars are preserved.
TARGETS=(
  ".build_tmp"
  ".sprint_decompile"
)

moved_any=0
mkdir -p "$DEST"

for target in "${TARGETS[@]}"; do
  src="$ROOT_DIR/$target"
  if [[ -e "$src" ]]; then
    mv "$src" "$DEST/"
    echo "Archived: $target -> .cleanup_archive/$TIMESTAMP/"
    moved_any=1
  fi
done

if [[ "$moved_any" -eq 0 ]]; then
  rmdir "$DEST" 2>/dev/null || true
  echo "Nothing to clean."
else
  echo "Cleanup complete. Builds were not modified."
fi
