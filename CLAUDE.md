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
