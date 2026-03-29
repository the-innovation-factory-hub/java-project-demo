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
