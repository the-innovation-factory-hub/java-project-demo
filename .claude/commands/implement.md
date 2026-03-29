# /implement — Implement a validated analysis

## Usage
/implement <feature-slug>

The feature-slug must correspond to an existing analysis in `docs/analyses/<feature-slug>.md`.

## Behavior
Delegate to @developer agent in implementation mode.

1. Read the analysis document in `docs/analyses/<feature-slug>.md`.
2. Read all 4 files in docs/ to reload project context.
3. Implement following strict TDD, in this order:
   a. Domain model (entities, VOs) + domain tests
   b. Ports (interfaces — input and output)
   c. Application services + service unit tests (mock output ports)
   d. JPA entities + persistence mapper + repository adapter + persistence tests
   e. REST DTOs + REST mapper + controller + controller tests
   f. Exception handler (if new exceptions introduced)
   g. Configuration (if new beans needed)
4. After all code is written, run `./gradlew build`.
5. Fix any compilation errors or failing tests.
6. Report the result.

## Important
- Follow TDD: write the test FIRST, verify it fails, then write implementation.
- Never skip a layer. Even if a layer seems trivial, create the files.
- After implementation, the build MUST pass and ALL tests MUST be green.
