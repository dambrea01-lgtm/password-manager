# 🔐 Password Manager

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

A multiplatform application for securely managing credentials. The project is currently being developed as a Java-based command-line application, with the long-term goal of evolving into a graphical application for desktop and mobile platforms using Flutter and Dart.

The main objective is to provide secure credential management while keeping business logic, security and persistence independent of the user interface and operating system.

## 🚀 Features and Project Status

The project is under active development. Its implementation is being carried out incrementally, following Clean Architecture principles and prioritizing security, maintainability and testability.

<details>
<summary>✅ Implemented features</summary>

### Project foundation and domain

- Initial Java 17 project setup with Maven.
- Git and GitHub repository configuration.
- Initial command-line application structure.
- Clean Architecture project structure.
- Detailed JavaDoc documentation.
- `Credential` domain entity with input validation.
- Automatic UUID and creation timestamp generation.
- Optional notes field.
- Automatic trimming of service and username fields.
- `CredentialRepository` interface defining `save()` and `findAll()`.
- `CreateCredentialService` application service.
- Constructor-based dependency injection.
- JUnit 5 configuration and unit tests.

### Application layer and ports

- `VaultStorage` application port for checking vault existence and creating an empty vault without exposing infrastructure persistence models.
- `SaltGenerator` application port for requesting cryptographically secure salts.
- `VaultService` application service for coordinating vault creation through application ports.
- Validation that a vault does not already exist before creation.
- Validation that generated salts are non-null and exactly 16 bytes.
- Defensive copying of the generated salt before passing it to storage.
- Conversion of storage `IOException` failures into `UncheckedIOException`, preserving the original cause.
- Fake implementations of application ports for isolated unit testing.

### Security

- AES-256-GCM authenticated encryption and decryption.
- Random 12-byte IV generation using `SecureRandom`.
- AES-256 key validation.
- Authentication tag verification during decryption.
- PBKDF2-HMAC-SHA-256 master key derivation.
- 256-bit derived encryption keys.
- Random 16-byte salt generation and validation.
- Password and salt input validation.
- `VaultSession` for managing the locked and unlocked states of the vault.
- In-memory storage and controlled access to the derived master key.
- `MasterKeyDeriver` implements the `SaltGenerator` application port.

### Persistence and data management

- `InMemoryCredentialRepository` implementation.
- Jackson Databind integration for JSON processing.
- Jackson Datatype JSR-310 integration for Java date and time support.
- `EncryptedCredentialData` record with validation and defensive copying.
- `VaultFile` record containing the format version, salt and encrypted credentials.
- `CredentialData` persistence model.
- Conversion between `Credential` and `CredentialData`.
- Restoration of credentials while preserving their original UUID and creation timestamp.
- `VaultJsonMapper` for vault and credential JSON serialization and deserialization.
- Base64 representation of binary data in JSON.
- `VaultFileStorage` for local JSON file persistence.
- `VaultFileStorage` implements the `VaultStorage` application port.
- Automatic creation of missing parent directories.
- Temporary file creation and cleanup.
- Atomic file replacement attempt with a regular replacement fallback.
- Vault file loading and validation.
- `EncryptedCredentialRepository` implementation of encrypted credential saving and retrieval through `save()` and `findAll()`.
- Replacement of an existing credential when its UUID is saved again, preserving its position in the collection.
- Removal of historical duplicate entries for the same credential UUID during an update.
- Appending newly saved credentials while preserving insertion order.
- Cleanup of the temporary plaintext byte array used during encryption.

</details>

<details>
<summary>📋 Planned features</summary>

- Complete vault initialization and authentication workflow.
- Complete vault opening and unlocking workflow.
- Persistent cryptographic verification of the master password.
- Integration of `VaultSession` with the application-level vault lifecycle.
- Integration of the application services with the command-line interface.
- Secure password generator.
- Credential search and filtering.
- Additional security and credential management features.
- Multiplatform graphical interface using Flutter and Dart.
- Platform-specific storage protection for desktop and mobile environments.
- Integration strategy between the Java application core and Flutter.

