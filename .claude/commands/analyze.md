# /analyze — Analyze a feature before implementation

## Usage
/analyze <feature description in natural language>

## Behavior
Delegate to @developer agent in analysis mode.

1. Read all 4 files in docs/ to load project context.
2. Read the current source code to understand existing state.
3. Produce a structured analysis document following the template in @developer agent's analysis mode specification.
4. Save the analysis to `docs/analyses/<feature-slug>.md`.
5. Present the analysis to the developer for validation.

## Important
- Do NOT write any code.
- Do NOT modify any existing files.
- The analysis must be validated by the developer before /implement is used.
- If the feature is unclear, ask clarifying questions BEFORE producing the analysis.
