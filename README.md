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

This implementation allows application services to work with a concrete repository without introducing file handling or permanent storage yet.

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

### Understanding the `save()` Flow

The `save()` operation is responsible for adding a credential to the repository.

In the current implementation, the repository is in memory. This means that the credential is added to an internal Java collection, not written to a file or database.

<details>
<summary>➕ Show the save() flow</summary>

1. **The application requests that a credential be saved.**

   An application service, such as `CreateCredentialService`, receives the credential information and creates a `Credential` domain object.

2. **The service calls the repository.**

   The service uses the `CredentialRepository` abstraction and invokes `save()` with the newly created credential.

3. **The repository validates the input.**

   `InMemoryCredentialRepository` uses `Objects.requireNonNull()` to reject a null credential.

4. **The credential is added to the internal collection.**

   The repository calls `credentials.add(credential)`, storing the object in its internal `ArrayList`.

5. **The operation finishes.**

   The credential remains available through that repository instance while the application is running.

**Important:** this implementation does not encrypt the credential or save it permanently. It is an in-memory implementation used to establish and test the repository contract.

</details>

### Understanding the `findAll()` Flow

The `findAll()` operation retrieves all credentials currently stored in the repository.

The implementation returns a snapshot rather than exposing the internal collection directly.

<details>
<summary>📥 Show the findAll() flow</summary>

1. **The application requests all stored credentials.**

   A component that needs to retrieve credentials invokes `findAll()` through the `CredentialRepository` interface.

2. **The repository accesses its internal collection.**

   `InMemoryCredentialRepository` reads the credentials stored in its internal `ArrayList`.

3. **The repository creates a snapshot.**

   It uses `List.copyOf(credentials)` to create an unmodifiable list containing the elements currently stored in the repository.

4. **The snapshot is returned.**

   The caller receives the list and can iterate over its credentials, but cannot add or remove elements through that returned list.

5. **The repository retains control of its collection.**

   Changes made to the repository after the snapshot was created do not change the contents of the previously returned list.

If no credentials have been stored, `findAll()` returns an empty list rather than `null`.

**Important:** `List.copyOf()` creates a shallow copy. The list structure is independent and unmodifiable, but the individual `Credential` objects are not cloned.

</details>

**Important implementation detail:**

`List.copyOf()` prevents callers from adding or removing elements through the returned list. However, it creates a shallow copy: the individual `Credential` objects are not cloned.

### Understanding the Vault Concept

A **vault** is the logical container that holds the information required to manage a collection of credentials securely.

Instead of treating every credential as an independent file, the application will use one vault structure to organize the encrypted credential records and the cryptographic information required to access them.

The vault is designed to contain:

- A format version, identifying the structure of the stored data.
- A cryptographic salt, used to derive the encryption key from the master password.
- A collection of encrypted credential records.

The vault does **not** need to store the master password or the derived encryption key.

#### How the Vault Is Intended to Work

The planned workflow is:

1. **Vault creation:** when a new vault is created, the application generates a random cryptographic salt.
2. **Master password input:** the user provides the master password that will protect access to the vault.
3. **Key derivation:** `MasterKeyDeriver` combines the master password with the vault's salt using PBKDF2-HMAC-SHA-256 to derive an AES-256 key.
4. **Credential encryption:** `CredentialEncryptor` uses the derived key to encrypt credential information.
5. **Vault storage:** the vault structure stores the salt and encrypted credential records.
6. **Vault unlocking:** when the user later opens the same vault, the application reads the existing salt and derives the key again using the supplied master password.
7. **Credential decryption:** after deriving the correct key, the application can decrypt the stored credentials.

The salt must be reused when unlocking the same vault. Generating a new salt during every unlock would produce a different derived key and prevent the existing encrypted data from being decrypted.

This describes the intended design. The complete vault creation, unlocking and file persistence workflows have not yet been implemented.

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

`VaultFile` represents the overall structure of a password vault. It is located in the infrastructure persistence package and is designed to serve as the root data model for the future JSON storage implementation.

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

The planned JSON structure is:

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

**Planned responsibilities of the cryptographic and persistence components:**

- `MasterKeyDeriver` will derive the AES-256 key from the master password and the vault salt.
- `CredentialEncryptor` will encrypt and decrypt credential data.
- `EncryptedCredentialData` will represent individual encrypted credentials.
- `VaultFile` will represent the complete vault data structure.
- Jackson will serialize and deserialize the JSON storage structure.
- The persistence implementation will store and retrieve the salt and encrypted credential records.

The master password and derived AES key must never be stored in the JSON file.

Local JSON file persistence has not yet been implemented. The structure above is the planned design, not an existing file format.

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