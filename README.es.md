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

### Password space menu

![Password space menu](./images/password-space-menu.png)

### Credential management

![Credential management](./images/credential-management.png)

### Password generation

![Password generation](./images/password-generation.png)

---

## 🔒 Security design

Security is a central consideration in the application's architecture. The vault uses authenticated encryption, password-based key derivation, and a separate master-password verification mechanism.

### Credential encryption

The application uses **AES-256-GCM** (Advanced Encryption Standard with a 256-bit key in Galois/Counter Mode).

This provides:

- 256-bit encryption keys.
- Unique random 12-byte initialization vectors for encryption operations.
- Authenticated encryption.
- Confidentiality and integrity protection for encrypted credential data.

### Master-key derivation

The encryption key is derived from the master password using **PBKDF2-HMAC-SHA-256**.

| Parameter | Configuration |
|---|---|
| Key derivation algorithm | PBKDF2-HMAC-SHA-256 |
| Iterations | 600,000 |
| Salt length | 16 bytes |
| Derived key length | 256 bits |

The salt is generated during vault creation and reused when unlocking the same vault.

### Master-password verification

A separate password-verifier mechanism authenticates the master password before the encryption key is derived.

It uses:

- PBKDF2-HMAC-SHA-256.
- 600,000 iterations.
- 256-bit verifier output.
- A dedicated domain-separation label.

The original master password is never persisted. Verification uses Java's `MessageDigest.isEqual()` for constant-time comparison.

### Master-password validation

Manually created master passwords must satisfy the following requirements:

- At least 16 characters.
- At least one uppercase ASCII letter.
- At least one lowercase ASCII letter.
- At least one digit.
- At least one symbol.
- No leading or trailing whitespace.

Internal whitespace is permitted. Manual creation also requires password confirmation.

### Sensitive-data handling

The application applies defensive practices where possible:

- Uses `char[]` for master-password handling.
- Clears temporary sensitive arrays after use where possible.
- Uses defensive copies for mutable byte arrays.
- Avoids directly persisting plaintext credentials.
- Locks vault sessions after use.

These practices reduce unnecessary exposure but cannot guarantee complete removal of sensitive information from Java memory.

<details>
<summary>Vault deletion and filesystem considerations</summary>

Deleting a vault requires explicit user confirmation and successful master-password authentication.

Vault data and security metadata are stored separately. Their deletion is not an atomic filesystem transaction. A filesystem failure during deletion may leave an incomplete state requiring manual recovery.

</details>

---

## 🏗️ Architecture

The project follows **Clean Architecture**, separating business rules, application workflows, technical implementations, and user interaction.

| Layer | Responsibility |
|---|---|
| Domain | Core business models, validation, and repository contracts. |
| Application | Application services and use cases. |
| Infrastructure | Persistence, cryptographic implementations, and technical dependencies. |
| Presentation | Console menus, language selection, and user interaction. |

The application layer depends on abstractions rather than concrete infrastructure implementations. This separation improves maintainability and allows application services to be tested independently.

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

This is a simplified representation of the project structure.

---

## 💾 Data persistence

The application uses Jackson for JSON serialization and file-based persistence.

Two separate files are used:

- **Vault file:** Stores the vault structure and encrypted credential entries.
- **Vault metadata file:** Stores the master-key derivation salt and password-verifier value.

The metadata file does not store the original master password or the derived encryption key.

Credential persistence is handled by `EncryptedCredentialRepository`, which supports saving, retrieving, searching by UUID, updating, and deleting credentials.

<details>
<summary>File storage implementation</summary>

File storage uses temporary files and attempts atomic replacement when supported by the filesystem.

A regular replacement fallback is used when atomic moves are unavailable.

The use of temporary files does not make every filesystem operation atomic.

</details>

---

## 🧪 Testing

The project uses **JUnit 5** for unit tests, component-level tests, and application integration tests.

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

## ⚠️ Disclaimer

This project is educational and is not a production-ready password manager.

Do not use it to store real passwords, financial information, or other sensitive data.

Although the application implements encryption, password verification, authentication, and encrypted credential persistence, these mechanisms have not undergone an independent security audit or certification.

Further security reviews, testing, recovery mechanisms, and platform-specific assessments are required before considering production use.

---

## 📄 License

The project's license has not yet been defined.

Until a license is added to the repository, all rights remain with the copyright holder. No permissions for redistribution, modification, or commercial use should be assumed.