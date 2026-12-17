# 🔐 Password Manager — v0.1.0

> **PROJECT DOCUMENTATION**
>
> [🏠 Main project page](../../README.md)
>
> **Documentation language:** 🇬🇧 English · [🇪🇸 Español](./README.es.md)

---

**Password Manager v0.1.0** is the first published development release of a password management application built with Java 17.

This version provides a functional bilingual command-line interface (CLI) for creating and managing an encrypted password vault.

The application focuses on secure credential management, master-password authentication, password generation, encrypted persistence, and Clean Architecture principles.

| Information | Details |
|---|---|
| Version | 0.1.0 |
| Status | Initial development release |
| Interface | Interactive Java console application |
| Execution | IntelliJ IDEA terminal or Maven |
| Language support | English and Spanish |

> **Important:** This is an educational project and is not production-ready. Do not use it to store real passwords or sensitive information.

---

## ✨ Features

### Password vault management

- Create a password vault protected by a master password.
- Generate a master password automatically or create one manually.
- Validate manually created master passwords.
- Authenticate and unlock an existing vault.
- Delete the complete password vault after explicit confirmation and authentication.
- Prevent accidental creation of an additional vault when vault data or metadata already exists.
- Manage locked and unlocked vault sessions.

### Credential management

- Create and save credentials.
- List saved credentials without displaying their passwords.
- View an individual credential password.
- Edit existing credentials.
- Delete credentials with explicit confirmation.
- Preserve credential identity and original creation timestamp when updating entries.
- Store credentials in encrypted form.

### Password generation

- Generate secure random passwords using Java's `SecureRandom`.
- Configure password length and character categories.
- Support uppercase letters, lowercase letters, digits, and symbols.
- Guarantee at least one character from each selected category.

### Bilingual console

- English and Spanish language support.
- Initial language selection.
- Runtime language switching.
- Dynamic main-menu options depending on vault existence.
- Interactive master-password workflows.
- Confirmation and cancellation messages.
- Input validation and error feedback.

---

## 🖥️ Application screenshots

The following screenshots illustrate the application running in the IntelliJ IDEA terminal.

### Main menu

![Password Manager main menu](./images/main-menu.png)

### Private password-space menu

![Password space menu](./images/password-space-menu.png)

### Credential management

![Credential management](./images/credential-management.png)

### Password generation

![Password generation](./images/password-generation.png)

---

## 🔒 Security design

Security is a central consideration in the application architecture.

### Credential encryption

- AES-256-GCM authenticated encryption.
- Unique random 12-byte initialization vectors for encryption operations.
- Encrypted credential data stored in the vault.
- Authentication and integrity protection provided by GCM.

### Master-key derivation

The application derives a 256-bit encryption key from the master password using PBKDF2-HMAC-SHA-256.

Current configuration:

- 600,000 iterations.
- 16-byte random salt.
- 256-bit derived key.

The salt is generated during vault creation and reused when unlocking the same vault.

### Password verification

A separate password-verifier mechanism is used to authenticate the master password.

It uses:

- PBKDF2-HMAC-SHA-256.
- 600,000 iterations.
- 256-bit verifier output.
- A dedicated domain-separation label.

The stored verifier is checked before deriving the master encryption key.

The original master password is not persisted. Password verification uses a constant-time comparison mechanism provided by Java's `MessageDigest.isEqual()`.

### Master-password validation

Manually created master passwords must satisfy the following requirements:

- At least 16 characters.
- At least one uppercase ASCII letter.
- At least one lowercase ASCII letter.
- At least one digit.
- At least one symbol.
- No leading or trailing whitespace.

Internal whitespace is permitted.

Manual creation also requires password confirmation.

### Sensitive-data handling

The application applies defensive practices where possible:

- Uses `char[]` for master-password handling.
- Clears temporary sensitive arrays after use where possible.
- Uses defensive copies for mutable byte arrays.
- Avoids directly persisting plaintext credentials.
- Locks vault sessions after use.

These practices reduce unnecessary exposure but cannot guarantee complete removal of sensitive information from Java memory.

### Vault deletion

Deleting a vault requires explicit user confirmation and successful master-password authentication.

Vault data and security metadata are stored separately. Their deletion is not an atomic filesystem transaction. A filesystem failure during deletion may leave an incomplete state requiring manual recovery.

---

## 🏗️ Architecture

The project follows **Clean Architecture**, separating business rules, application workflows, technical implementations, and user interaction.

| Directory | Responsibility |
|---|---|
| `domain/model` | Core business models and validation. |
| `domain/repository` | Repository contracts. |
| `application/service` | Application services and use cases. |
| `application/port` | Abstractions required by application services. |
| `infrastructure/persistence` | JSON serialization, vault storage, and repositories. |
| `infrastructure/security` | Cryptographic operations, password generation, and verification. |
| `presentation/console` | Console menus, language selection, and user interaction. |

