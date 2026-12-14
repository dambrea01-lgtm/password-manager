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
| Vault metadata | Domain model and application storage port |
| Persistence | JSON vault file and encrypted credential repository |
| Testing | JUnit 5 unit tests with fakes and temporary files |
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

- Implement `VaultMetadataFileStorage` as the infrastructure adapter for `VaultMetadataStorage`.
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

| Application port | Responsibility | Current adapter / status |
|---|---|---|
| `VaultStorage` | Check vault existence and create an empty vault. | `VaultFileStorage` |
| `SaltGenerator` | Generate a cryptographically secure salt. | `MasterKeyDeriver` |
| `VaultMetadataStorage` | Check, save and load vault security metadata. | Infrastructure adapter planned |

`VaultMetadataStorage` is currently an interface only. Its contract is tested with a fake implementation; file-based metadata persistence has not yet been implemented.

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

The persistence design separates domain objects, application ports, persistence representations, encrypted data, JSON conversion and file-system operations.

<details>
<summary>🗃️ Vault data model</summary>

### `VaultFile`

The root representation of a persisted vault. It contains:

- `formatVersion`: identifies the vault storage format.
- `salt`: the cryptographic salt used for master-key derivation.
- `credentials`: encrypted credential records.

The model validates its fields, defensively copies its salt and stores an unmodifiable copy of the credential list. An empty credential list is valid for a newly created vault.

### `CredentialData`

An intermediate representation between the domain `Credential` and Jackson JSON processing. It carries the credential UUID, service, username, password, notes and creation timestamp.

- `fromCredential()` creates the persistence representation.
- `toCredential()` reconstructs the domain object while preserving its UUID and creation timestamp.

`CredentialData` contains readable sensitive information. It must only be used temporarily in memory before encryption or after decryption; it must never be written directly to the vault file.

### `EncryptedCredentialData`

A record containing a credential UUID and its encrypted bytes. It validates its input and defensively copies the byte array. Encryption itself belongs to `CredentialEncryptor`.

### `VaultMetadata`

A domain record containing:

- A 16-byte salt.
- A 32-byte password-verifier value.

It validates both arrays and protects them with defensive copies. The verifier's cryptographic calculation and comparison are not implemented yet.

</details>

<details>
<summary>📦 Vault creation and metadata ports</summary>

### `VaultService`

Coordinates empty-vault creation through `VaultStorage` and `SaltGenerator`. Its current `createVault()` workflow:

1. Checks whether a vault already exists.
2. Rejects creation if a vault is already present.
3. Requests a new salt.
4. Rejects a null salt or one that is not exactly 16 bytes.
5. Passes a defensive copy of the salt to the storage port.
6. Converts storage `IOException` failures into `UncheckedIOException`, preserving the cause.

This creates an empty vault. It does not yet complete master-password setup or metadata-based authentication.

### `VaultStorage`

Defines `exists()` and `createEmptyVault(byte[] salt)`. `VaultFileStorage` implements this port without exposing `VaultFile` to the application layer.

### `SaltGenerator`

Defines `generateSalt()`. `MasterKeyDeriver` implements this port.

### `VaultMetadataStorage`

Defines three operations:

- `exists()` checks whether metadata exists.
- `save(VaultMetadata metadata)` stores metadata.
- `load()` retrieves metadata.

The port is implemented and its contract has been tested with a fake. A real infrastructure adapter and persistent metadata file are still planned.

</details>

<details>
<summary>📄 JSON mapping and local file storage</summary>

### `VaultJsonMapper`

Receives a Jackson `ObjectMapper` through constructor injection. It currently supports:

- `toJson()` and `fromJson()` for `VaultFile`.
- `credentialDataToJson()` and `credentialDataFromJson()` for `CredentialData`.
- Null and blank-input validation.
- Conversion of JSON processing failures into documented exceptions.
- Jackson Base64 handling for binary arrays.

Jackson's `JavaTimeModule` supports `LocalDateTime`.

### `VaultFileStorage`

Receives a destination `Path` and a `VaultJsonMapper`. It implements `VaultStorage`.

