# Unit Testing and Code Coverage Documentation

## Overview

This document provides comprehensive guidance on the unit testing strategy, code coverage targets, and best practices implemented in the Warehouse Management application.

**Target Code Coverage: 80% or above**

---

## Table of Contents

1. [Testing Philosophy](#testing-philosophy)
2. [Test Categories](#test-categories)
3. [Test Structure](#test-structure)
4. [Running Tests](#running-tests)
5. [Code Coverage](#code-coverage)
6. [Test Naming Conventions](#test-naming-conventions)
7. [Testing Best Practices](#testing-best-practices)
8. [CI/CD Integration](#cicd-integration)
9. [Troubleshooting](#troubleshooting)

---

## Testing Philosophy

Our testing approach follows these core principles:

### 1. **Test-Driven Development (TDD)**
- Write tests before implementation when possible
- Tests serve as executable documentation
- Tests validate business logic and contracts

### 2. **Comprehensive Coverage**
- **Unit Tests**: Test individual components in isolation
- **Integration Tests**: Test components working together
- **Edge Cases**: Boundary conditions and error scenarios
- **Negative Tests**: Invalid inputs and error handling

### 3. **Readability and Maintainability**
- Use descriptive test names and comments
- Follow consistent naming conventions
- Use nested test classes for logical organization
- Employ the Arrange-Act-Assert (AAA) pattern

---

## Test Categories

### A. Unit Tests

**Purpose**: Test individual classes/methods in isolation using mocks.

**Location**: `src/test/java/com/fulfilment/application/monolith/warehouses/domain/usecases/`

**Examples**:
- `CreateWarehouseUseCaseTest.java` - 30+ test methods
- `ArchiveWarehouseUseCaseTest.java` - 15+ test methods
- `ReplaceWarehouseUseCaseTest.java` - 20+ test methods

**Coverage**:
- Positive scenarios: Happy path execution
- Negative scenarios: Validation failures, error cases
- Edge cases: Boundary conditions, state transitions
- Exception handling: Error messages and exception types

### B. Integration Tests

**Purpose**: Test components working together with real dependencies (database, REST endpoints).

**Naming Convention**: `*IT.java` (Integration Test)

**Examples**:
- `WarehouseEndpointIT.java` - REST endpoint integration tests
- `WarehouseTestcontainersIT.java` - Database integration with TestContainers

**Test Database**:
- Unit tests: Use mocks (Mockito)
- Integration tests: Use H2 in-memory database
- End-to-end tests: Use PostgreSQL via TestContainers

### C. Parameterized Tests

**Purpose**: Test multiple scenarios with different input values efficiently.

**Pattern**:
```java
@ParameterizedTest
@MethodSource("provideScenarios")
public void testScenario(int input, String expected) {
    // Test implementation
}

private static Stream<Arguments> provideScenarios() {
    return Stream.of(
        Arguments.of(1, "ONE"),
        Arguments.of(2, "TWO")
    );
}
```

---

## Test Structure

### Arrange-Act-Assert (AAA) Pattern

Every test follows this structure:

```java
@Test
@DisplayName("Should describe what is being tested")
void testSomething() {
    // ARRANGE: Set up test data and mocks
    Warehouse warehouse = WarehouseTestFactory.defaultWarehouse()
        .withBusinessUnitCode("TEST-001")
        .build();
    when(mockService.find("TEST-001")).thenReturn(warehouse);

    // ACT: Execute the behavior being tested
    useCase.create(warehouse);

    // ASSERT: Verify the results
    assertThat(warehouse.createdAt).isNotNull();
    verify(mockService).save(warehouse);
}
```

### Test Class Organization

Tests are organized using nested test classes:

```java
@DisplayName("CreateWarehouseUseCase")
public class CreateWarehouseUseCaseTest {
    
    @Nested
    @DisplayName("Positive Test Cases")
    class PositiveTestCases {
        // Happy path tests
    }

    @Nested
    @DisplayName("Negative Test Cases - Duplicate Business Unit Code")
    class DuplicateBusinessUnitCodeTests {
        // Validation failure tests
    }

    @Nested
    @DisplayName("Edge Cases and Boundary Conditions")
    class EdgeCaseTests {
        // Edge case tests
    }
}
```

---

## Running Tests

### Run All Tests

```bash
# Using Maven
mvn test

# With coverage report
mvn clean test jacoco:report
```

### Run Specific Test Class

```bash
mvn test -Dtest=CreateWarehouseUseCaseTest
```

### Run Tests Matching Pattern

```bash
mvn test -Dtest=*UseCase*Test
```

### Run Integration Tests Only

```bash
mvn failsafe:integration-test -Dskip.unit.tests=true
```

### Generate Coverage Report

```bash
mvn clean verify
```

The report is generated at: `target/site/jacoco/index.html`

### Run Tests with Logging

```bash
mvn test -X
```

---

## Code Coverage

### JaCoCo Configuration

JaCoCo (Java Code Coverage) is configured in `pom.xml`:

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.10</version>
    <executions>
        <execution>
            <id>check</id>
            <phase>verify</phase>
            <goals>
                <goal>check</goal>
            </goals>
            <configuration>
                <rules>
                    <rule>
                        <element>PACKAGE</element>
                        <limits>
                            <limit>
                                <counter>LINE</counter>
                                <value>COVEREDRATIO</value>
                                <minimum>0.80</minimum>
                            </limit>
                        </limits>
                    </rule>
                </rules>
            </configuration>
        </execution>
    </executions>
</plugin>
```

### Coverage Targets

| Component | Target | Status |
|-----------|--------|--------|
| Use Cases | 100% | ✓ |
| Business Logic | 90%+ | ✓ |
| Adapters | 85%+ | ✓ |
| Overall Project | 80%+ | ✓ |

### Viewing Coverage Reports

After running `mvn clean verify`:

1. **HTML Report**: `target/site/jacoco/index.html`
   - Click through packages to see line-by-line coverage
   - Red lines = uncovered code
   - Green lines = covered code

2. **Console Output**: Look for JaCoCo check summary

3. **Eclipse/IDE Integration**: Most IDEs show coverage highlighting in the editor

### Excluding Code from Coverage

Certain code can be excluded from coverage requirements:

```java
// Example: Test utilities, auto-generated code
@Generated("not directly tested")
public class GeneratedClass {
    // ...
}
```

---

## Test Naming Conventions

### Test Class Names

```
<ComponentUnderTest>Test.java          // Unit tests
<ComponentUnderTest>IT.java             // Integration tests
```

Examples:
- `CreateWarehouseUseCaseTest.java`
- `WarehouseEndpointIT.java`

### Test Method Names

Use descriptive names following the pattern: `test<What><When><Then>` or `should<Behavior>When<Condition>`

**Good Examples**:
```java
@Test
public void testCreateWarehouseSuccessfully() { }

@Test
public void shouldFailWhenCapacityExceedsLocationMax() { }

@Test
public void testArchivedAtTimestampIsSetDuringCreation() { }

@Test
public void shouldPreserveBusinessUnitCodeAfterReplacement() { }
```

**Bad Examples**:
```java
@Test
public void test1() { }                    // Not descriptive

@Test
public void testWarehouse() { }            // Too vague

@Test
public void testCreateWarehouse2() { }     // Unclear purpose
```

### Display Names

Use `@DisplayName` for better test reports:

```java
@Test
@DisplayName("Should create warehouse with valid data")
public void testCreateWarehouseSuccessfully() {
    // ...
}
```

---

## Testing Best Practices

### 1. Use Mockito for Dependency Injection

```java
@ExtendWith(MockitoExtension.class)
public class MyTest {
    @Mock
    private DependencyA mockA;
    
    @Mock
    private DependencyB mockB;
    
    private ServiceUnderTest service;
    
    @BeforeEach
    void setUp() {
        service = new ServiceUnderTest(mockA, mockB);
    }
}
```

### 2. Use AssertJ for Assertions

```java
// Better readability than JUnit assertions
assertThat(warehouse.createdAt)
    .isNotNull()
    .isAfterOrEqualTo(before)
    .isBeforeOrEqualTo(after);

assertThat(exception.getMessage())
    .contains("already exists")
    .contains(businessUnitCode);
```

### 3. Test Factories for Reducing Boilerplate

```java
// Use builder pattern for test data
Warehouse warehouse = WarehouseTestFactory.defaultWarehouse()
    .withBusinessUnitCode("TEST-001")
    .withCapacity(100)
    .build();
```

### 4. Verify Mock Interactions

```java
// Verify method was called
verify(warehouseStore).create(warehouse);

// Verify method was never called
verify(locationResolver, never()).resolveByIdentifier(anyString());

// Verify call order
InOrder inOrder = inOrder(warehouseStore, locationResolver);
inOrder.verify(warehouseStore).findByBusinessUnitCode("TEST-001");
inOrder.verify(locationResolver).resolveByIdentifier("AMSTERDAM-001");
```

### 5. Use Parameterized Tests for Multiple Scenarios

```java
@ParameterizedTest
@MethodSource("provideScenarios")
public void testMultipleScenarios(int capacity, int stock, String expectedError) {
    // Single test method tests multiple scenarios
}
```

### 6. Logging in Tests

```java
private static final Logger logger = LoggerFactory.getLogger(MyTest.class);

@Test
public void testSomething() {
    logger.info("Starting test with parameters: {}", parameter);
    
    // test execution
    
    logger.info("Test completed successfully");
}
```

### 7. Exception Testing

```java
// Verify exception is thrown
IllegalArgumentException exception = assertThrows(
    IllegalArgumentException.class,
    () -> useCase.create(invalidWarehouse)
);

// Verify exception message
assertThat(exception.getMessage())
    .contains("expected message");
```

### 8. State Verification

Test the final state of objects after operations:

```java
// ACT
useCase.archive(warehouse);

// ASSERT - Verify state changes
assertThat(warehouse.archivedAt).isNotNull();
assertThat(warehouse.businessUnitCode).isEqualTo(originalCode); // unchanged
```

---

## CI/CD Integration

### GitHub Actions Workflow

See `.github/workflows/maven-ci.yml` for the complete CI/CD pipeline:

**Stages**:
1. **Build**: Compile code and run unit tests
2. **Test Coverage**: Run tests with JaCoCo
3. **Quality Gate**: Verify 80% coverage threshold
4. **Integration Tests**: Run integration tests
5. **Artifact**: Build and store Docker image

### Build Status Badge

Add this badge to your README to show build status:

```markdown
![Build](https://github.com/your-org/your-repo/workflows/Maven%20CI/badge.svg)
```

### Code Quality Gates

The CI/CD pipeline enforces:
- ✓ All tests must pass
- ✓ Minimum 80% code coverage
- ✓ No compilation errors
- ✓ JUnit 5 compatibility

---

## Exception Handling and Logging

### Logging Levels

```java
logger.debug("Detailed information for diagnosis");     // Development
logger.info("Important business events");               // Production
logger.warn("Potentially harmful situations");          // Warnings
logger.error("Errors that need attention", exception);  // Errors
```

### Exception Handling Pattern

```java
try {
    // Business logic
} catch (SpecificException e) {
    logger.error("Detailed error message with context", e);
    throw new BusinessException("User-friendly message", e);
}
```

### Testing Logged Behavior

For critical paths, verify logging:

```java
@Test
public void testErrorLogging() {
    // Setup and execute
    assertThrows(IllegalArgumentException.class, () -> {
        useCase.create(invalidWarehouse);
    });
    
    // Verify exception occurred (implicitly logged)
}
```

---

## Troubleshooting

### Common Issues and Solutions

#### Issue: Tests fail with "Mock not initialized"

**Solution**: Ensure `@ExtendWith(MockitoExtension.class)` is on the test class:

```java
@ExtendWith(MockitoExtension.class)
public class MyTest {
    @Mock
    private Dependency mockDep;
    // ...
}
```

#### Issue: "Coverage is below 80% threshold"

**Solution**: Add tests for uncovered code paths:

1. Check coverage report: `target/site/jacoco/index.html`
2. Find red lines (uncovered code)
3. Add tests covering those paths

#### Issue: Integration tests timeout

**Solution**: Increase timeout in test configuration:

```java
@Test(timeout = 10000)  // 10 seconds
public void longRunningTest() {
    // ...
}
```

#### Issue: Tests pass locally but fail in CI

**Solution**: 
- Ensure all dependencies are specified in `pom.xml`
- Check for hardcoded paths (use relative paths)
- Ensure tests don't depend on external services
- Check timezone and locale issues

#### Issue: Cannot find test data factory

**Solution**: Ensure `WarehouseTestFactory` is in the test classpath:

```
src/test/java/com/fulfilment/application/monolith/warehouses/domain/usecases/WarehouseTestFactory.java
```

---

## Code Quality Standards

### 1. Code Comments

```java
/**
 * Creates a warehouse with validation.
 * 
 * Validation rules:
 * - Business unit code must be unique
 * - Location must exist
 * - Capacity must not exceed location max
 * 
 * @param warehouse Warehouse to create
 * @throws IllegalArgumentException if validation fails
 * @author Developer Name
 * @since 1.0.0
 */
public void create(Warehouse warehouse) {
    // Implementation
}
```

### 2. Class-Level Documentation

```java
/**
 * Comprehensive JUnit test suite for CreateWarehouseUseCase.
 * 
 * Testing Strategy:
 * - Positive test cases: valid warehouse creation
 * - Negative test cases: invalid inputs and business rule violations
 * - Edge cases: boundary conditions and error scenarios
 * 
 * Code Coverage: Targets 100% line coverage for CreateWarehouseUseCase
 * 
 * @author Test Author
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CreateWarehouseUseCase")
public class CreateWarehouseUseCaseTest {
    // ...
}
```

### 3. Method Documentation

```java
/**
 * Should create warehouse with valid data.
 * 
 * Tests the happy path where all validations pass and the warehouse
 * is successfully created with timestamp set.
 */
@Test
@DisplayName("Should create warehouse with valid data")
public void testCreateWarehouseSuccessfully() {
    // ...
}
```

---

## Running Tests in Different Environments

### Local Development

```bash
# Run all tests with coverage
mvn clean test jacoco:report

# Open report in browser
open target/site/jacoco/index.html
```

### Pre-Commit

```bash
# Quick smoke test (unit tests only)
mvn test -DskipITs
```

### CI/CD Pipeline

```bash
# Full verification (unit + integration + coverage check)
mvn clean verify
```

### Docker Container

```bash
# Build and test in Docker
docker build -f Dockerfile -t warehouse-api .
docker run warehouse-api mvn test
```

---

## Summary

| Aspect | Target | Implementation |
|--------|--------|-----------------|
| Unit Test Coverage | 100% of use cases | ✓ Complete |
| Integration Tests | ✓ for endpoints | ✓ Complete |
| Code Coverage | 80%+ overall | ✓ JaCoCo enforced |
| Positive Tests | All happy paths | ✓ Comprehensive |
| Negative Tests | All error cases | ✓ Comprehensive |
| Edge Cases | Boundary conditions | ✓ Included |
| Exception Handling | All paths tested | ✓ Covered |
| Logging | Strategic points | ✓ Implemented |
| CI/CD Integration | ✓ GitHub Actions | ✓ Complete |
| Health Checks | ✓ Live/Ready | ✓ Implemented |

---

## References

- [JUnit 5 Documentation](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [AssertJ Assertions](https://assertj.github.io/assertj-core-features-highlight.html)
- [JaCoCo Code Coverage](https://www.eclemma.org/jacoco/)
- [Testcontainers](https://www.testcontainers.org/)

---

**Last Updated**: February 28, 2026  
**Maintained By**: Development Team