</details>

## 🏗️ Project Architecture

The project follows **Clean Architecture**, separating responsibilities into four layers:

| Layer          | Responsibility                                                 |
| -------------- | -------------------------------------------------------------- |
| Domain         | Entities, business rules and repository interfaces.            |
| Application    | Use cases, application services and ports.                     |
| Infrastructure | Technical implementations, encryption and persistence.         |
| Presentation   | User interaction through command-line or graphical interfaces. |

Dependencies point inward. The domain layer does not depend on infrastructure or presentation details. Application services depend on application ports rather than concrete infrastructure classes.

This structure allows technical implementations to evolve without changing the core business rules. It also makes individual components easier to test and replace.

### Cross-Platform Architecture Strategy

The long-term objective is to support:

- Windows.
- Linux.
- macOS.
- Android.
- iOS.

**Flutter and Dart are planned for the graphical interface across desktop and mobile platforms.**

The intention is to provide a shared interface and consistent application experience instead of developing separate graphical applications for desktop and mobile. The current implementation uses Java for the application core. The integration between Java and Flutter, particularly on mobile platforms, remains a future architectural decision.

The following principles will guide that development:

- Business rules must remain independent of operating-system-specific APIs.
- The domain layer must not depend on Flutter, Dart or platform-specific storage mechanisms.
- Infrastructure components must isolate technical details such as file access and storage permissions.
- Platform-specific functionality should be introduced behind suitable abstractions.
- The same security principles must apply across all supported platforms.
- The graphical interface must not contain business or cryptographic logic that belongs in the application core.

## 💾 Persistence Strategy

Persistence is being developed incrementally. The current implementation separates domain objects, application ports, persistence representations, encrypted data, JSON conversion and file-system operations.

### In-Memory Repository

`InMemoryCredentialRepository` implements `CredentialRepository` using an internal `ArrayList`.

Its main characteristics are:

- `save()` adds a non-null credential to the collection.
- `findAll()` returns an unmodifiable snapshot using `List.copyOf()`.
- An empty repository returns an empty list rather than `null`.
- Insertion order is preserved.
- The returned list is a shallow copy: the list structure is independent, but the individual `Credential` objects are not cloned.
- Data is temporary and is lost when the application terminates.
- The implementation is not thread-safe.

This repository provides a simple implementation of the repository contract without requiring permanent storage.

### Vault Concept and Data Model

A **vault** is the logical container that organizes the information required to manage credentials securely.

The `VaultFile` data model contains:

- `formatVersion`: identifies the vault storage format.
- `salt`: the cryptographic salt used for master key derivation.
- `credentials`: a collection of encrypted credential records.

The vault must never store the master password or the derived encryption key.

The following components represent the different parts of the persistence model:

**`CredentialData`**

An intermediate representation between the domain `Credential` object and Jackson JSON processing. It contains the same six fields as `Credential`: UUID, service, username, password, notes and creation timestamp.

- `fromCredential()` converts a domain credential into a persistence representation.
- `toCredential()` reconstructs a domain credential while preserving its original UUID and creation timestamp.

`CredentialData` contains readable sensitive information. It must only be used temporarily in memory before encryption or after decryption. It must never be written directly to the vault file.

**`EncryptedCredentialData`**

A Java record representing one encrypted credential. It stores the original credential UUID and encrypted credential data as a `byte[]`.

The record validates its input and performs defensive copying of the encrypted array. It does not perform encryption itself; that responsibility belongs to `CredentialEncryptor`.

**`VaultFile`**

Represents the complete vault structure and acts as the root data model for JSON persistence.

It validates the format version, salt and credential collection. It also uses defensive copying for its mutable byte array and an unmodifiable copy of the credentials list.

An empty credentials list is supported, allowing the representation of a newly created vault.

