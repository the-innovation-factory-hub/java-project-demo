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
