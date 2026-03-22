#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PLUGIN_DIR="$ROOT_DIR/BetaSprint"
LIB_JAR="$ROOT_DIR/libs/craftbukkit-1060 bukkit.jar"
BUILDS_DIR="$ROOT_DIR/builds"
TMP_DIR="$ROOT_DIR/.build_tmp"
CLASSES_DIR="$TMP_DIR/classes"

if [[ ! -d "$PLUGIN_DIR" ]]; then
  echo "Missing plugin directory: $PLUGIN_DIR" >&2
  exit 1
fi

if [[ ! -f "$LIB_JAR" ]]; then
  echo "Missing Bukkit jar: $LIB_JAR" >&2
  exit 1
fi

mkdir -p "$BUILDS_DIR"
rm -rf "$TMP_DIR"
mkdir -p "$CLASSES_DIR"

max_tenths=0
found_any=0
latest_jar=""
for built_jar in "$BUILDS_DIR"/BetaSprint_v*.jar; do
  if [[ ! -e "$built_jar" ]]; then
    continue
  fi

  filename="$(basename "$built_jar")"
  if [[ "$filename" =~ ^BetaSprint_v([0-9]+)\.([0-9]+)\.jar$ ]]; then
    major="${BASH_REMATCH[1]}"
    minor="${BASH_REMATCH[2]}"
    current_tenths=$((major * 10 + minor))
    if [[ $found_any -eq 0 || $current_tenths -gt $max_tenths ]]; then
      max_tenths=$current_tenths
      latest_jar="$built_jar"
      found_any=1
    fi
  fi
done

find "$PLUGIN_DIR/com" -name '*.java' -print0 | xargs -0 javac -Xlint:-options --release 8 -cp "$LIB_JAR" -d "$CLASSES_DIR"

if [[ $found_any -eq 1 ]]; then
  latest_dir="$TMP_DIR/latest"
  mkdir -p "$latest_dir"
  unzip -qq "$latest_jar" -d "$latest_dir"

  current_manifest="$TMP_DIR/current_manifest.txt"
  latest_manifest="$TMP_DIR/latest_manifest.txt"

  (
    find "$CLASSES_DIR" -type f -name '*.class' -print0 | sort -z | while IFS= read -r -d '' file; do
      rel_path="./${file#"$CLASSES_DIR"/}"
      hash_value="$(sha256sum "$file" | awk '{print $1}')"
      printf '%s  %s\n' "$hash_value" "$rel_path"
    done
    plugin_hash="$(sha256sum "$PLUGIN_DIR/plugin.yml" | awk '{print $1}')"
    printf '%s  %s\n' "$plugin_hash" "./plugin.yml"
  ) > "$current_manifest"

  (
    find "$latest_dir" -type f \( -name '*.class' -o -name 'plugin.yml' \) -print0 | sort -z | while IFS= read -r -d '' file; do
      rel_path="./${file#"$latest_dir"/}"
      hash_value="$(sha256sum "$file" | awk '{print $1}')"
      printf '%s  %s\n' "$hash_value" "$rel_path"
    done
  ) > "$latest_manifest"

  if cmp -s "$current_manifest" "$latest_manifest"; then
    current_major=$((max_tenths / 10))
    current_minor=$((max_tenths % 10))
    echo "No functional changes detected. Kept existing build: $BUILDS_DIR/BetaSprint_v${current_major}.${current_minor}.jar"
    exit 0
  fi
fi

if [[ $found_any -eq 0 ]]; then
  next_tenths=1
else
  next_tenths=$((max_tenths + 1))
fi

next_major=$((next_tenths / 10))
next_minor=$((next_tenths % 10))
next_version="${next_major}.${next_minor}"
output_jar="$BUILDS_DIR/BetaSprint_v${next_version}.jar"

jar cf "$output_jar" \
  -C "$CLASSES_DIR" . \
  -C "$PLUGIN_DIR" plugin.yml

echo "Built: $output_jar"
