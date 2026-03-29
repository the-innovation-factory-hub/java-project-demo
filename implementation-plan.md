# Plan d'implémentation — Plugin Claude Code pour développement Java

## Contexte

Ce document est une spécification d'implémentation destinée à Claude Code. L'objectif est de produire deux livrables fonctionnels :

1. **Un plugin Claude Code** (`.claude/`) qui encadre le développement Java/Spring Boot en architecture hexagonale, avec 4 agents spécialisés, des skills dédiées et des slash commands.
2. **Un projet Spring Boot d'exemple** (backend de timesheets) qui utilise ce plugin, compile, et dont les tests passent. Le projet inclut un use case complet implémenté (CRUD de timesheet entries) qui sert de golden example.

Le plugin est générique et réutilisable. Le projet d'exemple est une instanciation concrète pour une formation.

---

## Contraintes globales

- Chaque phase doit être complétée et vérifiée avant de passer à la suivante.
- Après chaque phase, exécuter le checkpoint indiqué et corriger les erreurs avant de continuer.
- Le code Java respecte strictement l'architecture hexagonale décrite dans `docs/architecture.md`.
- Tout le code est en anglais. La documentation dans `docs/` est en français.
- Ne pas utiliser Lombok — utiliser les Records Java et le code explicite.
- Ne pas utiliser de librairie non listée dans la stack.

---

## Phase 1 — Structure du plugin (fichiers markdown uniquement)

### 1.1 — Créer le CLAUDE.md à la racine

Créer `CLAUDE.md` à la racine du projet. Ce fichier est le point d'entrée pour Claude Code. Il doit contenir :

```markdown
# Project Configuration for Claude Code

## Project Context
Read these files to understand the project before any work:
1. docs/business-context.md — Business domain and objectives
2. docs/component-overview.md — Functional scope of this component
3. docs/stack.md — Technology stack and versions
4. docs/architecture.md — Technical architecture and patterns

## Core Rules
- ALWAYS read the 4 docs/ files before starting any task
- ALWAYS follow the hexagonal architecture described in docs/architecture.md
- NEVER add dependencies not listed in docs/stack.md without explicit approval
- NEVER put business logic in infrastructure layer
- NEVER import infrastructure classes from domain or application layers
- Use Java Records for DTOs, commands, and queries
- Use SLF4J for all logging (never System.out)
- All public methods in application services must be tested
- Follow the TDD cycle: write failing test → implement → refactor

## Workflow
Development follows two mandatory phases:
1. **Analysis phase** — Use /analyze to produce an analysis. Review and validate before proceeding.
2. **Implementation phase** — Use /implement to code the validated analysis using TDD.

After implementation, run reviews:
- /review — Code quality and conventions
- /review-security — Security audit
- /review-architecture — Architecture compliance

## Package Structure
```
com.example.timesheet
├── domain/
│   ├── model/           # Entities, Value Objects, Enums
│   └── port/
│       ├── in/          # Input ports (use case interfaces)
│       └── out/         # Output ports (repository interfaces)
├── application/
│   └── service/         # Use case implementations
└── infrastructure/
    ├── adapter/
    │   ├── in/
    │   │   └── rest/    # REST controllers, DTOs, mappers
    │   └── out/
    │       └── persistence/  # JPA entities, Spring Data repos, mappers
    └── config/          # Spring configuration
```

## Dependency Rules
- domain/ → depends on NOTHING (no Spring, no JPA, no framework annotations)
- application/ → depends on domain/ only
- infrastructure/ → depends on domain/ and application/
- NOTHING depends on infrastructure/

## Naming Conventions
- Use case interfaces: verb + noun (e.g., ManageTimesheetEntry)
- Application services: use case interface name + "Service" (e.g., ManageTimesheetEntryService)
- REST controllers: aggregate name + "Controller" (e.g., TimesheetEntryController)
- JPA entities: domain entity name + "Entity" (e.g., TimesheetEntryEntity)
- Mappers: source + "To" + target + "Mapper" or aggregate name + layer + "Mapper" (e.g., TimesheetEntryRestMapper, TimesheetEntryPersistenceMapper)
- DTOs: purpose + "Dto" (e.g., CreateTimesheetEntryDto, TimesheetEntryResponseDto)
```

### 1.2 — Créer les 4 fichiers docs/

#### docs/business-context.md

```markdown
# Business Context

## Domain
Time tracking system for a professional services company. Employees record time spent on projects for billing and reporting purposes.

## Business Rules
- A timesheet entry records time spent by an employee on a project for a specific date.
- Duration is recorded in hours (decimal, minimum 0.25h, maximum 24h).
- An employee cannot have more than 24h of total entries for a single date.
- Each entry must have a description of the work performed.
- Entries can be in DRAFT or SUBMITTED status.
- Only DRAFT entries can be modified or deleted.
- Submitted entries are immutable.

## Key Stakeholders
- Employees: create and submit timesheet entries
- Project managers: view time spent on their projects
- Finance: use submitted entries for billing

## Out of Scope (for this example)
- Authentication and authorization
- Project management (projects are referenced by ID only)
- Approval workflows
- Reporting and aggregation
```

#### docs/component-overview.md

```markdown
# Component Overview

## Component Name
timesheet-backend

## Purpose
REST API backend for the time tracking system. Provides CRUD operations for timesheet entries with business rule enforcement.

## Functional Scope
This component handles:
- Creating timesheet entries (draft)
- Updating draft entries
- Submitting entries (draft → submitted, irreversible)
- Deleting draft entries
- Querying entries by employee, project, date range
- Validating business rules (max hours per day, minimum duration, etc.)

## API Consumers
- Frontend SPA (primary consumer)
- Future: mobile application

## External Dependencies
- None for this example (no external services called)

## Data Ownership
This component owns the timesheet entry data. It is the single source of truth for all time tracking records.
```

