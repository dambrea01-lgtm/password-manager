# 🔐 Password Manager

[🇬🇧 English](./README.md) · [🇪🇸 Español](./README.es.md)

A multiplatform password manager currently being developed as a **Java 17 command-line application**. The long-term goal is to evolve the project into a desktop and mobile application with a shared graphical interface built with Flutter and Dart.

The project focuses on secure credential management, clear separation of responsibilities and an architecture that can evolve without tying business rules to a specific interface or operating system.

> 🚧 **Project status: In development**
>
> This is an educational project. The complete vault authentication workflow and platform-specific protections are not yet implemented. **Do not use it to store real passwords or sensitive information.**

---

## ✨ Project at a glance

| Area | Current status |
|---|---|
| Architecture | Clean Architecture layers and application ports |
| Credential management | Domain model, creation service and repository implementations |
| Encryption | AES-256-GCM |
| Key derivation | PBKDF2-HMAC-SHA-256 |
| Password verification | PBKDF2-HMAC-SHA-256 verifier generation and verification implemented, not yet integrated into vault workflows |
| Vault lifecycle | Empty-vault creation and session state management |
| Vault metadata | Domain model, application port and JSON file-storage adapter |
| Persistence | JSON vault file and encrypted credential repository |
| File management | Vault and metadata file creation, loading and deletion |
| Testing | JUnit 5 unit tests with fakes and temporary directories |
| Graphical interface | Planned: Flutter and Dart |

<details>
<summary>✅ Implemented features</summary>

### Project foundation and domain

- Java 17 project configured with Maven.
- Git and GitHub repository setup.
- Clean Architecture project structure.
- Detailed JavaDoc documentation in English.
- `Credential` domain entity with input validation, generated UUID and creation timestamp.
- Optional notes and automatic trimming of service and username fields.
- `CredentialRepository` contract with `save()` and `findAll()`.
- `CreateCredentialService` with constructor-based dependency injection.

### Application layer and ports

- `VaultStorage` port for checking vault existence and requesting vault creation and deletion.
- `SaltGenerator` port for requesting cryptographically secure salts.
- `PasswordVerifierGenerator` port for requesting password-verifier generation.
- `VaultMetadataStorage` port defining `exists()`, `save()`, `load()` and `delete()` for vault security metadata.
- `VaultService` for coordinating empty-vault creation through application ports.
- Validation that a vault does not already exist before creation.
- Validation that generated salts are non-null and exactly 16 bytes.
- Defensive copying of generated salt data before passing it to storage.
- Translation of storage `IOException` failures into `UncheckedIOException`, preserving the original cause.
- Fake port implementations for isolated application-layer tests.

### Domain security metadata

- `VaultMetadata` record containing a 16-byte salt and a 32-byte password-verifier value.
- Validation of null values and exact array lengths.
- Defensive copies on construction and when returning either byte array.
- Unit tests for validation, defensive copying and independent metadata instances.

### Security

- AES-256-GCM authenticated encryption and decryption through `CredentialEncryptor`.
- Random 12-byte IV generation using `SecureRandom`.
- AES key algorithm and length validation.
- Authentication-tag verification during decryption.
- PBKDF2-HMAC-SHA-256 master-key derivation.
- 256-bit derived encryption keys and random 16-byte salt generation.
- Password and salt input validation.
- `PasswordVerifier` for generating and verifying password-verifier values using PBKDF2-HMAC-SHA-256.
- 600,000 PBKDF2 iterations and a 256-bit verifier output.
- A dedicated authentication domain-separation label to distinguish password-verifier derivation from master-key derivation.
- Password-verifier comparison using `MessageDigest.isEqual()`.
- Cleanup of temporary password-derivation data where applicable.
- `VaultSession` for managing locked and unlocked states and controlled access to the derived key.
- `MasterKeyDeriver` implements the `SaltGenerator` application port.
- `PasswordVerifier` implements the `PasswordVerifierGenerator` application port.

