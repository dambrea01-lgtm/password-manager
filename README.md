
# 🔐 Password Manager

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

A multiplatform application for securely managing credentials. The project starts as a Java-based command-line application and is being designed to evolve into a multiplatform graphical application using Flutter and Dart.

The long-term objective is to provide a consistent user experience across desktop and mobile platforms while keeping business logic, security and persistence independent of the user interface.

## 🚀 Features

<details>
<summary>✅ Completed features (61)</summary>

- [x] Initial Java project setup with Maven.
- [x] Git and GitHub repository configuration.
- [x] Basic command-line menu.
- [x] JavaDoc documentation.
- [x] Clean Architecture project structure.
- [x] `Credential` domain entity with validation.
- [x] Automatic UUID and creation timestamp generation.
- [x] Optional notes field.
- [x] Automatic trimming of service and username fields.
- [x] JUnit 5 configuration and parameterized tests.
- [x] `CredentialRepository` interface with `save()` and `findAll()`.
- [x] `CreateCredentialService` application service.
- [x] Constructor-based dependency injection.
- [x] Unit tests for `Credential` and `CreateCredentialService`.
- [x] Fake repository implementation for testing.
- [x] AES-256-GCM encryption and authenticated decryption.
- [x] Random IV generation using `SecureRandom`.
- [x] AES-256 key validation.
- [x] PBKDF2-HMAC-SHA-256 master key derivation.
- [x] Random salt generation and validation.
- [x] Unit and integration tests for the security components.
- [x] `InMemoryCredentialRepository` implementation and tests.
- [x] Jackson Databind dependency for JSON processing.
- [x] Jackson Datatype JSR-310 dependency for Java date and time support.
- [x] `EncryptedCredentialData` record with validation and defensive copying.
- [x] `VaultFile` record with format version, salt and encrypted credentials.
- [x] `VaultFile` validation and defensive copying.
- [x] Unit tests for `EncryptedCredentialData` and `VaultFile`.
- [x] `CredentialData` persistence model.
- [x] Conversion from `Credential` to `CredentialData` using `fromCredential()`.
- [x] Conversion from `CredentialData` to `Credential` using `toCredential()`.
- [x] Additional `Credential` constructor for restoring existing credentials while preserving their original UUID and creation timestamp.
- [x] Unit tests for `CredentialData`, including conversion, validation, JSON serialization and deserialization.
- [x] Complete restoration test from JSON to the domain `Credential` object.
- [x] `VaultJsonMapper` class with constructor-based dependency injection.
- [x] `VaultFile` JSON serialization using `toJson()`.
- [x] Null input validation during vault serialization.
- [x] Serialization error handling using `IllegalStateException`.
- [x] Automatic Base64 serialization of binary `byte[]` data by Jackson.
- [x] Unit tests for `VaultJsonMapper` serialization.
- [x] `VaultFile` JSON deserialization using `fromJson()`.
- [x] Null and blank JSON input validation during vault deserialization.
- [x] Deserialization error handling using `IllegalArgumentException`.
- [x] Vault data validation during JSON deserialization.
- [x] Unit tests for `VaultJsonMapper` deserialization.
- [x] `VaultFileStorage` class with constructor-based dependency injection.
- [x] Destination file path configuration using Java NIO `Path`.
- [x] Vault JSON file saving through `VaultFileStorage.save()`.
- [x] Automatic creation of missing parent directories.
- [x] Temporary file creation for safer vault file replacement.
- [x] Atomic file replacement attempt with a regular replacement fallback when atomic moves are unsupported.
- [x] Temporary file cleanup after successful and failed save operations.
- [x] Six unit tests for `VaultFileStorage.save()`.
- [x] Vault JSON file loading through `VaultFileStorage.load()`.
- [x] Five unit tests for `VaultFileStorage.load()`, covering successful loading, missing files, invalid JSON, empty vaults and multiple credentials.
- [x] `VaultSession` class for managing the vault's locked and unlocked states and retaining the derived master key.
- [x] Unit tests for `VaultSession`, covering initialization, unlocking, locking, key access, derivation failures, null derived keys and state consistency.

</details>

<details>
<summary>📋 Planned features (6)</summary>