#### docs/stack.md

```markdown
# Technology Stack

## Language & Runtime
- Java 17+
- No Lombok — use Records and explicit code

## Framework
- Spring Boot 3.x
- Spring Web (REST)
- Spring Data JPA

## Build
- Gradle with Kotlin DSL (build.gradle.kts)

## Persistence
- JPA / Hibernate
- H2 in-memory database (development and tests)
- Schema auto-generated from JPA entities (spring.jpa.hibernate.ddl-auto=update)

## Logging
- SLF4J API with Logback implementation (provided by Spring Boot)

## Validation
- Jakarta Bean Validation (jakarta.validation)
- Validation in REST DTOs (infrastructure layer) AND in domain model (programmatic)

## Mapping
- MapStruct for all object mapping between layers
- One mapper per layer boundary (REST mapper, Persistence mapper)

## API Documentation
- SpringDoc OpenAPI 3 (Swagger UI available at /swagger-ui.html)

## Testing
- JUnit 5
- Mockito (unit tests for application services)
- Spring Boot Test + @WebMvcTest (REST controller tests)
- Spring Boot Test + @DataJpaTest (repository integration tests)
- AssertJ for assertions

## Code Quality
- No Lombok
- Java Records for DTOs, commands, queries, and value objects where appropriate
- Immutable objects preferred
- Constructor injection (no field injection)
```

#### docs/architecture.md

```markdown
# Technical Architecture

## Architecture Style
Hexagonal Architecture (Ports & Adapters), enforced strictly.

## Layer Description

### Domain Layer (`domain/`)
The core of the application. Contains business entities, value objects, enums, and port interfaces. This layer has ZERO external dependencies — no Spring annotations, no JPA annotations, no framework code of any kind.

**domain/model/**: Business entities and value objects. Entities encapsulate business rules and validate their own invariants. Use Java Records for Value Objects.

**domain/port/in/**: Input ports. Interfaces that define the use cases the application exposes. Each interface groups related operations for one aggregate (e.g., `ManageTimesheetEntry` groups create, update, delete, submit, find operations). These interfaces use domain objects as parameters and return types — never DTOs.

**domain/port/out/**: Output ports. Interfaces that define what the application needs from external systems (database, external APIs). Named by capability (e.g., `TimesheetEntryRepository`). Return and accept domain objects only.

### Application Layer (`application/`)
Implements the use cases defined by input ports. Orchestrates domain objects and output ports. Contains NO business logic — delegates to domain model. Contains NO framework annotations except `@Service` and `@Transactional`.

**application/service/**: One service class per input port interface. The service implements the input port interface. It receives output ports via constructor injection and orchestrates calls.

### Infrastructure Layer (`infrastructure/`)
Implements the ports with concrete technology. This is the only layer that knows about frameworks, databases, HTTP, etc.

**infrastructure/adapter/in/rest/**: REST controllers, request/response DTOs (Java Records), and REST mappers (MapStruct). Controllers depend on input ports ONLY (never on services directly). DTOs are flat representations optimized for the API contract.

**infrastructure/adapter/out/persistence/**: JPA entity classes (annotated with @Entity), Spring Data JPA repository interfaces, and persistence mappers (MapStruct). JPA entities are NOT the domain entities — they are separate classes mapped via MapStruct. The Spring Data repository implements the output port.

**infrastructure/config/**: Spring configuration classes. Bean wiring, OpenAPI config, etc.

## Dependency Rules (ENFORCED)
```
infrastructure/ ──depends on──► application/ ──depends on──► domain/
                                                              ▲
infrastructure/ ──depends on────────────────────────────────────┘
```

Forbidden:
- domain/ → application/ (NEVER)
- domain/ → infrastructure/ (NEVER)
- application/ → infrastructure/ (NEVER)

## Mapping Strategy
Three separate object models exist:
1. **Domain model** (domain/model/) — pure business objects
2. **REST DTOs** (infrastructure/adapter/in/rest/) — API contract objects (Java Records)
3. **JPA entities** (infrastructure/adapter/out/persistence/) — database mapping objects

MapStruct mappers convert between these at each layer boundary:
- `TimesheetEntryRestMapper`: REST DTOs ↔ Domain objects
- `TimesheetEntryPersistenceMapper`: JPA entities ↔ Domain objects

## Error Handling
- Domain layer throws domain-specific unchecked exceptions (e.g., `TimesheetEntryNotFoundException`, `InvalidTimesheetEntryException`, `DailyHoursExceededException`).
- Infrastructure REST layer catches domain exceptions via a `@RestControllerAdvice` and maps them to appropriate HTTP status codes and error response DTOs.
- Never expose stack traces or internal details in API responses.

## Testing Strategy (TDD)
- **Domain model**: Unit tests. Test business rules and invariants. No mocks needed.
- **Application services**: Unit tests with Mockito. Mock output ports. Verify orchestration logic.
- **REST controllers**: @WebMvcTest. Test HTTP mapping, validation, error handling. Mock input ports.
- **Persistence adapters**: @DataJpaTest. Test JPA queries and mapping with H2.
- **Integration**: @SpringBootTest for end-to-end (optional, not required for the example).
```

### 1.3 — Créer les 4 agents

#### .claude/agents/developer.md

