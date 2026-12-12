
# 🔐 Password Manager

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

A multiplatform application for securely managing credentials. The project starts as a Java-based command-line application and will evolve into a multiplatform graphical interface using Flutter and Dart.

## 🚀 Features

<details>
<summary>✅ Completed features (37)</summary>

- [x] Initial Java project setup with Maven.
- [x] Git and GitHub repository configuration.
- [x] Basic command-line menu.
- [x] JavaDoc documentation.
- [x] Clean Architecture project structure.
- [x] `Credential` entity with validation.
- [x] Automatic UUID generation.
- [x] Automatic creation timestamp.
- [x] Optional notes field.
- [x] Automatic trimming of service and username fields.
- [x] JUnit 5 configuration.
- [x] Parameterized tests for required field validation.
- [x] `CredentialRepository` interface.
- [x] `CredentialRepository.findAll()` operation.
- [x] `CreateCredentialService` application service.
- [x] Constructor-based dependency injection.
- [x] Unit tests for the `Credential` entity.
- [x] Unit tests for `CreateCredentialService`.
- [x] Fake Repository implementation for testing.
- [x] Dependency and input validation before saving credentials.
- [x] AES-GCM encryption implementation.
- [x] Random IV generation using `SecureRandom`.
- [x] AES-GCM decryption with authentication verification.
- [x] AES-256 key validation, rejecting keys with other sizes.
- [x] PBKDF2-HMAC-SHA-256 master key derivation implementation.
- [x] Unit tests for `CredentialEncryptor`.
- [x] Unit tests for PBKDF2 key derivation and salt generation.
- [x] Master password and salt validation tests.
- [x] Integration tests between `MasterKeyDeriver` and `CredentialEncryptor`.
- [x] `InMemoryCredentialRepository` implementation.
- [x] Unit tests for `InMemoryCredentialRepository`.
- [x] Jackson Databind dependency added for JSON processing.
- [x] `EncryptedCredentialData` storage model with defensive copying of encrypted data.
- [x] `VaultFile` data model with format version, salt and encrypted credentials.
- [x] `VaultFile` validation and defensive copying of its salt and credentials collection.
- [x] Unit tests for `EncryptedCredentialData`, covering validation and defensive copying.
- [x] Unit tests for `VaultFile`, covering validation, defensive copying and immutable credentials collection.

</details>

<details>
<summary>📋 Planned features (6)</summary>

- [ ] Implement local persistence of encrypted credentials using JSON.
- [ ] Implement master password authentication.
- [ ] Develop a secure password generator.
- [ ] Implement credential search and filtering.
- [ ] Develop a multiplatform graphical interface using Flutter and Dart.
- [ ] Add further security and credential management features.

</details>

## 🏗️ Project Architecture

The project follows **Clean Architecture** principles, separating responsibilities into different layers to improve maintainability, testability and future development.

| Layer | Responsibility |
|---|---|
| Domain | Entities, business rules and repository interfaces. |
| Application | Use cases and application logic. |
| Infrastructure | Technical implementations, encryption and persistence. |
| Presentation | User interaction and command-line interface. |

### Dependency Direction

Dependencies should point inward towards the core of the architecture. Outer layers may depend on inner abstractions, but the domain layer must not depend on infrastructure or presentation details.

## 💾 Persistence Strategy

The persistence implementation is being developed incrementally to keep the architecture testable and easy to understand.

### In-Memory Repository

The first concrete repository implementation is `InMemoryCredentialRepository`, located in the infrastructure persistence package.

Its purpose is to provide a simple repository implementation that stores credentials in memory while the application is running.

**Current implementation characteristics:**

<details>
<summary>📦 In-memory repository characteristics</summary>

- Implements the `CredentialRepository` interface.
- Uses an `ArrayList` to store credentials in memory.
- Implements `save()` to add credentials to the internal collection.
- Rejects null credentials using `Objects.requireNonNull()`.
- Implements `findAll()` to retrieve all stored credentials.
- Returns an unmodifiable snapshot of the collection using `List.copyOf()`.
- Returns an empty list when no credentials are stored.
- Preserves insertion order.
- Does not provide permanent storage.
- Stored data is lost when the application terminates.
- Is not thread-safe and is intended for the current single-threaded application workflow.

