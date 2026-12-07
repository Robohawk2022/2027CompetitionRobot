# Claude Session Logs

This folder contains logs of AI coding assistant sessions. Each file documents what was done during a session, including:

- Files created, modified, or deleted
- Config changes
- Commands added
- Testing performed
- Known issues and TODOs

## Purpose

These logs help:
1. **Track changes** - Know what was modified and why
2. **Onboard new sessions** - AI assistants can read past logs for context
3. **Debug issues** - Trace when and why changes were made
4. **Team communication** - Human developers can see what AI assistants did

## File Naming

Files are named: `YYYY-MM-DD-brief-description.md`

Examples:
- `2025-01-15-add-shooter-subsystem.md`
- `2025-01-15-fix-arm-pid-tuning.md`
- `2025-01-16-refactor-swerve-commands.md`

## Rules

- **Never delete** existing log files
- **Always create** a new log at the end of each session
- **Be specific** about what changed and why
- **Include testing results** so issues can be traced

## Log File Template

Create a new markdown file for each session: `claude-docs/YYYY-MM-DD-brief-description.md`

```markdown
# Session: [Brief Description]

**Date**: YYYY-MM-DD
**Duration**: ~X minutes

## Summary

[1-2 sentence overview of what was accomplished]

## Changes Made

### Files Created
- `path/to/NewFile.java` - [description]

### Files Modified
- `path/to/ExistingFile.java` - [what changed and why]

### Files Deleted
- `path/to/RemovedFile.java` - [reason for deletion]

## Config Changes

- Added `Category/Parameter` with default value X
- Modified `Category/OtherParam` from X to Y

## Commands Added/Modified

| Command | Subsystem | Description |
|---------|-----------|-------------|
| `commandName()` | XxxSubsystem | [what it does] |

## Testing Done

- [ ] `./gradlew build` - passed/failed
- [ ] Simulation tested - [results]
- [ ] Specific tests run - [results]

## Known Issues / TODO

- [ ] Issue that needs follow-up
- [ ] Thing that wasn't finished

## Notes for Next Session

[Any context the next AI assistant (or human) should know]
```

Log at the end of every session, before switching tasks, after finishing a feature, and when blocked.
