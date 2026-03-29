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