</details>

**Important implementation detail:**

`List.copyOf()` prevents callers from adding or removing elements through the returned list. However, it creates a shallow copy: the individual `Credential` objects are not cloned.

### Encrypted Credential Storage Model

The first storage model introduced for the JSON persistence implementation is `EncryptedCredentialData`, located in the infrastructure persistence package.

Its responsibility is to represent an individual credential in encrypted form, separating the persistence structure from the domain model.

**Current implementation characteristics:**

<details>
<summary>🔐 Encrypted credential storage model</summary>

- Uses a Java record to represent an encrypted credential.
- Stores the original credential UUID as an identifier.
- Stores the encrypted credential data as a byte array.
- Includes the Initialization Vector (IV) as part of the encrypted data.
- Rejects null credential identifiers.
- Rejects null encrypted data.
- Creates a defensive copy of the encrypted data during construction.
- Returns a defensive copy through the `encryptedData()` accessor.
- Does not perform encryption or decryption itself.
- Delegates cryptographic operations to `CredentialEncryptor`.

</details>

This model keeps the persistence representation separate from the domain entity `Credential`.

The defensive copying mechanism is particularly important because Java arrays are mutable. Although records have final component fields, the contents of an array can still be modified. Copying the array during construction and when returning it prevents external code from directly modifying the internal encrypted data.

### Vault File Data Model

`VaultFile` represents the overall structure of a password vault. It is located in the infrastructure persistence package and is designed to serve as the root data model for the JSON storage implementation.

It brings together the vault format version, the cryptographic salt and the collection of encrypted credentials.

**Current implementation characteristics:**

<details>
<summary>🗄️ Vault file data model</summary>

- Uses a Java record to represent the vault structure.
- Stores the vault format version as an integer.
- Stores the cryptographic salt as a byte array.
- Stores encrypted credentials as a list of `EncryptedCredentialData` objects.
- Rejects format versions that are not positive.
- Rejects null salts.
- Requires the salt to contain exactly 16 bytes, matching `MasterKeyDeriver`.
- Creates a defensive copy of the salt during construction.
- Returns a defensive copy through the `salt()` accessor.
- Uses `List.copyOf()` to create an unmodifiable copy of the credentials collection.
- Rejects null credential lists and null elements.
- Allows an empty credentials list, supporting newly created vaults.
- Does not perform JSON serialization or file operations itself.

</details>

The defensive copying of the salt is important because Java arrays are mutable. The constructor protects the internal array from modifications to the original input, while the overridden `salt()` accessor prevents callers from modifying the internal array through the returned reference.

The credentials collection is also protected using `List.copyOf()`, which prevents external code from adding or removing elements through the original or returned list.

The `EncryptedCredentialData` elements provide their own defensive copying for encrypted byte arrays.

### Local File Persistence

The next stage will introduce local file persistence using JSON as the storage format.

The goal is to store encrypted credential data so that it remains available after the application terminates.

**Jackson Databind** has been added as a Maven dependency to support JSON serialization and deserialization. The project has successfully compiled after adding this dependency.

#### Planned JSON structure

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

**Planned structure fields:**

- `formatVersion`: identifies the storage format version and allows future format changes.
- `salt`: contains the Base64-encoded salt required to derive the master key when unlocking the vault.
- `credentials`: contains the encrypted credential records.
- `id`: identifies each credential using its UUID.
- `encryptedData`: contains the encrypted credential information, encoded in Base64 for JSON storage.

The complete credential information, including service, username, password and notes, is intended to be encrypted before storage. The UUID is retained as an identifier outside the encrypted data.

The encrypted binary data will preserve the format already implemented by `CredentialEncryptor`:

```text
[12-byte IV][Ciphertext + 128-bit Authentication Tag]
```

The IV is included with the encrypted data because it is required for decryption and does not need to be secret.

#### Planned JSON repository

The planned implementation is `JsonCredentialRepository`, which will be located in the infrastructure persistence package.

It will implement the existing `CredentialRepository` interface, allowing application services to use the JSON implementation without depending on its technical details.

Its constructor is planned to receive five parameters:

| Parameter | Type | Responsibility |
|---|---|---|
| `filePath` | `Path` | Identifies the location of the JSON vault file. |
| `encryptionKey` | `SecretKey` | Provides the previously derived AES-256 key. |
| `salt` | `byte[]` | Preserves the salt associated with the vault. |
| `credentialEncryptor` | `CredentialEncryptor` | Performs credential encryption and decryption. |
| `objectMapper` | `ObjectMapper` | Handles JSON serialization and deserialization. |

The repository will receive an already-derived encryption key. Master password handling and key derivation will remain outside the repository.

The salt will also be supplied by the component responsible for opening or creating the vault. This is important because an existing vault must be read before deriving its key: its stored salt must be reused to derive the correct AES key.

#### New vault and existing vault behavior

The planned repository behavior is:

- If the JSON file does not exist, a new vault will be initialized with the supplied salt and an empty credentials collection.
- If the file already exists, its stored information will be loaded.
- Existing vault data must not be overwritten with a newly generated salt.
- The same salt must be retained when updating an existing vault.
- A missing file will be treated as a new vault, while malformed or invalid existing data must produce an error rather than silently returning an empty collection.

A new salt will be generated by the vault creation workflow, not by the repository every time a credential is saved or retrieved.

#### Planned `save()` operation

The repository will implement the `save(Credential credential)` operation defined by `CredentialRepository`.

Its planned workflow is:

1. Validate the incoming credential.
2. Convert the credential information into a byte representation.
3. Encrypt that information using `CredentialEncryptor` and the supplied AES-256 key.
4. Create an `EncryptedCredentialData` instance using the original credential UUID and encrypted bytes.
5. Preserve all previously stored encrypted credentials.
6. Add the new encrypted record to the collection.
7. Create an updated `VaultFile`, retaining the original format version and salt.
8. Serialize the complete vault using Jackson.
9. Write the updated JSON file.

The implementation is intended to use a temporary file before replacing the existing vault file. This reduces the risk of leaving the original file partially written if an error occurs during an update. The exact replacement guarantees will depend on filesystem support.

#### Planned `findAll()` operation

The repository will implement the `findAll()` operation defined by `CredentialRepository`.

Its planned workflow is:

1. Check whether the vault file exists.
2. Return an empty list if no vault file exists yet.
3. Read the JSON file using Jackson.
4. Reconstruct the `VaultFile` object.
5. Retrieve its encrypted credential records.
6. Decrypt each credential using `CredentialEncryptor` and the supplied key.
7. Reconstruct the original `Credential` objects.
8. Return the resulting list.

An existing file that is empty, corrupted or contains invalid data must not be silently treated as an empty vault. Appropriate errors will be reported instead.

#### Reconstructing domain credentials

The current `Credential` constructor automatically generates a UUID and creation timestamp.

However, retrieving an existing credential requires preserving its original UUID and `createdAt` value.

Therefore, the domain model will need a suitable reconstruction mechanism that accepts the original identifier and timestamp while retaining the existing validation rules.

This mechanism must not generate a new identity or creation date when restoring previously stored credentials.

#### Separation of responsibilities

The planned responsibilities are:

| Component | Responsibility |
|---|---|
| `MasterKeyDeriver` | Derives the AES-256 key from the master password and vault salt. |
| `CredentialEncryptor` | Encrypts and decrypts credential data. |
| `EncryptedCredentialData` | Represents an individual encrypted credential. |
| `VaultFile` | Represents the complete vault data structure. |
| `ObjectMapper` | Serializes and deserializes JSON. |
| `JsonCredentialRepository` | Implements credential storage and retrieval. |
| Vault initialization workflow | Creates a new salt or reads an existing vault salt before key derivation. |

The master password and derived AES key must never be stored in the JSON file.

**Implementation status:** Jackson is already included as a dependency, and the persistence data models have been implemented and tested. However, `JsonCredentialRepository`, JSON file operations, credential reconstruction and complete local persistence are still planned and have not yet been implemented.

## 🔒 Security and Encryption

The project implements two complementary cryptographic components: authenticated encryption using AES-256-GCM and master key derivation using PBKDF2-HMAC-SHA-256.

<details>
<summary>🔐 AES-256-GCM Encryption and Decryption</summary>

The project uses **AES-256-GCM** as its authenticated encryption algorithm.