**Important:** Password-verifier generation and verification are implemented as a security component, but they have not yet been integrated into vault creation, authentication or unlocking. `VaultSession` does not currently authenticate passwords against persisted metadata.

### Persistence and data management

- `InMemoryCredentialRepository`.
- Jackson Databind and Jackson Datatype JSR-310 integration.
- `CredentialData` persistence model and conversion to and from `Credential`.
- Restoration of credentials while preserving UUID and creation timestamp.
- `EncryptedCredentialData` record with validation and defensive copying.
- `VaultFile` record containing format version, salt and encrypted credentials.
- `VaultJsonMapper` for vault and credential JSON serialization and deserialization.
- Base64 representation of binary data in JSON.
- `VaultFileStorage` for local JSON file persistence; it implements `VaultStorage`.
- `VaultMetadataFileStorage` for local JSON metadata persistence; it implements `VaultMetadataStorage`.
- Existence checks, creation, loading and deletion operations for vault and metadata files.
- Automatic creation of missing parent directories when saving files.
- Temporary-file writing and cleanup, with an atomic replacement attempt and regular replacement fallback.
- Vault loading and validation.
- `EncryptedCredentialRepository` for encrypted credential saving and retrieval.
- UUID-based updates that preserve insertion position and remove historical duplicate entries.
- Appending new credentials while preserving insertion order.
- Cleanup of the temporary plaintext byte array used during encryption.

</details>

<details>
<summary>🧭 Planned features</summary>

- Integrate password-verifier generation into vault creation.
- Integrate password-verifier verification into vault authentication.
- Coordinate vault and metadata persistence through `VaultService`.
- Complete vault initialization, authentication, unlocking and locking workflows.
- Integrate application services with the command-line interface.
- Secure password generation.
- Credential search and filtering.
- Additional security and credential-management features.
- Flutter and Dart graphical interface for desktop and mobile.
- Platform-specific storage protection and key-management integration.
- Decide and implement the integration strategy between the Java application core and Flutter.

</details>

---

## 🏗️ Architecture

The project follows **Clean Architecture**, separating business rules from application orchestration, technical implementations and user interaction.

| Layer | Responsibility |
|---|---|
| **Domain** | Entities, value models, business rules and repository contracts. |
| **Application** | Use cases, application services and ports. |
| **Infrastructure** | Technical implementations, cryptography, JSON and file persistence. |
| **Presentation** | User interaction through command-line or future graphical interfaces. |

Dependencies point inward. The domain does not depend on infrastructure or presentation details. Application services communicate with technical implementations through ports rather than concrete infrastructure classes.

<details>
<summary>🔌 Application ports and adapters</summary>

Application ports define the operations required by the application layer without exposing the technical details of their implementations.

Infrastructure adapters implement these contracts and provide the actual functionality.

| Application port | Responsibility | Current adapter |
|---|---|---|
| `VaultStorage` | Check vault existence and request vault creation and deletion. | `VaultFileStorage` |
| `SaltGenerator` | Generate a cryptographically secure salt. | `MasterKeyDeriver` |
| `PasswordVerifierGenerator` | Generate a password-verifier value. | `PasswordVerifier` |
| `VaultMetadataStorage` | Check, save, load and delete vault security metadata. | `VaultMetadataFileStorage` |

The application layer depends on these abstractions rather than directly instantiating or accessing infrastructure implementations.

This approach makes application services easier to test using fake implementations and allows technical adapters to be replaced without changing business rules.

</details>

<details>
<summary>🌍 Cross-platform direction</summary>

The long-term target platforms are:

- Windows
- Linux
- macOS
- Android
- iOS

Flutter and Dart are planned for a shared desktop and mobile graphical interface.

The current application core is written in Java. The integration between Java and Flutter, particularly on mobile platforms, remains an architectural decision for a future phase.

Guiding principles:

- Keep business rules independent of operating-system APIs.
- Keep the domain independent of Flutter, Dart and platform-specific storage.
- Isolate file access, permissions and platform services behind suitable abstractions.
- Apply consistent security principles across supported platforms.
- Keep business and cryptographic logic out of the graphical interface.