- [ ] Integrate vault loading and encrypted persistence through `JsonCredentialRepository`.
- [ ] Integrate master password verification and vault unlocking with persistent vault data.
- [ ] Develop a secure password generator.
- [ ] Implement credential search and filtering.
- [ ] Develop a multiplatform graphical interface using Flutter and Dart.
- [ ] Add further security and credential management features.

</details>

## 🏗️ Project Architecture

The project follows **Clean Architecture**, separating responsibilities into four layers:

| Layer | Responsibility |
|---|---|
| Domain | Entities, business rules and repository interfaces. |
| Application | Use cases and application logic. |
| Infrastructure | Technical implementations, encryption and persistence. |
| Presentation | User interaction and graphical or command-line interfaces. |

Dependencies point inward: the domain layer does not depend on infrastructure or presentation details.

The architecture is being designed to keep business rules independent of the operating system and the user interface.

### Cross-Platform Architecture Strategy

The long-term goal is to support the following platforms:

- Windows.
- Linux.
- macOS.
- Android.
- iOS.

**Flutter and Dart are planned for the graphical interface on both desktop and mobile platforms.**

The intention is to maintain a shared user interface and a consistent application experience across these platforms, rather than developing separate interfaces for desktop and mobile.

The current implementation is a Java-based application. The integration between the Java application core and the future Flutter interface, particularly on mobile platforms, remains a future architectural decision.

**Important architectural principles:**

- Business rules must remain independent of operating-system-specific APIs.
- The domain layer must not depend on Flutter, Dart or platform-specific storage mechanisms.
- Infrastructure components should isolate technical details such as file access and storage permissions.
- Platform-specific functionality should be introduced behind suitable abstractions whenever necessary.
- The same security principles must apply across all supported platforms.
- The graphical interface should not contain business or cryptographic logic that belongs in the application core.

The intention is to avoid building a solution that only works on one operating system and later requires extensive modifications to support other platforms.

## 💾 Persistence Strategy

Persistence is being developed incrementally. The current implementations establish the repository contract, the data structures required for encrypted storage, JSON conversion and local file-system operations.

### In-Memory Repository

`InMemoryCredentialRepository` implements `CredentialRepository` using an internal `ArrayList`.

<details>
<summary>📦 In-memory repository characteristics</summary>

- `save()` adds a non-null credential to the collection.
- `findAll()` returns an unmodifiable snapshot using `List.copyOf()`.
- An empty repository returns an empty list, not `null`.
- Insertion order is preserved.
- The repository does not provide permanent storage.
- Data is lost when the application terminates.
- It is not thread-safe.

</details>

### Understanding the `save()` Flow

<details>
<summary>➕ Show the in-memory save() flow</summary>

1. `CreateCredentialService` creates a domain `Credential`.
2. The service calls `save()` through the `CredentialRepository` interface.
3. `InMemoryCredentialRepository` rejects a null credential.
4. The credential is added to its internal `ArrayList`.
5. The credential remains available through that repository instance while the application is running.

**Important:** this implementation stores objects only in memory. It does not encrypt them or write them to a permanent file.

</details>

### Understanding the `findAll()` Flow

<details>
<summary>📥 Show the findAll() flow</summary>

1. A component requests all stored credentials through `CredentialRepository.findAll()`.
2. The repository reads its internal collection.
3. `List.copyOf()` creates an unmodifiable snapshot.
4. The caller receives the snapshot and can iterate over its elements.
5. Later changes to the repository do not modify the previously returned list.

If no credentials exist, an empty list is returned.

**Important:** this is a shallow copy. The list structure is independent and unmodifiable, but the individual `Credential` objects are not cloned.

</details>

### Understanding the Vault Concept

A **vault** is the logical container that organizes the information needed to manage a collection of credentials securely.

The vault structure contains:

- `formatVersion`: identifies the storage format.
- `salt`: the cryptographic salt used for master key derivation.
- `credentials`: a collection of encrypted credential records.

The vault must never store the master password or the derived encryption key.

<details>
<summary>🗄️ Intended vault workflow</summary>

1. **Creation:** generate a random 16-byte salt for the new vault.
2. **Master password:** the user provides the password that protects the vault.
3. **Key derivation:** `MasterKeyDeriver` derives an AES-256 key using PBKDF2-HMAC-SHA-256 and the vault salt.
4. **Encryption:** `CredentialEncryptor` encrypts credential information.
5. **Storage:** the vault contains the salt and encrypted credential records.
6. **Unlocking:** the application reads the existing salt and derives the key again from the supplied master password.
7. **Decryption:** the derived key is used to decrypt the stored credentials.

