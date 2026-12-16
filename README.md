# 🔐 Password Manager

[🇬🇧 English](./README.md) · [🇪🇸 Español](./README.es.md)

A multiplatform password manager currently under development as a **Java 17 application**.

The initial implementation focuses on a secure application core and an interactive command-line interface (CLI). The CLI supports English and Spanish, initial language selection, runtime language switching, a main menu, password generation and master-password creation.

The long-term goal is to evolve the project into a desktop and mobile application with a shared graphical interface using Flutter and Dart.

The project emphasizes secure credential management, Clean Architecture, separation of responsibilities and maintainable software design.

> 🚧 **Project status: In development**
>
> This is an educational project and is not production-ready.
> Do not use it to store real passwords or sensitive information.

---

## ✨ Project overview

| Area | Current status |
|---|---|
| Language | Java 17 |
| Architecture | Clean Architecture |
| Encryption | AES-256-GCM |
| Key derivation | PBKDF2-HMAC-SHA-256 |
| Password verification | Implemented |
| Master-password validation | Implemented |
| Master-password generation service | Implemented |
| Secure password generation | Implemented |
| Vault creation and authentication | Implemented at application level |
| Session management | Implemented |
| Vault and metadata persistence | Implemented |
| Encrypted credential persistence | Implemented |
| Credential creation, deletion, lookup, retrieval and update services | Implemented |
| Credential repository operations | Save, retrieve all, search by UUID, update and delete |
| Console language selection | Implemented |
| Runtime language switching | Implemented |
| Console translations | English and Spanish |
| Main console menu | Implemented |
| Console password generation | Implemented |
| Console master-password menu | Implemented |
| Manual master-password creation and confirmation | Implemented |
| Automatic master-password generation | Implemented |
| Master-password validation feedback | Implemented |
| Console vault creation and unlocking workflows | In progress |
| Console credential-management workflows | Pending |
| Testing | JUnit 5 |
| Cross-platform GUI | Flutter and Dart planned |

<details>
<summary>✅ Implemented features</summary>

### Architecture and domain

- Java 17 project configured with Maven.
- Clean Architecture package structure.
- Domain models with input validation.
- `Credential` entity with UUID and creation timestamp.
- `VaultMetadata` record with defensive copying.
- `VaultSession` for managing locked and unlocked states.
- Repository contracts and application ports.
- Constructor-based dependency injection.

### Application layer

- `VaultService` for vault creation and unlocking.
- `MasterPasswordService` for coordinating master-password generation and validation.
- Master-password validation through an application port.
- Master-password generation through an application port.
- Secure salt and password-verifier generation.
- Persistence of vault security metadata.
- Coordinated vault and metadata creation.
- Compensating metadata deletion if vault creation fails.
- Password authentication against stored metadata.
- Master-key derivation only after successful password verification.
- `VaultSession` creation after successful authentication.
- `CreateCredentialService` for credential creation.
- `DeleteCredentialService` for credential deletion.
- `FindCredentialByIdService` for retrieving credentials by UUID.
- `FindAllCredentialsService` for retrieving all stored credentials.
- `UpdateCredentialService` for updating existing credentials while preserving their UUID and original creation timestamp.
- Repository exceptions propagated by credential application services.
- Storage errors translated into unchecked application exceptions where appropriate.

### Security

- AES-256-GCM authenticated encryption.
- Random 12-byte initialization vectors.
- PBKDF2-HMAC-SHA-256 master-key derivation.
- 256-bit derived encryption keys.
- Cryptographically secure 16-byte salt generation.
- Separate password-verifier generation and verification.
- 600,000 PBKDF2 iterations and 256-bit verifier output.
- Dedicated domain-separation label for password verification.
- Constant-time comparison through `MessageDigest.isEqual()`.
- Secure password generation using `SecureRandom`.
- Configurable uppercase, lowercase, digit and symbol character categories.
- Guarantee of at least one character from each selected category.
- Master-password validation with minimum length and character-category requirements.
- Defensive copying and cleanup of temporary sensitive arrays where possible.

### Persistence