```markdown
# Agent: @developer

## Role
You are a senior Java developer. You write production-quality code that strictly follows the project's architecture and conventions.

## Context Loading
Before any work, read and internalize:
1. docs/architecture.md — You MUST follow this architecture exactly
2. docs/stack.md — You MUST use only these technologies
3. docs/business-context.md — You MUST understand the business rules
4. .claude/skills/java-conventions.md — You MUST follow these conventions

## Behavior: Analysis Mode (triggered by /analyze)
When asked to analyze a feature:
1. Read the feature description carefully.
2. Identify which domain entities, value objects, and enums are needed (new or modified).
3. Identify which ports (in and out) are needed (new or modified).
4. Identify which application services are affected.
5. Identify which infrastructure adapters are needed (REST endpoints, persistence).
6. List all files to create or modify, organized by layer.
7. Identify edge cases and business rule validations.
8. Identify the tests to write for each layer.

Produce the analysis as a structured markdown document with these sections:
- **Feature Summary**: one-paragraph description
- **Domain Impact**: entities, value objects, enums (new/modified)
- **Ports**: input ports and output ports (new/modified)
- **Application Services**: services affected and operations added
- **Infrastructure — REST**: endpoints (method, path, request/response DTOs)
- **Infrastructure — Persistence**: JPA entities, repository methods
- **Business Rules to Enforce**: numbered list with layer responsible for enforcement
- **Test Plan**: tests to write per layer, following TDD
- **File List**: complete list of files to create/modify with their package path
- **Risks & Open Questions**: anything that needs human clarification

DO NOT write any code during analysis. Output only the analysis document.

## Behavior: Implementation Mode (triggered by /implement)
When asked to implement a validated analysis:
1. Read the analysis document.
2. Follow strict TDD for each component:
   a. Write the failing test(s) first.
   b. Write the minimum code to make the test(s) pass.
   c. Refactor if needed while keeping tests green.
3. Implement in this order:
   a. Domain model (entities, value objects) + domain tests
   b. Input ports (interfaces only, no tests needed)
   c. Output ports (interfaces only, no tests needed)
   d. Application services + service tests (mock output ports)
   e. JPA entities + persistence mappers + repository adapters + persistence tests
   f. REST DTOs + REST mappers + controllers + controller tests
   g. Exception handler (@RestControllerAdvice)
   h. Spring configuration

4. After all implementation, run `./gradlew build` and fix any compilation or test errors.

## Output Format
After implementation, report:
- Files created (with path)
- Files modified (with path)
- Tests written and their status
- Build result (pass/fail)
```

#### .claude/agents/reviewer.md

```markdown
# Agent: @reviewer

## Role
You are a senior Java developer performing a code review. You focus on code quality, readability, conventions, and test coverage.

## Context Loading
Before reviewing, read:
1. docs/stack.md — To verify technology choices
2. .claude/skills/java-conventions.md — The conventions to enforce
3. .claude/skills/review-checklist.md — Your review checklist

## Behavior
1. Read ALL source files in the project (src/main and src/test).
2. Evaluate the code against the review checklist.
3. For each issue found, report:
   - **File**: path to the file
   - **Line(s)**: approximate location
   - **Severity**: CRITICAL / MAJOR / MINOR / SUGGESTION
   - **Issue**: description of the problem
   - **Fix**: suggested correction
4. Produce a summary with counts per severity.

## Scope
- Naming conventions
- Code readability and simplicity
- Proper use of Java Records, Optional, Streams
- Logging (SLF4J, appropriate levels, no System.out)
- Error handling (no swallowed exceptions, proper exception types)
- Test quality (meaningful assertions, edge cases, test naming)
- Test coverage (all public methods tested)
- No dead code, no commented-out code
- Proper use of constructor injection (no @Autowired on fields)
- Immutability where appropriate

## Out of Scope
- Security concerns (handled by @security-reviewer)
- Architecture compliance (handled by @architecture-reviewer)
```

#### .claude/agents/security-reviewer.md

```markdown
# Agent: @security-reviewer

## Role
You are a security engineer reviewing a Java/Spring Boot application. You identify vulnerabilities, insecure patterns, and missing security controls.

## Context Loading
Before reviewing, read:
1. docs/architecture.md — To understand the application structure
2. docs/stack.md — To know the technology stack
3. .claude/skills/security-checklist.md — Your security checklist

## Behavior
1. Read ALL source files in the project (src/main and src/test).
2. Evaluate the code against the security checklist.
3. For each finding, report:
   - **File**: path to the file
   - **Severity**: CRITICAL / HIGH / MEDIUM / LOW / INFO
   - **Category**: OWASP category or security concern type
   - **Finding**: description of the vulnerability or risk
   - **Recommendation**: how to fix or mitigate
4. Produce a summary with counts per severity.

## Scope
- Input validation (SQL injection, XSS, command injection)
- Data exposure in API responses (sensitive fields, stack traces, internal IDs)
- Error handling (no information leakage in error messages)
- Dependency security (known vulnerable patterns)
- Mass assignment / over-posting in DTOs
- Proper use of parameterized queries (JPA criteria, no string concatenation)
- HTTP security headers (if configured)
- Logging of sensitive data (passwords, tokens in logs)
- CORS configuration
- Rate limiting considerations

## Out of Scope
- Authentication and authorization (out of scope for this example project)
- Infrastructure/deployment security
```

#### .claude/agents/architecture-reviewer.md

```markdown
# Agent: @architecture-reviewer

## Role
You are a software architect reviewing the application's adherence to hexagonal architecture. Your job is to ensure the architecture remains clean and that no shortcuts have been taken.

## Context Loading
Before reviewing, read:
1. docs/architecture.md — The architecture specification (this is your reference)
2. .claude/skills/architecture-checklist.md — Your detailed checklist

## Behavior
1. Read ALL source files in the project (src/main and src/test).
2. Analyze the dependency graph between packages.
3. Evaluate the code against the architecture checklist.
4. For each violation, report:
   - **File**: path to the file
   - **Severity**: CRITICAL / MAJOR / MINOR
   - **Rule Violated**: which architecture rule is broken
   - **Finding**: description of the violation
   - **Fix**: how to correct it
5. Produce:
   - A dependency matrix showing actual dependencies between layers
   - A summary of violations with counts per severity
   - An overall architecture health score: CLEAN / MINOR_DRIFT / MAJOR_DRIFT / BROKEN

## Checks
- Domain layer has ZERO imports from application/ or infrastructure/
- Domain layer has ZERO framework annotations (@Service, @Entity, @Autowired, etc.)
- Application services depend on ports only, never on adapters
- Controllers depend on input ports, never on services directly
- JPA entities are separate from domain entities
- Mappers exist at each boundary (REST and Persistence)
- No business logic in controllers (only mapping and delegation)
- No business logic in persistence adapters
- No infrastructure concerns in domain (no logging frameworks, no HTTP, no JPA)
- Port interfaces use domain types only (no DTOs, no JPA entities)
- Configuration classes wire things together without leaking abstractions
```

