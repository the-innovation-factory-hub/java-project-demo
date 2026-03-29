# Analysis: Employee Entity

## Feature Summary

Introduce a proper `Employee` domain entity with `id` (Long), `firstName` (String), `lastName` (String), and `email` (String, unique) to replace the current loosely-typed `employeeId` (String) used throughout the timesheet system. `TimesheetEntry` will reference an `Employee` by its `Long` id instead of an arbitrary string. A full CRUD REST API for employees will be exposed, and the existing timesheet endpoints will be updated so that `employeeId` becomes a `Long`. Backward compatibility of the existing timesheet REST API contract is preserved by keeping `employeeId` as a string in the JSON payloads (the string will now represent a numeric Long id).

---

## Domain Impact

### New

| Type | Name | Package | Description |
|------|------|---------|-------------|
| Entity (class) | `Employee` | `domain.model` | Domain entity. Fields: `id` (Long, nullable for new), `firstName` (String, non-blank), `lastName` (String, non-blank), `email` (String, non-blank, email format). Validates its own invariants. |
| Exception | `EmployeeNotFoundException` | `domain.model` | Thrown when an employee is not found by id. |
| Exception | `DuplicateEmployeeEmailException` | `domain.model` | Thrown when attempting to create/update an employee with an email that already exists. |
| Exception | `InvalidEmployeeException` | `domain.model` | Thrown when employee invariants are violated (blank name, invalid email, etc.). |

### Modified

| Type | Name | Change |
|------|------|--------|
| Entity | `TimesheetEntry` | Change `employeeId` type from `String` to `Long`. Update constructor, getter, and `validateEmployeeId` (validate non-null positive Long instead of non-blank String). |

---

## Ports

### Input Ports

#### New: `ManageEmployee` (`domain.port.in`)

```
Employee create(String firstName, String lastName, String email)
Employee update(Long id, String firstName, String lastName, String email)
void delete(Long id)
Employee findById(Long id)
List<Employee> findAll()
```

#### Modified: `ManageTimesheetEntry` (`domain.port.in`)

| Method | Change |
|--------|--------|
| `create(...)` | `employeeId` parameter: `String` -> `Long` |
| `findByEmployeeId(...)` | Parameter: `String` -> `Long` |
| `findByEmployeeIdAndDateBetween(...)` | `employeeId` parameter: `String` -> `Long` |

### Output Ports

#### New: `EmployeeRepository` (`domain.port.out`)

```
Employee save(Employee employee)
Optional<Employee> findById(Long id)
Optional<Employee> findByEmail(String email)
List<Employee> findAll()
void deleteById(Long id)
boolean existsByEmail(String email)
boolean existsByEmailAndIdNot(String email, Long id)
```

#### Modified: `TimesheetEntryRepository` (`domain.port.out`)

| Method | Change |
|--------|--------|
| `findByEmployeeId(...)` | Parameter: `String` -> `Long` |
| `findByEmployeeIdAndDateBetween(...)` | `employeeId` parameter: `String` -> `Long` |
| `sumHoursByEmployeeIdAndDate(...)` | `employeeId` parameter: `String` -> `Long` |

---

## Application Services

### New: `ManageEmployeeService` (`application.service`)

Implements `ManageEmployee`. Injected dependencies: `EmployeeRepository`.

| Operation | Logic |
|-----------|-------|
| `create` | Validate email uniqueness via repository, construct `Employee`, save, return. |
| `update` | Find by id or throw, check email uniqueness (excluding self), update fields, save, return. |
| `delete` | Find by id or throw, delete. Consider: should deletion be blocked if the employee has timesheet entries? (see Open Questions). |
| `findById` | Find by id or throw `EmployeeNotFoundException`. |
| `findAll` | Delegate to repository. |

### Modified: `ManageTimesheetEntryService`

