# /review-architecture — Architecture compliance review

## Usage
/review-architecture

## Behavior
Delegate to @architecture-reviewer agent.

1. The agent reads all source files.
2. The agent evaluates against .claude/skills/architecture-checklist.md and docs/architecture.md.
3. The agent produces a structured architecture report.

## Output
A markdown report with:
- Violations (file, severity, rule violated, description, fix)
- Dependency matrix between layers
- Overall architecture health: CLEAN / MINOR_DRIFT / MAJOR_DRIFT / BROKEN