### Application Ports and Vault Creation

The application layer communicates with infrastructure through ports:

**`VaultStorage`**

Defines the storage operations required by the application:

- `exists()` checks whether a vault already exists.
- `createEmptyVault(byte[] salt)` requests creation and persistence of a new empty vault.

The interface does not expose `VaultFile` or other infrastructure persistence models. `VaultFileStorage` implements this port and handles the infrastructure-specific details.

**`SaltGenerator`**

Defines the operation required by the application to generate a cryptographically secure salt. `MasterKeyDeriver` implements this port.

**`VaultService`**

Coordinates vault creation using `VaultStorage` and `SaltGenerator`, without depending on concrete infrastructure implementations.

Its current `createVault()` workflow is:

1. Check whether a vault already exists.
2. Reject creation if a vault is already present, preventing accidental replacement.
3. Request a new salt from `SaltGenerator`.
4. Reject a null salt.
5. Validate that the salt contains exactly 16 bytes.
6. Create a defensive copy of the salt.
7. Request creation of an empty vault through `VaultStorage`.
8. Convert storage `IOException` failures into `UncheckedIOException`, preserving the original cause.

This implements the application-level coordination for creating an empty vault. It does not yet implement the complete initialization and authentication workflow.

### Vault Creation and Unlocking Workflow

The intended complete vault workflow is:

1. Generate a random 16-byte salt when creating a new vault.
2. Obtain the user's master password.
3. Derive a 256-bit encryption key using `MasterKeyDeriver`.
4. Persist the salt and vault structure.
5. Persist a cryptographic password verifier so a later unlock attempt can be authenticated.
6. Encrypt credential information using `CredentialEncryptor`.
7. When opening an existing vault, read its stored salt and verifier.
8. Derive the master key again using the supplied password and the existing salt.
9. Verify the derived key against the stored verifier before unlocking the session.
10. Use the derived key to decrypt stored credentials.

**Important:** the same salt must be reused when unlocking an existing vault. Generating a new salt would produce a different derived key.

The complete authentication workflow is not yet implemented. In particular, `VaultSession` currently manages the session state and derived key, but does not independently verify whether the supplied master password is correct. PBKDF2 derives a key; by itself, it does not authenticate the password against an existing vault.

### Vault JSON Mapping

`VaultJsonMapper` converts vault and credential persistence objects into JSON and reconstructs them from JSON.

It receives a Jackson `ObjectMapper` through constructor-based dependency injection. This keeps JSON configuration outside the mapper and makes the component easier to test.

Its current responsibilities include:

- Serializing `VaultFile` objects through `toJson()`.
- Reconstructing vault objects through `fromJson()`.
- Serializing `CredentialData` through `credentialDataToJson()`.
- Reconstructing `CredentialData` through `credentialDataFromJson()`.
- Validating null and blank inputs.
- Converting serialization and deserialization errors into appropriate unchecked exceptions.
- Preserving the original exception as the cause when wrapping errors.
- Using Jackson's Base64 representation for binary `byte[]` data.

Jackson is configured with `JavaTimeModule` to support `LocalDateTime`.

### Local JSON File Persistence

`VaultFileStorage` separates file-system operations from JSON conversion. It receives a `Path` representing the destination and a `VaultJsonMapper`. It also implements the application-level `VaultStorage` port.

**`save(VaultFile)`**

- Validates the supplied vault.
- Converts the vault into JSON.
- Creates missing parent directories.
- Creates a temporary file in the destination directory.
- Writes the serialized JSON to the temporary file.
- Attempts to replace the destination using `ATOMIC_MOVE` and `REPLACE_EXISTING`.
- Falls back to a regular replacement if atomic moves are unsupported.
- Attempts to clean up the temporary file after success or failure.

**`load()`**

- Reads the configured JSON file using `Files.readString()`.
- Reconstructs the vault using `VaultJsonMapper.fromJson()`.
- Reports file-system failures through `IOException`.
- Delegates JSON validation and deserialization to the mapper.

