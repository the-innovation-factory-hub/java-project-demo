# Analysis: Add Phone Number (GSM) to Employee

## Feature Summary

Add an optional `phoneNumber` field to the Employee entity, representing the employee's GSM number. The phone number must be validated against the E.164 international format (e.g. `+32470123456`): starts with `+`, followed by 1-3 digit country code and subscriber number, for a total length between 8 and 15 digits after the `+`. Validation is enforced both at the domain level (programmatic) and at the REST DTO level (Jakarta Bean Validation). The field is nullable -- an employee may exist without a phone number.

## Domain Impact

### Modified: `Employee` (domain entity)

- Add a `private String phoneNumber` field (nullable).
- Add a `private static final Pattern PHONE_PATTERN` for E.164 validation: `^\+[1-9]\d{6,14}$` (plus sign, non-zero first digit of country code, 6-14 additional digits, total 7-15 digits after `+`).
- Add a `private static void validatePhoneNumber(String phoneNumber)` method that:
  - Accepts `null` (field is optional).
  - Rejects non-null values that do not match the E.164 pattern.
  - Throws `InvalidEmployeeException` on invalid format.
- Modify constructors to accept `phoneNumber` parameter.
- Modify `update(...)` method to accept `phoneNumber` parameter.
- Add `getPhoneNumber()` getter.

### No new Value Objects

The phone number is a simple validated string. A Value Object (`PhoneNumber` record) could be introduced later but is not necessary at this stage given the field is optional and has a single validation rule.

### No new Enums or Exceptions

The existing `InvalidEmployeeException` is sufficient for validation errors.

## Ports

### Modified: `ManageEmployee` (input port)

- `create(String firstName, String lastName, String email, String phoneNumber)` -- add `phoneNumber` parameter.
- `update(Long id, String firstName, String lastName, String email, String phoneNumber)` -- add `phoneNumber` parameter.
- `findById`, `findAll`, `delete` -- unchanged (phone number is returned via the domain entity).

### Unchanged: `EmployeeRepository` (output port)

No new query methods needed. The `save` method already persists the full Employee domain object. No search-by-phone-number use case is requested.

## Application Services

### Modified: `ManageEmployeeService`

- `create(...)` -- pass `phoneNumber` to the `Employee` constructor.
- `update(...)` -- pass `phoneNumber` to `employee.update(...)`.
- No new orchestration logic; validation is handled by the domain entity.

## Infrastructure -- REST

### Endpoints (unchanged routes, updated payloads)

| Method | Path               | Change                                      |
|--------|--------------------|---------------------------------------------|
| POST   | /api/employees     | `CreateEmployeeDto` gains `phoneNumber`     |
| PUT    | /api/employees/{id}| `UpdateEmployeeDto` gains `phoneNumber`     |
| GET    | /api/employees/{id}| `EmployeeResponseDto` gains `phoneNumber`   |
| GET    | /api/employees     | `EmployeeResponseDto` gains `phoneNumber`   |
| DELETE | /api/employees/{id}| No change                                   |

### Modified DTOs

- **`CreateEmployeeDto`**: add `@Pattern(regexp = "^\\+[1-9]\\d{6,14}$", message = "Phone number must be in E.164 international format") String phoneNumber`. The field has no `@NotBlank` -- it is optional (nullable).
- **`UpdateEmployeeDto`**: same as above.
- **`EmployeeResponseDto`**: add `String phoneNumber` field (nullable).

### Modified Mapper

- **`EmployeeRestMapper`**: no explicit changes needed -- MapStruct will map `phoneNumber` by name convention. Verify generated code maps correctly.

### Backward Compatibility

The new field is optional and nullable. Existing API consumers that do not send `phoneNumber` will get `null` deserialized, which the domain accepts. Existing responses will gain a new `phoneNumber` field (additive, non-breaking for JSON consumers). This is backward compatible.

## Infrastructure -- Persistence

### Modified: `EmployeeEntity` (JPA entity)

- Add `@Column(length = 16) private String phoneNumber` field (nullable by default in JPA, which is correct).
- Add getter and setter.
- Schema evolution: since `spring.jpa.hibernate.ddl-auto=update`, the column will be added automatically to the `employees` table.

### Modified: `EmployeePersistenceMapper`

- `toEntity(Employee domain)`: MapStruct handles by name convention -- no explicit change.
- `toDomain(EmployeeEntity entity)`: update the manual `new Employee(...)` call to pass `entity.getPhoneNumber()`.

## Business Rules to Enforce

| # | Rule                                                          | Layer      | Enforcement                                |
|---|---------------------------------------------------------------|------------|--------------------------------------------|
| 1 | Phone number is optional (null allowed)                       | Domain     | `validatePhoneNumber` accepts null          |
| 2 | When provided, phone number must match E.164 format           | Domain     | Regex `^\+[1-9]\d{6,14}$`                  |
| 3 | Phone number must match E.164 format at API boundary          | REST (DTO) | Jakarta `@Pattern` annotation               |
| 4 | Phone number column is nullable in persistence                | Persistence| JPA `@Column` defaults (nullable = true)    |

## Test Plan

### Domain Layer -- `EmployeeTest`

