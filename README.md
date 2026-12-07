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
- [x] Unit tests for Credential creation and metadata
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

- **Arrange:** prepare the data and initial conditions.
- **Act:** execute the behavior being tested.
- **Assert:** verify that the result matches expectations.

Current tests cover:

- Credential creation with valid data.
- UUID generation and uniqueness.
- Automatic creation timestamp assignment.

Run the tests with:

```bash
mvn test
```

## 📚 Documentation

The project uses **JavaDoc** to document classes, constructors and methods.

Generate the documentation with:

```bash
mvn javadoc:javadoc
```

The generated documentation can be found at:

```text
target/reports/apidocs/index.html
```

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

**Do not use it to store real passwords or sensitive information.** Security features must be properly implemented and tested before the application can be considered suitable for real-world use.

## 📌 Project Status

**Currently in development.**

The project currently includes its initial Clean Architecture structure, the Credential domain entity, field validation, JavaDoc documentation and unit tests.

## 👨‍💻 Author

Developed as a personal learning project by [Miguel Brea](https://github.com/dambrea01-lgtm).