**`exists()` and `createEmptyVault(byte[] salt)`**

- `exists()` checks whether the configured vault file exists.
- `createEmptyVault()` creates a version 1 `VaultFile` with the supplied salt and an empty credential list, then persists it through `save()`.

The temporary-file approach helps reduce the risk of leaving a partially written vault file. Atomic replacement is attempted when supported by the file system, but is not guaranteed on every platform.

### Encrypted Credential Repository

`EncryptedCredentialRepository` implements the domain `CredentialRepository` contract using the vault persistence and security components.

It receives these dependencies through constructor-based dependency injection:

- `VaultFileStorage`.
- `VaultJsonMapper`.
- `CredentialEncryptor`.
- `VaultSession`.

**`save(Credential)`**

The implemented workflow is:

1. Validate the credential.
2. Obtain the master key from the unlocked vault session.
3. Load the existing vault file.
4. Convert the domain credential into `CredentialData`.
5. Serialize the persistence representation into JSON.
6. Convert the JSON string into UTF-8 bytes.
7. Encrypt the bytes using `CredentialEncryptor`.
8. Create an `EncryptedCredentialData` record.
9. Replace an existing record with the same UUID, preserving its position; remove any additional historical entries with that UUID.
10. Append the record if its UUID is not already present.
11. Create an updated `VaultFile` and save it.

The temporary plaintext byte array used for encryption is overwritten in a `finally` block. This is a limited cleanup measure; it does not guarantee that all sensitive copies, including immutable Java `String` instances, are erased from memory.

**`findAll()`**

The implemented workflow is:

1. Verify that the vault session is unlocked.
2. Obtain the master encryption key.
3. Load the existing vault file.
4. Iterate over its encrypted credential records.
5. Decrypt each record using `CredentialEncryptor`.
6. Convert the decrypted bytes into a UTF-8 JSON string.
7. Reconstruct `CredentialData` using `VaultJsonMapper`.
8. Convert each persistence object into a domain `Credential`.
9. Return an unmodifiable list of reconstructed credentials.

The repository does not perform master password authentication itself. It relies on the key currently available through `VaultSession`.

The repository's tests cover saving and retrieving encrypted credentials, updating existing entries, preserving insertion order, preventing and cleaning up duplicate identifiers, rejecting saves while the vault is locked, and handling persistence failures.

### Cross-Platform Storage Considerations

The current `VaultFileStorage` implementation uses Java NIO `Path`, keeping the destination configurable rather than hardcoding an operating-system-specific location.

| Platform | Intended storage protection                                                  |
| -------- | ---------------------------------------------------------------------------- |
| Windows  | File permissions and Access Control Lists (ACLs).                            |
| Linux    | POSIX file and directory permissions where supported.                        |
| macOS    | POSIX permissions and applicable platform security mechanisms.               |
| Android  | Application-private storage and Android Keystore for protected key material. |
| iOS      | Application-private storage and Keychain for protected key material.         |

These protections are architectural goals, not implemented features. The current Java implementation does not yet configure POSIX permissions, Windows ACLs, Android Keystore or iOS Keychain.

Operating-system permissions will provide an additional protection layer, not a replacement for encryption.

## 🔒 Security and Encryption

The project implements three main security components.

### AES-256-GCM Encryption

`CredentialEncryptor` uses authenticated encryption to provide confidentiality and detect unauthorized modifications.

Current configuration:

- AES-256 with a 32-byte key.
- `AES/GCM/NoPadding` transformation.
- 96-bit (12-byte) random IV generated using `SecureRandom`.
- 128-bit authentication tag.
- A new IV for every encryption operation.
- Validation of AES key algorithm and length.
- Detection of modified encrypted data and incorrect keys.

The encrypted binary format is:

```text
[12-byte IV][Ciphertext + 128-bit Authentication Tag]
```

