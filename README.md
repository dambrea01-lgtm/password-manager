# 🔐 Password Manager

[🇬🇧 English](README.md) · [🇪🇸 Español](README.es.md)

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
| Vault lifecycle | Empty-vault creation and session state management |
| Vault metadata | Domain model, application port and JSON file-storage adapter |
| Persistence | JSON vault file and encrypted credential repository |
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

- `VaultStorage` port for checking vault existence and requesting creation of an empty vault.
- `SaltGenerator` port for requesting cryptographically secure salts.
- `VaultMetadataStorage` port defining `exists()`, `save()` and `load()` for vault security metadata.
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

**Important:** `VaultMetadata` currently represents and validates the data only. The cryptographic generation and verification of the password verifier, and its integration into vault creation and unlocking, are still planned.

### Security

- AES-256-GCM authenticated encryption and decryption through `CredentialEncryptor`.
- Random 12-byte IV generation using `SecureRandom`.
- AES key algorithm and length validation.
- Authentication-tag verification during decryption.
- PBKDF2-HMAC-SHA-256 master-key derivation.
- 256-bit derived encryption keys and random 16-byte salt generation.
- Password and salt input validation.
- `VaultSession` for managing locked and unlocked states and controlled access to the derived key.
- `MasterKeyDeriver` implements the `SaltGenerator` application port.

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
- Automatic creation of missing parent directories.
- Temporary-file writing and cleanup, with an atomic replacement attempt and regular replacement fallback.
- Vault loading and validation.
- `EncryptedCredentialRepository` for encrypted credential saving and retrieval.
- UUID-based updates that preserve insertion position and remove historical duplicate entries.
- Appending new credentials while preserving insertion order.
- Cleanup of the temporary plaintext byte array used during encryption.

</details>

<details>
<summary>🧭 Planned features</summary>

- Define and implement the cryptographic password-verifier generation and verification process.
- Integrate metadata persistence into vault creation and opening.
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

| Application port | Responsibility | Current adapter |
|---|---|---|
| `VaultStorage` | Check vault existence and create an empty vault. | `VaultFileStorage` |
| `SaltGenerator` | Generate a cryptographically secure salt. | `MasterKeyDeriver` |
| `VaultMetadataStorage` | Check, save and load vault security metadata. | `VaultMetadataFileStorage` |

</details>

<details>
<summary>🌍 Cross-platform direction</summary>

The long-term target platforms are:

- Windows
- Linux
- macOS
- Android
- iOS

Flutter and Dart are planned for a shared desktop and mobile graphical interface. The current application core is written in Java. The integration between Java and Flutter, particularly on mobile platforms, remains an architectural decision for a future phase.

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
- Creating missing parent directories when necessary.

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

The application layer depends on this abstraction rather than directly accessing the filesystem.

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

The password-verifier field is currently a data structure only. Its cryptographic generation and verification have not yet been integrated into the vault authentication workflow.

### VaultMetadataStorage

`VaultMetadataStorage` is an application-layer port defining the operations required to persist vault security metadata.

It exposes:

- `exists()`
- `save(VaultMetadata metadata)`
- `load()`

This abstraction keeps the application layer independent of the chosen storage mechanism.

### VaultMetadataFileStorage

`VaultMetadataFileStorage` is the filesystem adapter implementing `VaultMetadataStorage`.

Its responsibilities include:

- Checking whether the metadata file exists.
- Serializing metadata into JSON.
- Saving metadata to a local file.
- Loading metadata from a local file.
- Deserializing JSON into `VaultMetadata`.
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

Binary arrays are serialized by Jackson as Base64 strings by default.

**Security note:** The metadata file contains the salt and password-verifier value. It does not contain the original master password or the derived encryption key. The complete password-verification workflow remains to be implemented.

### VaultMetadataFileStorageTest

The adapter is covered by `VaultMetadataFileStorageTest`, which contains 16 tests.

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

Security is a central concern of the project. The current implementation includes authenticated encryption, password-based key derivation and vault session state management.

The security components are located in the infrastructure layer and are designed to be independent of the presentation layer.

<details>
<summary>🔑 Master key derivation</summary>

### MasterKeyDeriver

`MasterKeyDeriver` derives a cryptographic master key from a user-provided password using:

