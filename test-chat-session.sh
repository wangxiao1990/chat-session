#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"

echo "Using API base URL: $BASE_URL"

# 1. Create a chat session
create_response=$(curl -s -X POST "$BASE_URL/chat-sessions" -H "Content-Type: application/json")
echo "Create session response: $create_response"

session_id=$(python3 -c 'import json, sys; obj = json.load(sys.stdin); print(obj.get("sessionId", ""))' <<<"$create_response")

if [[ -z "$session_id" ]]; then
  echo "Failed to parse sessionId from create response"
  exit 1
fi

echo "Created session: $session_id"

# 2. Send a user message
send_response=$(curl -s -X POST "$BASE_URL/chat-sessions/$session_id/messages" \
  -H "Content-Type: application/json" \
  -d '{"content": "Hello, I need help with my order."}')
echo "Send message response: $send_response"

# 3. Retrieve conversation history
history_response=$(curl -s -X GET "$BASE_URL/chat-sessions/$session_id/messages")
echo "Conversation history: $history_response"

# 4. End the session
end_response=$(curl -s -o /dev/null -w "%{http_code}" -X DELETE "$BASE_URL/chat-sessions/$session_id")
echo "End session HTTP status: $end_response"

if [[ "$end_response" != "204" ]]; then
  echo "Failed to end session"
  exit 1
fi

echo "Chat session flow completed successfully."