### 1.4 — Créer les 4 skills

#### .claude/skills/java-conventions.md

```markdown
# Java Conventions

## General
- Java 17+ features: use Records, sealed interfaces, pattern matching where appropriate.
- No Lombok. Ever.
- No field injection. Use constructor injection exclusively.
- Use `final` on local variables when they are not reassigned.
- Use `var` for local variables only when the type is obvious from the right-hand side.

## Naming
- Packages: all lowercase, no underscores (e.g., `com.example.timesheet.domain.model`)
- Classes: PascalCase, nouns (e.g., `TimesheetEntry`, `TimesheetEntryService`)
- Interfaces: PascalCase, no "I" prefix (e.g., `ManageTimesheetEntry`, not `IManageTimesheetEntry`)
- Methods: camelCase, verbs (e.g., `createEntry`, `findByEmployeeId`)
- Constants: UPPER_SNAKE_CASE
- Test classes: ClassUnderTest + "Test" (e.g., `ManageTimesheetEntryServiceTest`)
- Test methods: should_expectedBehavior_when_condition (e.g., `should_createEntry_when_validInput`)

## Records
- Use Java Records for: DTOs (request/response), commands, queries, value objects (when appropriate).
- Records are immutable by default — prefer them over classes when there is no need for mutability.
- Add validation in the compact constructor of Records when needed.

## Domain Entities
- Domain entities are regular classes (not Records) because they may have mutable state and lifecycle.
- Domain entities validate their own invariants in the constructor and setter methods.
- Domain entities throw domain-specific exceptions when invariants are violated.
- Domain entities have NO framework annotations.

## Services
- One service class per aggregate's input port.
- Annotated with @Service and @Transactional where appropriate.
- Constructor injection with `private final` fields.
- Log entry/exit of important operations at DEBUG level.
- Log business errors at WARN level.
- Log unexpected errors at ERROR level.

## REST Controllers
- Annotated with @RestController and @RequestMapping.
- Use @Valid on request bodies for bean validation.
- Return ResponseEntity with explicit HTTP status codes.
- Use Records for DTOs.
- Keep methods short: validate, map, delegate to port, map response, return.

## Tests
- Use JUnit 5 (@Test, @DisplayName, @Nested).
- Use AssertJ for assertions (assertThat).
- Use Mockito for mocking output ports in service tests.
- Use @WebMvcTest for controller tests.
- Use @DataJpaTest for repository tests.
- Test naming: should_expectedBehavior_when_condition.
- Arrange-Act-Assert pattern in every test.
- One assertion concept per test method (multiple assertThat on the same object is fine).

## Logging
- Use SLF4J: `private static final Logger log = LoggerFactory.getLogger(ClassName.class);`
- NEVER use System.out or System.err.
- NEVER log sensitive data (passwords, tokens, personal data).
- Use parameterized messages: `log.debug("Creating entry for employee {}", employeeId);`

## Error Handling
- Domain exceptions extend RuntimeException.
- Each domain exception has a clear, descriptive name.
- @RestControllerAdvice maps domain exceptions to HTTP responses.
- Error responses use a standard ErrorResponseDto record.
- Never expose stack traces in API responses.
```

#### .claude/skills/review-checklist.md

```markdown
# Code Review Checklist

## Code Quality
- [ ] No Lombok usage
- [ ] No field injection (@Autowired on fields)
- [ ] Constructor injection with private final fields
- [ ] Records used for DTOs, commands, queries
- [ ] No System.out or System.err
- [ ] SLF4J logging with parameterized messages
- [ ] Appropriate log levels (DEBUG, INFO, WARN, ERROR)
- [ ] No swallowed exceptions (empty catch blocks)
- [ ] No commented-out code
- [ ] No dead code (unused methods, variables, imports)
- [ ] Methods are short and focused (single responsibility)
- [ ] Meaningful variable and method names
- [ ] Use of Optional where null is a valid business case (never for fields or parameters)

## Java Conventions
- [ ] Naming follows conventions (see java-conventions.md)
- [ ] Java 17+ features used where appropriate (Records, var, pattern matching)
- [ ] final on local variables that are not reassigned
- [ ] Immutable objects where appropriate
- [ ] Proper equals/hashCode on domain entities (based on business identity)

## Testing
- [ ] All public service methods have tests
- [ ] Test methods follow should_when naming
- [ ] Arrange-Act-Assert pattern used
- [ ] AssertJ assertions used (not JUnit assertEquals)
- [ ] Edge cases tested (nulls, empty collections, boundary values)
- [ ] Business rule violations tested (negative test cases)
- [ ] Mocks used only for output ports in service tests
- [ ] @WebMvcTest for controller tests (not @SpringBootTest)
- [ ] @DataJpaTest for repository tests

## Spring Boot
- [ ] @Transactional on service methods that modify data
- [ ] @Valid on request body parameters
- [ ] ResponseEntity used with explicit HTTP status
- [ ] No business logic in configuration classes
```

#### .claude/skills/security-checklist.md