The same salt must be reused when unlocking an existing vault. Generating a new salt would produce a different derived key.

</details>

### Encrypted Credential Storage Model

`EncryptedCredentialData` is a Java record representing one encrypted credential.

<details>
<summary>🔐 EncryptedCredentialData characteristics</summary>

- Stores the original credential UUID.
- Stores the encrypted data as a `byte[]`.
- The encrypted data includes the IV required for decryption.
- Rejects null identifiers and null encrypted data.
- Copies the encrypted array during construction.
- Returns a defensive copy through `encryptedData()`.
- Does not perform encryption itself; that responsibility belongs to `CredentialEncryptor`.

</details>

### Vault File Data Model

`VaultFile` represents the complete vault structure and is designed to be the root data model for JSON persistence.

<details>
<summary>🗄️ VaultFile characteristics</summary>

- Stores a positive format version.
- Stores a 16-byte cryptographic salt.
- Stores a list of `EncryptedCredentialData` records.
- Rejects null salts, invalid salt lengths, null lists and null elements.
- Copies the salt during construction and through the `salt()` accessor.
- Uses `List.copyOf()` to protect the credentials collection.
- Allows an empty credentials list for a new vault.
- Does not perform JSON or file operations itself.

</details>

### Credential Persistence Model

`CredentialData` is an intermediate representation between the domain model `Credential` and Jackson's JSON serialization process.

It contains the same six fields as `Credential`: UUID, service, username, password, notes and creation timestamp.

Its two conversion methods have complementary responsibilities:

- `fromCredential()`: copies the information from a domain credential into a `CredentialData` object.
- `toCredential()`: reconstructs a domain credential from the persistence representation.

The reconstructed credential uses the additional `Credential` constructor, preserving its original UUID and creation timestamp rather than generating new values.

**Security note:** `CredentialData` contains readable sensitive information. It is intended for temporary in-memory processing before encryption or after decryption. It must never be written directly to the vault file.

### Vault JSON Mapping

`VaultJsonMapper` is responsible for converting vault data objects into JSON and reconstructing them from JSON.

The class receives a Jackson `ObjectMapper` through constructor-based dependency injection. This keeps JSON configuration outside the mapper and makes the component easier to test.

<details>
<summary>📝 Current VaultJsonMapper functionality</summary>

**Implemented:**

- `toJson(VaultFile)`: converts a valid `VaultFile` into a JSON string.
- Rejects null vault objects using `IllegalArgumentException`.
- Converts Jackson serialization errors into `IllegalStateException`.
- Uses Jackson's default Base64 representation for Java `byte[]` fields.
- `fromJson(String)`: reconstructs a `VaultFile` from a JSON string.
- Rejects null and blank JSON input using `IllegalArgumentException`.
- Converts Jackson deserialization errors into `IllegalArgumentException`, preserving the original exception as the cause.
- Relies on `VaultFile` validation to reject invalid format versions, invalid salt lengths and invalid credential collections.

**Tests implemented:**

- Successful serialization of a valid vault.
- Rejection of a null vault.
- Verification of Base64 encoding for binary data.
- Successful deserialization of a valid vault.
- Rejection of null JSON input.
- Rejection of blank JSON input.
- Rejection of malformed JSON.
- Rejection of invalid vault format versions.
- Rejection of invalid salt lengths.
- Rejection of null credential entries.

</details>

### Local JSON File Persistence

File-based persistence is implemented in a separate component to keep JSON conversion and file-system operations independent.

Jackson Databind and Jackson Datatype JSR-310 are used for JSON processing and Java date and time support.

#### VaultFileStorage

`VaultFileStorage` is responsible for saving and loading the encrypted vault representation from a local JSON file.

It receives two dependencies through its constructor:

- `Path`: represents the destination file-system location.
- `VaultJsonMapper`: converts between the `VaultFile` object and JSON.

<details>
<summary>💾 Current VaultFileStorage functionality</summary>

**Implemented:**