</details>

---

## 💾 Persistence

The infrastructure layer is responsible for translating application and domain data into persistent representations.

The project uses JSON files for vault and metadata storage, Jackson for serialization and deserialization, and dedicated classes to keep persistence concerns separate from domain models.

<details>
<summary>📁 Vault file persistence</summary>

### VaultFile

`VaultFile` is an immutable record representing the persisted vault structure.

It contains:

- `formatVersion`: the vault file format version.
- `salt`: the salt used for master-key derivation.
- `credentials`: the list of encrypted credential entries.

The record validates its data during construction:

- The format version must be positive.
- The salt must not be null and must contain exactly 16 bytes.
- The credentials list must not be null.
- The salt is defensively copied.
- The credentials list is made unmodifiable with `List.copyOf()`.

The `salt()` accessor returns a defensive copy to prevent external modifications.

### VaultFileStorage

`VaultFileStorage` is the filesystem adapter implementing the `VaultStorage` application port.

Its responsibilities include:

- Checking whether the vault file exists.
- Creating an empty vault using a supplied salt.
- Serializing and saving a vault.
- Loading and deserializing an existing vault.
- Deleting the vault file when requested.
- Creating missing parent directories when necessary.

The adapter receives its dependencies through its constructor:

- A `Path` identifying the vault file.
- A `VaultJsonMapper` responsible for vault serialization and deserialization.

The `save()` operation uses a temporary file in the destination directory before replacing the target file.

The replacement process:

1. Converts the vault into JSON.
2. Creates the destination directory if necessary.
3. Creates a temporary file.
4. Writes the JSON content to the temporary file.
5. Attempts to replace the destination using `ATOMIC_MOVE` and `REPLACE_EXISTING`.
6. Falls back to a regular replacement if atomic moves are not supported.
7. Attempts to delete the temporary file in a `finally` block.

This approach reduces the risk of leaving a partially written vault file. However, the fallback replacement does not provide the same atomicity guarantee.

### VaultStorage

`VaultStorage` is an application-layer port that defines the operations required by the application to manage the vault file.

It exposes:

- `exists()`
- `createEmptyVault(byte[] salt)`
- `delete()`

The `delete()` operation requests the removal of the vault file. The filesystem adapter uses `Files.deleteIfExists()`, so requesting deletion when the file is already absent does not cause an error.

The application layer depends on this abstraction rather than directly accessing the filesystem.

### VaultFileStorageTest

`VaultFileStorage` is covered by `VaultFileStorageTest`.

The tests validate vault file persistence, including existence checks, creation, loading, saving, replacement, invalid data handling and deletion.

Filesystem tests use temporary directories to avoid modifying real user data.

</details>

<details>
<summary>🗂️ Vault metadata persistence</summary>

### VaultMetadata

`VaultMetadata` is a domain record representing the security metadata associated with a vault.

It contains:

- A 16-byte salt.
- A 32-byte password-verifier value.

The record validates both values and uses defensive copying to prevent external modifications to its internal arrays.

The salt and verifier are returned as copies rather than references to the internal arrays.

The password verifier is generated and checked by the `PasswordVerifier` security component. However, its integration into vault creation and authentication is still pending.

### VaultMetadataStorage

`VaultMetadataStorage` is an application-layer port defining the operations required to persist vault security metadata.

It exposes:

- `exists()`
- `save(VaultMetadata metadata)`
- `load()`
- `delete()`

The `delete()` operation allows the application layer to request the removal of persisted metadata.

This abstraction keeps the application layer independent of the chosen storage mechanism.

### VaultMetadataFileStorage

`VaultMetadataFileStorage` is the filesystem adapter implementing `VaultMetadataStorage`.

Its responsibilities include:

- Checking whether the metadata file exists.
- Serializing metadata into JSON.
- Saving metadata to a local file.
- Loading metadata from a local file.
- Deserializing JSON into `VaultMetadata`.
- Deleting the metadata file when requested.
- Creating missing parent directories when saving metadata.

