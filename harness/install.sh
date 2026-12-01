#!/usr/bin/env bash
# Installs the KMP harness template into a target repository root.
#
#   harness/install.sh [--check] [--prune] <target-dir>
#
# Harness-owned files are overwritten on every run. Project-owned files are created
# only when missing. .cursor/harness.json records the version and the managed files.
#   --check  report drift between the target and this template; write nothing
#   --prune  delete files a previous install managed that this template no longer ships
set -euo pipefail

HARNESS_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
TEMPLATE_DIR="$HARNESS_DIR/template"
MANIFEST_REL=".cursor/harness.json"
PROJECT_OWNED="AGENTS.md
.cursor/mcp.json
.cursor/rules/project-config.mdc"

usage() {
  sed -n '2,9p' "$0" | sed 's/^# \{0,1\}//'
  exit 2
}

CHECK=0
PRUNE=0
TARGET=""
for arg in "$@"; do
  case "$arg" in
    --check) CHECK=1 ;;
    --prune) PRUNE=1 ;;
    -h|--help) usage ;;
    -*) echo "Unknown option: $arg" >&2; usage ;;
    *) [ -z "$TARGET" ] || usage; TARGET="$arg" ;;
  esac
done
[ -n "$TARGET" ] || usage
[ -d "$TARGET" ] || { echo "Target is not a directory: $TARGET" >&2; exit 2; }
TARGET="$(cd "$TARGET" && pwd)"
case "$TARGET/" in
  "$TEMPLATE_DIR/"*) echo "Target is inside the template folder; refusing." >&2; exit 2 ;;
esac
if [ "$CHECK" -eq 1 ] && [ "$PRUNE" -eq 1 ]; then
  echo "--check and --prune cannot be combined." >&2
  exit 2
fi

VERSION="$(sed -n 's/^## \[\{0,1\}\([0-9][0-9.]*\)\]\{0,1\}.*/\1/p' "$HARNESS_DIR/CHANGELOG.md" | head -n 1)"
[ -n "$VERSION" ] || { echo "Could not read the version from CHANGELOG.md" >&2; exit 1; }

is_project_owned() {
  printf '%s\n' "$PROJECT_OWNED" | grep -qxF "$1"
}

MANAGED="$(cd "$TEMPLATE_DIR" && find . -type f ! -name '.DS_Store' | sed 's|^\./||' | LC_ALL=C sort | while read -r f; do
  is_project_owned "$f" || printf '%s\n' "$f"
done)"

previous_managed() {
  local manifest="$TARGET/$MANIFEST_REL"
  [ -f "$manifest" ] || return 0
  sed -n '/"managed": \[/,/\]/p' "$manifest" | sed -n 's/^ *"\(.*\)",\{0,1\}$/\1/p'
}

previous_version() {
  local manifest="$TARGET/$MANIFEST_REL"
  [ -f "$manifest" ] || return 0
  sed -n 's/^ *"version": "\(.*\)",\{0,1\}$/\1/p' "$manifest"
}

STALE="$(previous_managed | while read -r f; do
  [ -n "$f" ] || continue
  printf '%s\n' "$MANAGED" | grep -qxF "$f" || printf '%s\n' "$f"
done)"

if [ "$CHECK" -eq 1 ]; then
  drift=0
  installed="$(previous_version)"
  if [ -z "$installed" ]; then
    echo "not installed: $MANIFEST_REL is missing"
    drift=1
  elif [ "$installed" != "$VERSION" ]; then
    echo "version: installed $installed, template $VERSION"
    drift=1
  fi
  while read -r f; do
    if [ ! -f "$TARGET/$f" ]; then
      echo "missing:  $f"; drift=1
    elif ! cmp -s "$TEMPLATE_DIR/$f" "$TARGET/$f"; then
      echo "modified: $f"; drift=1
    fi
  done <<EOF
$MANAGED
EOF
  printf '%s\n' "$PROJECT_OWNED" | while read -r f; do
    [ -f "$TARGET/$f" ] || echo "missing project-owned file: $f"
  done
  if [ -n "$STALE" ]; then
    printf '%s\n' "$STALE" | sed 's/^/stale:    /'
    drift=1
  fi
  if [ "$drift" -eq 0 ]; then
    echo "No drift: $TARGET matches harness $VERSION."
  fi
  exit "$drift"
fi

while read -r f; do
  mkdir -p "$(dirname "$TARGET/$f")"
  cp -p "$TEMPLATE_DIR/$f" "$TARGET/$f"
done <<EOF
$MANAGED
EOF
echo "Installed $(printf '%s\n' "$MANAGED" | grep -c .) harness-owned files (version $VERSION)."

printf '%s\n' "$PROJECT_OWNED" | while read -r f; do
  if [ -f "$TARGET/$f" ]; then
    echo "kept:   $f (project-owned)"
  else
    mkdir -p "$(dirname "$TARGET/$f")"
    cp -p "$TEMPLATE_DIR/$f" "$TARGET/$f"
    echo "seeded: $f (project-owned; fill in the placeholders)"
  fi
done

if [ -n "$STALE" ]; then
  if [ "$PRUNE" -eq 1 ]; then
    printf '%s\n' "$STALE" | while read -r f; do
      rm -f "$TARGET/$f"
      echo "pruned: $f"
      d="$(dirname "$TARGET/$f")"
      while [ "$d" != "$TARGET" ] && rmdir "$d" 2>/dev/null; do d="$(dirname "$d")"; done
    done
  else
    printf '%s\n' "$STALE" | sed 's/^/stale (rerun with --prune to delete): /'
  fi
fi

RECORDED="$MANAGED"
if [ -n "$STALE" ] && [ "$PRUNE" -eq 0 ]; then
  RECORDED="$(printf '%s\n%s\n' "$MANAGED" "$STALE" | LC_ALL=C sort)"
fi

{
  echo "{"
  echo "  \"version\": \"$VERSION\","
  echo "  \"managed\": ["
  printf '%s\n' "$RECORDED" | sed 's/.*/    "&",/' | sed '$ s/,$//'
  echo "  ]"
  echo "}"
} > "$TARGET/$MANIFEST_REL"
echo "Wrote $MANIFEST_REL."