Current implementation characteristics:

- AES-256 as the symmetric encryption algorithm, requiring a 256-bit (32-byte) secret key.
- AES keys that do not contain exactly 32 bytes are rejected.
- GCM mode to provide confidentiality, integrity and authenticity.
- `AES/GCM/NoPadding` transformation.
- 96-bit (12-byte) Initialization Vector (IV).
- 128-bit authentication tag.
- A new random IV generated using `SecureRandom` for every encryption operation.
- The IV is stored alongside the ciphertext because it does not need to remain secret.
- AES-GCM authentication verification during decryption.
- Unauthorized modifications to encrypted data are detected.
- Decryption with an incorrect AES key is rejected.
- AES-128 and AES-192 keys are rejected during both encryption and decryption.

The encrypted data format is:

```text
[12-byte IV][Ciphertext + 128-bit Authentication Tag]
```

The `CredentialEncryptor` component is responsible for encryption and decryption operations.

</details>

<details>
<summary>🔑 Master Key Derivation with PBKDF2</summary>

The `MasterKeyDeriver` component derives AES-256 secret keys from a master password using **PBKDF2 with HMAC-SHA-256**.

Current implementation characteristics:

- Generates cryptographically secure random salts containing 16 bytes (128 bits) using `SecureRandom`.
- Validates master passwords, rejecting null, empty and whitespace-only values.
- Validates salts, requiring exactly 16 bytes.
- Uses `PBKDF2WithHmacSHA256` as the key derivation algorithm.
- Uses an iteration count of 600,000.
- Derives a 256-bit (32-byte) key compatible with `CredentialEncryptor`.
- Uses `PBEKeySpec` to provide the password, salt, iteration count and requested key length to the derivation algorithm.
- Uses `SecretKeyFactory` to perform the PBKDF2 derivation.
- Uses `SecretKeySpec` to represent the derived bytes as an AES secret key.
- Clears the internal password copy held by `PBEKeySpec` after the derivation attempt.
- Overwrites the temporary derived key byte array after creating the AES secret key.
- Converts cryptographic failures into `IllegalStateException`, preserving the original exception as the cause.

### Salt Management

The salt is not secret and can be stored alongside the encrypted vault data or its metadata.

- A new random salt is generated when creating a new vault.
- The previously stored salt must be reused when unlocking the same vault.
- A new salt should be generated when creating a different vault or intentionally establishing a new key derivation context.
- Generating a new salt for every unlock attempt would produce a different derived key and prevent decryption of the existing data.

### Iteration Count

The current iteration count is set to 600,000 as an initial configuration value. It has not yet been benchmarked or established as the final project setting. Its suitability must be reviewed against current security guidance and measured on the target environment.

### Sensitive Data Handling

The caller remains responsible for clearing the original master password `char[]` when it is no longer required.

Clearing temporary arrays reduces exposure of sensitive data in memory, but does not guarantee that every internal copy has been erased.

Master password authentication and local persistence of encrypted credentials have not yet been implemented.

Overall security will also depend on key management and the protection of local data.

</details>

## 🧪 Testing

The project uses **JUnit 5** for unit testing.

Tests follow the **Arrange-Act-Assert (AAA)** pattern:

1. **Arrange:** Prepare the required test data and objects.
2. **Act:** Execute the behavior being tested.
3. **Assert:** Verify that the result matches the expected outcome.

Test details are organized by class:

<details>
<summary>🧪 CredentialTest</summary>

Unit tests for the `Credential` entity.

- Verify the creation of valid credentials.
- Check that unique identifiers are generated.
- Verify the creation timestamp.
- Validate required fields (`service`, `username` and `password`).
- Verify that the `notes` field accepts null, empty and blank values.
- Check the expected exception messages.

</details>

<details>
<summary>🧪 CreateCredentialServiceTest</summary>

Unit tests for the `CreateCredentialService` application service.

- Verify that a credential is created and saved.
- Check that the repository receives the created credential.
- Validate required fields.
- Verify that invalid credentials are not saved.
- Check the behavior when the repository is null.
- Verify the expected exception messages.

A `FakeCredentialRepository` is used to verify repository interactions without requiring a real persistence implementation. It implements `findAll()` by returning an empty list because retrieval is not required by these service tests.

