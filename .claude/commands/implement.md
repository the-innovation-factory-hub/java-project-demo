# /implement — Implement a validated analysis

## Usage
/implement <feature-slug>

The feature-slug must correspond to an existing analysis in `docs/analyses/<feature-slug>.md`.

## Behavior
Delegate to @developer agent in implementation mode.

1. Read the analysis document in `docs/analyses/<feature-slug>.md`.
2. Read all context docs (docs/architecture.md, docs/stack.md, docs/business-context.md, docs/component-overview.md) and .claude/skills/java-conventions.md.
3. Implement following the TDD procedure defined in @developer's Implementation Mode, including ALL mandatory test runs.

## TDD Enforcement
This command follows a "compilable red" TDD approach for Java:

For each testable layer (domain, application, persistence, REST):
1. Write the test class.
2. Create a minimal stub of the production class (just enough to compile, NOT enough to pass).
3. **RUN tests and verify they FAIL** (RED phase).
4. Implement the real logic.
5. **RUN tests and verify they PASS** (GREEN phase).
6. Refactor, re-run tests.

The test commands at each checkpoint:
- Domain:       `./gradlew test --tests "com.example.*.domain.*"`
- Application:  `./gradlew test --tests "com.example.*.domain.*" --tests "com.example.*.application.*"`
- Persistence:  `./gradlew test --tests "com.example.*.domain.*" --tests "com.example.*.application.*" --tests "com.example.*.infrastructure.adapter.out.*"`
- REST + Final: `./gradlew test`

After all layers: `./gradlew build`

## Important
- You MUST execute test commands at each checkpoint. This is not optional.
- Never move to the next layer if the current layer's tests are failing.
- Never skip a layer. Even if a layer seems trivial, create the files.
- Report RED/GREEN status explicitly after each test run in your output.
- After full implementation, the build MUST pass and ALL tests MUST be green.