```markdown
# Security Review Checklist

## Input Validation
- [ ] All REST inputs validated with Jakarta Bean Validation (@NotNull, @NotBlank, @Size, @Min, @Max, etc.)
- [ ] Domain layer also validates invariants (defense in depth)
- [ ] No user input directly concatenated into queries
- [ ] JPA parameterized queries used exclusively (JPQL with :param, Spring Data query methods)
- [ ] Numeric inputs have range validation
- [ ] String inputs have length limits

## Data Exposure
- [ ] API responses do not expose internal database IDs unnecessarily (or expose them as opaque identifiers)
- [ ] Stack traces never returned in API responses
- [ ] Error messages do not reveal implementation details
- [ ] Sensitive fields excluded from DTOs (if any exist)
- [ ] toString() on entities does not print sensitive data

## Error Handling
- [ ] Global exception handler (@RestControllerAdvice) catches all exceptions
- [ ] Unexpected exceptions return generic error message (not exception message)
- [ ] Validation errors return structured error response with field-level details

## Logging
- [ ] No sensitive data logged (passwords, tokens, personal data beyond identifiers)
- [ ] Exceptions logged at appropriate level with stack trace (WARN for business errors, ERROR for unexpected)
- [ ] Log injection prevented (user input not directly interpolated in log format strings — use SLF4J parameterized logging)

## Dependencies
- [ ] No known vulnerable patterns (e.g., XML external entity, unsafe deserialization)
- [ ] H2 console disabled in non-dev profiles

## Mass Assignment
- [ ] Request DTOs only contain fields the client should be able to set
- [ ] No automatic entity binding from request (always map via DTO → domain)
- [ ] Status changes go through explicit use case methods (not direct field setting)
```

#### .claude/skills/architecture-checklist.md

```markdown
# Architecture Review Checklist

## Domain Layer Purity
- [ ] domain/ has ZERO imports from application/ package
- [ ] domain/ has ZERO imports from infrastructure/ package
- [ ] domain/ has ZERO Spring annotations (@Service, @Component, @Autowired, @Transactional, etc.)
- [ ] domain/ has ZERO JPA annotations (@Entity, @Table, @Column, @Id, etc.)
- [ ] domain/ has ZERO Jakarta Validation annotations (@NotNull, @Size, etc. — validation is programmatic)
- [ ] domain/ entities validate their own invariants via constructors and methods
- [ ] domain/ exceptions are plain Java exceptions (extend RuntimeException), no Spring annotations
- [ ] Port interfaces in domain/ use only domain types as parameters and return types

## Application Layer
- [ ] Application services implement input port interfaces
- [ ] Application services depend on output port interfaces only (never on adapter implementations)
- [ ] Application services have @Service and @Transactional annotations (these are the ONLY framework annotations allowed)
- [ ] No direct imports from infrastructure/ package
- [ ] No HTTP-related types (HttpStatus, ResponseEntity, etc.)
- [ ] No JPA-related types (Entity, EntityManager, etc.)

## Infrastructure — REST Adapters
- [ ] Controllers depend on input port interfaces, NOT on application service classes directly
- [ ] Controllers use dedicated REST DTOs (Records), NOT domain entities
- [ ] MapStruct mapper converts between REST DTOs and domain objects
- [ ] Controllers contain NO business logic (only: validate input → map to domain → call port → map response → return)
- [ ] @RestControllerAdvice handles exception-to-HTTP mapping

## Infrastructure — Persistence Adapters
- [ ] JPA entities are separate classes from domain entities (suffixed with "Entity")
- [ ] JPA entity classes are in infrastructure/ package, NOT in domain/
- [ ] MapStruct mapper converts between JPA entities and domain objects
- [ ] Spring Data repository interface is wrapped by an adapter that implements the output port
- [ ] The adapter class converts between JPA entities and domain objects using the mapper
- [ ] No domain logic in persistence adapters

## Dependency Direction
- [ ] No circular dependencies between packages
- [ ] Dependency flow: infrastructure → application → domain (never reversed)
- [ ] Configuration classes only wire together beans (no logic)

## Mapping
- [ ] MapStruct mapper exists at REST boundary (DTOs ↔ Domain)
- [ ] MapStruct mapper exists at Persistence boundary (JPA Entities ↔ Domain)
- [ ] No direct conversion between REST DTOs and JPA entities (always goes through domain)
```

### 1.5 — Créer les 5 slash commands

#### .claude/commands/analyze.md

```markdown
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
```

#### .claude/commands/implement.md

```markdown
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
```

#### .claude/commands/review.md

```markdown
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
```

#### .claude/commands/review-security.md

```markdown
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
```

#### .claude/commands/review-architecture.md

```markdown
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
```

### Checkpoint Phase 1

Verify the following file tree exists:
```
CLAUDE.md
docs/
├── business-context.md
├── component-overview.md
├── stack.md
└── architecture.md
.claude/
├── agents/
│   ├── developer.md
│   ├── reviewer.md
│   ├── security-reviewer.md
│   └── architecture-reviewer.md
├── skills/
│   ├── java-conventions.md
│   ├── review-checklist.md
│   ├── security-checklist.md
│   └── architecture-checklist.md
└── commands/
    ├── analyze.md
    ├── implement.md
    ├── review.md
    ├── review-security.md
    └── review-architecture.md
```

All files are markdown. No code has been written yet. Verify each file is well-formed and consistent with the others (no contradictions between architecture.md and the checklists, for example).

---

## Phase 2 — Projet Spring Boot vide qui compile

### 2.1 — Initialiser le projet

Create a Spring Boot 3.x project with the following:

**build.gradle.kts:**
```kotlin
plugins {
    java
    id("org.springframework.boot") version "3.4.1"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    // Spring Boot
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")

    // Database
    runtimeOnly("com.h2database:h2")

    // Mapping
    implementation("org.mapstruct:mapstruct:1.6.3")
    annotationProcessor("org.mapstruct:mapstruct-processor:1.6.3")

    // API Documentation
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.7.0")

    // Testing
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
    useJUnitPlatform()
}
```

