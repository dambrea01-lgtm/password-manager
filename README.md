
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
- [x] Automatic creation timestamp assignment
- [x] Optional notes field
- [x] Unit tests using JUnit 5
- [x] Parameterized tests for credential validation
- [ ] Credential management (CRUD)
- [ ] Local data persistence
- [ ] Master password authentication
- [ ] Data encryption
- [ ] Secure password generator
- [ ] Search and filtering system
- [ ] Cross-platform graphical interface using Flutter

## 🏗️ Architecture

The project follows **Clean Architecture** principles, organizing the application into separate layers:

- **Domain:** core business entities and rules.
- **Application:** use cases and application logic.
- **Infrastructure:** data persistence and external implementations.
- **Presentation:** user interaction and command-line interface.

### Why Clean Architecture?

This approach separates responsibilities, reduces dependencies and makes the application easier to maintain, test and extend.

It also allows the application to evolve without tying its business logic to a specific interface or storage technology.

## 🧪 Testing

The project uses **JUnit 5** for unit testing.

Test methods follow the **Arrange-Act-Assert (AAA)** pattern:

- **Arrange:** prepare the test data and initial conditions.
- **Act:** execute the behavior being tested.
- **Assert:** verify that the actual result matches the expected result.

### Current test coverage

The `Credential` entity tests currently cover:

- Credential creation with valid data.
- Correct storage of credential fields.
- UUID generation and uniqueness.
- Automatic creation timestamp assignment.
- Required field validation:
    - `service` cannot be null, empty or blank.
    - `username` cannot be null, empty or blank.
    - `password` cannot be null, empty or blank.
- Optional notes validation:
    - `notes` can be null.
    - `notes` can be empty.
    - `notes` can contain only whitespace.
- Expected exception types and validation messages.

### Parameterized tests

JUnit 5 parameterized tests are used to verify multiple input scenarios without duplicating test methods.

Current parameterized testing annotations:

- `@ParameterizedTest`: executes the same test with different arguments.
- `@NullSource`: supplies a null value.
- `@ValueSource`: supplies predefined values such as empty strings and whitespace.

### Running tests

Execute all unit tests with Maven:

```bash
mvn test
```

## 📚 Documentation

The project uses **JavaDoc** to document classes, constructors and methods.

Generate the documentation with:

```bash
mvn javadoc:javadoc
```

The generated documentation can be found locally at:

```text
target/reports/apidocs/index.html
```

Generated JavaDoc files are excluded from Git through the `target/` entry in `.gitignore`. They are generated locally when the Maven command is executed.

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

## 📁 Project Structure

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
│   │               ├── application/
│   │               │   └── service/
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

## 🎯 Project Goals

- Strengthen Java and object-oriented programming skills.
- Apply Clean Architecture and SOLID principles.
- Develop maintainable and testable software.
- Understand data protection and cybersecurity fundamentals.
- Build the application incrementally, understanding each technical decision.

## 🚀 Long-Term Vision

The final goal is to build a cross-platform password manager with:

- Secure local credential storage.
- Master password authentication.
- Strong encryption for stored data.
- Secure password generation.
- Search and filtering capabilities.
- A graphical interface for desktop and mobile devices using Flutter and Dart.

Development will begin with a Java command-line application. Once its core functionality and architecture are established, we will explore a graphical and cross-platform version.

## 🔒 Security Notice

This project is under development and is intended for educational purposes.

**Do not use it to store real passwords or sensitive information.**

Security features must be properly implemented and tested before the application can be considered suitable for real-world use.

## 📌 Project Status

**Currently in development.**

The initial project structure, Credential domain entity and its validation tests have been implemented. Development is progressing incrementally, following Clean Architecture principles.
