#!/usr/bin/env bash
set -euo pipefail

# Supplied by the GitHub Actions workflow.
: "${BASE_URL:?BASE_URL is required}"
: "${ACCESS_TOKEN:?ACCESS_TOKEN is required}"

BASE_URL="${BASE_URL%/}"
CAMPAIGN_NAME="smoke-${GITHUB_RUN_ID:-local}-${GITHUB_RUN_ATTEMPT:-1}-$(date +%s)"

# Store responses temporarily and remove them when the script exits.
TEMP_DIR=$(mktemp -d)
trap 'rm -rf "$TEMP_DIR"' EXIT

# Fail the test if the HTTP status differs from the expected value.
assert_status() {
  local actual="$1"
  local expected="$2"
  local operation="$3"

  if [[ "$actual" != "$expected" ]]; then
    echo "FAIL: $operation — expected HTTP $expected, got $actual"
    exit 1
  fi
}

# ---------- Test 1: Create a campaign ----------

PAYLOAD=$(jq -n \
  --arg name "$CAMPAIGN_NAME" \
  '{name: $name, description: "Automated staging smoke test"}')

CREATE_STATUS=$(curl --silent --show-error \
  --connect-timeout 10 \
  --max-time 30 \
  --request POST \
  --header "Authorization: Bearer $ACCESS_TOKEN" \
  --header "Content-Type: application/json" \
  --data "$PAYLOAD" \
  --output "$TEMP_DIR/created.json" \
  --write-out '%{http_code}' \
  "$BASE_URL/api/campaigns")

assert_status "$CREATE_STATUS" "201" "Create campaign"

CAMPAIGN_ID=$(jq -er \
  '.id | select(. != null) | tostring | select(length > 0)' \
  "$TEMP_DIR/created.json")

jq -e --arg name "$CAMPAIGN_NAME" \
  '.name == $name' \
  "$TEMP_DIR/created.json" > /dev/null

echo "PASS: Create campaign"

# Encode the ID so it can safely be used in the URL.
ENCODED_ID=$(jq -rn --arg id "$CAMPAIGN_ID" '$id | @uri')

# ---------- Test 2: Retrieve the campaign ----------

GET_STATUS=$(curl --silent --show-error \
  --connect-timeout 10 \
  --max-time 30 \
  --header "Authorization: Bearer $ACCESS_TOKEN" \
  --output "$TEMP_DIR/retrieved.json" \
  --write-out '%{http_code}' \
  "$BASE_URL/api/campaigns/$ENCODED_ID")

assert_status "$GET_STATUS" "200" "Retrieve campaign"

jq -e \
  --arg id "$CAMPAIGN_ID" \
  --arg name "$CAMPAIGN_NAME" \
  '(.id | tostring) == $id and .name == $name' \
  "$TEMP_DIR/retrieved.json" > /dev/null

echo "PASS: Retrieve campaign"
echo "All campaign smoke tests passed"