- Constructor-based dependency injection for the destination `Path` and `VaultJsonMapper`.
- Validation that both constructor dependencies are not null.
- `save(VaultFile)`: serializes and saves the vault JSON to the configured destination.
- Rejects a null `VaultFile` using `IllegalArgumentException`.
- Automatically creates missing parent directories using `Files.createDirectories()`.
- Creates a temporary file in the destination directory before replacing the vault file.
- Writes the serialized JSON to the temporary file.
- Attempts to replace the destination using `StandardCopyOption.ATOMIC_MOVE` and `StandardCopyOption.REPLACE_EXISTING`.
- Falls back to a regular replacement operation when atomic moves are not supported.
- Attempts to delete the temporary file in a `finally` block, whether saving succeeds or fails.
- `load()`: reads the JSON file from the configured path using `Files.readString()`.
- Converts the JSON content into a `VaultFile` through `VaultJsonMapper.fromJson()`.
- Reports file-system failures through `IOException`.
- Invalid JSON is rejected by the JSON mapper with `IllegalArgumentException`.

**Tests implemented:**

- `shouldSaveVaultFileToDisk`: verifies that the JSON file is created and contains the expected content.
- `shouldRejectNullVaultFileWhenSaving`: verifies null input validation and confirms that no destination file is created.
- `shouldCreateVaultFileWhenParentDirectoryDoesNotExist`: verifies automatic creation of missing parent directories.
- `shouldReplaceExistingVaultFileWhenSavingNewVault`: verifies that a new vault replaces the previous file content.
- `shouldDeleteTemporaryFileWhenSavingFails`: verifies that temporary files are cleaned up after a failed save operation.
- `shouldNotLeaveTemporaryFilesAfterSuccessfulSave`: verifies that no temporary files remain after a successful save.
- `shouldLoadVaultFileFromDisk`: verifies that a saved vault can be loaded and reconstructed.
- `shouldThrowIOExceptionWhenLoadingNonExistentVaultFile`: verifies the behavior when the destination file does not exist.
- `shouldThrowIllegalArgumentExceptionWhenLoadingInvalidJson`: verifies that invalid JSON is rejected.
- `shouldLoadVaultFileWithEmptyCredentials`: verifies that a vault with no credentials can be loaded.
- `shouldLoadVaultFileWithMultipleCredentials`: verifies that a vault containing multiple encrypted credential records can be loaded.

</details>

### Cross-Platform Storage and Security

The storage architecture must take into account the differences between desktop and mobile operating systems.

The current `VaultFileStorage` implementation receives its destination through a Java NIO `Path`. This keeps the file location configurable and avoids hardcoding a specific operating-system directory.

However, file-system permissions and secure storage mechanisms differ between platforms.

**Planned platform considerations:**

| Platform | Intended storage protection |
|---|---|
| Windows | Windows file permissions and Access Control Lists (ACLs). |
| Linux | POSIX file and directory permissions where supported. |
| macOS | POSIX permissions and applicable platform security mechanisms. |
| Android | Application-private storage and Android Keystore for protected key material. |
| iOS | Application-private storage and Keychain for protected key material. |

**Architectural decisions:**

1. `VaultFileStorage` should remain independent of platform-specific security APIs.
2. A future abstraction may be introduced to handle storage protection separately from file reading and writing.
3. Platform-specific implementations should be isolated in the infrastructure layer.
4. The application should use private application storage whenever the platform provides it.
5. Operating-system permissions are an additional security layer, not a replacement for encryption.
6. AES-256-GCM remains responsible for protecting the confidentiality and integrity of encrypted credential data.

**Important implementation status:**

These platform-specific storage protections are architectural goals, not implemented features. The current Java file-storage component does not yet configure POSIX permissions, Windows ACLs, Android Keystore or iOS Keychain.

The integration between the Java application core and Flutter, particularly for mobile platforms, must also be evaluated before selecting the final platform-specific storage implementations.

**Still planned:**

- `JsonCredentialRepository`: implement the `CredentialRepository` contract using encrypted local JSON persistence.
- Integrate vault loading and saving with the credential repository.
- Introduce platform-aware storage protection when the cross-platform integration is designed.

#### Intended JSON Structure

The intended JSON structure is:

```json
{
  "formatVersion": 1,
  "salt": "BASE64_ENCODED_SALT",
  "credentials": [
    {
      "id": "CREDENTIAL_UUID",
      "encryptedData": "BASE64_ENCODED_ENCRYPTED_DATA"
    }
  ]
}
```