| Change | Detail |
|--------|--------|
| Add dependency | Inject `EmployeeRepository` (output port). |
| `create(...)` | Before creating entry, verify the referenced employee exists via `EmployeeRepository.findById(employeeId)`. Throw `EmployeeNotFoundException` if not found. Change `employeeId` parameter type from `String` to `Long`. |
| `findByEmployeeId(...)` | Parameter type `String` -> `Long`. |
| `findByEmployeeIdAndDateBetween(...)` | Parameter type `String` -> `Long`. |
| `checkDailyHoursLimit(...)` | Parameter type `String` -> `Long`. |

---

## Infrastructure -- REST

### New Endpoints: `EmployeeController`

Base path: `/api/employees`

| Method | Path | Request Body | Response Body | Status |
|--------|------|-------------|---------------|--------|
| POST | `/api/employees` | `CreateEmployeeDto` | `EmployeeResponseDto` | 201 |
| PUT | `/api/employees/{id}` | `UpdateEmployeeDto` | `EmployeeResponseDto` | 200 |
| GET | `/api/employees/{id}` | - | `EmployeeResponseDto` | 200 |
| GET | `/api/employees` | - | `List<EmployeeResponseDto>` | 200 |
| DELETE | `/api/employees/{id}` | - | - | 204 |

#### New DTOs (Records)

- `CreateEmployeeDto`: `firstName` (@NotBlank), `lastName` (@NotBlank), `email` (@NotBlank @Email)
- `UpdateEmployeeDto`: `firstName` (@NotBlank), `lastName` (@NotBlank), `email` (@NotBlank @Email)
- `EmployeeResponseDto`: `id` (Long), `firstName` (String), `lastName` (String), `email` (String)

#### New Mapper

- `EmployeeRestMapper` (MapStruct, `@Mapper(componentModel = "spring")`)

### Modified Endpoints

| Endpoint | Change |
|----------|--------|
| `POST /api/timesheet-entries` | `CreateTimesheetEntryDto.employeeId` remains a `String` in the JSON for backward compat, but the controller parses it to `Long` before passing to the input port. Alternatively, change the DTO field type to `Long` (which is still JSON-compatible as a number). |
| `GET /api/timesheet-entries?employeeId=...` | `employeeId` query param parsed as `Long`. |
| `TimesheetEntryResponseDto` | `employeeId` field type changes from `String` to `Long`. This is backward-compatible at the JSON level (number vs quoted string). |

**Backward compatibility note**: The `employeeId` field changes from a JSON string (`"123"`) to a JSON number (`123`) in both request and response DTOs. This is a **breaking change** at the JSON type level. To maintain strict backward compatibility, the DTO field can remain `String` with a custom conversion to `Long` in the controller/mapper. See Open Questions.

### Modified: `GlobalExceptionHandler`

Add handlers for:
- `EmployeeNotFoundException` -> 404
- `DuplicateEmployeeEmailException` -> 409
- `InvalidEmployeeException` -> 400

---

## Infrastructure -- Persistence

### New: `EmployeeEntity` (`infrastructure.adapter.out.persistence`)

JPA entity mapped to table `employees`.

| Column | Type | Constraints |
|--------|------|-------------|
| `id` | Long | @Id @GeneratedValue(IDENTITY) |
| `first_name` | String | @Column(nullable = false) |
| `last_name` | String | @Column(nullable = false) |
| `email` | String | @Column(nullable = false, unique = true) |

### New: `SpringDataEmployeeRepository`

Extends `JpaRepository<EmployeeEntity, Long>`.

Methods:
- `Optional<EmployeeEntity> findByEmail(String email)`
- `boolean existsByEmail(String email)`
- `boolean existsByEmailAndIdNot(String email, Long id)`

### New: `EmployeeRepositoryAdapter`

Implements `EmployeeRepository` output port. Delegates to `SpringDataEmployeeRepository` via `EmployeePersistenceMapper`.

### New: `EmployeePersistenceMapper`

MapStruct mapper between `Employee` (domain) and `EmployeeEntity` (JPA).

### Modified: `TimesheetEntryEntity`