- `save()` serializes the vault, creates missing parent directories, writes to a temporary file and attempts atomic replacement. It falls back to regular replacement if atomic moves are unsupported.
- `load()` reads the JSON file and reconstructs a `VaultFile`.
- `exists()` checks whether the configured file exists.
- `createEmptyVault()` persists a version 1 vault with the supplied salt and an empty credential list.

Temporary-file handling helps reduce the risk of partial writes. Atomic replacement is not guaranteed on every file system.

</details>

<details>
<summary>🔐 Encrypted credential repository</summary>

`EncryptedCredentialRepository` implements `CredentialRepository` using `VaultFileStorage`, `VaultJsonMapper`, `CredentialEncryptor` and `VaultSession`.

**`save(Credential)`**:

1. Validates the credential and obtains the key from the unlocked session.
2. Loads the existing vault.
3. Converts the credential to `CredentialData`, serializes it to JSON and encodes it as UTF-8.
4. Encrypts the bytes and creates an `EncryptedCredentialData` record.
5. Replaces an existing entry with the same UUID while preserving its position, removing any additional historical duplicates; otherwise appends the new entry.
6. Saves the updated vault.

The temporary plaintext byte array is overwritten in a `finally` block. This is a limited cleanup measure: it cannot guarantee erasure of every sensitive copy, including immutable Java `String` instances.

**`findAll()`** checks that the session is unlocked, loads the vault, decrypts and reconstructs each credential, and returns an unmodifiable list.

The repository does not authenticate the master password itself. It relies on the key currently available through `VaultSession`.

</details>

<details>
<summary>🧠 In-memory repository</summary>

`InMemoryCredentialRepository` implements `CredentialRepository` using an internal `ArrayList`.

- `save()` adds a non-null credential.
- `findAll()` returns an unmodifiable snapshot using `List.copyOf()`.
- An empty repository returns an empty list, not `null`.
- Insertion order is preserved.
- The snapshot is shallow: the list structure is independent, but the individual `Credential` objects are not cloned.
- Data is lost when the process terminates.
- The implementation is not thread-safe.

</details>

---

## 🔒 Security

The project currently implements authenticated credential encryption, password-based key derivation and in-memory vault-session state management.

<details>
<summary>🛡️ AES-256-GCM encryption</summary>

`CredentialEncryptor` uses authenticated encryption to provide confidentiality and detect unauthorized modifications.

| Setting | Current configuration |
|---|---|
| Transformation | `AES/GCM/NoPadding` |
| Key | 256-bit AES (32 bytes) |
| IV | 96-bit (12 bytes), generated with `SecureRandom` |
| Authentication tag | 128 bits |
| IV policy | A new random IV for every encryption operation |

Encrypted binary layout:

```text
[12-byte IV][Ciphertext + 128-bit Authentication Tag]
```

The IV is stored alongside the ciphertext because decryption requires it. It is not secret.

</details>

<details>
<summary>🔑 PBKDF2-HMAC-SHA-256 key derivation</summary>

`MasterKeyDeriver` derives a 256-bit AES key from the master password.

| Setting | Current configuration |
|---|---|
| Algorithm | `PBKDF2WithHmacSHA256` |
| Iterations | 600,000 |
| Salt | 16 random bytes |
| Derived key | 256 bits |

The implementation validates password and salt inputs, clears the internal password copy held by `PBEKeySpec` and overwrites the temporary derived-key byte array after creating the AES key.

**Salt lifecycle:**

- Generate a new salt when creating a vault.
- Persist it with the vault.
- Reuse that same salt when deriving the key to open the existing vault.

The 600,000-iteration setting is the current project configuration and has not yet been benchmarked as the final setting. The caller remains responsible for clearing the original password `char[]`. Clearing temporary arrays does not guarantee that every internal copy has been erased.

</details>

<details>
<summary>🔐 Vault session and password verification status</summary>

`VaultSession` manages the locked and unlocked states and provides controlled access to the derived master key.

Implemented behavior:

- Starts locked.
- Derives a key when `unlock()` is called with a password and salt.
- Rejects a null derived key.
- Provides the key through `getMasterKey()` only while unlocked.
- Clears its key reference and returns to the locked state through `lock()`.
- Exposes its state through `isUnlocked()`.

Security limitations:

- The session does not yet verify the supplied password against stored vault metadata.
- PBKDF2 derives a key; it does not, by itself, authenticate a password against an existing vault.
- `lock()` clears the session's key reference but cannot guarantee physical erasure of key material from memory.
- The session does not persist the master password or derived key.
- The caller remains responsible for clearing the original password array.

The `VaultMetadata` model and `VaultMetadataStorage` port are in place, but verifier generation, verification and integration into the unlock workflow remain planned.

</details>

<details>
<summary>🖥️ Cross-platform storage protection</summary>

| Platform | Intended protection |
|---|---|
| Windows | File permissions and Access Control Lists (ACLs) |
| Linux | POSIX file and directory permissions where supported |
| macOS | POSIX permissions and applicable platform security mechanisms |
| Android | Application-private storage and Android Keystore for protected key material |
| iOS | Application-private storage and Keychain for protected key material |

These are architectural goals, not implemented features. The current Java implementation does not yet configure these platform-specific protections. Operating-system permissions are an additional layer, not a replacement for encryption.

</details>

---

## 🧪 Testing

The project uses **JUnit 5** and the **Arrange–Act–Assert (AAA)** pattern:

1. **Arrange** — prepare the test data and objects.
2. **Act** — execute the behavior.
3. **Assert** — verify the expected result.

Tests use fictional data. Fake dependencies isolate application logic, while temporary directories isolate file-system tests.

<details>
<summary>📊 Test coverage by class</summary>

| Test class | Main coverage |
|---|---|
| `CredentialTest` | Credential creation, generated metadata, validation and optional notes |
| `CreateCredentialServiceTest` | Credential creation, repository interaction and invalid inputs or dependencies |
| `CredentialEncryptorTest` | Encryption, decryption, IV generation, key validation and authentication failures |
| `MasterKeyDeriverTest` | Salt generation, password validation and key derivation |
| `VaultSessionTest` | Locked and unlocked states, key access and derivation failures |
| `InMemoryCredentialRepositoryTest` | Saving, retrieval, order, empty results and unmodifiable snapshots |
| `EncryptedCredentialDataTest` | Identifier validation and defensive copying |
| `VaultFileTest` | Format version, salt validation, defensive copying and credential collection |
| `CredentialDataTest` | Domain conversion, validation, JSON processing and restoration |
| `VaultJsonMapperTest` | Vault and credential JSON serialization and deserialization |
| `VaultFileStorageTest` | File saving, replacement, cleanup, loading, existence, empty-vault creation and failures |
| `EncryptedCredentialRepositoryTest` | Encrypted saving and retrieval, UUID updates, ordering, duplicate cleanup, locked-vault rejection and persistence failures |
| `VaultServiceTest` | Dependency validation, vault creation, existing-vault rejection, salt validation and storage failures |
| `VaultMetadataTest` | Metadata validation, exact array lengths and defensive copying |
| `VaultMetadataStorageTest` | Port contract exercised with an in-memory fake: existence, saving, loading, replacement and null rejection |

`VaultMetadataStorageTest` tests the fake implementation of the port contract. It does not yet test a real file-based metadata adapter.

</details>

<details>
<summary>▶️ Run tests</summary>

Run all tests:

```bash
mvn clean test
```

Run a specific test class:

```bash
mvn -Dtest=CredentialTest test
mvn -Dtest=CredentialEncryptorTest test
mvn -Dtest=MasterKeyDeriverTest test
mvn -Dtest=VaultSessionTest test
mvn -Dtest=InMemoryCredentialRepositoryTest test
mvn -Dtest=CredentialDataTest test
mvn -Dtest=VaultJsonMapperTest test
mvn -Dtest=VaultFileStorageTest test
mvn -Dtest=EncryptedCredentialRepositoryTest test
mvn -Dtest=VaultServiceTest test
mvn -Dtest=VaultMetadataTest test
mvn -Dtest=VaultMetadataStorageTest test
```