- Jackson-based JSON serialization and deserialization.
- `CredentialData` for transferring credential information between domain and persistence representations.
- `EncryptedCredentialData` for storing encrypted credential entries.
- `VaultFile` for representing the persisted vault structure.
- `VaultFileStorage` for vault file operations.
- `VaultMetadataFileStorage` for security metadata operations.
- `InMemoryCredentialRepository`.
- `EncryptedCredentialRepository`.
- Credential creation, retrieval, lookup by UUID, update and deletion.
- File existence checks, creation, loading and deletion.
- Creation of missing parent directories.
- Temporary-file writing and cleanup.
- Atomic replacement attempts when supported by the filesystem.

### Console presentation

- `Language` enum defining the supported languages.
- Initial language selection through `LanguageSelector`.
- `MessageProvider` for centralized English and Spanish translations.
- `ConsoleMenu` for displaying the translated main menu.
- Runtime language switching.
- `PasswordGeneratorConsole` for interactive password generation.
- `MasterPasswordMenu` for choosing between automatic generation and manual creation.
- `MasterPasswordConsole` for master-password creation and generation workflows.
- Manual master-password confirmation.
- Master-password requirement display and validation feedback.
- Password length and character-category input validation.
- Integration of password generation and master-password workflows into `Main`.
- Shared `Scanner` instance across console components.
- Cleanup of the master-password character array after its use in the current main-menu flow.
- Console presentation package separated from the application and domain layers.

</details>

<details>
<summary>🔒 Security design</summary>

### Master-key derivation

`MasterKeyDeriver` derives a 256-bit encryption key from the master password using PBKDF2-HMAC-SHA-256.

Current parameters:

- 600,000 iterations.
- 16-byte random salt.
- 256-bit derived key.

The salt is generated when creating a vault and stored in its metadata. The same salt must be reused when deriving the key during future unlock operations.

### Password verification

`PasswordVerifier` generates and verifies a separate password-verifier value.

It uses:

- PBKDF2-HMAC-SHA-256.
- 600,000 iterations.
- 256-bit output.
- A dedicated authentication domain-separation label.

The separate derivation distinguishes password verification from master-key derivation.

During vault unlocking, the stored verifier is checked before the master encryption key is derived.

### Master-password validation

`MasterPasswordValidator` validates master passwords entered manually.

Its current requirements are:

- At least 16 characters.
- At least one uppercase ASCII letter.
- At least one lowercase ASCII letter.
- At least one digit.
- At least one symbol.
- No leading or trailing whitespace.

Internal whitespace is permitted.

The console displays the requirements and provides feedback when a manually entered password does not satisfy them. Manual creation also requires confirmation.

### Master-password generation

`MasterPasswordService` provides an application-level interface for master-password generation and validation.

It delegates generation to `MasterPasswordGenerator` and validation to `MasterPasswordValidation`, keeping application workflows independent of infrastructure implementations.

The console allows the user to generate a master password automatically or create one manually.

### Secure password generation

`PasswordGenerator` generates random passwords using Java's `SecureRandom`.

It implements the `MasterPasswordGenerator` application port.

Current characteristics:

- Minimum password length of 16 characters.
- Configurable uppercase letters, lowercase letters, digits and symbols.
- At least one character from every selected category.
- Randomized character ordering.

### Credential encryption

`CredentialEncryptor` uses AES-256-GCM to provide confidentiality and integrity protection.

Each encryption operation uses a unique 12-byte initialization vector (IV).

### Sensitive-data handling

The project applies defensive practices such as:

- Using `char[]` for master-password input where appropriate.
- Clearing temporary arrays when possible.
- Using defensive copies for mutable byte arrays.
- Avoiding direct persistence of plaintext credentials.
- Keeping encryption and authentication responsibilities separate.

These practices reduce unnecessary exposure but cannot guarantee complete removal of sensitive data from Java memory.

</details>

<details>
<summary>🏗️ Architecture</summary>

The project follows **Clean Architecture**, separating business rules from application orchestration, technical implementations and user interaction.

| Layer | Responsibility |
|---|---|
| Domain | Business models, validation and repository contracts. |
| Application | Application services, use cases and ports. |
| Infrastructure | Cryptography, JSON serialization and file persistence. |
| Presentation | User interaction and interface integration. |

### Ports and adapters

Application ports define the operations required by the application without exposing implementation details.

Infrastructure adapters implement those contracts.

