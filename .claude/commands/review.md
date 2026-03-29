# /review — Code quality review

## Usage
/review

## Behavior
Delegate to @reviewer agent.

1. The agent reads all source files and test files.
2. The agent evaluates against .claude/skills/review-checklist.md.
3. The agent produces a structured review report.

## Output
A markdown report with:
- Issues found (file, severity, description, fix suggestion)
- Summary counts per severity
- Overall quality assessment
