# 🔐 Password Manager

[🇬🇧 English](./README.md) · [🇪🇸 Español](./README.es.md)

A multiplatform password manager currently under development as a **Java 17 application**.

The initial implementation focuses on a secure application core and a fully interactive command-line interface (CLI). The CLI supports English and Spanish, initial language selection, runtime language switching, vault creation, authentication, credential management, password generation and master-password management.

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
| Vault creation | Implemented |
| Vault authentication and unlocking | Implemented |
| Vault deletion | Implemented |
| Session management | Implemented |
| Vault and metadata persistence | Implemented |
| Encrypted credential persistence | Implemented |
| Credential creation, deletion, lookup, retrieval and update services | Implemented |
| Credential repository operations | Save, retrieve all, search by UUID, update and delete |
| Console language selection | Implemented |
| Runtime language switching | Implemented |
| Console translations | English and Spanish |
| Main console menu | Implemented |
| Dynamic menu options | Implemented |
| Console password generation | Implemented |
| Console master-password menu | Implemented |
| Manual master-password creation and confirmation | Implemented |
| Automatic master-password generation | Implemented |
| Master-password validation feedback | Implemented |
| Console vault creation and unlocking workflows | Implemented |
| Console vault deletion workflow | Implemented |
| Private password-space menu | Implemented |
| Console credential listing | Implemented |
| Individual credential password viewing | Implemented |
| Console credential creation | Implemented |
| Console credential editing | Implemented |
| Console credential deletion | Implemented |
| Operation confirmation and cancellation | Implemented |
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
- Separation between domain rules, application use cases, infrastructure and presentation.

### Application layer

- `VaultService` for vault creation, authentication, unlocking and deletion.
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
- Session locking after use.
- Vault and metadata deletion operations.
- Authentication before vault deletion.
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
- Authentication before vault unlocking.
- Authentication before vault deletion.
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
- Fallback to regular replacement when atomic moves are unavailable.
- File deletion operations for vault and metadata storage.

### Console presentation

- `Language` enum defining the supported languages.
- Initial language selection through `LanguageSelector`.
- `MessageProvider` for centralized English and Spanish translations.
- `ConsoleMenu` for displaying the translated main menu.
- Runtime language switching.
- Dynamic main-menu options depending on vault existence.
- Vault creation option when no vault exists.
- Vault opening and deletion options when a vault exists.
- `PasswordGeneratorConsole` for interactive password generation.
- `MasterPasswordMenu` for choosing between automatic generation and manual creation.
- `MasterPasswordConsole` for master-password creation and generation workflows.
- Manual master-password confirmation.
- Master-password requirement display and validation feedback.
- Password length and character-category input validation.
- Integration of password generation and master-password workflows into `Main`.
- Console vault creation and unlocking workflows.
- Authentication before accessing the private password space.
- Private password-space menu.
- Listing saved credentials without displaying their passwords.
- Individual credential password viewing.
- Credential creation through the console.
- Credential editing through the console.
- Credential deletion with explicit confirmation.
- Cancellation of credential operations where supported.
- Vault deletion with explicit confirmation and master-password authentication.
- English and Spanish confirmation messages.
- Input validation and handling of invalid menu selections.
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

The derivation process uses Java's standard cryptographic APIs.

### Password verification

`PasswordVerifier` generates and verifies a separate password-verifier value.

It uses:

- PBKDF2-HMAC-SHA-256.
- 600,000 iterations.
- 256-bit output.
- A dedicated authentication domain-separation label.

The separate derivation distinguishes password verification from master-key derivation.

During vault unlocking, the stored verifier is checked before the master encryption key is derived.

The verifier is stored in the vault metadata. The original master password is not persisted.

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

The console exposes the password generator through the main menu.

### Credential encryption

`CredentialEncryptor` uses AES-256-GCM to provide confidentiality and integrity protection.

Each encryption operation uses a unique 12-byte initialization vector (IV).

The encrypted credential representation is stored in the vault rather than storing credential information directly as plaintext.

### Vault authentication and unlocking

The vault unlocking workflow performs password verification before deriving the master encryption key.

The general process is:

1. Validate the supplied master password.
2. Check that the vault and metadata exist.
3. Load the stored security metadata.
4. Verify the supplied password against the stored verifier.
5. Derive the master encryption key.
6. Create an unlocked `VaultSession`.

If authentication fails, the vault is not unlocked.

### Vault deletion

The vault deletion workflow requires master-password authentication.

The application authenticates the user before deleting the vault data and its security metadata.

The console also requires explicit confirmation before proceeding with deletion.

Vault data and metadata are separate files. Their deletion is not an atomic filesystem transaction. A failure during the deletion sequence may leave an incomplete state that requires further recovery handling.

### Sensitive-data handling

The project applies defensive practices such as:

- Using `char[]` for master-password input where appropriate.
- Clearing temporary arrays when possible.
- Using defensive copies for mutable byte arrays.
- Avoiding direct persistence of plaintext credentials.
- Keeping encryption and authentication responsibilities separate.
- Locking vault sessions after use.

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

### Domain layer

The domain layer contains the core business models and repository contracts.

Its responsibilities include:

- Representing credentials.
- Representing vault security metadata.
- Validating domain data.
- Defining the credential repository contract.

The domain layer does not depend on infrastructure implementations or console components.

### Application layer

The application layer coordinates use cases through services and ports.

It contains:

- Vault creation and authentication.
- Vault unlocking and deletion.
- Session management.
- Credential creation and deletion.
- Credential retrieval.
- Credential lookup by UUID.
- Credential updates.
- Master-password generation and validation workflows.

Application services depend on abstractions rather than concrete infrastructure classes.

### Infrastructure layer

The infrastructure layer provides technical implementations.

Its responsibilities include:

- Cryptographic operations.
- Master-key derivation.
- Password verification.
- Password generation.
- Credential encryption and decryption.
- JSON serialization.
- Vault file persistence.
- Metadata file persistence.
- Encrypted credential repository operations.

### Presentation layer

The presentation layer contains the command-line interface.

Its responsibilities include:

- Initial language selection.
- Runtime language switching.
- Displaying translated menus.
- Collecting and validating user input.
- Coordinating console workflows.
- Displaying credential information.
- Handling operation confirmations and cancellation.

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

The main application coordinates the console workflows and connects them to the application services.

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

The vault file stores encrypted credential information.

### Vault metadata

`VaultMetadata` stores:

- A 16-byte salt.
- A 32-byte password-verifier value.

The metadata file does not store the original master password or the derived encryption key.

The salt is used during master-key derivation and password-verifier generation.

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

### Credential repository implementations

`InMemoryCredentialRepository` provides an in-memory implementation of the credential repository contract.

`EncryptedCredentialRepository` provides the persistent encrypted implementation.

Both implementations expose the repository operations required by the application layer.

### File operations

The filesystem adapters support creation, loading, saving and deletion.

Saving uses temporary files and attempts atomic replacement when supported.

A regular replacement fallback is used when atomic moves are unavailable.

This reduces the risk of partially written files, but the fallback does not provide the same atomicity guarantee.

Vault and metadata deletion are separate operations and are not guaranteed to be atomic as a pair.

</details>

<details>
<summary>🖥️ Console application</summary>

The command-line interface provides an interactive way to use the password manager without requiring a graphical interface.

### Language selection

The application supports:

- English.
- Spanish.

The user selects the initial language when starting the application.

The language can also be changed at runtime through the main menu.

`MessageProvider` centralizes the translated messages used by the console components.

### Main menu

The main menu displays different options depending on whether vault files already exist.

When no vault exists, the menu provides the option to create one.

When a vault exists, the menu provides options to open or delete it.

Password generation, language switching and application exit remain available.

### Vault creation

The vault creation workflow:

1. Requests a master password.
2. Allows automatic generation or manual creation.
3. Validates manually entered passwords.
4. Requires confirmation for manual creation.
5. Creates the vault and its security metadata through the application service.

The application prevents creating a new vault when vault data or metadata already exists.

### Vault unlocking

The vault opening workflow requests the master password.

The application verifies the password against the stored metadata before deriving the encryption key.

After successful authentication, the user can access the private password-space menu.

### Private password-space menu

The private menu provides access to saved credentials.

Its current operations include:

- Listing saved credentials.
- Viewing an individual credential password.
- Creating a credential.
- Editing an existing credential.
- Deleting a credential.
- Returning to the main menu.

The listing operation hides credential passwords by default.

Individual password viewing is a separate operation, so passwords are not automatically displayed when listing credentials.

### Credential creation

The console allows the user to enter credential information and save it through the application layer.

The encrypted repository handles persistence and encryption.

### Credential editing

The console allows the user to select an existing credential and update its information.

The application service preserves the credential UUID and original creation timestamp when updating it.

The workflow supports cancellation without applying unintended changes.

### Credential deletion

The console allows the user to select a saved credential for deletion.

The operation requires explicit confirmation.

The interface supports confirmation and cancellation in both English and Spanish.

### Vault deletion

The main menu provides a vault deletion workflow when a vault exists.

The operation requires:

- Explicit confirmation.
- Master-password authentication.

The application then coordinates deletion of the vault and its security metadata.

### Input validation

The console validates user input for menu options and supported operations.

Invalid numeric input and unavailable menu options are handled without treating them as valid selections.

Confirmation prompts support the appropriate responses for the selected language.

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

#### Domain

- Domain model validation.
- Credential creation and data validation.
- Vault metadata validation.
- Defensive copying of mutable arrays.

#### Application services