</details>

<details>
<summary>🧪 CredentialEncryptorTest</summary>

Unit tests for the `CredentialEncryptor` component.

**Encryption tests:**

- Verify successful data encryption.
- Check the expected encrypted output length.
- Verify that each encryption operation generates a different IV.
- Check that two encryption operations produce different results.
- Verify that null plaintext is rejected.
- Verify that null secret keys are rejected.
- Verify that non-AES secret keys are rejected.
- Verify that AES-128 keys are rejected.
- Verify that AES-192 keys are rejected.

**Decryption tests:**

- Verify successful data decryption.
- Check that the decrypted data matches the original plaintext.
- Verify that null encrypted data is rejected.
- Verify that null secret keys are rejected.
- Verify that non-AES secret keys are rejected.
- Verify that encrypted data shorter than the minimum required length is rejected.
- Verify that modifications to encrypted data are detected.
- Verify that decryption with a different AES secret key is rejected.
- Verify that AES-128 keys are rejected.
- Verify that AES-192 keys are rejected.

</details>

<details>
<summary>🧪 MasterKeyDeriverTest</summary>

Unit tests for the `MasterKeyDeriver` component.

**Salt generation tests:**

- Verify that generated salts contain exactly 16 bytes (128 bits).
- Verify that consecutive salt generation operations produce different values.
- Verify that each salt generation operation returns an independent array.

These tests verify the expected behavior of the random salt generation mechanism. Random generation cannot mathematically guarantee that collisions will never occur.

**Key derivation tests:**

- Verify that a valid AES-256 secret key is returned.
- Verify that the same master password and salt produce the same derived key.
- Verify that different salts produce different derived keys.
- Verify that the derived key always contains 256 bits (32 bytes).
- Verify that the original master password array is not modified.
- Verify that repeated key derivation does not modify the original master password.

**Master password and salt validation tests:**

- Verify that null master passwords are rejected.
- Verify that empty master passwords are rejected.
- Verify that whitespace-only master passwords are rejected.
- Verify that null salts are rejected.
- Verify that salts with an invalid length are rejected.
- Verify that an invalid salt does not cause the original master password to be modified.

**Integration tests:**

- Verify that a derived AES-256 key works correctly with `CredentialEncryptor` for encryption and decryption.
- Verify that a key derived from a different master password cannot decrypt data encrypted with the original derived key.

</details>

<details>
<summary>🧪 InMemoryCredentialRepositoryTest</summary>

Unit tests for the `InMemoryCredentialRepository` implementation.

- Verify that a newly created repository returns an empty list.
- Verify that a valid credential is stored correctly.
- Verify that multiple credentials can be stored.
- Verify that insertion order is preserved.
- Verify that saving a null credential is rejected.
- Verify that the list returned by `findAll()` is unmodifiable.
- Verify that each returned list is an independent snapshot of the repository collection.

</details>

<details>
<summary>🧪 EncryptedCredentialDataTest</summary>

Unit tests for the `EncryptedCredentialData` record.

- Verify that a record can be created with a valid UUID and encrypted data.
- Verify that null credential identifiers are rejected with `IllegalArgumentException`.
- Verify that null encrypted data is rejected with `IllegalArgumentException`.
- Verify that the constructor creates a defensive copy of the encrypted data array.
- Verify that the `encryptedData()` accessor returns a defensive copy and does not expose the internal array.

These tests ensure that encrypted credential data cannot be modified through external array references.

**Total: 5 tests.**

</details>

<details>
<summary>🧪 VaultFileTest</summary>

Unit tests for the `VaultFile` record.

- Verify that a vault can be created with a valid format version, salt and credentials list.
- Verify that zero and negative format versions are rejected.
- Verify that a null cryptographic salt is rejected.
- Verify that salts shorter or longer than 16 bytes are rejected.
- Verify that a null credentials list is rejected.
- Verify that a credentials list containing a null element is rejected.
- Verify that the constructor creates a defensive copy of the cryptographic salt.
- Verify that the `salt()` accessor returns a defensive copy.
- Verify that the credentials collection returned by the record is unmodifiable.
- Verify that a vault can be created with an empty credentials list.