- PBKDF2-HMAC-SHA-256.
- 600,000 iterations.
- A 16-byte cryptographically secure random salt.
- A 256-bit derived key.

The class implements the `SaltGenerator` application port.

#### Salt generation

The `generateSalt()` method generates a new 16-byte salt using `SecureRandom`.

A salt is generated when creating a new vault and must be stored with the vault so that the same salt can be reused when deriving the master key during subsequent unlock operations.

A new salt must not be generated every time an existing vault is unlocked.

#### Key derivation

The `deriveKey(char[] password, byte[] salt)` method:

1. Validates that the password is not null, empty or blank.
2. Validates that the salt is not null and contains exactly 16 bytes.
3. Creates a `PBEKeySpec` using the supplied password and salt.
4. Derives a 256-bit key using PBKDF2-HMAC-SHA-256.
5. Wraps the derived bytes in an AES `SecretKey`.
6. Clears the internal password copy held by `PBEKeySpec`.
7. Clears the temporary derived-key byte array.

The original password array belongs to the caller. The caller is responsible for clearing it when it is no longer needed.

The implementation does not modify the original password array.

**Key exportability:** The implementation uses encoded key material to construct the AES key. Consequently, it requires the derived key to be exportable through `SecretKey.getEncoded()`.

</details>

<details>
<summary>🛡️ Authenticated encryption</summary>

### CredentialEncryptor

`CredentialEncryptor` provides authenticated encryption and decryption using:

- AES-256.
- Galois/Counter Mode (GCM).
- `AES/GCM/NoPadding`.
- A 12-byte initialization vector (IV).
- A 128-bit authentication tag.
- `SecureRandom` for IV generation.

#### Encryption

The `encrypt(byte[] plaintext, SecretKey key)` operation:

1. Validates the encryption key.
2. Generates a new random 12-byte IV.
3. Initializes AES-GCM encryption.
4. Encrypts the plaintext.
5. Produces the ciphertext and authentication tag.
6. Combines the IV and encrypted output into a single byte array.

The stored binary representation is:

`[12-byte IV][Ciphertext + 128-bit Authentication Tag]`

A new IV is generated for every encryption operation.

#### Decryption

The `decrypt(byte[] encryptedData, SecretKey key)` operation:

1. Validates the encryption key.
2. Checks that the encrypted input is long enough to contain the IV and authentication tag.
3. Extracts the IV.
4. Extracts the ciphertext and authentication tag.
5. Initializes AES-GCM decryption.
6. Verifies the authentication tag.
7. Returns the plaintext only if authentication succeeds.

If the ciphertext has been modified or the wrong key is supplied, authentication fails.

#### Key validation

The implementation validates that:

- The key is not null.
- The key algorithm is AES.
- The encoded key material is available.
- The encoded key contains exactly 32 bytes.

Keys that cannot expose their encoded material are not supported by this implementation.

</details>

<details>
<summary>🔓 Vault session management</summary>

### VaultSession

`VaultSession` manages the in-memory state of an opened vault and provides controlled access to its derived master key.

Its responsibilities include:

- Deriving a master key when an unlock operation is requested.
- Storing the derived key while the vault is unlocked.
- Providing the key to authorized infrastructure components.
- Preventing key access while the vault is locked.
- Clearing the session reference when the vault is locked.

#### Unlocking

The `unlock()` operation receives the password and the vault salt.

It delegates key derivation to `MasterKeyDeriver` and stores the resulting key in the session.

If key derivation fails, the previous session state is preserved.

#### Accessing the master key

`getMasterKey()` returns the current master key only when the session is unlocked.

Calling this method while the vault is locked results in an `IllegalStateException`.

#### Locking

The `lock()` operation:

- Sets the stored master key reference to `null`.
- Changes the session state to locked.

The `isUnlocked()` method indicates whether the session currently holds an active master key.

**Important security limitation:** Setting the reference to `null` does not guarantee that the underlying key material has been physically erased from memory. Java and the JVM do not provide a general guarantee of complete memory zeroization.

#### Authentication limitation

`VaultSession` currently derives and stores a key, but it does not authenticate the supplied password against the persisted password-verifier metadata.

The complete authentication workflow, including password-verifier generation and verification, remains to be implemented.

</details>

<details>
<summary>⚠️ Current security limitations</summary>