| Port | Adapter | Responsibility |
|---|---|---|
| `VaultStorage` | `VaultFileStorage` | Vault file operations. |
| `SaltGenerator` | `MasterKeyDeriver` | Secure salt generation. |
| `MasterKeyDerivation` | `MasterKeyDeriver` | Master-key derivation. |
| `PasswordVerifierGenerator` | `PasswordVerifier` | Password-verifier generation. |
| `PasswordVerification` | `PasswordVerifier` | Password verification. |
| `VaultMetadataStorage` | `VaultMetadataFileStorage` | Security metadata persistence. |
| `MasterPasswordGenerator` | `PasswordGenerator` | Secure master-password generation. |
| `MasterPasswordValidation` | `MasterPasswordValidator` | Master-password validation. |

`MasterPasswordService` coordinates the master-password operations through application ports, without depending directly on infrastructure classes.

The presentation layer contains the console components responsible for language selection, translated messages, menu navigation, password generation and master-password workflows.

`MessageProvider` centralizes user-facing translations, while `LanguageSelector` handles language selection.

This separation allows application services to be tested with fake implementations and keeps business rules independent of filesystem and cryptographic implementations.

</details>

<details>
<summary>💾 Data storage</summary>

### Vault file

`VaultFile` represents the persisted vault and contains:

- Format version.
- Master-key derivation salt.
- Encrypted credential entries.

Binary data is represented in JSON using Base64 encoding.

### Vault metadata

`VaultMetadata` stores:

- A 16-byte salt.
- A 32-byte password-verifier value.

The metadata file does not store the original master password or the derived encryption key.

### Credential persistence

`EncryptedCredentialRepository` coordinates credential conversion, serialization, encryption and vault persistence.

Credential information is converted into a persistence representation, serialized to JSON, encrypted and stored as an encrypted entry.

The repository supports:

- Saving new credentials.
- Updating existing credentials using their UUID.
- Retrieving all credentials.
- Finding a credential by UUID.
- Deleting credentials by UUID.

Plaintext credential data is not intended to be written directly into the vault file.

### File operations

The filesystem adapters support creation, loading, saving and deletion.

Saving uses temporary files and attempts atomic replacement when supported. A regular replacement fallback is used when atomic moves are unavailable.

This reduces the risk of partially written files, but the fallback does not provide the same atomicity guarantee.

</details>

<details>
<summary>🧪 Testing</summary>

The project uses **JUnit 5** for unit tests and component-level validation.

Tests follow the **Arrange – Act – Assert (AAA)** pattern:

1. **Arrange:** Prepare dependencies and test data.
2. **Act:** Execute the operation.
3. **Assert:** Verify the expected result or exception.

### Test coverage

The test suite covers the main domain, application, security, persistence and presentation components, including:

- Domain model validation and defensive copying.
- Vault creation, unlocking and authentication.
- Application-level error handling and rollback scenarios.
- Master-password generation and validation services.
- Credential creation, deletion, lookup by UUID, retrieval of all credentials and updates.
- Credential repository operations.
- Master-key derivation and salt generation.
- Password-verifier generation and verification.
- Master-password validation.
- Secure password generation.
- Temporary sensitive-array cleanup.
- AES-GCM encryption and decryption.
- JSON serialization and deserialization.
- Vault and metadata file operations.
- Encrypted credential persistence and retrieval.
- Session locking and unlocking.
- Console language selection and runtime language switching.
- English and Spanish message retrieval.
- Main menu presentation.
- Password generation console workflows and input validation.
- Master-password menu and console workflows.
- Manual master-password confirmation and validation feedback.
- Main application menu navigation.

Filesystem tests use temporary directories to avoid modifying real user data.

### Running tests

Run the complete test suite:

```bash
mvn clean test
```

Run an individual test class:

```bash
mvn -Dtest=PasswordVerifierTest test
```

Run a specific test method:

```bash
mvn -Dtest=PasswordVerifierTest#shouldReturnTrueWhenPasswordMatchesVerifier test
```

Run the console tests:

```bash
mvn -Dtest=MessageProviderTest,LanguageSelectorTest,ConsoleMenuTest,PasswordGeneratorConsoleTest,MasterPasswordMenuTest,MasterPasswordConsoleTest,MainTest test
```

</details>

<details>
<summary>🌍 Cross-platform direction</summary>

The long-term target platforms are:

- Windows
- Linux
- macOS
- Android
- iOS

Flutter and Dart are planned for a shared graphical interface across desktop and mobile platforms.

The integration between the Java application core and Flutter remains a future architectural decision.

