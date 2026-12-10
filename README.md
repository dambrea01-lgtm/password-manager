# 🔐 Password Manager

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

A multiplatform application for securely managing credentials. The project starts as a Java-based command-line application and will evolve into a multiplatform graphical interface using Flutter and Dart.

## 🚀 Features

<details>
<summary>✅ Completed features (23)</summary>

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

</details>

<details>
<summary>📋 Planned features (7)</summary>

- [ ] Derive cryptographic keys from a master password using PBKDF2.
- [ ] Implement local persistence of encrypted credentials.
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

## 🔒 Security and Encryption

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

### Master Key Derivation

The `MasterKeyDeriver` component has been introduced as the foundation for password-based cryptographic key derivation.

Current implementation:

- Generates random 16-byte (128-bit) salts using `SecureRandom`.
- Provides input validation methods for master passwords and salts.
- Includes unit tests for salt length and consecutive salt generation.

PBKDF2 key derivation using HMAC-SHA-256 and master password authentication have not yet been implemented.

Overall security will also depend on key management and the protection of local data.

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

A `FakeCredentialRepository` is used to verify repository interactions without requiring a real persistence implementation.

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

- Verify that generated salts are not null.
- Check that generated salts contain exactly 16 bytes (128 bits).
- Verify that consecutive salt generation operations produce different values.

These tests verify the expected behavior of the random salt generation mechanism. Random generation cannot mathematically guarantee that collisions will never occur.

</details>

### Running the Tests

To execute all unit tests from the project root directory:

```bash
mvn clean test
```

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
- **JUnit 5:** Unit testing framework.
- **Java Cryptography Architecture (JCA):** Java cryptographic API.
- **AES-256-GCM:** Authenticated encryption.
- **Git and GitHub:** Version control and repository hosting.
- **IntelliJ IDEA:** Integrated development environment.

## 📚 Documentation

The source code includes JavaDoc documentation in English, describing classes, methods, parameters, return values and exceptions.

The JavaDoc configuration includes private members to make the implementation documentation available.

To generate JavaDoc documentation:

```bash
mvn javadoc:javadoc
```

## 🎯 Learning Objectives

This project aims to develop practical knowledge of:

- Software architecture and separation of concerns.
- SOLID principles and object-oriented design.
- Dependency injection.
- Unit testing and parameterized testing.
- Secure programming and applied cryptography.
- Local data persistence.
- Multiplatform development with Flutter and Dart.
- Professional Git and GitHub workflows.

## ⚠️ Security Notice

This project is intended for educational purposes. It should not be used to store real passwords or sensitive information until all necessary security measures have been implemented and reviewed.

---

**Project status:** In development 🚧