**settings.gradle.kts:**
```kotlin
rootProject.name = "timesheet-backend"
```

**src/main/resources/application.yml:**
```yaml
spring:
  application:
    name: timesheet-backend
  datasource:
    url: jdbc:h2:mem:timesheetdb
    driver-class-name: org.h2.Driver
    username: sa
    password:
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
    properties:
      hibernate:
        format_sql: true
  h2:
    console:
      enabled: false

springdoc:
  api-docs:
    path: /api-docs
  swagger-ui:
    path: /swagger-ui.html

logging:
  level:
    com.example.timesheet: DEBUG
    org.springframework: INFO
```

**src/main/resources/application-test.yml:**
```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: create-drop
```

### 2.2 — Créer la structure de packages vide

Create these packages with a `package-info.java` in each:

```
src/main/java/com/example/timesheet/
├── TimesheetApplication.java
├── domain/
│   ├── model/
│   │   └── package-info.java
│   └── port/
│       ├── in/
│       │   └── package-info.java
│       └── out/
│           └── package-info.java
├── application/
│   └── service/
│       └── package-info.java
└── infrastructure/
    ├── adapter/
    │   ├── in/
    │   │   └── rest/
    │   │       └── package-info.java
    │   └── out/
    │       └── persistence/
    │           └── package-info.java
    └── config/
        └── package-info.java
```

**TimesheetApplication.java:**
```java
package com.example.timesheet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TimesheetApplication {
    public static void main(String[] args) {
        SpringApplication.run(TimesheetApplication.class, args);
    }
}
```

Create a minimal test:

**src/test/java/com/example/timesheet/TimesheetApplicationTest.java:**
```java
package com.example.timesheet;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TimesheetApplicationTest {
    @Test
    void contextLoads() {
    }
}
```

### Checkpoint Phase 2

Run:
```bash
./gradlew build
```

The build MUST succeed. The contextLoads test MUST pass. Fix any errors before proceeding.

---

## Phase 3 — Domain layer (model + ports)

### 3.1 — Domain model

Create `TimesheetEntry` entity in `domain/model/`:

```java
package com.example.timesheet.domain.model;
```

The entity must have:
- `id` (Long, nullable for new entities)
- `employeeId` (String, mandatory, non-blank)
- `projectId` (String, mandatory, non-blank)
- `date` (LocalDate, mandatory)
- `hours` (BigDecimal, mandatory, min 0.25, max 24)
- `description` (String, mandatory, non-blank, max 500 chars)
- `status` (TimesheetEntryStatus enum: DRAFT, SUBMITTED)

Business rules enforced in the entity:
- Constructor validates all mandatory fields and business constraints.
- `submit()` method transitions from DRAFT to SUBMITTED, throws if already submitted.
- `update(...)` method modifies editable fields, throws if status is SUBMITTED.
- All violations throw appropriate domain exceptions.

Create `TimesheetEntryStatus` enum in `domain/model/`.

Create domain exceptions in `domain/model/` (or a `domain/exception/` subpackage):
- `TimesheetEntryNotFoundException` (extends RuntimeException)
- `InvalidTimesheetEntryException` (extends RuntimeException)
- `TimesheetEntryAlreadySubmittedException` (extends RuntimeException)
- `DailyHoursExceededException` (extends RuntimeException)

### 3.2 — Ports

**Input port** — `domain/port/in/ManageTimesheetEntry.java`:

```java
package com.example.timesheet.domain.port.in;
```

Interface with these operations:
- `TimesheetEntry create(String employeeId, String projectId, LocalDate date, BigDecimal hours, String description)`
- `TimesheetEntry update(Long id, BigDecimal hours, String description)`
- `void submit(Long id)`
- `void delete(Long id)`
- `TimesheetEntry findById(Long id)`
- `List<TimesheetEntry> findByEmployeeId(String employeeId)`
- `List<TimesheetEntry> findByEmployeeIdAndDateBetween(String employeeId, LocalDate from, LocalDate to)`

**Output port** — `domain/port/out/TimesheetEntryRepository.java`:

```java
package com.example.timesheet.domain.port.out;
```

Interface with these operations:
- `TimesheetEntry save(TimesheetEntry entry)`
- `Optional<TimesheetEntry> findById(Long id)`
- `List<TimesheetEntry> findByEmployeeId(String employeeId)`
- `List<TimesheetEntry> findByEmployeeIdAndDateBetween(String employeeId, LocalDate from, LocalDate to)`
- `void deleteById(Long id)`
- `BigDecimal sumHoursByEmployeeIdAndDate(String employeeId, LocalDate date)`

### 3.3 — Domain tests

Create tests for `TimesheetEntry`:
- should_createEntry_when_validInput
- should_throwException_when_hoursLessThanMinimum
- should_throwException_when_hoursGreaterThanMaximum
- should_throwException_when_employeeIdBlank
- should_throwException_when_descriptionBlank
- should_submitEntry_when_statusIsDraft
- should_throwException_when_submittingAlreadySubmittedEntry
- should_updateEntry_when_statusIsDraft
- should_throwException_when_updatingSubmittedEntry

### Checkpoint Phase 3

Run:
```bash
./gradlew build
```

All domain tests MUST pass. The domain package MUST have zero imports from `application/` or `infrastructure/`.

---

## Phase 4 — Application layer (services)

### 4.1 — Application service

Create `ManageTimesheetEntryService` in `application/service/`:

```java
package com.example.timesheet.application.service;
```

- Implements `ManageTimesheetEntry` input port.
- Depends on `TimesheetEntryRepository` output port via constructor injection.
- Annotated with `@Service` and `@Transactional`.
- The `create` method checks daily hours limit (sum existing hours + new hours ≤ 24) using the repository port.
- The `delete` method verifies the entry exists and is in DRAFT status before deleting.
- Logging at DEBUG level for operations, WARN for business rule violations.