The adapter receives its dependencies through its constructor:

- A `Path` identifying the metadata file.
- An `ObjectMapper` responsible for JSON serialization and deserialization.

Both dependencies are validated during construction.

The `save()` operation follows a temporary-file replacement strategy:

1. Validates that the metadata object is not null.
2. Serializes the metadata into JSON.
3. Creates missing parent directories.
4. Creates a temporary file in the destination directory.
5. Writes the JSON content to the temporary file.
6. Attempts an atomic replacement using `ATOMIC_MOVE` and `REPLACE_EXISTING`.
7. Falls back to a regular replacement if atomic moves are unsupported.
8. Attempts to delete the temporary file in a `finally` block.

The `load()` operation reads the file content and deserializes it into a `VaultMetadata` instance.

The `delete()` operation uses `Files.deleteIfExists()`. It is therefore safe to request deletion when the metadata file does not exist.

Binary arrays are serialized by Jackson as Base64 strings by default.

**Security note:** The metadata file contains the salt and password-verifier value. It does not contain the original master password or the derived encryption key. The complete password-authentication workflow remains to be integrated.

### VaultMetadataFileStorageTest

`VaultMetadataFileStorage` is covered by `VaultMetadataFileStorageTest`.

The tests cover:

- File existence checks.
- Saving and loading metadata.
- Replacing existing metadata.
- Missing metadata files.
- Null metadata validation.
- Invalid JSON.
- JSON missing required metadata fields.
- Creation of parent directories.
- Temporary-file cleanup after a successful save.
- Invalid salt length.
- Invalid verifier length.
- Attempting to load a directory instead of a file.
- Parent paths that are existing files.
- Non-existing parent directories.
- Deleting existing metadata.
- Requesting deletion when metadata does not exist.

Temporary directories are used to isolate filesystem tests and avoid modifying real user data.

</details>

<details>
<summary>🔄 JSON serialization and data transfer</summary>

### VaultJsonMapper

`VaultJsonMapper` centralizes JSON serialization and deserialization for vault and credential persistence data.

It provides operations for:

- Converting a `VaultFile` into JSON.
- Restoring a `VaultFile` from JSON.
- Converting `CredentialData` into JSON.
- Restoring `CredentialData` from JSON.

The mapper receives an `ObjectMapper` through constructor injection.

It validates null and blank inputs and translates Jackson processing failures into the appropriate unchecked exceptions.

### CredentialData

`CredentialData` is a persistence-oriented Java class used to transfer credential information between the domain and JSON representations.

It contains:

- `UUID id`
- `String service`
- `String username`
- `String password`
- `String notes`
- `LocalDateTime createdAt`

It provides a no-argument constructor and getters and setters for Jackson deserialization.

The conversion methods are:

- `fromCredential(Credential credential)`: creates a persistence representation from a domain credential.
- `toCredential()`: restores a domain credential from the persistence representation.

The conversion preserves the original UUID and creation timestamp.

Domain validation is applied when restoring the `Credential` object.

**Security note:** `CredentialData` contains credential information in plaintext while it exists in memory. It must not be written directly to the vault file. It is serialized into a temporary JSON representation that is subsequently encrypted before persistence.

### EncryptedCredentialData

`EncryptedCredentialData` is an immutable record containing:

- The credential UUID.
- The encrypted credential data as a byte array.

It validates that neither field is null and uses defensive copying for the encrypted byte array.

The accessor returns a copy to prevent external modification of the internal data.

</details>

<details>
<summary>🧠 In-memory credential persistence</summary>

### InMemoryCredentialRepository

`InMemoryCredentialRepository` is a simple implementation of `CredentialRepository` that stores credentials in an in-memory collection.

Its behavior includes:

- Rejecting null credentials.
- Preserving insertion order.
- Returning an unmodifiable snapshot through `findAll()`.
- Keeping the repository implementation independent of the domain entity's internal collection.

The returned list is a shallow snapshot: the list structure cannot be modified, but the contained `Credential` objects are not deep-copied.

