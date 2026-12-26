#!/usr/bin/env bash
# Keeps the knowledge base current without anybody having to remember it, and has it asked before the code is searched.
# Claude Code runs this before and after every shell command and before every search, with the call as JSON on stdin.
set -uo pipefail
cd "${CLAUDE_PROJECT_DIR:-$(dirname "$0")/../..}" || exit 0
command -v jq > /dev/null || exit 0

call=$(cat)
event=$(jq -r '.hook_event_name // ""' <<< "$call")
command=$(jq -r '.tool_input.command // ""' <<< "$call")
map=(graphify-out/graph.json graphify-out/GRAPH_REPORT.md)

tell() {
    jq -n --arg event "$event" --arg text "$1" \
        '{hookSpecificOutput: {hookEventName: $event, additionalContext: $text}}'
}

runs_git() {
    grep -qE "(^|[^[:alnum:]_./-])git([[:space:]][^|;&]*)?[[:space:]]($1)([[:space:]]|$)" <<< "$command"
}

searches_code() {
    [[ -z $command ]] || grep -qE "(^|[^[:alnum:]_./-])(rg|git[[:space:]]+grep|e?grep[[:space:]]+(-[[:alnum:]-]+[[:space:]]+)*-[[:alnum:]]*[rR])" <<< "$command"
}

update() {
    local problem
    problem=$(tools/knowledge.sh update 2>&1 > /dev/null) && return
    tell "The knowledge base could not be updated: $(tail -n 3 <<< "$problem"). Run tools/knowledge.sh update and tell the user if it still fails."
    exit 0
}

if [[ $event == PreToolUse ]] && runs_git commit; then
    update
    git add -- "${map[@]}"
elif [[ $event == PostToolUse ]] && runs_git "merge|pull|rebase|cherry-pick|revert|am"; then
    update
    if [[ -n $(git status --porcelain -- "${map[@]}") ]]; then
        tell "This changed the code, so the knowledge base was drawn again. Commit graphify-out before pushing."
    fi
elif [[ $event == PreToolUse ]] && searches_code; then
    # Only a hint: silent where the program has not been fetched yet.
    UV_OFFLINE=1 tools/knowledge.sh hook-guard search <<< "$call" 2> /dev/null
fi
exit 0
