#!/bin/bash
# PreToolUse guard for Edit|Write: blocks edits to files CLAUDE.md says never to modify.
# Exit 2 = block (message goes back to Claude). Exit 0 = allow.
#
# Escape hatch for the 2027 upgrade or a deliberate regeneration:
#   ALLOW_PROTECTED_EDIT=1 claude        (set before starting the session)
# It only guards Edit/Write; shell commands (sed -i, redirects) are NOT covered. See claude-docs.

input_data=$(cat)
file_path=$(echo "$input_data" | jq -r '.tool_input.file_path // .tool_input.filePath // ""' 2>/dev/null)

[[ -z "$file_path" ]] && exit 0
[[ "$ALLOW_PROTECTED_EDIT" == "1" ]] && exit 0

reason=""
case "$file_path" in
    */vendordeps/*)           reason="vendordeps/ is managed by the WPILib extension" ;;
    */.wpilib/*)              reason=".wpilib/ is only changed during the 2027 upgrade" ;;
    */WPILib-License.md)      reason="WPILib-License.md must not be modified" ;;
    */LimelightHelpers.java)  reason="LimelightHelpers is vendor code (replace it with the vendor's file)" ;;
    */TunerConstants.java)    reason="TunerConstants is generated: regenerate it in Tuner X" ;;
esac

if [[ -n "$reason" ]]; then
    echo "BLOCKED: $file_path - $reason." >&2
    echo "If this change is intended (e.g. the 2027 upgrade), ask the user to restart with ALLOW_PROTECTED_EDIT=1." >&2
    exit 2
fi
exit 0