The IV is stored alongside the ciphertext because it is required for decryption. It does not need to be secret.

### PBKDF2-HMAC-SHA-256 Key Derivation

`MasterKeyDeriver` derives a 256-bit AES key from the master password.

Current configuration:

- `PBKDF2WithHmacSHA256`.
- 600,000 iterations.
- 16-byte random salts.
- 256-bit derived key.
- `PBEKeySpec`, `SecretKeyFactory` and `SecretKeySpec`.

It validates the password and salt inputs, clears the internal password copy held by `PBEKeySpec` and overwrites the temporary derived key byte array after creating the AES key.

**Salt management:**

- Generate a new salt when creating a vault.
- Store the salt in the vault file.
- Reuse the stored salt when unlocking that vault.

**Configuration note:** 600,000 iterations is the current project setting. It has not yet been benchmarked as the final configuration.

**Sensitive data:** the caller remains responsible for clearing the original master password `char[]` when it is no longer needed. Clearing temporary arrays does not guarantee that every internal copy has been erased.

### VaultSession

`VaultSession` manages the current security state of the vault and provides controlled access to the derived master key.

Implemented functionality:

- Receives a `MasterKeyDeriver` through constructor-based dependency injection.
- Starts in a locked state.
- Derives the master encryption key when `unlock()` is called.
- Uses the supplied vault salt for key derivation.
- Rejects null derived keys.
- Stores the derived key while the vault is unlocked.
- Provides access through `getMasterKey()`.
- Prevents access to the master key while the vault is locked.
- Clears its master key reference and returns to the locked state through `lock()`.
- Exposes the current state through `isUnlocked()`.

**Security considerations:**

- The master password is received as a `char[]`.
- The original password and salt arrays are not modified by the session.
- The caller remains responsible for clearing the original password array.
- Setting the master key reference to `null` does not guarantee that the key material has been physically erased from memory.
- The session does not persist the master password or derived key.
- The session does not yet verify the supplied password against existing vault data.

## 🧪 Testing

The project uses **JUnit 5** and follows the **Arrange-Act-Assert (AAA)** pattern:

1. **Arrange:** prepare the test data and objects.
2. **Act:** execute the behavior.
3. **Assert:** verify the expected result.

The implemented tests cover the following components:

| Test class                          | Main coverage                                                                                                                                    |
| ----------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------ |
| `CredentialTest`                    | Credential creation, metadata generation, validation and optional notes.                                                                         |
| `CreateCredentialServiceTest`       | Credential creation, repository interaction and invalid dependencies or inputs.                                                                  |
| `CredentialEncryptorTest`           | Encryption, decryption, IV generation, key validation and authentication failures.                                                               |
| `MasterKeyDeriverTest`              | Salt generation, password validation, key derivation and encryption integration.                                                                 |
| `InMemoryCredentialRepositoryTest`  | Saving, retrieval, insertion order, empty results and unmodifiable snapshots.                                                                    |
| `EncryptedCredentialDataTest`       | Identifier validation and defensive copying of encrypted data.                                                                                   |
| `VaultFileTest`                     | Format version, salt validation, defensive copying and credential collection handling.                                                           |
| `CredentialDataTest`                | Domain conversion, validation, JSON processing and credential restoration.                                                                       |
| `VaultJsonMapperTest`               | Vault and credential JSON serialization and deserialization.                                                                                     |
| `VaultFileStorageTest`              | File saving, replacement, cleanup, loading, existence checks, empty vault creation and error handling.                                           |
| `VaultSessionTest`                  | Locked and unlocked states, master key access and key derivation failures.                                                                       |
| `EncryptedCredentialRepositoryTest` | Encrypted saving and retrieval, UUID-based updates, insertion order, duplicate cleanup, locked-vault rejection and persistence failure handling. |
| `VaultServiceTest`                  | Dependency validation, vault creation, existing-vault rejection, salt validation, defensive copying and storage failure handling.                |