- `employeeId` field type: `String` -> `Long`.
- Optionally add a `@ManyToOne` JPA relationship to `EmployeeEntity` with a foreign key constraint. However, to keep the domain model clean and persistence concerns isolated, a simple `Long employeeId` with a `@Column` foreign key annotation is simpler and sufficient. See Open Questions.

### Modified: `SpringDataTimesheetEntryRepository`

- All methods referencing `String employeeId` change to `Long employeeId`.
- JPQL query in `sumHoursByEmployeeIdAndDate` unchanged (field name stays `employeeId`, type changes).

### Modified: `TimesheetEntryPersistenceMapper`

- Adjust mapping for `employeeId` (trivial, Long<->Long).

---

## Business Rules to Enforce

| # | Rule | Layer |
|---|------|-------|
| 1 | Employee `firstName` must not be blank | Domain (`Employee` constructor) |
| 2 | Employee `lastName` must not be blank | Domain (`Employee` constructor) |
| 3 | Employee `email` must not be blank and must be a valid email format | Domain (`Employee` constructor) |
| 4 | Employee `email` must be unique across all employees | Application (`ManageEmployeeService.create/update`) |
| 5 | A timesheet entry's `employeeId` must reference an existing Employee | Application (`ManageTimesheetEntryService.create`) |
| 6 | All existing TimesheetEntry business rules remain unchanged | Domain + Application (unchanged) |

---

## Test Plan

### Domain Layer

**`EmployeeTest`** (unit tests, no mocks):
- `should_createEmployee_when_allFieldsValid`
- `should_throwInvalidEmployeeException_when_firstNameBlank`
- `should_throwInvalidEmployeeException_when_lastNameBlank`
- `should_throwInvalidEmployeeException_when_emailBlank`
- `should_throwInvalidEmployeeException_when_emailInvalidFormat`
- `should_setId_when_assigned`

**`TimesheetEntryTest`** (update existing):
- Update existing tests to use `Long` employeeId instead of `String`.
- `should_throwInvalidTimesheetEntryException_when_employeeIdNull` (replaces blank-string test)

### Application Layer

**`ManageEmployeeServiceTest`** (unit tests, mock `EmployeeRepository`):
- `should_createEmployee_when_validInputAndUniqueEmail`
- `should_throwDuplicateEmployeeEmailException_when_emailAlreadyExists`
- `should_updateEmployee_when_validInputAndUniqueEmail`
- `should_throwEmployeeNotFoundException_when_updateNonExistentEmployee`
- `should_throwDuplicateEmployeeEmailException_when_updateWithExistingEmail`
- `should_deleteEmployee_when_exists`
- `should_throwEmployeeNotFoundException_when_deleteNonExistentEmployee`
- `should_findEmployee_when_existsById`
- `should_throwEmployeeNotFoundException_when_notFoundById`
- `should_returnAllEmployees_when_findAll`

**`ManageTimesheetEntryServiceTest`** (update existing):
- Add mock for `EmployeeRepository`.
- `should_throwEmployeeNotFoundException_when_creatingEntryForNonExistentEmployee`
- Update all existing tests to use `Long` employeeId.

### Infrastructure -- REST

**`EmployeeControllerTest`** (`@WebMvcTest`):
- `should_createEmployee_when_validInput` (POST, 201)
- `should_returnBadRequest_when_invalidInput` (POST, 400)
- `should_updateEmployee_when_validInput` (PUT, 200)
- `should_deleteEmployee_when_exists` (DELETE, 204)
- `should_findEmployeeById_when_exists` (GET, 200)
- `should_returnNotFound_when_employeeNotFound` (GET, 404)
- `should_findAllEmployees` (GET, 200)

**`TimesheetEntryControllerTest`** (update existing):
- Adjust request payloads to use numeric `employeeId`.

### Infrastructure -- Persistence

**`EmployeeRepositoryAdapterTest`** (`@DataJpaTest`):
- `should_saveAndRetrieveEmployee`
- `should_findByEmail`
- `should_returnTrue_when_existsByEmail`
- `should_returnFalse_when_notExistsByEmail`
- `should_existsByEmailAndIdNot`
- `should_deleteEmployee`

