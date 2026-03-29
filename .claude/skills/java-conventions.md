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
