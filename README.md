# 🔐 Password Manager

[🇬🇧 English](./README.md) · [🇪🇸 Español](./README.es.md)

A multiplatform password manager currently under development as a **Java 17 command-line application**.

The long-term goal is to evolve the project into a desktop and mobile application with a shared graphical interface using Flutter and Dart.

The project focuses on secure credential management, Clean Architecture, separation of responsibilities and maintainable software design.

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
| Password verification | Implemented and integrated into vault creation |
| Vault metadata | JSON persistence implemented |
| Vault persistence | JSON file storage implemented |
| Credential persistence | Encrypted credential repository implemented |
| Testing | JUnit 5 |
| User interface | Command-line interface planned |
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

- `VaultService` for coordinating vault creation.
- Validation of master passwords and generated salts.
- Password-verifier generation during master-password-based vault creation.
- Persistence of vault security metadata.
- Compensating metadata deletion when vault creation fails.
- Storage errors translated into unchecked application exceptions.

### Security

- AES-256-GCM authenticated encryption.
- Random 12-byte initialization vectors.
- PBKDF2-HMAC-SHA-256 master-key derivation.
- 256-bit derived encryption keys.
- Cryptographically secure 16-byte salt generation.
- Password-verifier generation and verification.
- 600,000 PBKDF2 iterations and 256-bit verifier output.
- Dedicated domain-separation label for password verification.
- Constant-time comparison through `MessageDigest.isEqual()`.
- Defensive handling and cleanup of temporary sensitive arrays where possible.

### Persistence

- Jackson-based JSON serialization and deserialization.
- `CredentialData` for transferring credential information between domain and persistence representations.
- `EncryptedCredentialData` for storing encrypted credential entries.
- `VaultFile` for representing the persisted vault structure.
- `VaultFileStorage` for vault file operations.
- `VaultMetadataFileStorage` for security metadata operations.
- `InMemoryCredentialRepository`.
- `EncryptedCredentialRepository`.
- File existence checks, creation, loading and deletion.
- Creation of missing parent directories.
- Temporary-file writing and cleanup.
- Atomic replacement attempts when supported by the filesystem.

</details>

<details>
<summary>🔒 Security design</summary>

### Master-key derivation

`MasterKeyDeriver` derives a 256-bit encryption key from the master password using PBKDF2-HMAC-SHA-256.

Current parameters:

- 600,000 iterations.
- 16-byte random salt.
- 256-bit derived key.

The salt is generated when creating a vault and must be reused when deriving the key during future unlock operations.

### Password verification

`PasswordVerifier` generates and verifies a separate password-verifier value.

It uses:

- PBKDF2-HMAC-SHA-256.
- 600,000 iterations.
- 256-bit output.
- A dedicated authentication domain-separation label.

The separate derivation distinguishes password verification from master-key derivation.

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
| `PasswordVerifierGenerator` | `PasswordVerifier` | Password-verifier generation. |
| `VaultMetadataStorage` | `VaultMetadataFileStorage` | Security metadata persistence. |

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

The test suite covers the main domain, application, security and persistence components, including:

- Domain model validation and defensive copying.
- Vault creation and application-level error handling.
- Master-key derivation and salt generation.
- Password-verifier generation and verification.
- AES-GCM encryption and decryption.
- JSON serialization and deserialization.
- Vault and metadata file operations.
- Encrypted credential persistence and retrieval.

Filesystem tests use temporary directories to avoid modifying real user data.

### Running tests

Run the complete test suite:

```bash
mvn test
```

Run an individual test class:

```bash
mvn -Dtest=PasswordVerifierTest test
```

Run a specific test method:

```bash
mvn -Dtest=PasswordVerifierTest#shouldReturnTrueWhenPasswordMatchesVerifier test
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

## 📂 Project structure

```text
password-manager/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── passwordmanager/
│   │               ├── domain/
│   │               │   ├── model/
│   │               │   │   ├── Credential.java
│   │               │   │   ├── VaultMetadata.java
│   │               │   │   └── VaultSession.java
│   │               │   │
│   │               │   └── repository/
│   │               │       └── CredentialRepository.java
│   │               │
│   │               ├── application/
│   │               │   ├── port/
│   │               │   │   ├── PasswordVerifierGenerator.java
│   │               │   │   ├── SaltGenerator.java
│   │               │   │   ├── VaultMetadataStorage.java
│   │               │   │   └── VaultStorage.java
│   │               │   │
│   │               │   └── service/
│   │               │       ├── CreateCredentialService.java
│   │               │       └── VaultService.java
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
│   │               │   │
│   │               │   └── security/
│   │               │       ├── CredentialEncryptor.java
│   │               │       ├── MasterKeyDeriver.java
│   │               │       └── PasswordVerifier.java
│   │               │
│   │               └── presentation/
│   │                   └── console/
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── passwordmanager/
│                   ├── domain/
│                   │   └── model/
│                   │       ├── CredentialTest.java
│                   │       ├── VaultMetadataTest.java
│                   │       └── VaultSessionTest.java
│                   │
│                   ├── application/
│                   │   └── service/
│                   │       └── VaultServiceTest.java
│                   │
│                   └── infrastructure/
│                       ├── persistence/
│                       │   ├── EncryptedCredentialRepositoryTest.java
│                       │   ├── InMemoryCredentialRepositoryTest.java
│                       │   ├── VaultFileStorageTest.java
│                       │   ├── VaultFileTest.java
│                       │   ├── VaultJsonMapperTest.java
│                       │   └── VaultMetadataFileStorageTest.java
│                       │
│                       └── security/
│                           ├── CredentialEncryptorTest.java
│                           ├── MasterKeyDeriverTest.java
│                           └── PasswordVerifierTest.java
│
├── pom.xml
├── README.md
└── README.es.md
```

**Note:** This tree shows the main classes and test classes currently identified in the project. The exact directory structure may evolve as development progresses.

The package structure separates business models, application workflows, technical implementations and user interaction.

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
mvn test
```

---

## 🗺️ Roadmap

The project is being developed incrementally, following a security-first approach.

<details>
<summary>✅ Completed work</summary>

- [x] Configure Java and Maven.
- [x] Establish the Clean Architecture package structure.
- [x] Implement the initial domain models.
- [x] Define repository contracts and application ports.
- [x] Implement vault and metadata file storage.
- [x] Implement JSON serialization with Jackson.
- [x] Implement encrypted credential persistence.
- [x] Implement AES-256-GCM encryption.
- [x] Implement PBKDF2 master-key derivation.
- [x] Implement password-verifier generation and verification.
- [x] Introduce domain separation for password verification.
- [x] Implement initial vault creation and metadata persistence.
- [x] Add vault and metadata deletion operations.
- [x] Add unit tests for the implemented components.

</details>

<details>
<summary>🚧 Current and planned work</summary>

### Vault lifecycle and authentication

- [ ] Complete coordinated vault and metadata creation.
- [ ] Complete failure handling and rollback scenarios.
- [ ] Implement password authentication against stored metadata.
- [ ] Complete vault unlocking.
- [ ] Integrate successful authentication with `VaultSession`.
- [ ] Implement reliable session locking and closure.

### Application and user interface

- [ ] Complete application workflows.
- [ ] Implement the command-line interface.
- [ ] Add vault creation and unlocking commands.
- [ ] Add credential management commands.
- [ ] Implement secure password generation and credential search.

### Cross-platform development

- [ ] Evaluate Java and Flutter integration.
- [ ] Design the shared desktop and mobile interface.
- [ ] Evaluate platform-specific secure storage.
- [ ] Implement desktop and mobile platform support.

### Hardening and release preparation

- [ ] Perform a security review.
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