This implementation is useful for development and testing, but it does not provide permanent storage. Its contents are lost when the application terminates.

It is not designed for concurrent access.

</details>

<details>
<summary>🔐 Encrypted credential repository</summary>

### EncryptedCredentialRepository

`EncryptedCredentialRepository` is the infrastructure implementation responsible for storing credentials inside the encrypted vault.

It implements `CredentialRepository` and coordinates:

- `VaultFileStorage`
- `VaultJsonMapper`
- `CredentialEncryptor`
- `VaultSession`

#### Saving credentials

The `save()` operation:

1. Validates the credential.
2. Obtains the master key from the unlocked vault session.
3. Loads the current vault file.
4. Converts the domain credential into `CredentialData`.
5. Serializes the persistence representation into JSON.
6. Converts the JSON into UTF-8 bytes.
7. Encrypts the bytes using `CredentialEncryptor`.
8. Clears the temporary plaintext byte array in a `finally` block.
9. Creates an `EncryptedCredentialData` entry.
10. Updates an existing entry with the same UUID or appends a new entry.
11. Persists the updated vault.

When updating an existing credential, its original insertion position is preserved.

Historical duplicate entries with the same UUID are removed during the update.

#### Retrieving credentials

The `findAll()` operation:

1. Requires an unlocked vault session.
2. Loads the current vault file.
3. Iterates through the encrypted credential entries.
4. Decrypts each entry using the current master key.
5. Restores the corresponding `CredentialData` object.
6. Converts the persistence object back into a domain `Credential`.
7. Validates that the restored credential identifier matches the encrypted entry identifier.
8. Returns the credentials in their stored order.

The returned list is unmodifiable.

#### Error handling

Filesystem errors are translated into `UncheckedIOException`.

Cryptographic and serialization failures are represented using unchecked exceptions appropriate to the failure.

The repository does not expose plaintext credential persistence as a supported operation.

</details>

---

## 🔒 Security

Security is a central design concern of this project. The current implementation includes password-based key derivation, password-verifier generation and verification, authenticated encryption and defensive handling of sensitive data.

However, the security workflow is still under development. Some implemented components have not yet been integrated into the complete vault lifecycle.

<details>
<summary>🔑 Master key derivation</summary>

### MasterKeyDeriver

`MasterKeyDeriver` is responsible for generating a cryptographically secure salt and deriving the vault's master encryption key from the user's master password.

It uses:

- PBKDF2-HMAC-SHA-256.
- 600,000 iterations.
- A 16-byte randomly generated salt.
- A 256-bit derived key.

The salt is generated when a new vault is created and must be stored so that the same key can be derived when the vault is unlocked later.

A new salt must not be generated every time an existing vault is unlocked.

The implementation uses `PBEKeySpec` and clears its internal password copy after key derivation.

Temporary key material is cleared when possible.

The caller remains responsible for clearing the original password `char[]` when it is no longer needed.

</details>

<details>
<summary>🔐 Password verification</summary>

### PasswordVerifier

`PasswordVerifier` implements the `PasswordVerifierGenerator` application port.

It generates and verifies password-verifier values using:

- PBKDF2-HMAC-SHA-256.
- 600,000 iterations.
- A 256-bit (32-byte) output.
- A dedicated authentication domain-separation label.

The dedicated label separates password-verifier derivation from master-key derivation, even when both operations use the same password and original salt.

Password verification uses `MessageDigest.isEqual()` to compare the expected and generated verifier values.

Temporary password-derived byte arrays are cleared when possible.

The original password array is not modified by the component. Its caller remains responsible for clearing it when appropriate.

### Current integration status

The password-verifier component is implemented and tested independently.

However, it has not yet been integrated into:

- Vault creation.
- Password authentication.
- Vault unlocking.
- `VaultSession` initialization.

The complete authentication workflow remains planned work.

</details>

<details>
<summary>🛡️ Authenticated encryption</summary>

### CredentialEncryptor

`CredentialEncryptor` is responsible for encrypting and decrypting credential data using authenticated encryption.

It uses AES-256-GCM.

