# /review-security — Security review

## Usage
/review-security

## Behavior
Delegate to @security-reviewer agent.

1. The agent reads all source files.
2. The agent evaluates against .claude/skills/security-checklist.md.
3. The agent produces a structured security report.

## Output
A markdown report with:
- Findings (file, severity, OWASP category, description, recommendation)
- Summary counts per severity
- Overall security assessment