| Test                                                                  | Type   |
|-----------------------------------------------------------------------|--------|
| `should_createEmployee_when_phoneNumberNull`                          | Unit   |
| `should_createEmployee_when_phoneNumberValidE164`                     | Unit   |
| `should_throwInvalidEmployeeException_when_phoneNumberMissingPlus`    | Unit   |
| `should_throwInvalidEmployeeException_when_phoneNumberTooShort`       | Unit   |
| `should_throwInvalidEmployeeException_when_phoneNumberTooLong`        | Unit   |
| `should_throwInvalidEmployeeException_when_phoneNumberContainsLetters`| Unit   |
| `should_throwInvalidEmployeeException_when_phoneNumberBlank`          | Unit   |
| `should_updateEmployee_when_phoneNumberValid`                         | Unit   |
| `should_updateEmployee_when_phoneNumberSetToNull`                     | Unit   |

### Application Layer -- `ManageEmployeeServiceTest`

| Test                                                                  | Type   |
|-----------------------------------------------------------------------|--------|
| `should_createEmployee_when_validInputWithPhoneNumber`                | Unit   |
| `should_createEmployee_when_validInputWithoutPhoneNumber`             | Unit   |
| `should_updateEmployee_when_validInputWithPhoneNumber`                | Unit   |

### REST Layer -- `EmployeeControllerTest`

| Test                                                                  | Type           |
|-----------------------------------------------------------------------|----------------|
| `should_createEmployee_when_validInputWithPhoneNumber -> 201`         | @WebMvcTest    |
| `should_createEmployee_when_phoneNumberOmitted -> 201`                | @WebMvcTest    |
| `should_returnBadRequest_when_phoneNumberInvalidFormat -> 400`        | @WebMvcTest    |
| `should_returnPhoneNumber_when_getEmployee -> 200`                    | @WebMvcTest    |

### Persistence Layer -- `EmployeeRepositoryAdapterTest`

| Test                                                                  | Type           |
|-----------------------------------------------------------------------|----------------|
| `should_saveAndRetrieveEmployee_when_phoneNumberProvided`             | @DataJpaTest   |
| `should_saveAndRetrieveEmployee_when_phoneNumberNull`                 | @DataJpaTest   |

## File List

### Files to modify

| File                                                                                          | Layer          |
|-----------------------------------------------------------------------------------------------|----------------|
| `src/main/java/com/example/timesheet/domain/model/Employee.java`                             | Domain         |
| `src/main/java/com/example/timesheet/domain/port/in/ManageEmployee.java`                     | Domain (port)  |
| `src/main/java/com/example/timesheet/application/service/ManageEmployeeService.java`          | Application    |
| `src/main/java/com/example/timesheet/infrastructure/adapter/in/rest/CreateEmployeeDto.java`   | Infrastructure |
| `src/main/java/com/example/timesheet/infrastructure/adapter/in/rest/UpdateEmployeeDto.java`   | Infrastructure |
| `src/main/java/com/example/timesheet/infrastructure/adapter/in/rest/EmployeeResponseDto.java` | Infrastructure |
| `src/main/java/com/example/timesheet/infrastructure/adapter/in/rest/EmployeeController.java`  | Infrastructure |
| `src/main/java/com/example/timesheet/infrastructure/adapter/in/rest/EmployeeRestMapper.java`  | Infrastructure |
| `src/main/java/com/example/timesheet/infrastructure/adapter/out/persistence/EmployeeEntity.java`         | Infrastructure |
| `src/main/java/com/example/timesheet/infrastructure/adapter/out/persistence/EmployeePersistenceMapper.java` | Infrastructure |
| `src/test/java/com/example/timesheet/domain/model/EmployeeTest.java`                         | Test           |
| `src/test/java/com/example/timesheet/application/service/ManageEmployeeServiceTest.java`      | Test           |
| `src/test/java/com/example/timesheet/infrastructure/adapter/in/rest/EmployeeControllerTest.java` | Test       |
| `src/test/java/com/example/timesheet/infrastructure/adapter/out/persistence/EmployeeRepositoryAdapterTest.java` | Test |

### No new files to create

All changes fit within existing files.

## Risks & Open Questions

1. **E.164 regex strictness**: The proposed regex `^\+[1-9]\d{6,14}$` covers the E.164 standard (max 15 digits including country code). Should we also accept spaces or dashes for readability (e.g. `+32 470 12 34 56`)? If yes, we would need to strip formatting before validation, or use a more permissive pattern. **Recommendation**: enforce strict E.164 (no spaces/dashes) to keep a canonical storage format; let the frontend handle formatting.
Strict
2. **Existing Employee constructor calls**: All existing tests and mapper code call `Employee` constructors without `phoneNumber`. These calls must be updated to pass `null` for backward compatibility. The `EmployeePersistenceMapper.toDomain()` method is manual (not MapStruct-generated) and must be updated explicitly.
ok
3. **Existing `ManageEmployee` port signature change**: Changing `create` and `update` signatures is a breaking change for any other consumers of this interface. Since this is an internal port (not exposed externally) and the project has a single controller as consumer, the risk is low. However, all test mocks for `ManageEmployee` must be updated.
ok
4. **Phone number uniqueness**: The feature request does not mention uniqueness. Multiple employees could share the same phone number. If uniqueness is desired, it would require an additional business rule and a repository method. **Recommendation**: do not enforce uniqueness unless explicitly requested.
unique
5. **Database migration**: Since `ddl-auto=update` is used, the new nullable column will be added automatically. In a production setup, a Flyway/Liquibase migration script would be needed. Not required for this project's current configuration.
ok