The credential's service, username, password, notes and creation timestamp will be serialized into a temporary representation, converted to bytes and encrypted before storage.

The encrypted binary format is:

```text
[12-byte IV][Ciphertext + 128-bit Authentication Tag]
```

Base64 allows binary data to be represented safely in JSON. It does not provide encryption; confidentiality is provided by AES-256-GCM.

**Current status:** the data models, credential conversion operations, `VaultJsonMapper.toJson()`, `VaultJsonMapper.fromJson()`, both `VaultFileStorage.save()` and `VaultFileStorage.load()`, and the `VaultSession` state-management component are implemented and tested. Integration with a persistent credential repository and the complete authentication workflow are still pending.

## 🔒 Security and Encryption

The project implements three complementary security components.

<details>
<summary>🔐 AES-256-GCM Encryption</summary>

`CredentialEncryptor` uses authenticated encryption to provide confidentiality and detect unauthorized modifications.

- AES-256 with a 32-byte key.
- `AES/GCM/NoPadding` transformation.
- 96-bit (12-byte) random IV generated with `SecureRandom`.
- 128-bit authentication tag.
- A new IV for every encryption operation.
- Rejects keys that are not AES-256.
- Detects modified encrypted data and incorrect keys.

Encrypted data format:

```text
[12-byte IV][Ciphertext + 128-bit Authentication Tag]
```

</details>

<details>
<summary>🔑 PBKDF2-HMAC-SHA-256 Key Derivation</summary>

`MasterKeyDeriver` derives a 256-bit AES key from a master password.

- Uses `PBKDF2WithHmacSHA256`.
- Uses 600,000 iterations.
- Generates 16-byte random salts.
- Rejects null, empty and whitespace-only passwords.
- Validates that salts contain exactly 16 bytes.
- Uses `PBEKeySpec`, `SecretKeyFactory` and `SecretKeySpec`.
- Clears the internal password copy held by `PBEKeySpec`.
- Overwrites the temporary derived key byte array after creating the AES key.

**Salt management:** generate a new salt when creating a vault and reuse its stored salt when unlocking that same vault.

**Configuration note:** 600,000 iterations is the current project setting. It has not yet been benchmarked as the final configuration.

**Sensitive data:** the caller remains responsible for clearing the original master password `char[]` when it is no longer needed. Clearing temporary arrays does not guarantee that every internal copy has been erased.

</details>

<details>
<summary>🔐 VaultSession</summary>

`VaultSession` manages the current security state of the vault and provides controlled access to the derived master key.

**Implemented functionality:**

- Receives a `MasterKeyDeriver` through constructor-based dependency injection.
- Starts in a locked state.
- Derives the master encryption key when `unlock()` is called.
- Uses the existing vault salt to derive the key.
- Rejects a null derived key.
- Stores the derived key while the vault is unlocked.
- Provides access to the master key through `getMasterKey()`.
- Prevents access to the master key while the vault is locked.
- Clears its master key reference and returns to the locked state through `lock()`.
- Exposes the current state through `isUnlocked()`.

**Security considerations:**

- The master password is received as a `char[]`.
- The original password and salt arrays are not modified by `VaultSession`.
- The caller remains responsible for clearing the original password array.
- Setting the master key reference to `null` does not guarantee that the key material has been physically erased from memory.
- The session does not persist the master password or the derived key.

**Current scope:**

`VaultSession` manages the in-memory unlocking state and derived key. Integration with persistent vault loading, credential decryption and effective master password verification remains part of the future application workflow.

</details>

## 🧪 Testing

The project uses **JUnit 5** and follows the **Arrange-Act-Assert (AAA)** pattern:

1. **Arrange:** prepare the test data and objects.
2. **Act:** execute the behavior.
3. **Assert:** verify the expected result.

<details>
<summary>🧪 CredentialTest and CreateCredentialServiceTest</summary>

- Valid credential creation and automatic metadata generation.
- Required field validation and optional notes.
- Credential creation and repository interaction.
- Rejection of invalid inputs and null repositories.

</details>

<details>
<summary>🧪 CredentialEncryptorTest</summary>

- Successful encryption and decryption.
- Random IV generation.
- Null input and invalid key rejection.
- AES-128 and AES-192 key rejection.
- Detection of modified encrypted data and incorrect keys.

</details>