**`TimesheetEntryRepositoryAdapterTest`** (update existing):
- Update test data to use `Long` employeeId.

---

## File List

### New Files

| File | Package |
|------|---------|
| `src/main/java/com/example/timesheet/domain/model/Employee.java` | `domain.model` |
| `src/main/java/com/example/timesheet/domain/model/EmployeeNotFoundException.java` | `domain.model` |
| `src/main/java/com/example/timesheet/domain/model/DuplicateEmployeeEmailException.java` | `domain.model` |
| `src/main/java/com/example/timesheet/domain/model/InvalidEmployeeException.java` | `domain.model` |
| `src/main/java/com/example/timesheet/domain/port/in/ManageEmployee.java` | `domain.port.in` |
| `src/main/java/com/example/timesheet/domain/port/out/EmployeeRepository.java` | `domain.port.out` |
| `src/main/java/com/example/timesheet/application/service/ManageEmployeeService.java` | `application.service` |
| `src/main/java/com/example/timesheet/infrastructure/adapter/in/rest/EmployeeController.java` | `infrastructure.adapter.in.rest` |
| `src/main/java/com/example/timesheet/infrastructure/adapter/in/rest/CreateEmployeeDto.java` | `infrastructure.adapter.in.rest` |
| `src/main/java/com/example/timesheet/infrastructure/adapter/in/rest/UpdateEmployeeDto.java` | `infrastructure.adapter.in.rest` |
| `src/main/java/com/example/timesheet/infrastructure/adapter/in/rest/EmployeeResponseDto.java` | `infrastructure.adapter.in.rest` |
| `src/main/java/com/example/timesheet/infrastructure/adapter/in/rest/EmployeeRestMapper.java` | `infrastructure.adapter.in.rest` |
| `src/main/java/com/example/timesheet/infrastructure/adapter/out/persistence/EmployeeEntity.java` | `infrastructure.adapter.out.persistence` |
| `src/main/java/com/example/timesheet/infrastructure/adapter/out/persistence/SpringDataEmployeeRepository.java` | `infrastructure.adapter.out.persistence` |
| `src/main/java/com/example/timesheet/infrastructure/adapter/out/persistence/EmployeeRepositoryAdapter.java` | `infrastructure.adapter.out.persistence` |
| `src/main/java/com/example/timesheet/infrastructure/adapter/out/persistence/EmployeePersistenceMapper.java` | `infrastructure.adapter.out.persistence` |
| `src/test/java/com/example/timesheet/domain/model/EmployeeTest.java` | test |
| `src/test/java/com/example/timesheet/application/service/ManageEmployeeServiceTest.java` | test |
| `src/test/java/com/example/timesheet/infrastructure/adapter/in/rest/EmployeeControllerTest.java` | test |
| `src/test/java/com/example/timesheet/infrastructure/adapter/out/persistence/EmployeeRepositoryAdapterTest.java` | test |

### Modified Files