This provides:

- Confidentiality of credential data.
- Integrity protection.
- Authentication of encrypted data through a GCM authentication tag.

The implementation uses a unique initialization vector (IV) for each encryption operation.

Reusing a GCM IV with the same encryption key is unsafe and must be avoided.

The encryption component receives the key through its method arguments rather than managing password storage or vault authentication itself.

</details>

<details>
<summary>🧹 Defensive handling of sensitive data</summary>

The project applies several defensive programming practices:

- Passwords are represented as `char[]` where appropriate.
- `PBEKeySpec.clearPassword()` is used to clear its internal password copy.
- Temporary byte arrays containing sensitive intermediate data are cleared when possible.
- Domain models use defensive copies for mutable byte arrays.
- Encrypted credential data is kept separate from plaintext domain representations.
- Password-verifier comparisons use `MessageDigest.isEqual()`.

These practices reduce unnecessary exposure of sensitive data, but they do not guarantee complete removal of secrets from memory.

Java does not provide absolute control over all memory copies created by the runtime, libraries or garbage collector.

</details>

<details>
<summary>⚠️ Current security limitations</summary>

The project is still under active development and must not be used to store real passwords or sensitive information.

Current limitations include:

- Password-verifier generation and verification are implemented but not yet integrated into the vault lifecycle.
- `VaultSession` does not yet authenticate the supplied master password against the stored verifier.
- Vault creation and unlocking do not yet implement the complete metadata and authentication workflow.
- Secure deletion of sensitive information from memory cannot be guaranteed.
- The complete recovery, backup and migration workflows are not implemented.
- The security architecture still requires further review and testing.

The implementation should be considered an educational project in development, not a production-ready password manager.

</details>

## 🧪 Testing

The project uses **JUnit 5** for unit and integration-style tests.

Tests are organized around individual components and focus on validating expected behavior, input validation, error handling and interactions with dependencies.

The test suite follows the **Arrange – Act – Assert (AAA)** pattern:

1. **Arrange:** Prepare the required objects, dependencies and test data.
2. **Act:** Execute the operation being tested.
3. **Assert:** Verify the expected result or exception.

### Test organization

Tests are located under:

`src/test/java/com/passwordmanager/`

The test packages mirror the main source structure, making it easier to locate the tests associated with each component.

### Main test coverage

| Component | Test class | Main scenarios |
|---|---|---|
| `Credential` | `CredentialTest` | Construction, validation and domain behavior. |
| `VaultMetadata` | `VaultMetadataTest` | Metadata validation and defensive copying. |
| `VaultSession` | `VaultSessionTest` | Session state and master-key access. |
| `VaultService` | `VaultServiceTest` | Vault creation and application-level validation. |
| `MasterKeyDeriver` | `MasterKeyDeriverTest` | Salt generation, key derivation and invalid inputs. |
| `PasswordVerifier` | `PasswordVerifierTest` | Verifier generation, password verification, domain separation and input validation. |
| `CredentialEncryptor` | `CredentialEncryptorTest` | Encryption, decryption and authenticated-encryption behavior. |
| `VaultFileStorage` | `VaultFileStorageTest` | Vault file creation, loading, saving, replacement and deletion. |
| `VaultMetadataFileStorage` | `VaultMetadataFileStorageTest` | Metadata persistence, JSON handling, validation and deletion. |
| `VaultJsonMapper` | `VaultJsonMapperTest` | JSON serialization, deserialization and invalid input handling. |
| `InMemoryCredentialRepository` | `InMemoryCredentialRepositoryTest` | In-memory storage, ordering and repository behavior. |
| `EncryptedCredentialRepository` | `EncryptedCredentialRepositoryTest` | Encrypted credential persistence, retrieval, updates and error handling. |

### Filesystem test isolation

Persistence tests use JUnit temporary-directory support through `@TempDir`.

This ensures that:

- Tests operate on isolated temporary paths.
- Real user files are not modified.
- Temporary test data is managed by the test environment.
- File creation, replacement, loading and deletion can be tested independently.