The project is still under development. The following limitations must be considered:

- Password-verifier generation and verification are not yet implemented.
- Vault authentication is not yet integrated with metadata persistence.
- The complete vault creation and unlocking workflow is not finished.
- The current session implementation does not guarantee physical erasure of key material from memory.
- `SecretKey.getEncoded()` requires exportable key material.
- JSON metadata contains the salt and password-verifier value in readable form.
- Atomic file replacement is attempted, but the fallback operation does not guarantee atomicity.
- The application does not yet integrate platform-specific secure storage or hardware-backed key protection.

The current implementation should therefore be considered a development foundation, not a finished production-grade password manager.

</details>

---

## 🧪 Testing

The project uses **JUnit 5** for unit testing.

Tests are organized to validate individual components independently, including domain models, application services, security components and infrastructure adapters.

The testing strategy includes:

- Unit tests for domain validation and business rules.
- Application-service tests using fake implementations of application ports and repositories.
- Security tests for encryption, decryption and key derivation.
- Persistence tests using temporary directories and files.
- JSON serialization and deserialization tests.
- Validation of invalid inputs and exceptional conditions.
- Verification of defensive copying and immutability.
- Verification that failed persistence operations do not unnecessarily modify existing vault data.

### Test coverage by component

The following table summarizes the main test classes implemented in the project.

| Component | Test class | Focus |
|---|---|---|
| `Credential` | `CredentialTest` | Domain validation and restoration |
| `CreateCredentialService` | `CreateCredentialServiceTest` | Credential creation and repository interaction |
| `InMemoryCredentialRepository` | `InMemoryCredentialRepositoryTest` | In-memory storage and retrieval |
| `CredentialEncryptor` | `CredentialEncryptorTest` | AES-GCM encryption and decryption |
| `MasterKeyDeriver` | `MasterKeyDeriverTest` | Salt generation and key derivation |
| `VaultSession` | `VaultSessionTest` | Session state and key access |
| `VaultFile` | `VaultFileTest` | Validation and defensive copying |
| `CredentialData` | `CredentialDataTest` | Domain and persistence conversion |
| `VaultJsonMapper` | `VaultJsonMapperTest` | JSON serialization and deserialization |
| `VaultFileStorage` | `VaultFileStorageTest` | Vault file persistence |
| `EncryptedCredentialRepository` | `EncryptedCredentialRepositoryTest` | Encrypted credential storage and retrieval |
| `VaultService` | `VaultServiceTest` | Vault creation orchestration |
| `VaultMetadata` | `VaultMetadataTest` | Metadata validation and defensive copying |
| `VaultMetadataFileStorage` | `VaultMetadataFileStorageTest` | Metadata file persistence |

The test suite evolves alongside the implementation. The table lists the principal test classes and their responsibilities rather than claiming a particular overall coverage percentage.

### Running tests

Run all tests:

    mvn test

Run tests for a specific class:

    mvn -Dtest=VaultMetadataFileStorageTest test

Compile the project without running tests:

    mvn -DskipTests compile

---

## 🛠️ Technologies and tools

### Main technologies

| Technology | Purpose |
|---|---|
| Java 17 | Main programming language |
| Maven 3.8.6 | Build and dependency management |
| JUnit 5.10.2 | Unit testing |
| Jackson Databind 2.20.1 | JSON serialization and deserialization |
| Jackson Datatype JSR-310 2.20.1 | Java date and time support |
| Java Cryptography Architecture | Cryptographic operations |
| Git | Version control |
| GitHub | Source-code hosting |
| IntelliJ IDEA | Development environment |

### Cryptographic algorithms

| Algorithm | Purpose |
|---|---|
| AES-256-GCM | Authenticated encryption of credential data |
| PBKDF2-HMAC-SHA-256 | Derivation of the master encryption key |
| SecureRandom | Generation of salts and initialization vectors |

---

## 📂 Project structure