<details>
<summary>🧪 MasterKeyDeriverTest</summary>

- Salt generation and validation.
- Password validation.
- Key length and deterministic derivation.
- Different salts producing different derived keys.
- Integration with `CredentialEncryptor`.
- Preservation of the caller's original password array.

</details>

<details>
<summary>🧪 VaultSessionTest</summary>

The `VaultSessionTest` class contains **13 tests** covering vault session state management and master key handling.

**Initialization and dependency validation:**

- Verifies that a new session starts in the locked state.
- Verifies that a null `MasterKeyDeriver` dependency is rejected.

**Unlocking and master key access:**

- Verifies that unlocking stores the derived master key.
- Verifies that the supplied master password and salt are passed to `MasterKeyDeriver`.
- Verifies that master key access is rejected while the vault is locked.
- Verifies that the vault can be unlocked again after being locked.

**Locking behavior:**

- Verifies that locking prevents further master key access.
- Verifies that locking an already locked vault preserves the locked state.

**Error handling and state consistency:**

- Verifies that the vault remains locked when key derivation fails.
- Verifies that an existing master key is preserved when a subsequent unlocking attempt fails.
- Verifies that the vault remains locked when key derivation returns null.
- Verifies that repeated locking and unlocking operations maintain a consistent state.

**Input preservation:**

- Verifies that the original master password and salt arrays are not modified during unlocking.

</details>

<details>
<summary>🧪 InMemoryCredentialRepositoryTest</summary>

- Empty repository behavior.
- Saving one or multiple credentials.
- Insertion order preservation.
- Null credential rejection.
- Unmodifiable snapshots and independent list structure.

</details>

<details>
<summary>🧪 EncryptedCredentialDataTest and VaultFileTest</summary>

- Validation of identifiers, encrypted data, format versions and salts.
- Defensive copying of mutable byte arrays.
- Unmodifiable credentials collection.
- Support for an empty vault.

</details>

<details>
<summary>🧪 CredentialDataTest</summary>

The `CredentialDataTest` class verifies conversion, validation and JSON processing.

**Conversion tests:**

- Copies all six fields when converting from `Credential` to `CredentialData`.
- Restores all six fields when converting from `CredentialData` to `Credential`.
- Rejects a null `Credential` during `fromCredential()`.

**Validation tests:**

- Rejects a null UUID when converting to a domain credential.
- Rejects a null creation timestamp.
- Rejects null and blank service values.
- Rejects null and blank username values.
- Rejects null and blank password values.

**JSON processing tests:**

- Serializes `CredentialData` into JSON.
- Deserializes JSON into `CredentialData`.
- Restores a domain `Credential` from JSON while preserving all six fields.

Jackson is configured with `JavaTimeModule` to support `LocalDateTime`. The `WRITE_DATES_AS_TIMESTAMPS` serialization feature is disabled to use the ISO-8601 string representation for date and time values.

</details>

<details>
<summary>🧪 VaultJsonMapperTest</summary>

The `VaultJsonMapperTest` class contains **10 tests** covering JSON serialization and deserialization.

**Serialization tests:**

- Successfully serializes a valid `VaultFile` into JSON.
- Rejects null vault input.
- Verifies that Jackson represents binary `byte[]` data using Base64 encoding.

**Deserialization tests:**

- Successfully deserializes a valid JSON string into a `VaultFile`.
- Rejects null JSON input.
- Rejects blank JSON input.
- Rejects malformed JSON.
- Rejects invalid vault format versions.
- Rejects invalid salt lengths.
- Rejects null credential entries.

</details>

<details>
<summary>🧪 VaultFileStorageTest</summary>

The `VaultFileStorageTest` class currently contains **11 tests** covering both `save()` and `load()` operations.

**Save tests:**

- Verifies that a vault JSON file is created and contains the expected serialized content.
- Verifies that null vault input is rejected.
- Verifies that missing parent directories are created automatically.
- Verifies that an existing vault file is replaced with the new content.
- Verifies that temporary files are cleaned up when saving fails.
- Verifies that temporary files do not remain after a successful save.

**Load tests:**

- Verifies that a vault file is read and reconstructed successfully.
- Verifies that loading a non-existent file throws `IOException`.
- Verifies that invalid JSON is rejected.
- Verifies that a vault with an empty credentials list can be loaded.
- Verifies that a vault containing multiple encrypted credential records can be loaded.

