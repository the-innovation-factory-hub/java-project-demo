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