The application layer depends on abstractions rather than concrete infrastructure implementations.

This separation improves maintainability and allows application services to be tested independently.

### Simplified project structure

```text
password-manager/
├── src/
│   ├── main/java/com/passwordmanager/
│   │   ├── domain/
│   │   ├── application/
│   │   ├── infrastructure/
│   │   └── presentation/console/
│   └── test/java/com/passwordmanager/
├── pom.xml
├── README.md
└── README.es.md
```

This is a simplified representation of the project structure. Individual packages and directories may evolve in future versions.

---

## 💾 Data persistence

The application uses Jackson for JSON serialization and file-based persistence.

Two separate files are used:

**Vault file**

- Stores the vault structure.
- Contains encrypted credential entries.
- Stores the information required by the vault format.

**Vault metadata file**

- Stores the master-key derivation salt.
- Stores the password-verifier value.
- Does not store the original master password or derived encryption key.

Credential persistence is handled by `EncryptedCredentialRepository`.

The repository supports saving, retrieving, searching by UUID, updating, and deleting credentials.

File storage uses temporary files and attempts atomic replacement when supported by the filesystem. A regular replacement fallback is used when atomic moves are unavailable.

The use of temporary files does not make every filesystem operation atomic.

---

## 🧪 Testing

The project uses **JUnit 5** for unit tests and component-level testing.

Tests follow the Arrange – Act – Assert (AAA) pattern.

The test suite covers:

- Domain models and validation.
- Application services and use cases.
- Master-key derivation and password verification.
- AES-GCM encryption and decryption.
- Secure password generation.
- Vault creation, authentication, unlocking, and deletion.
- Credential creation, retrieval, update, and deletion.
- JSON serialization and file persistence.
- English and Spanish console messages.
- Console navigation and input validation.
- Integrated application workflows through `MainTest`.

Console tests use controlled input and output streams. Filesystem tests use temporary directories to isolate test data.

### Run the complete test suite

```bash
mvn clean test
```

### Run an individual test class

```bash
mvn -Dtest=MainTest test
```

---

## 🛠️ Technologies

| Technology | Version | Purpose |
|---|---|---|
| Java | 17 | Main programming language |
| Maven | 3.8.6 | Build and dependency management |
| JUnit | 5.10.2 | Testing |
| Jackson Databind | 2.20.1 | JSON processing |
| Jackson JSR-310 | 2.20.1 | Java date and time support |
| IntelliJ IDEA | — | Development environment |
| Git | — | Version control |
| GitHub | — | Repository hosting |

Cryptographic operations use Java's standard security APIs.

---

## 🚀 Getting started

### Prerequisites

- JDK 17.
- Apache Maven 3.8.6 or compatible.
- Git.
- IntelliJ IDEA (optional, for development).

### Clone the repository

```bash
git clone https://github.com/dambrea01-lgtm/password-manager.git
```

### Enter the project directory

```bash
cd password-manager
```

### Compile the project

```bash
mvn clean compile
```

### Run the tests

```bash
mvn clean test
```

### Run the console application

The application can be launched through Maven:

```bash
mvn exec:java -Dexec.mainClass="com.passwordmanager.Main"
```

Alternatively, open the project in IntelliJ IDEA and run the `Main` class.

The application starts with a language selection menu.

The main menu provides access to:

- Creating a password vault.
- Opening an existing password vault.
- Deleting an existing password vault.
- Generating passwords.
- Changing the console language.
- Exiting the application.

After successfully unlocking a vault, the user can access the private password-space menu to manage saved credentials.

---

## 📌 Version scope and future development

Version `v0.1.0` establishes the functional Java application core and its interactive bilingual console.

The next development stages are planned as follows:

| Version | Planned direction |
|---|---|
| `v0.1.0` | Initial Java console application and core password-management workflows. |
| `v0.2.0` | Enhanced CLI presentation, independent application execution, and executable packaging. |
| `v0.3.0` | Flutter-based graphical interface and cross-platform development. |

These are development goals, not features included in this release.

---

## ⚠️ Disclaimer

This project is educational and is not a production-ready password manager.

Do not use it to store real passwords, financial information, or other sensitive data.

Although the application implements encryption, password verification, authentication, and encrypted credential persistence, these mechanisms have not undergone an independent security audit or certification.

Further security reviews, testing, recovery mechanisms, and platform-specific assessments are required before considering production use.

---

## 📄 License

The project's license has not yet been defined.

Until a license is added to the repository, all rights remain with the copyright holder. No permissions for redistribution, modification, or commercial use should be assumed.