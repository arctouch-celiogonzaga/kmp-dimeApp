#!/usr/bin/env bash
# Validates the harness: skill/rule/subagent frontmatter, relative links, stale paths,
# Cursor-only wording, ASCII text and US English spelling. Exits 1 on any failure.
#
#   harness/scripts/validate.sh
set -uo pipefail

HARNESS_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TEMPLATE_DIR="$HARNESS_DIR/template"
CURSOR_DIR="$TEMPLATE_DIR/.cursor"
FAILURES=0

fail() {
  echo "FAIL: $*"
  FAILURES=$((FAILURES + 1))
}

frontmatter() {
  awk 'NR == 1 && $0 != "---" { exit } NR > 1 && $0 == "---" { exit } NR > 1 { print }' "$1"
}

field() {
  frontmatter "$1" | sed -n "s/^$2: *//p" | head -n 1
}

rel() {
  printf '%s\n' "${1#"$HARNESS_DIR"/}"
}

# Skills: name matches folder, description present.
while IFS= read -r skill; do
  dir_name="$(basename "$(dirname "$skill")")"
  [ "$(head -n 1 "$skill")" = "---" ] || { fail "$(rel "$skill"): missing frontmatter"; continue; }
  name="$(field "$skill" name)"
  [ "$name" = "$dir_name" ] || fail "$(rel "$skill"): name '$name' does not match folder '$dir_name'"
  [ -n "$(field "$skill" description)" ] || fail "$(rel "$skill"): missing description"
done < <(find "$CURSOR_DIR/skills" -name SKILL.md | LC_ALL=C sort)

# Rules: .mdc only, valid frontmatter.
while IFS= read -r rule; do
  case "$rule" in
    *.mdc) ;;
    *) fail "$(rel "$rule"): rules must use the .mdc extension"; continue ;;
  esac
  [ "$(head -n 1 "$rule")" = "---" ] || { fail "$(rel "$rule"): missing frontmatter"; continue; }
  always="$(field "$rule" alwaysApply)"
  case "$always" in
    true|false) ;;
    *) fail "$(rel "$rule"): alwaysApply must be true or false" ;;
  esac
  [ -n "$(field "$rule" description)" ] || fail "$(rel "$rule"): missing description"
  if frontmatter "$rule" | grep -q '^globs: *\[ *\]'; then
    fail "$(rel "$rule"): omit globs instead of 'globs: []'"
  fi
done < <(find "$CURSOR_DIR/rules" -type f ! -name '.DS_Store' | LC_ALL=C sort)

# Subagents: name matches file, description present, read-only.
while IFS= read -r agent; do
  file_name="$(basename "$agent" .md)"
  [ "$(field "$agent" name)" = "$file_name" ] || fail "$(rel "$agent"): name does not match file name"
  [ -n "$(field "$agent" description)" ] || fail "$(rel "$agent"): missing description"
  [ "$(field "$agent" readonly)" = "true" ] || fail "$(rel "$agent"): must set readonly: true"
done < <(find "$CURSOR_DIR/agents" -name '*.md' | LC_ALL=C sort)

# Relative markdown links resolve.
check_links() {
  local doc dir target path
  while IFS= read -r doc; do
    dir="$(dirname "$doc")"
    grep -o '\]([^)]*)' "$doc" | sed 's/^](//; s/)$//; s/ .*//' | while IFS= read -r target; do
      case "$target" in
        ''|http://*|https://*|mailto:*|\#*) continue ;;
      esac
      path="${target%%#*}"
      [ -e "$dir/$path" ] || echo "FAIL: $(rel "$doc"): broken link '$target'"
    done
  done < <(find "$HARNESS_DIR" \( -name '*.md' -o -name '*.mdc' \) -not -path '*/.git/*' | LC_ALL=C sort)
}
link_hits="$(check_links)"
if [ -n "$link_hits" ]; then
  printf '%s\n' "$link_hits"
  FAILURES=$((FAILURES + $(printf '%s\n' "$link_hits" | wc -l)))
fi

# Content checks. docs/ and CHANGELOG.md are historical records, so they are only checked for ASCII.
CONTENT_PATHS=("$TEMPLATE_DIR" "$HARNESS_DIR/README.md" "$HARNESS_DIR/install.sh")
ALL_TEXT_PATHS=("${CONTENT_PATHS[@]}" "$HARNESS_DIR/CHANGELOG.md" "$HARNESS_DIR/docs" "$HARNESS_DIR/scripts")

strip_urls() {
  sed -E 's#https?://[^ )>"`]+##g'
}

report_matches() {
  local label="$1" pattern="$2" flags="$3"
  local hits
  hits="$(grep -rnI $flags -E "$pattern" "${CONTENT_PATHS[@]}" 2>/dev/null \
    | while IFS= read -r line; do
        content="${line#*:*:}"
        if printf '%s\n' "$content" | strip_urls | grep -q $flags -E "$pattern"; then
          printf '%s\n' "$line"
        fi
      done)"
  if [ -n "$hits" ]; then
    printf '%s\n' "$hits" | while IFS= read -r line; do echo "FAIL: $label: $(rel "$line")"; done
    FAILURES=$((FAILURES + $(printf '%s\n' "$hits" | wc -l)))
  fi
}

report_matches "stale path" '(\.ai/|\.agents/|android-skills(/|-mcp|\.config|\*\*|`? MCP)|kmp-skills\.config|ai-add-tool|android-mcp|mobile_[a-z]|perfetto-trace-analysis)' ""
report_matches "non-Cursor tool" '\b(Copilot|Firebender|Claude|Windsurf|Gemini|Codex|Cline|Aider)\b' ""
report_matches "British spelling" '\b(behaviour|colour|favour|honour|neighbour|centre|licence|catalogue|analys(e|ed|es|ing)|initialis|organis|recognis|optimis|minimis|maximis|prioritis|summaris|serialis|normalis|customis|authoris|standardis|utilis|categoris|synchronis|visualis|finalis|whilst|amongst|judgement|modelled|labelled|signalled|travelled)' "-i"

ascii_hits="$(LC_ALL=C grep -rnI '[^[:print:][:space:]]' "${ALL_TEXT_PATHS[@]}" 2>/dev/null)"
if [ -n "$ascii_hits" ]; then
  printf '%s\n' "$ascii_hits" | while IFS= read -r line; do echo "FAIL: non-ASCII: $(rel "$line")"; done
  FAILURES=$((FAILURES + $(printf '%s\n' "$ascii_hits" | wc -l)))
fi

# Leftovers that must not ship.
while IFS= read -r junk; do
  fail "$(rel "$junk"): remove this file"
done < <(find "$HARNESS_DIR" -name '.DS_Store' -not -path '*/.git/*')

if [ "$FAILURES" -eq 0 ]; then
  echo "OK: harness is valid."
  exit 0
fi
echo "$FAILURES problem(s) found."
exit 1