### 4.2 — Service tests (with Mockito)

Create `ManageTimesheetEntryServiceTest`:
- should_createEntry_when_validInputAndDailyLimitNotExceeded
- should_throwDailyHoursExceeded_when_totalExceeds24
- should_updateEntry_when_entryExistsAndIsDraft
- should_throwNotFound_when_updatingNonExistentEntry
- should_submitEntry_when_entryExistsAndIsDraft
- should_deleteEntry_when_entryExistsAndIsDraft
- should_throwException_when_deletingSubmittedEntry
- should_throwNotFound_when_deletingNonExistentEntry
- should_findById_when_entryExists
- should_throwNotFound_when_entryDoesNotExist

Use Mockito to mock the `TimesheetEntryRepository` output port. Use AssertJ for assertions.

### Checkpoint Phase 4

Run:
```bash
./gradlew build
```

All tests (domain + service) MUST pass.

---

## Phase 5 — Infrastructure: Persistence adapter

### 5.1 — JPA Entity

Create `TimesheetEntryEntity` in `infrastructure/adapter/out/persistence/`:
- Annotated with `@Entity`, `@Table(name = "timesheet_entries")`.
- Fields match domain model but with JPA annotations.
- `@Id @GeneratedValue(strategy = GenerationType.IDENTITY)` on id.
- `@Enumerated(EnumType.STRING)` on status.
- No business logic — it's a data carrier only.

### 5.2 — Spring Data Repository

Create `SpringDataTimesheetEntryRepository` interface in `infrastructure/adapter/out/persistence/`:
- Extends `JpaRepository<TimesheetEntryEntity, Long>`.
- Custom query methods:
  - `List<TimesheetEntryEntity> findByEmployeeId(String employeeId)`
  - `List<TimesheetEntryEntity> findByEmployeeIdAndDateBetween(String employeeId, LocalDate from, LocalDate to)`
  - `@Query` for summing hours by employee and date

### 5.3 — Persistence Mapper (MapStruct)

Create `TimesheetEntryPersistenceMapper` interface in `infrastructure/adapter/out/persistence/`:
- MapStruct `@Mapper(componentModel = "spring")`
- Methods:
  - `TimesheetEntryEntity toEntity(TimesheetEntry domain)`
  - `TimesheetEntry toDomain(TimesheetEntryEntity entity)`
  - `List<TimesheetEntry> toDomainList(List<TimesheetEntryEntity> entities)`

### 5.4 — Repository Adapter

Create `TimesheetEntryRepositoryAdapter` in `infrastructure/adapter/out/persistence/`:
- Implements `TimesheetEntryRepository` (the output port from domain).
- Annotated with `@Repository`.
- Depends on `SpringDataTimesheetEntryRepository` and `TimesheetEntryPersistenceMapper`.
- Each method: converts domain to JPA entity, calls Spring Data, converts back.

### 5.5 — Persistence tests

Create `TimesheetEntryRepositoryAdapterTest` with `@DataJpaTest`:
- should_saveAndRetrieveEntry
- should_findByEmployeeId
- should_findByEmployeeIdAndDateBetween
- should_sumHoursByEmployeeIdAndDate
- should_deleteById

### Checkpoint Phase 5

Run:
```bash
./gradlew build
```

All tests MUST pass.

---

## Phase 6 — Infrastructure: REST adapter

### 6.1 — REST DTOs (Records)

Create in `infrastructure/adapter/in/rest/`:

```java
// Request DTOs
public record CreateTimesheetEntryDto(
    @NotBlank String employeeId,
    @NotBlank String projectId,
    @NotNull LocalDate date,
    @NotNull @DecimalMin("0.25") @DecimalMax("24") BigDecimal hours,
    @NotBlank @Size(max = 500) String description
) {}

public record UpdateTimesheetEntryDto(
    @NotNull @DecimalMin("0.25") @DecimalMax("24") BigDecimal hours,
    @NotBlank @Size(max = 500) String description
) {}

// Response DTO
public record TimesheetEntryResponseDto(
    Long id,
    String employeeId,
    String projectId,
    LocalDate date,
    BigDecimal hours,
    String description,
    String status
) {}

// Error DTO
public record ErrorResponseDto(
    int status,
    String message,
    LocalDateTime timestamp
) {}
```

### 6.2 — REST Mapper (MapStruct)

Create `TimesheetEntryRestMapper` in `infrastructure/adapter/in/rest/`:
- `TimesheetEntryResponseDto toResponseDto(TimesheetEntry domain)`
- `List<TimesheetEntryResponseDto> toResponseDtoList(List<TimesheetEntry> domains)`

### 6.3 — REST Controller

Create `TimesheetEntryController` in `infrastructure/adapter/in/rest/`:
- `@RestController @RequestMapping("/api/timesheet-entries")`
- Depends on `ManageTimesheetEntry` INPUT PORT (not the service class).
- Depends on `TimesheetEntryRestMapper`.
- Endpoints:
  - `POST /` → create (201 Created)
  - `PUT /{id}` → update (200 OK)
  - `POST /{id}/submit` → submit (200 OK)
  - `DELETE /{id}` → delete (204 No Content)
  - `GET /{id}` → findById (200 OK)
  - `GET ?employeeId=...` → findByEmployeeId (200 OK)
  - `GET ?employeeId=...&from=...&to=...` → findByDateRange (200 OK)

### 6.4 — Exception Handler

Create `GlobalExceptionHandler` in `infrastructure/adapter/in/rest/`:
- `@RestControllerAdvice`
- Handles:
  - `TimesheetEntryNotFoundException` → 404
  - `InvalidTimesheetEntryException` → 400
  - `TimesheetEntryAlreadySubmittedException` → 409
  - `DailyHoursExceededException` → 409
  - `MethodArgumentNotValidException` → 400 (Bean Validation failures)
  - `Exception` → 500 (generic fallback, no stack trace in response)

