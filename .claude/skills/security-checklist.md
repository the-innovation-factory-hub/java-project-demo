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