These tests ensure that the vault data structure validates its required components and protects its mutable data from unintended external modifications.

**Total: 10 tests.**

</details>

### Running the Tests

To execute all unit tests from the project root directory:

```bash
mvn clean test
```

To execute only the in-memory repository tests:

```bash
mvn -Dtest=InMemoryCredentialRepositoryTest test
```

To execute only the encrypted credential data tests:

```bash
mvn -Dtest=EncryptedCredentialDataTest test
```

To execute only the vault file tests:

```bash
mvn -Dtest=VaultFileTest test
```

### Compiling the Project

To clean previous build files and compile the project:

```bash
mvn clean compile
```

The project compiles successfully with Java 17. The existing unit test suites, including the 5 tests for `EncryptedCredentialData` and the 10 tests for `VaultFile`, have passed their verification cycles.

## 📁 Project Structure

<details>
<summary>📂 Show directory structure</summary>

```text
password-manager/
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── passwordmanager/
│   │               │
│   │               ├── Main.java
│   │               │
│   │               ├── domain/
│   │               │   ├── model/
│   │               │   │   └── Credential.java
│   │               │   │
│   │               │   └── repository/
│   │               │       └── CredentialRepository.java
│   │               │
│   │               ├── application/
│   │               │   └── service/
│   │               │       └── CreateCredentialService.java
│   │               │
│   │               ├── infrastructure/
│   │               │   ├── persistence/
│   │               │   │   ├── EncryptedCredentialData.java
│   │               │   │   ├── InMemoryCredentialRepository.java
│   │               │   │   └── VaultFile.java
│   │               │   │
│   │               │   └── security/
│   │               │       ├── CredentialEncryptor.java
│   │               │       └── MasterKeyDeriver.java
│   │               │
│   │               └── presentation/
│   │                   └── console/
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── passwordmanager/
│                   │
│                   ├── domain/
│                   │   └── model/
│                   │       └── CredentialTest.java
│                   │
│                   ├── application/
│                   │   └── service/
│                   │       └── CreateCredentialServiceTest.java
│                   │
│                   └── infrastructure/
│                       ├── persistence/
│                       │   ├── EncryptedCredentialDataTest.java
│                       │   ├── InMemoryCredentialRepositoryTest.java
│                       │   └── VaultFileTest.java
│                       │
│                       └── security/
│                           ├── CredentialEncryptorTest.java
│                           └── MasterKeyDeriverTest.java
│
├── .gitignore
├── pom.xml
├── README.md
└── README.es.md
```

</details>

## 🛠️ Technologies

- **Java 17:** Main development language.
- **Maven:** Dependency management and project build.
- **Jackson Databind:** JSON serialization and deserialization (added for the upcoming local persistence implementation).
- **JUnit 5:** Unit testing framework.
- **Java Cryptography Architecture (JCA):** Java cryptographic API.
- **PBKDF2-HMAC-SHA-256:** Password-based key derivation.
- **AES-256-GCM:** Authenticated encryption.
- **Git and GitHub:** Version control and repository hosting.
- **IntelliJ IDEA:** Integrated development environment.

## 📚 Documentation

The source code includes JavaDoc documentation in English, describing classes, methods, parameters, return values, exceptions and relevant implementation details.

The JavaDoc configuration includes private members to make the implementation documentation available.

To generate JavaDoc documentation from the project root directory:

```bash
mvn clean javadoc:javadoc
```

The `clean` goal removes previously generated build files before generating fresh documentation. This helps prevent outdated JavaDoc files from remaining in the output directory.

The generated documentation is available at:

```text
target/reports/apidocs/index.html
```

## 🎯 Learning Objectives

This project aims to develop practical knowledge of:

- Software architecture and separation of concerns.
- SOLID principles and object-oriented design.
- Dependency injection.
- Unit testing and parameterized testing.
- Secure programming and applied cryptography.
- Password-based cryptographic key derivation.
- JSON serialization and deserialization.
- Local data persistence.
- Multiplatform development with Flutter and Dart.
- Professional Git and GitHub workflows.

## ⚠️ Security Notice

This project is intended for educational purposes. It should not be used to store real passwords or sensitive information until all necessary security measures have been implemented, tested and reviewed.

---

**Project status:** In development 🚧