The tests use temporary directories where necessary to isolate file-system operations. Repository and service tests use fake dependencies and fictional data.

### Running the Tests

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
```

Run a specific test method:

```bash
mvn -Dtest=VaultServiceTest#shouldCreateVaultWhenVaultDoesNotExist test
mvn -Dtest=VaultServiceTest#shouldRejectGeneratedSaltWithInvalidLength test
```

### Compiling the Project

Compile the project without running tests:

```bash
mvn compile
```

Compile both production and test sources without executing tests:

```bash
mvn test-compile
```

The project targets Java 17.

## 📁 Project Structure

```text
password-manager/
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/passwordmanager/
│   │           ├── Main.java
│   │           ├── domain/
│   │           │   ├── model/
│   │           │   │   └── Credential.java
│   │           │   └── repository/
│   │           │       └── CredentialRepository.java
│   │           ├── application/
│   │           │   ├── port/
│   │           │   │   ├── SaltGenerator.java
│   │           │   │   └── VaultStorage.java
│   │           │   └── service/
│   │           │       ├── CreateCredentialService.java
│   │           │       └── VaultService.java
│   │           ├── infrastructure/
│   │           │   ├── persistence/
│   │           │   │   ├── CredentialData.java
│   │           │   │   ├── EncryptedCredentialData.java
│   │           │   │   ├── EncryptedCredentialRepository.java
│   │           │   │   ├── InMemoryCredentialRepository.java
│   │           │   │   ├── VaultFile.java
│   │           │   │   ├── VaultJsonMapper.java
│   │           │   │   └── VaultFileStorage.java
│   │           │   └── security/
│   │           │       ├── CredentialEncryptor.java
│   │           │       ├── MasterKeyDeriver.java
│   │           │       └── VaultSession.java
│   │           └── presentation/
│   │               └── console/
│   └── test/
│       └── java/
│           └── com/passwordmanager/
│               ├── domain/
│               ├── application/
│               │   └── service/
│               │       └── VaultServiceTest.java
│               └── infrastructure/
│
├── .gitignore
├── pom.xml
├── README.md
└── README.es.md
```

## 🛠️ Technologies

- **Java 17:** main development language.
- **Maven:** dependency management and project build.
- **Jackson Databind:** JSON serialization and deserialization.
- **Jackson Datatype JSR-310:** Java date and time support, including `LocalDateTime`.
- **JUnit 5:** unit and integration testing.
- **Java Cryptography Architecture (JCA):** Java cryptographic API.
- **AES-256-GCM:** authenticated encryption.
- **PBKDF2-HMAC-SHA-256:** password-based key derivation.
- **Git and GitHub:** version control and repository hosting.
- **IntelliJ IDEA:** integrated development environment.
- **Flutter and Dart:** planned multiplatform graphical interface.

## 📚 Documentation

The source code includes detailed JavaDoc in English, covering classes, methods, parameters, return values, exceptions and relevant implementation decisions.

Generate the API documentation with:

```bash
mvn clean javadoc:javadoc
```

## 🎯 Learning Objectives

This project provides practical experience with:

- Software architecture and separation of concerns.
- Clean Architecture and SOLID principles.
- Object-oriented design and dependency injection.
- Application ports and dependency inversion.
- Unit and integration testing with fakes.
- Secure programming and applied cryptography.
- Password-based key derivation.
- Authenticated encryption.
- JSON serialization and deserialization.
- Data persistence and defensive copying.
- Java NIO file-system operations.
- Temporary file handling and atomic replacement.
- Cross-platform architecture and platform-specific storage considerations.
- Git and GitHub workflows.
- Multiplatform development with Flutter and Dart.

## ⚠️ Security Notice

This project is intended for educational purposes and is still under development. Do not use it to store real passwords or sensitive information until the complete security workflow has been implemented, tested and independently reviewed.

---

**Project status:** In development 🚧
