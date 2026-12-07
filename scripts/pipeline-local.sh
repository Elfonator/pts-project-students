#!/usr/bin/env bash
# Local stand-in for the example Jenkinsfile (no Jenkins required).
# Stages: environment → Maven suite → publish reports → refuse empty results.
#
# Usage:
#   ./scripts/pipeline-local.sh              # API suite (default)
#   ./scripts/pipeline-local.sh api
#   ./scripts/pipeline-local.sh gui
#   ./scripts/pipeline-local.sh demo-fail    # intentional red run
#
# Needs: Java 21+, Maven, running TestLab Shop backend (for api/gui),
#        and config/test.properties.
# Prefer FIXTURES_MODE=api + TEST_API_KEY from the environment for CI-like runs.

set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

SUITE="${1:-api}"
OUT_DIR="${PIPELINE_OUT_DIR:-pipeline-out}"
REPORT_DIR="target/surefire-reports"
ARTIFACT_SRC="target/artifacts"
MAVEN_STATUS=0

export HEADLESS="${HEADLESS:-true}"
export ALLOW_HTTP="${ALLOW_HTTP:-true}"

log() { printf '\n==> %s\n' "$*"; }
die() { printf 'ERROR: %s\n' "$*" >&2; exit 1; }

require_cmd() {
  command -v "$1" >/dev/null 2>&1 || die "Missing command: $1"
}

stage_environment() {
  log "Checkout & environment"
  require_cmd java
  require_cmd mvn
  java -version
  mvn -v
  if [[ "$SUITE" != "demo-fail" ]]; then
    [[ -f config/test.properties ]] || die "Missing config/test.properties (copy from config/test.example.properties)."
  fi
}

maven_profile_for() {
  case "$1" in
    api) echo suite-api ;;
    gui) echo suite-gui ;;
    mobile) echo suite-mobile ;;
    demo-fail) echo suite-demo-fail ;;
    *) die "Unknown suite '$1' (use api|gui|mobile|demo-fail)" ;;
  esac
}

stage_tests() {
  local profile
  profile="$(maven_profile_for "$SUITE")"
  log "Java tests (-P${profile})"

  # Preserve Maven exit code through the always-publish steps.
  set +e
  mvn -B -P"${profile}" clean test
  MAVEN_STATUS=$?
  set -e
}

stage_publish() {
  log "Publish results (always)"
  rm -rf "$OUT_DIR"
  mkdir -p "$OUT_DIR/surefire-reports" "$OUT_DIR/artifacts"

  local xml_count=0
  if [[ -d "$REPORT_DIR" ]]; then
    shopt -s nullglob
    local xmls=("$REPORT_DIR"/TEST-*.xml)
    xml_count="${#xmls[@]}"
    if [[ "$xml_count" -gt 0 ]]; then
      cp -a "${xmls[@]}" "$OUT_DIR/surefire-reports/"
    fi
    shopt -u nullglob
  fi

  if [[ -d "$ARTIFACT_SRC" ]]; then
    cp -a "$ARTIFACT_SRC"/. "$OUT_DIR/artifacts/" 2>/dev/null || true
  fi

  {
    printf 'surefire_xml_count=%s\n' "$xml_count"
    printf 'maven_exit_code=%s\n' "$MAVEN_STATUS"
    printf 'suite=%s\n' "$SUITE"
    printf 'published_at_utc=%s\n' "$(date -u +%Y-%m-%dT%H:%M:%SZ)"
  } > "$OUT_DIR/summary.txt"

  echo "Reports copied to: $OUT_DIR/"
  cat "$OUT_DIR/summary.txt"

  # Course rule: missing report is not success (Jenkins allowEmptyResults: false).
  if [[ "$xml_count" -eq 0 ]]; then
    die "No Surefire TEST-*.xml found under $REPORT_DIR — incomplete verification."
  fi
}

stage_decide() {
  log "Interpret result"
  if [[ "$MAVEN_STATUS" -ne 0 ]]; then
    die "Maven exited ${MAVEN_STATUS}. Pipeline must not be approved (failed tests)."
  fi
  echo "Suite finished with reports and exit code 0."
  echo "Inspect: $OUT_DIR/surefire-reports/ and $OUT_DIR/artifacts/"
}

stage_environment
stage_tests
stage_publish
stage_decide