The tests use JUnit 5's `@TempDir` annotation to isolate file-system operations inside temporary directories.

</details>

### Running the Tests

Run all tests:

```bash
mvn clean test
```

Run a specific test class:

```bash
mvn -Dtest=CredentialTest test
mvn -Dtest=CreateCredentialServiceTest test
mvn -Dtest=CredentialEncryptorTest test
mvn -Dtest=MasterKeyDeriverTest test
mvn -Dtest=VaultSessionTest test
mvn -Dtest=InMemoryCredentialRepositoryTest test
mvn -Dtest=EncryptedCredentialDataTest test
mvn -Dtest=VaultFileTest test
mvn -Dtest=CredentialDataTest test
mvn -Dtest=VaultJsonMapperTest test
mvn -Dtest=VaultFileStorageTest test
```

Run a specific `VaultSession` test:

```bash
mvn -Dtest=VaultSessionTest#shouldRemainLockedWhenKeyDerivationReturnsNull test
```

Run a specific `VaultFileStorage` test:

```bash
mvn -Dtest=VaultFileStorageTest#shouldLoadVaultFileFromDisk test
```

### Compiling the Project

```bash
mvn clean compile
```

The project targets Java 17.

## 📁 Project Structure

<details>
<summary>📂 Show directory structure</summary>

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
│   │           │   └── service/
│   │           │       └── CreateCredentialService.java
│   │           ├── infrastructure/
│   │           │   ├── persistence/
│   │           │   │   ├── CredentialData.java
│   │           │   │   ├── EncryptedCredentialData.java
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
│               ├── domain/model/
│               │   └── CredentialTest.java
│               ├── application/service/
│               │   └── CreateCredentialServiceTest.java
│               └── infrastructure/
│                   ├── persistence/
│                   │   ├── CredentialDataTest.java
│                   │   ├── EncryptedCredentialDataTest.java
│                   │   ├── InMemoryCredentialRepositoryTest.java
│                   │   ├── VaultFileTest.java
│                   │   ├── VaultJsonMapperTest.java
│                   │   └── VaultFileStorageTest.java
│                   └── security/
│                       ├── CredentialEncryptorTest.java
│                       ├── MasterKeyDeriverTest.java
│                       └── VaultSessionTest.java
│
├── .gitignore
├── pom.xml
├── README.md
└── README.es.md
```

</details>

## 🛠️ Technologies

<details>
<summary>🧰 Technologies and tools used</summary>

- **Java 17:** main development language.
- **Maven:** dependency management and project build.
- **Jackson Databind:** JSON serialization and deserialization.
- **Jackson Datatype JSR-310:** Jackson support for Java date and time API types, including `LocalDateTime`.
- **JUnit 5:** unit testing framework.
- **Java Cryptography Architecture (JCA):** Java cryptographic API.
- **PBKDF2-HMAC-SHA-256:** password-based key derivation.
- **AES-256-GCM:** authenticated encryption.
- **Git and GitHub:** version control and repository hosting.
- **IntelliJ IDEA:** integrated development environment.
- **Flutter and Dart:** planned multiplatform graphical interface for desktop and mobile.

</details>

## 📚 Documentation

The source code includes detailed JavaDoc in English, covering classes, methods, parameters, return values, exceptions and relevant implementation decisions.

Private members are included in the generated JavaDoc.

Generate the documentation with:

```bash
mvn clean javadoc:javadoc
```

Output:

```text
target/reports/apidocs/index.html
```

## 🎯 Learning Objectives

<details>
<summary>📖 Concepts and skills developed</summary>

- Software architecture and separation of concerns.
- SOLID principles and object-oriented design.
- Constructor-based dependency injection.
- Unit and parameterized testing.
- Secure programming and applied cryptography.
- Password-based key derivation.
- JSON serialization and deserialization.
- Data persistence and defensive copying.
- Java NIO file-system operations.
- Temporary file handling and atomic move operations.
- Cross-platform architecture and platform-specific storage considerations.
- Git and GitHub workflows.
- Multiplatform development with Flutter and Dart.

</details>

## ⚠️ Security Notice

This project is intended for educational purposes. Do not use it to store real passwords or sensitive information until all necessary security measures have been implemented, tested and reviewed.

---

**Project status:** In development 🚧