- Vault creation.
- Vault unlocking and authentication.
- Vault deletion.
- Application-level error handling.
- Rollback scenarios during vault creation.
- Master-password generation and validation services.
- Credential creation.
- Credential deletion.
- Credential lookup by UUID.
- Retrieval of all credentials.
- Credential updates.
- Preservation of credential identity and creation timestamp.
- Session locking and unlocking.

#### Security

- Master-key derivation.
- Salt generation.
- Password-verifier generation.
- Password verification.
- Domain separation for password verification.
- Master-password validation.
- Secure password generation.
- Temporary sensitive-array cleanup.
- AES-GCM encryption and decryption.

#### Persistence

- JSON serialization and deserialization.
- Vault file operations.
- Vault metadata file operations.
- File creation and loading.
- File deletion.
- Temporary-file handling.
- Encrypted credential persistence.
- Credential retrieval and repository operations.
- Credential update and deletion.

#### Console presentation

- Console language selection.
- English and Spanish message retrieval.
- Runtime language switching.
- Main menu presentation.
- Dynamic menu options.
- Password generation console workflows.
- Password generation input validation.
- Master-password menu navigation.
- Master-password console workflows.
- Manual master-password confirmation.
- Master-password validation feedback.
- Invalid menu input handling.

#### Main application workflows

`MainTest` covers the integrated console workflows, including:

- Main menu navigation.
- English and Spanish menu options.
- Invalid menu selections.
- Runtime language changes.
- Master-password menu navigation and cancellation.
- Vault creation and opening workflows.
- Listing saved credentials without revealing their passwords.
- Viewing an individual credential password.
- Editing saved credentials.
- Preserving existing data when an edit is cancelled.
- Credential deletion with confirmation.
- Credential deletion cancellation.
- Invalid numeric input.
- Vault deletion confirmation.
- Master-password authentication during vault deletion.
- Successful vault deletion.

Filesystem tests use temporary directories to avoid modifying real user data.

Console tests use controlled input and output streams and fictitious credential data.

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
- Reuse application services wherever possible.
- Avoid duplicating security-sensitive business logic in platform-specific interfaces.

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
│   │                       ├── CredentialMenu.java
│   │                       ├── Language.java
│   │                       ├── LanguageSelector.java
│   │                       ├── ManualMasterPasswordConsole.java
│   │                       ├── MasterPasswordConsole.java
│   │                       ├── MasterPasswordMenu.java
│   │                       ├── MessageProvider.java
│   │                       ├── PasswordSpaceMenu.java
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
│                   │       ├── CredentialConsoleTest.java
│                   │       ├── LanguageSelectorTest.java
│                   │       ├── MasterPasswordConsoleTest.java
│                   │       ├── MasterPasswordMenuTest.java
│                   │       ├── MessageProviderTest.java
│                   │       ├── PasswordSpaceMenuTest.java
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

The main menu provides access to:

- Creating a password vault when one does not exist.
- Opening an existing vault.
- Deleting an existing vault.
- Generating passwords.
- Changing the console language.
- Exiting the application.

When creating a vault, the user can generate a master password automatically or enter one manually.

Manual master-password creation requires confirmation and validation.

When opening a vault, the application authenticates the master password before deriving the encryption key and creating an unlocked session.

After unlocking the vault, the private password-space menu provides access to saved credentials.

The private menu supports listing credentials, viewing individual passwords, creating credentials, editing existing entries and deleting credentials.

Credential passwords are hidden in the standard listing and must be requested individually.

Credential deletion and vault deletion require explicit confirmation.

Vault deletion also requires master-password authentication.

---

## 🗺️ Roadmap

The project is being developed incrementally, following a security-first approach.

<details>
<summary>✅ Completed work</summary>

### Project foundation

- [x] Configure Java and Maven.
- [x] Establish the Clean Architecture package structure.
- [x] Implement domain models and repository contracts.
- [x] Define application ports and services.
- [x] Configure dependency management.

### Security and cryptography

- [x] Implement AES-256-GCM authenticated encryption.
- [x] Implement PBKDF2-HMAC-SHA-256 master-key derivation.
- [x] Implement secure salt generation.
- [x] Implement password-verifier generation and verification.
- [x] Introduce domain separation for password verification.
- [x] Implement master-password validation.
- [x] Implement master-password generation service.
- [x] Implement secure password generation using `SecureRandom`.
- [x] Define application ports for master-password generation and validation.
- [x] Implement credential encryption and decryption.
- [x] Implement sensitive-array cleanup where possible.

### Vault and session management

- [x] Implement vault and metadata file storage.
- [x] Implement JSON serialization with Jackson.
- [x] Implement vault creation and cryptographic metadata persistence.
- [x] Implement compensating rollback when vault creation fails.
- [x] Implement master-password authentication against stored metadata.
- [x] Implement vault unlocking and session creation after authentication.
- [x] Implement vault locking and session management.
- [x] Prevent vault creation when vault data or metadata already exists.
- [x] Implement vault and metadata deletion operations.
- [x] Require authentication before vault deletion.