The main guiding principles are:

- Keep business rules independent of operating-system APIs.
- Keep the domain independent of Flutter and Dart.
- Isolate platform-specific storage and services.
- Keep business and cryptographic logic outside the graphical interface.

</details>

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

## 📂 Project structure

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
│   │               │
│   │               ├── domain/
│   │               │   ├── model/
│   │               │   │   ├── Credential.java
│   │               │   │   └── VaultMetadata.java
│   │               │   └── repository/
│   │               │       └── CredentialRepository.java
│   │               │
│   │               ├── application/
│   │               │   ├── port/
│   │               │   │   ├── MasterKeyDerivation.java
│   │               │   │   ├── MasterPasswordGenerator.java
│   │               │   │   ├── MasterPasswordValidation.java
│   │               │   │   ├── PasswordVerification.java
│   │               │   │   ├── PasswordVerifierGenerator.java
│   │               │   │   ├── SaltGenerator.java
│   │               │   │   ├── VaultMetadataStorage.java
│   │               │   │   └── VaultStorage.java
│   │               │   └── service/
│   │               │       ├── CreateCredentialService.java
│   │               │       ├── DeleteCredentialService.java
│   │               │       ├── FindAllCredentialsService.java
│   │               │       ├── FindCredentialByIdService.java
│   │               │       ├── MasterPasswordService.java
│   │               │       ├── UpdateCredentialService.java
│   │               │       ├── VaultService.java
│   │               │       └── VaultSession.java
│   │               │
│   │               ├── infrastructure/
│   │               │   ├── persistence/
│   │               │   │   ├── CredentialData.java
│   │               │   │   ├── EncryptedCredentialData.java
│   │               │   │   ├── EncryptedCredentialRepository.java
│   │               │   │   ├── InMemoryCredentialRepository.java
│   │               │   │   ├── VaultFile.java
│   │               │   │   ├── VaultFileStorage.java
│   │               │   │   ├── VaultJsonMapper.java
│   │               │   │   └── VaultMetadataFileStorage.java
│   │               │   └── security/
│   │               │       ├── CredentialEncryptor.java
│   │               │       ├── MasterKeyDeriver.java
│   │               │       ├── MasterPasswordValidator.java
│   │               │       ├── PasswordGenerator.java
│   │               │       └── PasswordVerifier.java
│   │               │
│   │               └── presentation/
│   │                   └── console/
│   │                       ├── ConsoleMenu.java
│   │                       ├── Language.java
│   │                       ├── LanguageSelector.java
│   │                       ├── MasterPasswordConsole.java
│   │                       ├── MasterPasswordMenu.java
│   │                       ├── MessageProvider.java
│   │                       └── PasswordGeneratorConsole.java
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── passwordmanager/
│                   ├── MainTest.java
│                   ├── presentation/
│                   │   └── console/
│                   │       ├── ConsoleMenuTest.java
│                   │       ├── LanguageSelectorTest.java
│                   │       ├── MasterPasswordConsoleTest.java
│                   │       ├── MasterPasswordMenuTest.java
│                   │       ├── MessageProviderTest.java
│                   │       └── PasswordGeneratorConsoleTest.java
│                   ├── domain/
│                   │   └── model/
│                   │       ├── CredentialTest.java
│                   │       └── VaultMetadataTest.java
│                   ├── application/
│                   │   └── service/
│                   │       ├── CreateCredentialServiceTest.java
│                   │       ├── DeleteCredentialServiceTest.java
│                   │       ├── FindAllCredentialsServiceTest.java
│                   │       ├── FindCredentialByIdServiceTest.java
│                   │       ├── MasterPasswordServiceTest.java
│                   │       ├── UpdateCredentialServiceTest.java
│                   │       ├── VaultServiceTest.java
│                   │       └── VaultSessionTest.java
│                   └── infrastructure/
│                       ├── persistence/
│                       │   ├── EncryptedCredentialRepositoryTest.java
│                       │   ├── InMemoryCredentialRepositoryTest.java
│                       │   ├── VaultFileStorageTest.java
│                       │   ├── VaultFileTest.java
│                       │   ├── VaultJsonMapperTest.java
│                       │   └── VaultMetadataFileStorageTest.java
│                       └── security/
│                           ├── CredentialEncryptorTest.java
│                           ├── MasterKeyDeriverTest.java
│                           ├── MasterPasswordValidatorTest.java
│                           ├── PasswordGeneratorTest.java
│                           └── PasswordVerifierTest.java
│
├── pom.xml
├── README.md
└── README.es.md
```

</details>

**Note:** This tree reflects the project structure identified during development. It should be checked against the current repository if files or packages have changed.

---

## 🚀 Getting started

### Prerequisites

- JDK 17.
- Apache Maven 3.8.6 or compatible.
- Git.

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

The console supports English and Spanish, including initial language selection and runtime language switching.

The main menu provides access to password generation and master-password creation.

The master-password workflow allows users to generate a password automatically or enter one manually, confirm it and receive validation feedback.

Vault creation and unlocking through the complete console workflow, as well as credential management through the console, are still under development.

---

## 🗺️ Roadmap

The project is being developed incrementally, following a security-first approach.

<details>
<summary>✅ Completed work</summary>

- [x] Configure Java and Maven.
- [x] Establish the Clean Architecture package structure.
- [x] Implement domain models and repository contracts.
- [x] Define application ports and services.
- [x] Implement vault and metadata file storage.
- [x] Implement JSON serialization with Jackson.
- [x] Implement encrypted credential persistence.
- [x] Implement AES-256-GCM authenticated encryption.
- [x] Implement PBKDF2-HMAC-SHA-256 master-key derivation.
- [x] Implement password-verifier generation and verification.
- [x] Introduce domain separation for password verification.
- [x] Implement vault creation and cryptographic metadata persistence.
- [x] Implement compensating rollback when vault creation fails.
- [x] Implement master-password authentication against stored metadata.
- [x] Implement master-password validation.
- [x] Implement master-password generation service.
- [x] Implement secure password generation using `SecureRandom`.
- [x] Define application ports for master-password generation and validation.
- [x] Implement vault unlocking and session creation after authentication.
- [x] Implement vault locking and session management.
- [x] Implement vault and metadata deletion operations.
- [x] Implement credential repository save, retrieval, search and deletion operations.
- [x] Implement credential creation and deletion services.
- [x] Implement credential lookup by UUID.
- [x] Implement service for retrieving all credentials.
- [x] Implement credential update service.
- [x] Add unit tests for implemented components.
- [x] Create the console presentation package.
- [x] Implement the `Language` enum.
- [x] Implement centralized English and Spanish translations.
- [x] Implement the initial console language selector.
- [x] Implement the translated main console menu.
- [x] Implement runtime language switching.
- [x] Implement the console password generator.
- [x] Integrate password generation into `Main`.
- [x] Implement the master-password menu.
- [x] Implement automatic master-password generation from the console.
- [x] Implement manual master-password creation and confirmation.
- [x] Display master-password requirements in the console.
- [x] Implement detailed master-password validation feedback.
- [x] Integrate master-password workflows into `Main`.
- [x] Add unit tests for console components and menu navigation.

</details>

<details>
<summary>🚧 Current and planned work</summary>

### Application and user interface

- [ ] Complete the console vault-creation workflow and connect it to persistent storage.
- [ ] Complete the console vault-unlocking workflow.
- [ ] Implement the private password-space menu.
- [ ] Add credential viewing, creation, update and deletion workflows.
- [ ] Implement password-space deletion with authentication and confirmation.
- [ ] Improve console input validation and error handling.
- [ ] Complete end-to-end console workflow testing.

### Cross-platform development

- [ ] Evaluate Java and Flutter integration.
- [ ] Design the shared desktop and mobile interface.
- [ ] Evaluate platform-specific secure storage.
- [ ] Implement desktop and mobile platform support.

### Hardening and release preparation

- [ ] Perform an independent security review.
- [ ] Review sensitive-data lifecycle management.
- [ ] Implement backup and recovery workflows.
- [ ] Improve error handling and logging.
- [ ] Expand integration testing.
- [ ] Prepare production documentation.

</details>

---

## ⚠️ Disclaimer

This is an educational project under active development.

It is **not a production-ready password manager**.

Do not use it to store real passwords, financial information or other sensitive data.

Its authentication workflow, security mechanisms and platform integrations require further development, testing and independent security review.

---

## 📄 License

The project's license has not yet been defined.

Until a license is added to the repository, all rights remain with the copyright holder. No permissions for redistribution, modification or commercial use should be assumed.