| File | Change Summary |
|------|---------------|
| `src/main/java/com/example/timesheet/domain/model/TimesheetEntry.java` | `employeeId`: `String` -> `Long`, update validation |
| `src/main/java/com/example/timesheet/domain/port/in/ManageTimesheetEntry.java` | `employeeId` params: `String` -> `Long` |
| `src/main/java/com/example/timesheet/domain/port/out/TimesheetEntryRepository.java` | `employeeId` params: `String` -> `Long` |
| `src/main/java/com/example/timesheet/application/service/ManageTimesheetEntryService.java` | Inject `EmployeeRepository`, verify employee exists on create, type changes |
| `src/main/java/com/example/timesheet/infrastructure/adapter/in/rest/CreateTimesheetEntryDto.java` | `employeeId`: `String` -> `Long` (or keep `String` with conversion, see Open Questions) |
| `src/main/java/com/example/timesheet/infrastructure/adapter/in/rest/TimesheetEntryResponseDto.java` | `employeeId`: `String` -> `Long` |
| `src/main/java/com/example/timesheet/infrastructure/adapter/in/rest/TimesheetEntryController.java` | Type adjustments for `Long employeeId` |
| `src/main/java/com/example/timesheet/infrastructure/adapter/in/rest/TimesheetEntryRestMapper.java` | Adjust for `Long employeeId` |
| `src/main/java/com/example/timesheet/infrastructure/adapter/in/rest/GlobalExceptionHandler.java` | Add handlers for new Employee exceptions |
| `src/main/java/com/example/timesheet/infrastructure/adapter/out/persistence/TimesheetEntryEntity.java` | `employeeId`: `String` -> `Long` |
| `src/main/java/com/example/timesheet/infrastructure/adapter/out/persistence/SpringDataTimesheetEntryRepository.java` | `employeeId` params: `String` -> `Long` |
| `src/main/java/com/example/timesheet/infrastructure/adapter/out/persistence/TimesheetEntryPersistenceMapper.java` | Trivial type adjustment |
| `src/main/java/com/example/timesheet/infrastructure/adapter/out/persistence/TimesheetEntryRepositoryAdapter.java` | Type adjustments |
| `src/test/java/com/example/timesheet/domain/model/TimesheetEntryTest.java` | Update to `Long` employeeId |
| `src/test/java/com/example/timesheet/application/service/ManageTimesheetEntryServiceTest.java` | Add `EmployeeRepository` mock, update types |
| `src/test/java/com/example/timesheet/infrastructure/adapter/in/rest/TimesheetEntryControllerTest.java` | Update payloads |
| `src/test/java/com/example/timesheet/infrastructure/adapter/out/persistence/TimesheetEntryRepositoryAdapterTest.java` | Update types |

---

## Risks & Open Questions

1. **Backward compatibility of `employeeId` type in REST API**: Changing `employeeId` from `String` (JSON `"123"`) to `Long` (JSON `123`) in request/response DTOs is a breaking change for API consumers. **Decision needed**: Should we keep `employeeId` as `String` in the REST DTOs and convert to `Long` internally, or accept the breaking change? **Recommendation**: Change to `Long` in the DTOs. JSON parsers on the frontend typically handle both, and this is a pre-production system. Document the change.
No backward compatibility required
2. **JPA relationship vs plain foreign key**: Should `TimesheetEntryEntity` have a `@ManyToOne` relationship to `EmployeeEntity`, or just store a `Long employeeId` column? **Recommendation**: Use a plain `Long employeeId` column with a database-level foreign key constraint (`@Column` + `@JoinColumn` or manual schema). This keeps the persistence layer simpler and avoids lazy-loading concerns. The referential integrity check is done at the application layer (verifying employee exists before creating an entry).
JPA relationships
3. **Employee deletion with existing timesheet entries**: Should deleting an employee be blocked if they have associated timesheet entries? **Recommendation**: Yes, introduce a check in `ManageEmployeeService.delete` that verifies no timesheet entries reference the employee. Add a method `existsByEmployeeId(Long)` to `TimesheetEntryRepository`. Alternatively, rely on a database foreign key constraint to prevent orphan entries.
Cascade delete his timesheets
4. **Email validation strictness**: How strictly should the email format be validated in the domain layer? **Recommendation**: Use a basic regex pattern (similar to Jakarta `@Email`) in the domain model. The REST layer's `@Email` annotation provides additional validation.
RegExp
5. **Email case sensitivity**: Should email uniqueness checks be case-insensitive? **Recommendation**: Yes, store emails in lowercase (normalize in the domain entity constructor) and perform case-insensitive uniqueness checks.
case insensitive
6. **Employee name length constraints**: Should `firstName` and `lastName` have maximum length constraints? **Recommendation**: Yes, add a reasonable maximum (e.g., 100 characters) in both the domain entity and the DTO validation.
255 chars