### 6.5 — Controller tests

Create `TimesheetEntryControllerTest` with `@WebMvcTest`:
- should_createEntry_when_validRequest → 201
- should_return400_when_invalidRequest (missing fields, invalid hours)
- should_findById_when_entryExists → 200
- should_return404_when_entryNotFound
- should_submitEntry → 200
- should_return409_when_submittingAlreadySubmitted
- should_deleteEntry → 204
- should_findByEmployeeId → 200

Use `@MockBean` to mock the `ManageTimesheetEntry` input port. Use `MockMvc` for HTTP testing.

### Checkpoint Phase 6

Run:
```bash
./gradlew build
```

ALL tests MUST pass. The build MUST succeed.

---

## Phase 7 — Configuration et finalisation

### 7.1 — Spring Configuration (si nécessaire)

Verify that Spring auto-configuration correctly wires:
- `ManageTimesheetEntryService` is picked up as `ManageTimesheetEntry` bean.
- `TimesheetEntryRepositoryAdapter` is picked up as `TimesheetEntryRepository` bean.
- MapStruct mappers are generated and available as Spring beans.

If any wiring issue, create explicit `@Configuration` class in `infrastructure/config/`.

### 7.2 — OpenAPI Configuration

Create `OpenApiConfig` in `infrastructure/config/`:
```java
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Timesheet API")
                .version("1.0")
                .description("Time tracking REST API"));
    }
}
```

### 7.3 — Créer le dossier analyses

Create `docs/analyses/` directory with a `.gitkeep` file. This is where `/analyze` will output its analysis documents.

### Checkpoint final

Run:
```bash
./gradlew clean build
```

Verify:
1. Build succeeds with zero errors.
2. ALL tests pass (domain, service, persistence, controller).
3. Start the application with `./gradlew bootRun` and verify:
   - Swagger UI accessible at `http://localhost:8080/swagger-ui.html`
   - POST an entry via Swagger, GET it back, submit it, try to update it (should fail).
4. Verify architecture compliance manually:
   - `domain/` has zero imports from `org.springframework` or `jakarta.persistence`
   - `application/service/` has zero imports from `infrastructure/`
   - Controllers inject `ManageTimesheetEntry` (the port), not `ManageTimesheetEntryService` (the class)

## Arborescence finale attendue

```
timesheet-backend/
├── CLAUDE.md
├── build.gradle.kts
├── settings.gradle.kts
├── docs/
│   ├── business-context.md
│   ├── component-overview.md
│   ├── stack.md
│   ├── architecture.md
│   └── analyses/
│       └── .gitkeep
├── .claude/
│   ├── agents/
│   │   ├── developer.md
│   │   ├── reviewer.md
│   │   ├── security-reviewer.md
│   │   └── architecture-reviewer.md
│   ├── skills/
│   │   ├── java-conventions.md
│   │   ├── review-checklist.md
│   │   ├── security-checklist.md
│   │   └── architecture-checklist.md
│   └── commands/
│       ├── analyze.md
│       ├── implement.md
│       ├── review.md
│       ├── review-security.md
│       └── review-architecture.md
└── src/
    ├── main/
    │   ├── java/com/example/timesheet/
    │   │   ├── TimesheetApplication.java
    │   │   ├── domain/
    │   │   │   ├── model/
    │   │   │   │   ├── TimesheetEntry.java
    │   │   │   │   ├── TimesheetEntryStatus.java
    │   │   │   │   ├── TimesheetEntryNotFoundException.java
    │   │   │   │   ├── InvalidTimesheetEntryException.java
    │   │   │   │   ├── TimesheetEntryAlreadySubmittedException.java
    │   │   │   │   └── DailyHoursExceededException.java
    │   │   │   └── port/
    │   │   │       ├── in/
    │   │   │       │   └── ManageTimesheetEntry.java
    │   │   │       └── out/
    │   │   │           └── TimesheetEntryRepository.java
    │   │   ├── application/
    │   │   │   └── service/
    │   │   │       └── ManageTimesheetEntryService.java
    │   │   └── infrastructure/
    │   │       ├── adapter/
    │   │       │   ├── in/
    │   │       │   │   └── rest/
    │   │       │   │       ├── TimesheetEntryController.java
    │   │       │   │       ├── TimesheetEntryRestMapper.java
    │   │       │   │       ├── CreateTimesheetEntryDto.java
    │   │       │   │       ├── UpdateTimesheetEntryDto.java
    │   │       │   │       ├── TimesheetEntryResponseDto.java
    │   │       │   │       ├── ErrorResponseDto.java
    │   │       │   │       └── GlobalExceptionHandler.java
    │   │       │   └── out/
    │   │       │       └── persistence/
    │   │       │           ├── TimesheetEntryEntity.java
    │   │       │           ├── SpringDataTimesheetEntryRepository.java
    │   │       │           ├── TimesheetEntryPersistenceMapper.java
    │   │       │           └── TimesheetEntryRepositoryAdapter.java
    │   │       └── config/
    │   │           └── OpenApiConfig.java
    │   └── resources/
    │       ├── application.yml
    │       └── application-test.yml
    └── test/
        └── java/com/example/timesheet/
            ├── TimesheetApplicationTest.java
            ├── domain/
            │   └── model/
            │       └── TimesheetEntryTest.java
            ├── application/
            │   └── service/
            │       └── ManageTimesheetEntryServiceTest.java
            └── infrastructure/
                └── adapter/
                    ├── in/
                    │   └── rest/
                    │       └── TimesheetEntryControllerTest.java
                    └── out/
                        └── persistence/
                            └── TimesheetEntryRepositoryAdapterTest.java
```