### Security-related tests

Security components are tested independently to validate their expected behavior.

`PasswordVerifierTest` checks that:

- Generated verifier values have the expected length.
- The same password and salt produce the same verifier.
- Different passwords produce different verifier values.
- Invalid inputs are rejected.
- Correct passwords are accepted.
- Incorrect passwords are rejected.
- The verifier differs from the master-key derivation result when using the same password and original salt.
- The original salt is not modified.

These tests validate the component's behavior, but they do not demonstrate that the complete vault authentication workflow has been integrated.

### Running tests

Run the complete test suite with:

```bash
mvn test
```

Run an individual test class with:

```bash
mvn -Dtest=PasswordVerifierTest test
```

Run a specific test method with:

```bash
mvn -Dtest=PasswordVerifierTest#shouldReturnTrueWhenPasswordMatchesVerifier test
```

Tests should be executed after changes to the corresponding production code.

---

## 🛠️ Technologies

The project is built using the following technologies and tools:

| Technology | Version | Purpose |
|---|---|---|
| Java | 17 | Main programming language. |
| Maven | 3.8.6 | Dependency management and project build automation. |
| JUnit | 5.10.2 | Unit testing and component validation. |
| Jackson Databind | 2.20.1 | JSON serialization and deserialization. |
| Jackson JSR-310 | 2.20.1 | Java date and time support for Jackson. |
| IntelliJ IDEA | — | Development environment. |
| Git | — | Version control. |
| GitHub | — | Remote repository and project hosting. |

### Cryptographic technologies

The project uses standard Java cryptographic APIs:

- **PBKDF2-HMAC-SHA-256** for master-key derivation and password-verifier generation.
- **AES-256-GCM** for authenticated encryption of credential data.
- **SecureRandom** for cryptographically secure salt generation.
- **MessageDigest.isEqual()** for password-verifier comparison.

The cryptographic implementation is based on Java's standard security libraries rather than external cryptography dependencies.

---

## 📂 Project structure

The project follows a package structure based on Clean Architecture principles.

```text
src/
├── main/
│   └── java/
│       └── com/
│           └── passwordmanager/
│               ├── domain/
│               │   ├── model/
│               │   │   ├── Credential.java
│               │   │   ├── VaultMetadata.java
│               │   │   └── VaultSession.java
│               │   └── repository/
│               │       └── CredentialRepository.java
│               │
│               ├── application/
│               │   ├── port/
│               │   │   ├── PasswordVerifierGenerator.java
│               │   │   ├── SaltGenerator.java
│               │   │   ├── VaultMetadataStorage.java
│               │   │   └── VaultStorage.java
│               │   └── service/
│               │       └── VaultService.java
│               │
│               ├── infrastructure/
│               │   ├── persistence/
│               │   │   ├── CredentialData.java
│               │   │   ├── EncryptedCredentialData.java
│               │   │   ├── EncryptedCredentialRepository.java
│               │   │   ├── InMemoryCredentialRepository.java
│               │   │   ├── VaultFile.java
│               │   │   ├── VaultFileStorage.java
│               │   │   ├── VaultJsonMapper.java
│               │   │   └── VaultMetadataFileStorage.java
│               │   │
│               │   └── security/
│               │       ├── CredentialEncryptor.java
│               │       ├── MasterKeyDeriver.java
│               │       └── PasswordVerifier.java
│               │
│               └── presentation/
│                   └── console/
│
└── test/
    └── java/
        └── com/
            └── passwordmanager/
                ├── domain/
                ├── application/
                └── infrastructure/
```

**Note:** The structure above highlights the main architectural packages and components. Additional classes and test files may exist within these directories.

### Architectural organization

- `domain`: Contains the core business models and repository contracts.
- `application`: Contains application services and ports defining the operations required by the application.
- `infrastructure`: Contains technical implementations, including file persistence, JSON handling and cryptographic components.
- `presentation`: Reserved for user interaction and future interface implementations.

The separation between these packages helps keep business rules independent of technical implementation details.

---

