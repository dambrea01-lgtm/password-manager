# 🔐 Password Manager

A local password manager developed in Java as a personal learning project.

The main goal is to build a secure, maintainable and extensible application while improving programming skills and applying software development best practices.

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

## 🚀 Features

- [x] Initial Maven project structure
- [x] Basic command-line menu
- [x] JavaDoc documentation setup
- [x] Initial Clean Architecture package structure
- [x] Credential domain entity with field validation
- [x] Automatic UUID generation for credentials
- [x] Automatic creation date and time assignment
- [x] Optional notes field
- [x] Automatic whitespace normalization for service names and usernames
- [x] Unit tests with JUnit 5
- [x] Parameterized tests for credential validation
- [x] CredentialRepository domain interface
- [x] CreateCredentialService application use case
- [x] Constructor-based dependency injection
- [ ] Unit tests for application services
- [ ] Credential management (CRUD)
- [ ] Local data persistence
- [ ] Master password authentication
- [ ] Data encryption
- [ ] Secure password generator
- [ ] Search and filtering system
- [ ] Cross-platform graphical interface using Flutter

## 🏗️ Architecture

The project follows **Clean Architecture** principles, organizing the application into separate layers:

- **Domain:** core entities, business rules and repository abstractions.
- **Application:** use cases and application logic.
- **Infrastructure:** data persistence and external implementations.
- **Presentation:** user interaction and command-line interface.

### Why Clean Architecture?

This approach separates responsibilities, reduces dependencies and makes the application easier to maintain, test and extend.

It also allows the application to evolve without coupling its business logic to a specific interface or storage technology.

### Dependency Inversion Principle (DIP)

The application layer depends on abstractions rather than concrete infrastructure implementations.

For example, `CreateCredentialService` depends on the `CredentialRepository` interface instead of a specific file or database implementation.

This allows storage technologies to be changed without modifying the application use case.

### Dependency Injection

Dependencies are provided to classes through their constructors rather than being instantiated internally.

The project currently uses constructor-based dependency injection to provide the required repository abstraction to application services.

## 🧪 Testing

The project uses **JUnit 5** for unit testing.

Test methods follow the **Arrange-Act-Assert (AAA)** pattern:

- **Arrange:** prepare the test data and initial conditions.
- **Act:** execute the behavior being tested.
- **Assert:** verify that the actual result matches the expected result.

### Current test coverage

The `Credential` entity tests currently verify:

- Creation of credentials with valid data.
- Correct storage of credential fields.
- UUID generation and uniqueness.
- Automatic assignment of creation date and time.
- Validation of required fields:
    - `service` cannot be null, empty or contain only whitespace.
    - `username` cannot be null, empty or contain only whitespace.
    - `password` cannot be null, empty or contain only whitespace.
- Optional `notes` field:
    - `notes` may be null.
    - `notes` may be an empty string.
    - `notes` may contain only whitespace.
- Expected exception types and validation messages.
- Automatic removal of leading and trailing whitespace from `service` and `username`.

### Parameterized tests

JUnit 5 parameterized tests are used to verify multiple input scenarios without duplicating test methods.

Currently used annotations:

- `@ParameterizedTest`: executes the same test with different arguments.
- `@NullSource`: provides a null value.
- `@ValueSource`: provides predefined values, such as empty strings and whitespace.

### Running tests

To execute all unit tests using Maven:

```bash
mvn test
```

## 📚 Documentation

The project uses **JavaDoc** to document classes, constructors and methods.

To generate the documentation:

```bash
mvn javadoc:javadoc
```

The generated documentation is available locally at:

```text
target/reports/apidocs/index.html
```

Generated JavaDoc files are excluded from Git through the `target/` entry in `.gitignore`. They are generated locally whenever the Maven command is executed.

## 🛠️ Technologies

### Current technologies

- Java 17
- Maven
- JUnit 5
- IntelliJ IDEA
- Git and GitHub

### Planned technologies

- Flutter
- Dart

## 📁 Project structure

```text
password-manager/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── passwordmanager/
│   │               ├── Main.java
│   │               ├── domain/
│   │               │   ├── model/
│   │               │   │   └── Credential.java
│   │               │   └── repository/
│   │               │       └── CredentialRepository.java
│   │               ├── application/
│   │               │   └── service/
│   │               │       └── CreateCredentialService.java
│   │               ├── infrastructure/
│   │               │   └── persistence/
│   │               └── presentation/
│   │                   └── console/
│   └── test/
│       └── java/
│           └── com/
│               └── passwordmanager/
│                   └── domain/
│                       └── model/
│                           └── CredentialTest.java
├── .gitignore
├── pom.xml
├── README.md
└── README.es.md
```

## 🎯 Project goals

- Improve Java and object-oriented programming knowledge.
- Apply Clean Architecture and SOLID principles.
- Develop maintainable and testable software.
- Understand data protection and cybersecurity fundamentals.
- Build the application incrementally while understanding each technical decision.

## 🚀 Long-term vision

The final goal is to develop a cross-platform password manager that includes:

- Secure local credential storage.
- Master password authentication.
- Strong encryption for stored data.
- Secure password generation.
- Search and filtering features.
- A graphical interface for desktop and mobile devices using Flutter and Dart.

Development will begin with a Java command-line application. Once its core functionality and architecture are established, a graphical cross-platform version will be explored.

## 🔒 Security notice

This project is under development and is intended for educational purposes.

**Do not use it to store real passwords or sensitive information.**

Security features must be properly implemented and tested before the application can be considered suitable for real-world use.