Run a specific test method:

```bash
mvn -Dtest=VaultMetadataTest#shouldCreateVaultMetadataWithValidValues test
mvn -Dtest=VaultMetadataStorageTest#shouldReturnFalseWhenMetadataDoesNotExist test
```

</details>

<details>
<summary>⚙️ Build and compile</summary>

Compile production sources without running tests:

```bash
mvn compile
```

Compile production and test sources without executing tests:

```bash
mvn test-compile
```

The project targets Java 17.

</details>

---

## 📁 Project structure

<details>
<summary>Expand the source tree</summary>

```text
password-manager/
├── src/
│   ├── main/
│   │   └── java/com/passwordmanager/
│   │       ├── Main.java
│   │       ├── domain/
│   │       │   ├── model/
│   │       │   │   ├── Credential.java
│   │       │   │   └── VaultMetadata.java
│   │       │   └── repository/
│   │       │       └── CredentialRepository.java
│   │       ├── application/
│   │       │   ├── port/
│   │       │   │   ├── SaltGenerator.java
│   │       │   │   ├── VaultStorage.java
│   │       │   │   └── VaultMetadataStorage.java
│   │       │   └── service/
│   │       │       ├── CreateCredentialService.java
│   │       │       └── VaultService.java
│   │       ├── infrastructure/
│   │       │   ├── persistence/
│   │       │   │   ├── CredentialData.java
│   │       │   │   ├── EncryptedCredentialData.java
│   │       │   │   ├── EncryptedCredentialRepository.java
│   │       │   │   ├── InMemoryCredentialRepository.java
│   │       │   │   ├── VaultFile.java
│   │       │   │   ├── VaultFileStorage.java
│   │       │   │   └── VaultJsonMapper.java
│   │       │   └── security/
│   │       │       ├── CredentialEncryptor.java
│   │       │       ├── MasterKeyDeriver.java
│   │       │       └── VaultSession.java
│   │       └── presentation/
│   │           └── console/
│   └── test/
│       └── java/com/passwordmanager/
│           ├── domain/model/
│           │   └── VaultMetadataTest.java
│           ├── application/
│           │   ├── port/
│           │   │   └── VaultMetadataStorageTest.java
│           │   └── service/
│           │       └── VaultServiceTest.java
│           └── infrastructure/
├── .gitignore
├── pom.xml
├── README.md
└── README.es.md
```

</details>

---

## 🛠️ Technologies

- **Java 17** — main development language.
- **Maven** — dependency management and build.
- **Jackson Databind** — JSON serialization and deserialization.
- **Jackson Datatype JSR-310** — Java date and time support.
- **JUnit 5** — unit and integration testing.
- **Java Cryptography Architecture (JCA)** — Java cryptographic APIs.
- **AES-256-GCM** — authenticated encryption.
- **PBKDF2-HMAC-SHA-256** — password-based key derivation.
- **Git and GitHub** — version control and repository hosting.
- **IntelliJ IDEA** — integrated development environment.
- **Flutter and Dart** — planned graphical interface.

## 📚 Documentation

Source code includes detailed JavaDoc in English, covering classes, methods, parameters, return values, exceptions and relevant implementation decisions.

Generate API documentation with:

```bash
mvn clean javadoc:javadoc
```

## 🎯 Learning objectives

This project provides practical experience with:

- Clean Architecture, SOLID principles and separation of concerns.
- Object-oriented design, dependency injection and dependency inversion.
- Application ports and adapters.
- Unit and integration testing with fakes.
- Secure programming and applied cryptography.
- Password-based key derivation and authenticated encryption.
- JSON serialization, persistence and defensive copying.
- Java NIO file operations, temporary files and replacement strategies.
- Cross-platform architecture and platform-specific storage considerations.
- Git and GitHub workflows.
- Multiplatform development with Flutter and Dart.

---

## ⚠️ Security notice

This project is under active development and is intended for educational purposes. The complete master-password verification and vault-unlocking workflow, along with platform-specific storage protections, are not yet implemented or independently reviewed.

**Do not use this application to store real passwords, credentials or other sensitive information.**