The source code is organized according to Clean Architecture.

    password-manager/
    │
    ├── src/
    │   ├── main/
    │   │   └── java/
    │   │       └── com/
    │   │           └── passwordmanager/
    │   │               │
    │   │               ├── domain/
    │   │               │   ├── model/
    │   │               │   │   ├── Credential.java
    │   │               │   │   └── VaultMetadata.java
    │   │               │   │
    │   │               │   └── repository/
    │   │               │       └── CredentialRepository.java
    │   │               │
    │   │               ├── application/
    │   │               │   ├── port/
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
    │   │               │       └── VaultSession.java
    │   │               │
    │   │               └── presentation/
    │   │                   └── console/
    │   │
    │   └── test/
    │       └── java/
    │           └── com/
    │               └── passwordmanager/
    │                   ├── application/
    │                   ├── domain/
    │                   └── infrastructure/
    │
    ├── README.md
    ├── README.es.md
    └── pom.xml

The tree shows the main architectural organization. Additional test packages and classes may be present as the project evolves.

---

## 🚀 Getting started

### Prerequisites

Before building the project, make sure the following tools are installed:

- Java Development Kit (JDK) 17.
- Apache Maven 3.8.6 or compatible version.
- Git.
- An IDE such as IntelliJ IDEA (optional).

Check the installed versions:

    java -version
    mvn -version
    git --version

### Clone the repository

    git clone https://github.com/dambrea01-lgtm/password-manager.git

Navigate to the project directory:

    cd password-manager

### Compile the project

    mvn compile

### Run the tests

    mvn test

### Package the project

    mvn package

---

## 🗺️ Development roadmap

The project is being developed incrementally.

<details>
<summary>Phase 1 — Project foundation and architecture</summary>

- [x] Configure Java and Maven.
- [x] Establish the Git repository.
- [x] Define the Clean Architecture package structure.
- [x] Implement the initial domain model.
- [x] Define the credential repository contract.
- [x] Implement the credential creation service.

</details>

<details>
<summary>Phase 2 — Cryptographic foundations</summary>

- [x] Implement AES-256-GCM encryption and decryption.
- [x] Implement PBKDF2-HMAC-SHA-256 key derivation.
- [x] Implement secure salt generation.
- [x] Implement vault session state management.
- [x] Add unit tests for the security components.

</details>

<details>
<summary>Phase 3 — Vault persistence</summary>

- [x] Define the vault data model.
- [x] Implement credential persistence data conversion.
- [x] Implement JSON serialization and deserialization.
- [x] Implement vault file storage.
- [x] Implement encrypted credential repository.
- [x] Add persistence and repository tests.

</details>

<details>
<summary>Phase 4 — Vault metadata</summary>

- [x] Define the `VaultMetadata` domain model.
- [x] Define the `VaultMetadataStorage` application port.
- [x] Implement `VaultMetadataFileStorage`.
- [x] Add tests for metadata persistence.
- [ ] Implement cryptographic password-verifier generation.
- [ ] Implement password-verifier verification.
- [ ] Integrate metadata into vault creation and unlocking.

</details>

<details>
<summary>Phase 5 — Application workflows</summary>

- [ ] Complete vault initialization.
- [ ] Complete password authentication.
- [ ] Integrate vault unlocking and locking.
- [ ] Integrate credential management into the application workflow.
- [ ] Implement the command-line user interface.
- [ ] Add password generation and credential search.

</details>

<details>
<summary>Phase 6 — Graphical interface and cross-platform support</summary>

- [ ] Define the Java and Flutter integration architecture.
- [ ] Build the shared Flutter and Dart graphical interface.
- [ ] Add desktop support.
- [ ] Add Android support.
- [ ] Add iOS support.
- [ ] Integrate platform-specific secure storage where appropriate.

</details>

---

## 🤝 Contributing

This project is currently under active development.

Suggestions, bug reports and constructive feedback are welcome.

Before submitting changes:

1. Keep the Clean Architecture dependency rules intact.
2. Add or update unit tests for changed behavior.
3. Preserve existing validation and security requirements.
4. Document public classes and methods using JavaDoc.
5. Run the relevant tests before submitting changes.

---

## ⚠️ Disclaimer

This project is an educational software-development project and is not yet a production-ready password manager.

Although it includes cryptographic and persistence components, the complete authentication workflow and platform-specific security protections have not been implemented.

Do not use the current application to store real passwords, financial information or other sensitive data.

---

## 📄 License

No license has currently been specified for this repository.

Until a license is added, all rights remain with the copyright holder. Do not assume that the code is available for redistribution or reuse.

---

**Built with Java 17 and a focus on Clean Architecture, security and maintainability.**