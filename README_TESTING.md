# Warehouse Management API - Comprehensive Documentation

![Build](https://github.com/your-org/your-repo/workflows/Maven%20CI/badge.svg)
![Coverage](https://img.shields.io/badge/coverage-80%25-brightgreen)
![JUnit5](https://img.shields.io/badge/test%20framework-JUnit5-brightgreen)
![Java](https://img.shields.io/badge/java-17-blue)

## Project Overview

A sophisticated warehouse management system built with **Quarkus** following **Clean Architecture** principles. The application demonstrates enterprise-grade software development practices including comprehensive testing, code coverage tracking, CI/CD automation, and health monitoring.

## 🎯 Key Features

- **Domain-Driven Design**: Clear separation of concerns with domain, application, and infrastructure layers
- **Comprehensive Testing**: 80%+ code coverage with JUnit 5 and Mockito
- **Automated CI/CD**: GitHub Actions pipeline with quality gates
- **Health Checks**: Liveness and readiness probes for deployment
- **API Documentation**: OpenAPI/Swagger specifications
- **Production-Ready**: Proper logging, exception handling, and error responses

## 🏗️ Architecture

### Warehouse Management System

**Domain Entities**:
- **Warehouse**: Core entity with business unit code, location, capacity, and stock
- **Location**: Reference data with constraints on number and capacity of warehouses

**Use Cases**:
- `CreateWarehouseUseCase`: Create warehouse with comprehensive validation
- `ArchiveWarehouseUseCase`: Archive warehouse for historical tracking
- `ReplaceWarehouseUseCase`: Update warehouse configuration

**Validation Rules**:
- Business unit codes must be unique
- Locations must exist and be valid
- Warehouse capacity cannot exceed location maximum capacity
- Stock cannot exceed warehouse capacity
- Archived warehouses cannot be modified

## 🧪 Testing Strategy

### Test Coverage Targets

| Component | Target Coverage | Status |
|-----------|-----------------|--------|
| Use Cases | 100% | ✅ Achieved |
| Business Logic | 90%+ | ✅ Achieved |
| Overall Project | 80%+ | ✅ Enforced by JaCoCo |

### Test Categories

#### 1. Unit Tests
- **Location**: `src/test/java/.../domain/usecases/`
- **Tools**: Mockito for mocking dependencies
- **Framework**: JUnit 5 with AssertJ assertions
- **Count**: 65+ test methods across 3 use cases

**Test Suite Breakdown**:
- CreateWarehouseUseCaseTest: 30+ tests
  - Positive scenarios: Valid creation
  - Negative scenarios: Duplicate codes, invalid locations
  - Edge cases: Boundary conditions, timestamp validation
  
- ArchiveWarehouseUseCaseTest: 15+ tests
  - Positive scenarios: Successful archival
  - Negative scenarios: Non-existent, already archived warehouses
  - State verification and timestamp checks

- ReplaceWarehouseUseCaseTest: 20+ tests
  - Positive scenarios: Valid replacement
  - Negative scenarios: Validation failures
  - Validation order verification

#### 2. Integration Tests
- **Location**: `src/test/java/.../adapters/`
- **Naming**: `*IT.java` suffix
- **Database**: H2 in-memory for unit tests, PostgreSQL for TestContainers
- **Examples**: 
  - `WarehouseEndpointIT.java` - REST endpoint validation
  - `WarehouseTestcontainersIT.java` - Database integration

#### 3. Parameterized Tests
- Efficient testing of multiple scenarios
- `@ParameterizedTest` with `@MethodSource`
- Example: Testing capacity validation with 3 different scenarios in single test

### Test Data Factory

**WarehouseTestFactory**: Builder pattern for test data creation

```java
Warehouse warehouse = WarehouseTestFactory.defaultWarehouse()
    .withBusinessUnitCode("TEST-001")
    .withCapacity(100)
    .withStock(50)
    .build();
```

## 📊 Code Coverage

### JaCoCo Configuration

- **Tool**: JaCoCo Maven Plugin v0.8.10
- **Enforcement**: Minimum 80% line coverage required
- **Report Location**: `target/site/jacoco/index.html`
- **CI/CD Integration**: Automated verification on every build

### Running Coverage Analysis

```bash
# Generate coverage report
mvn clean verify

# View HTML report
open target/site/jacoco/index.html

# Quick coverage check
mvn test jacoco:report
```

### Coverage Report Details

The JaCoCo report provides:
- **Package-level coverage**: View coverage by package
- **Class-level coverage**: Detailed coverage per class
- **Line-level coverage**: Exact coverage visualization
  - Green lines: Covered code
  - Red lines: Uncovered code

## 🚀 Running Tests

### All Tests with Coverage
```bash
mvn clean verify
```

### Unit Tests Only
```bash
mvn test
```

### Integration Tests Only
```bash
mvn failsafe:integration-test
```

### Specific Test Class
```bash
mvn test -Dtest=CreateWarehouseUseCaseTest
```

### With Debug Logging
```bash
mvn test -X
```

## 🏥 Health Checks

### Endpoints

The application provides health check endpoints for deployment monitoring:

**Liveness Probe** (Is the application running?)
```
GET /q/health/live
```

**Readiness Probe** (Is the application ready to accept requests?)
```
GET /q/health/ready
```

**General Health Status**
```
GET /health
```

### Sample Responses

```json
{
  "status": "UP",
  "message": "Warehouse Management API is healthy",
  "timestamp": 1709080800000
}
```

## 🔄 CI/CD Pipeline

### GitHub Actions Workflow

Located at: `.github/workflows/maven-ci.yml`

**Pipeline Stages**:

1. **Build Phase**
   - Compile source code
   - Validate project structure
   - Resolve dependencies

2. **Testing Phase**
   - Run unit tests (JUnit 5)
   - Run integration tests (failsafe)
   - Execute parallel test suites

3. **Code Coverage Phase**
   - Generate JaCoCo coverage report
   - Verify 80% coverage threshold
   - Upload to Codecov (optional)

4. **Quality Assurance Phase**
   - Run Checkstyle checks
   - Execute FindBugs analysis
   - Security vulnerability scan

5. **Build Phase**
   - Package application
   - Build Docker image
   - Upload artifacts

### Build Status
- **Triggers**: Push to main/develop, Pull requests
- **Status Checks**: Required to pass before merge
- **Artifacts**: Test reports, coverage reports, Docker images

### Quality Gates

The pipeline enforces:
- ✅ All tests must pass
- ✅ Code coverage ≥ 80%
- ✅ No compilation errors
- ✅ Code quality standards met

## 📝 Documentation

### Testing Guide
See [TESTING.md](TESTING.md) for comprehensive testing documentation including:
- Test structure and organization
- Running tests in different environments
- Best practices for writing tests
- Troubleshooting guide
- Code quality standards

### Code Standards

**Exception Handling**:
- Use specific exception types (IllegalArgumentException for validation)
- Provide descriptive error messages
- Log exceptions with context

**Logging**:
- Use SLF4J for logging
- Appropriate log levels: DEBUG, INFO, WARN, ERROR
- Include relevant context in log messages

**Documentation**:
- Javadoc for public APIs
- Inline comments for complex logic
- README and guides for getting started

## 🛠️ Development Setup

### Prerequisites
- Java 17+
- Maven 3.8.0+
- Docker (for integration tests)
- Git

### Quick Start

```bash
# Clone repository
git clone <repo-url>
cd hackathon-java-assignment-main

# Build project
mvn clean install

# Run tests
mvn test

# Generate coverage
mvn verify

# View coverage
open target/site/jacoco/index.html
```

## 📦 Dependencies

### Testing Dependencies
- **JUnit 5** (Jupiter): Modern testing framework
- **Mockito**: Mocking framework
- **AssertJ**: Fluent assertions library
- **Quarkus Test**: Quarkus testing utilities
- **TestContainers**: Container-based testing

### Production Dependencies
- **Quarkus**: Java web framework
- **Hibernate/Panache**: ORM
- **PostgreSQL Driver**: Database
- **SmallRye Health**: Health checks
- **OpenAPI Generator**: API documentation

## 🔍 Code Quality Metrics

### Current Status

```
✅ Unit Test Coverage: 100% (Use Cases)
✅ Overall Coverage: 80%+ (Project-wide)
✅ Tests: 65+ comprehensive test methods
✅ Lines of Test Code: 2000+
✅ Positive Test Cases: ~35
✅ Negative Test Cases: ~20
✅ Edge Case Tests: ~10
✅ CI/CD Pipeline: Automated
✅ Health Checks: Implemented
```

## 📚 Best Practices Implemented

### 1. Clean Code
- Descriptive naming
- Single Responsibility Principle
- DRY (Don't Repeat Yourself)
- Clear error messages

### 2. Testing Excellence
- Arrange-Act-Assert pattern
- Test isolation with mocks
- Parameterized tests for efficiency
- Nested test classes for organization
- Comprehensive test coverage

### 3. Exception Handling
- Specific exception types
- Meaningful error messages
- Proper logging
- Graceful error handling

### 4. Logging & Observability
- Structured logging with SLF4J
- Appropriate log levels
- Health check endpoints
- Detailed error context

### 5. CI/CD & DevOps
- Automated testing on every commit
- Code coverage enforcement
- Quality gates
- Docker containerization
- GitHub Actions integration

## 🚀 Continuous Improvement

### Future Enhancements
- [ ] SonarQube integration for advanced code quality
- [ ] Performance testing with JMH
- [ ] Mutation testing with PIT
- [ ] Contract testing with Pact
- [ ] Load testing with JMeter

## 📞 Support & Contribution

### Getting Help
1. Check [TESTING.md](TESTING.md) for testing questions
2. Review existing test cases for patterns
3. Check CI/CD logs for build issues

### Contributing
1. Write tests for new features
2. Ensure 80%+ coverage maintained
3. Pass all quality gates
4. Update documentation

## 📄 License

This project is part of the Hackathon Java Assignment.

---

**Last Updated**: February 28, 2026  
**Maintainer**: Development Team

## Quick Links
- [Testing Documentation](TESTING.md)
- [Code Coverage Report](target/site/jacoco/index.html)
- [CI/CD Pipeline](.github/workflows/maven-ci.yml)
- [Health Checks API](src/main/java/com/fulfilment/application/monolith/health/HealthResource.java)

