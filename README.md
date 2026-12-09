# 🔐 Password Manager

A local password manager developed in Java as a personal learning project.

The main goal is to build a secure, maintainable and extensible application while improving programming skills and applying software development best practices.

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

## 🚀 Features

<details>
<summary>✅ Completed features (21)</summary>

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
- [x] Unit tests for Credential entity
- [x] Unit tests for CreateCredentialService
- [x] Repository interaction testing using a fake implementation
- [x] Validation of application service dependencies
- [x] AES-GCM encryption component
- [x] Secure random IV generation using SecureRandom
- [x] Unit tests for encryption operations and input validation

</details>

<details>
<summary>📋 Planned features (8)</summary>

- [ ] AES-GCM decryption
- [ ] Credential management (CRUD)
- [ ] Local encrypted data persistence
- [ ] Master password authentication
- [ ] Secure key derivation and management
- [ ] Secure password generator
- [ ] Search and filtering system
- [ ] Cross-platform graphical interface using Flutter

</details>

## 🏗️ Architecture

The project follows **Clean Architecture** principles, organizing the application into separate layers:

- **Domain:** core entities, business rules and repository abstractions.
- **Application:** use cases and application logic.
- **Infrastructure:** data persistence, cryptographic operations and external implementations.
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

`CreateCredentialService` receives a `CredentialRepository` implementation through its constructor.

This makes the service easier to test and prevents it from depending on a specific persistence implementation.

## 🔐 Encryption

The project uses the **AES-GCM** authenticated encryption mode through the Java Cryptography Architecture (JCA).

AES-GCM provides:

- **Confidentiality:** encrypted data cannot be read without the appropriate secret key.
- **Integrity:** modifications to encrypted data are detected.
- **Authenticity:** the authentication tag helps verify that encrypted data has not been tampered with.

### Current implementation

The `CredentialEncryptor` component currently supports encryption using:

- AES as the encryption algorithm.
- GCM as the authenticated encryption mode.
- NoPadding as the transformation padding configuration.
- A 96-bit (12-byte) Initialization Vector (IV).
- A 128-bit (16-byte) authentication tag.
- `SecureRandom` to generate a new random IV for each encryption operation.

The encrypted output uses the following format:

```text
[12-byte IV][Ciphertext + 16-byte Authentication Tag]
```

The IV is stored alongside the encrypted data because it is required for decryption. It is not a secret key.

A new IV must be generated for every encryption operation and must never be reused with the same AES-GCM key.

### Security considerations

The encryption component currently implements the encryption operation and its input validation.

The following security-related features are still pending:

- Decryption and authentication verification.
- Secure derivation of encryption keys from a master password.
- Salt generation and key management.
- Integration with encrypted local persistence.

AES-GCM alone does not guarantee that the complete application is secure. Key management, password handling and storage design are also essential.

## 🧪 Testing

The project uses **JUnit 5** for unit testing and **Maven Surefire Plugin** to execute tests.

Test methods follow the **Arrange-Act-Assert (AAA)** pattern:

- **Arrange:** prepare the test data, objects and initial conditions.
- **Act:** execute the behavior being tested.
- **Assert:** verify that the actual result matches the expected result.

### Current test coverage

#### Credential entity (`CredentialTest`)

<details>
<summary>View Credential entity tests</summary>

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

</details>

#### Application service (`CreateCredentialServiceTest`)

<details>
<summary>View application service tests</summary>

The application service tests currently verify:

- Successful credential creation through `CreateCredentialService`.
- Correct delivery of the created credential to the repository.
- Returning the created credential after successful execution.
- Repository `save()` method invocation count.
- Rejection of invalid `service`, `username` and `password` values:
    - Null.
    - Empty.
    - Whitespace-only.
- Prevention of repository calls when credential validation fails.
- Rejection of a null repository dependency during service construction.
- Expected exception message when a null repository is provided.

</details>

#### Encryption component (`CredentialEncryptorTest`)

<details>
<summary>View encryption tests</summary>

The encryption tests currently verify:

- Successful encryption of valid plaintext using an AES secret key.
- Expected encrypted output length, including the IV and authentication tag.
- Generation of different IVs for successive encryption operations.
- Different encrypted results when encrypting the same plaintext with the same key.
- Rejection of null plaintext.
- Rejection of a null secret key.

</details>

### Test doubles

The application service tests use a `FakeCredentialRepository`, a test-only implementation of the `CredentialRepository` interface.

It simulates repository behavior without requiring a real file system or database.

The fake repository keeps track of:

- The last credential received through `save()`.
- The number of times `save()` has been called.

This allows tests to verify interactions between the application service and its repository dependency.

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

The project uses **JavaDoc** to document classes, interfaces, constructors and methods.

Documentation includes explanations of responsibilities, parameters, return values, exceptions and relevant design decisions.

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
- Maven Surefire Plugin
- Java Cryptography Architecture (JCA)
- AES-GCM
- IntelliJ IDEA
- Git and GitHub

### Planned technologies

- Flutter
- Dart

## 📁 Project structure

<details>
<summary>View project structure</summary>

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
│   │               │   ├── persistence/
│   │               │   └── security/
│   │               │       └── CredentialEncryptor.java
│   │               └── presentation/
│   │                   └── console/
│   └── test/
│       └── java/
│           └── com/
│               └── passwordmanager/
│                   ├── domain/
│                   │   └── model/
│                   │       └── CredentialTest.java
│                   ├── application/
│                   │   └── service/
│                   │       └── CreateCredentialServiceTest.java
│                   └── infrastructure/
│                       └── security/
│                           └── CredentialEncryptorTest.java
├── .gitignore
├── pom.xml
├── README.md
└── README.es.md
```

</details>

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