### Credential management

- [x] Implement encrypted credential persistence.
- [x] Implement credential repository save operations.
- [x] Implement credential retrieval.
- [x] Implement credential search by UUID.
- [x] Implement credential deletion operations.
- [x] Implement credential creation service.
- [x] Implement credential deletion service.
- [x] Implement credential lookup by UUID service.
- [x] Implement service for retrieving all credentials.
- [x] Implement credential update service.
- [x] Preserve credential UUID and original creation timestamp during updates.

### Console foundation

- [x] Create the console presentation package.
- [x] Implement the `Language` enum.
- [x] Implement centralized English and Spanish translations.
- [x] Implement the initial console language selector.
- [x] Implement the translated main console menu.
- [x] Implement runtime language switching.
- [x] Implement dynamic main-menu options based on vault existence.

### Password generation and master-password workflows

- [x] Implement the console password generator.
- [x] Integrate password generation into `Main`.
- [x] Implement the master-password menu.
- [x] Implement automatic master-password generation from the console.
- [x] Implement manual master-password creation and confirmation.
- [x] Display master-password requirements in the console.
- [x] Implement detailed master-password validation feedback.
- [x] Integrate master-password workflows into `Main`.

### Vault console workflows

- [x] Implement vault creation through the console.
- [x] Implement vault opening and unlocking through the console.
- [x] Authenticate the master password before accessing the private password space.
- [x] Implement vault deletion through the console.
- [x] Require explicit confirmation before vault deletion.
- [x] Require master-password authentication before vault deletion.

### Credential console workflows

- [x] Implement the private password-space menu.
- [x] Implement saved credential listing.
- [x] Hide credential passwords in the standard listing.
- [x] Implement individual credential password viewing.
- [x] Implement credential creation through the console.
- [x] Implement credential editing through the console.
- [x] Preserve existing credential data when editing is cancelled.
- [x] Implement credential deletion through the console.
- [x] Require explicit confirmation before credential deletion.
- [x] Support returning from the private menu to the main menu.

### Testing

- [x] Add unit tests for domain models.
- [x] Add unit tests for application services.
- [x] Add unit tests for security components.
- [x] Add unit tests for persistence components.
- [x] Add unit tests for console components.
- [x] Add tests for English and Spanish menu workflows.
- [x] Add tests for invalid console input.
- [x] Add tests for vault creation, unlocking and deletion workflows.
- [x] Add tests for credential listing and individual password viewing.
- [x] Add tests for credential creation, editing and deletion workflows.
- [x] Add tests for confirmation and cancellation scenarios.
- [x] Add integrated console tests through `MainTest`.

</details>

<details>
<summary>🚧 Current and planned work</summary>

### Application improvements

- [ ] Review application-level error handling and recovery scenarios.
- [ ] Improve handling of incomplete vault and metadata deletion.
- [ ] Review cancellation and input-validation behavior across all console workflows.
- [ ] Improve user-facing error messages.
- [ ] Review session lifecycle and locking behavior.

### Security hardening

- [ ] Perform an independent security review.
- [ ] Review sensitive-data lifecycle management.
- [ ] Review cryptographic configuration and implementation.
- [ ] Evaluate secure memory handling limitations in Java.
- [ ] Evaluate backup and recovery mechanisms.
- [ ] Document security assumptions and limitations.

### Testing and quality

- [ ] Expand integration testing.
- [ ] Add further failure-scenario coverage.
- [ ] Review edge cases in filesystem operations.
- [ ] Improve test documentation.
- [ ] Maintain automated build and test validation.

### Cross-platform development

- [ ] Evaluate Java and Flutter integration.
- [ ] Design the shared desktop and mobile interface.
- [ ] Evaluate platform-specific secure storage.
- [ ] Implement desktop and mobile platform support.
- [ ] Validate application behavior across target operating systems.

### Release preparation

- [ ] Review project documentation.
- [ ] Define a production-oriented release process.
- [ ] Prepare installation and distribution workflows.
- [ ] Review licensing.
- [ ] Complete an independent security assessment before considering production use.

</details>

---

## ⚠️ Disclaimer

This is an educational project under active development.

It is **not a production-ready password manager**.

Do not use it to store real passwords, financial information or other sensitive data.

Although the project includes encryption, password verification, master-password authentication and encrypted credential persistence, these features do not constitute an independent security certification.

Its authentication workflow, security mechanisms, error recovery and platform integrations require further development, testing and independent security review.

---

## 📄 License

The project's license has not yet been defined.

Until a license is added to the repository, all rights remain with the copyright holder. No permissions for redistribution, modification or commercial use should be assumed.