## 🚀 Getting started

### Prerequisites

Before building the project, make sure you have installed:

- Java Development Kit (JDK) 17.
- Apache Maven 3.8.6 or compatible.
- Git.

### Clone the repository

```bash
git clone https://github.com/dambrea01-lgtm/password-manager.git
```

### Navigate to the project directory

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

### Phase 1 — Project foundation

- [x] Configure Java and Maven.
- [x] Establish the package structure.
- [x] Introduce Clean Architecture principles.
- [x] Configure JUnit 5.
- [x] Set up Git and GitHub.

### Phase 2 — Domain model

- [x] Implement the `Credential` domain model.
- [x] Implement `VaultMetadata`.
- [x] Implement `VaultSession`.
- [x] Define the `CredentialRepository` contract.
- [x] Add domain validation and defensive copying.

### Phase 3 — Persistence infrastructure

- [x] Implement `VaultFile`.
- [x] Implement `VaultFileStorage`.
- [x] Implement `VaultMetadataFileStorage`.
- [x] Define `VaultStorage` and `VaultMetadataStorage` application ports.
- [x] Implement JSON serialization with Jackson.
- [x] Implement `CredentialData` and `EncryptedCredentialData`.
- [x] Implement `InMemoryCredentialRepository`.
- [x] Implement `EncryptedCredentialRepository`.
- [x] Add file deletion operations to vault and metadata storage.

### Phase 4 — Cryptographic foundations

- [x] Implement master-key derivation using PBKDF2-HMAC-SHA-256.
- [x] Implement secure salt generation.
- [x] Implement authenticated encryption using AES-256-GCM.
- [x] Implement password-verifier generation and verification.
- [x] Introduce domain separation between master-key derivation and password-verifier generation.
- [ ] Integrate password verification into vault creation and authentication.
- [ ] Complete the vault unlocking workflow.

### Phase 5 — Application workflows

- [x] Implement the initial `VaultService`.
- [ ] Integrate vault metadata storage into `VaultService`.
- [ ] Coordinate vault and metadata creation.
- [ ] Implement failure handling and compensating deletion operations.
- [ ] Complete vault creation and unlocking use cases.
- [ ] Integrate authentication with `VaultSession`.

### Phase 6 — User interface

- [ ] Implement the initial console interface.
- [ ] Add vault creation and unlocking commands.
- [ ] Add credential management commands.
- [ ] Improve input validation and user feedback.

### Phase 7 — Cross-platform development

- [ ] Evaluate Java and Flutter integration.
- [ ] Design the shared desktop and mobile interface.
- [ ] Evaluate platform-specific secure storage.
- [ ] Implement Windows, Linux and macOS support.
- [ ] Evaluate Android and iOS integration.

### Phase 8 — Hardening and release preparation

- [ ] Perform a security review.
- [ ] Review sensitive-data lifecycle management.
- [ ] Implement backup and recovery workflows.
- [ ] Improve error handling and logging.
- [ ] Perform broader integration testing.
- [ ] Prepare production documentation.

---

## 🤝 Contributing

Contributions, suggestions and constructive feedback are welcome.

If you want to contribute:

1. Fork the repository.
2. Create a feature branch.
3. Implement your changes.
4. Add or update tests.
5. Run the relevant tests.
6. Submit a pull request describing your changes.

Please keep the following principles in mind:

- Follow the existing Clean Architecture structure.
- Keep domain logic independent of infrastructure.
- Use application ports to communicate with technical implementations.
- Add tests for new behavior.
- Avoid introducing unnecessary dependencies.
- Document security-related decisions clearly.

---

## ⚠️ Disclaimer

This project is an educational software development project and is still under active development.

It is not a production-ready password manager.

Do not use it to store real passwords, financial information or other sensitive data.

Its security mechanisms, authentication workflow and platform integrations require further development, testing and independent security review.

---

## 📄 License

The project's license has not yet been defined.

Until a license is added to the repository, all rights remain with the copyright holder. No permissions for redistribution, modification or commercial use should be assumed.