# 🔐 Password Manager — v0.3.0

> **PROJECT DOCUMENTATION**
>
> [🏠 Main project page](../../README.md)
>
> **Documentation language:** 🇬🇧 English · [🇪🇸 Español](./README.es.md)

---

## 1. Overview

Password Manager v0.3.0 represents a major technological and architectural transition for the project.

The application will move from its original Java and JavaFX implementation to a new multiplatform application built with Flutter and Dart.

The main objective is to establish a modern, adaptable and maintainable application that can provide a consistent user experience across desktop and mobile platforms.

The existing Java application from v0.2.0 will be preserved inside the `legacy/java/` directory as a historical reference.

The new Flutter application will be developed at the root of the repository.

**Version status:** Released (validated on Windows desktop and Android APK).

### Main objectives

- Migrate the application from Java to Dart.
- Adopt Flutter as the primary application framework.
- Develop a new adaptive graphical interface.
- Support desktop and mobile platforms.
- Reorganize the application around Clean Architecture principles.
- Adapt the existing domain models and business rules.
- Reimplement persistence and cryptographic functionality in Dart.
- Establish automated testing for the new application.
- Preserve the previous Java implementation.
- Prepare the application for multiplatform builds.

### Target platforms

The project aims to support the following platforms:

| Platform | Target |
|---|---|
| Windows | Desktop |
| Linux | Desktop |
| macOS | Desktop |
| Android | Mobile |
| iOS | Mobile |

Actual platform support will be validated progressively during development.

### Application screenshots

Screenshots will be added after the new Flutter interface has been implemented and validated.

---

## 2. Migration and development scope

Version 0.3.0 focuses on rebuilding the application using Flutter and Dart while preserving the functional concepts and security requirements established in previous versions.

This is not intended to be a mechanical translation of Java source code.

Existing functionality will be evaluated and adapted to the new technology stack and architecture.

### Java to Dart migration

The previous Java implementation will remain available under:

```text
legacy/java/
```

This directory preserves the v0.2.0 source code, Maven configuration, resources and automated tests.

The new Flutter application will be developed independently at the repository root.

The migration will include:

- Reviewing existing Java domain models.
- Identifying and adapting business rules.
- Reimplementing application services and use cases.
- Defining Dart repository contracts.
- Adapting persistence mechanisms.
- Evaluating and reimplementing cryptographic operations.
- Replacing JavaFX presentation components with Flutter widgets.
- Creating automated tests for the new implementation.

### New Flutter graphical interface

The JavaFX interface will be replaced by a Flutter-based graphical interface.

The new interface will focus on:

- Responsive and adaptive layouts.
- Consistent navigation.
- Reusable interface components.
- Clear validation and error messages.
- Accessible interaction patterns.
- Adaptation to different screen sizes.
- Consistent visual behavior across supported platforms.

The interface will be designed to adapt to desktop and mobile environments rather than simply reproducing the previous JavaFX screens.

### Multiplatform development

Flutter will provide the foundation for a shared application codebase across the target platforms.

The objective is to minimize platform-specific duplication while allowing platform-dependent behavior where necessary.

Platform-specific requirements, including storage, permissions, file access and application packaging, will be evaluated during implementation.

---

## 3. Technology stack

The technology stack used in v0.3.0 is:

| Technology | Purpose |
|---|---|
| Dart | Main programming language |
| Flutter | Multiplatform application framework |
| Flutter SDK | Application development and build tools |
| Dart SDK | Language runtime and development tools |
| `cryptography` | Authenticated AES-256-GCM encryption and PBKDF2-HMAC-SHA-256 key derivation |
| `uuid` | UUID v4 unique identifier generation |
| `file_selector` | Native OS file dialogs for encrypted backup export and import |
| `path_provider` | Persistent private application storage on Android and iOS |
| Flutter Test | Automated unit and widget testing |
| Pub | Dependency and package management |
| Git | Version control |
| GitHub | Source code hosting and release management |
| IntelliJ IDEA | Development environment |

---

## 4. Architecture and design principles

The new application will follow Clean Architecture principles.

The objective is to maintain a clear separation between business rules, application logic, external integrations and user interface components.

The planned architectural responsibilities are:

- **Domain:** Core entities, business rules and repository contracts.
- **Application:** Use cases and application-specific coordination.
- **Infrastructure:** Persistence, cryptography and external technical implementations.
- **Presentation:** Flutter screens, widgets, navigation and user interaction.
- **Configuration:** Dependency creation and application initialization.

### Architecture migration

The existing Java architecture provides a reference for identifying responsibilities and business rules.

However, the Dart implementation will be designed according to Flutter and Dart conventions.

Existing Java classes will not necessarily have direct one-to-one equivalents in the new application.

### Dependency management

Dependencies will be organized to preserve the separation between the domain and external implementations.

The presentation layer should not directly implement persistence or cryptographic operations.

---

## 5. Security

Security remains a fundamental requirement throughout v0.3.0.

The migration will review the security mechanisms implemented in previous versions before adapting them to Dart and Flutter.

Areas requiring particular attention include:

- Master password authentication.
- Cryptographic key derivation.
- Encryption and authenticated data protection.
- Secure random generation.
- Secure persistence of sensitive information.
- Protection of application session data.
- Handling of sensitive information in memory.
- Platform-specific secure storage capabilities.

The Dart implementation includes and validates the following security mechanisms through automated tests:

- **Master key derivation (`MasterKeyDeriver`):** PBKDF2-HMAC-SHA-256 with 600,000 iterations, a 16-byte random salt (`Random.secure()`), and a 256-bit derived key.
- **Master password verification (`PasswordVerifier`):** PBKDF2-HMAC-SHA-256 with 600,000 iterations, domain separation (`PASSWORD_MANAGER_AUTH_VERIFIER_V1`) from the encryption key, and constant-time comparison.
- **Authenticated encryption (`CredentialEncryptor`):** AES-256-GCM with a unique 12-byte random IV per encryption (`Random.secure()`) and a 16-byte authentication tag.
- **Multi-vault persistence and compatibility:** support for multiple isolated named vaults (stored under `vaults/<id>/` and indexed in `vaults-index.json`), automatic lossless migration from the legacy single-vault layout, temporary-file-and-replace writes, restrictive owner-only file permissions (`chmod 600`) on POSIX systems (Linux/macOS), zeroing of temporary plaintext byte buffers (`Uint8List`), and read compatibility with JSON vaults created by Java v0.2.0.
- **Secure vault editing and deletion:** authenticated vault renaming and optional master password rotation (re-encrypting all stored credentials with a fresh salt, verifier, and AES-256-GCM key), plus authenticated deletion and confirmed name-match force-deletion for unreachable vaults.
- **Session and runtime protection (`VaultSession`, `InactivityMonitor`, `SecureClipboardService`, `AuthenticationThrottler`):** automatic session locking when leaving the password space or after 5 minutes of inactivity, automatic clipboard clearing after 30 seconds (and on vault lock), progressive cooldown after 3 consecutive failed master password attempts, and post-decryption identifier consistency checks.

- **Vault usability and backups:** real-time credential search (never searching over passwords), sorting, quick username/password copy, configurable password generator (16–64 characters), password strength meter, and encrypted vault backup export/import (`.pmvault.json`) using native OS file dialogs with master password authorization (available both from the main menu and inside an unlocked vault).

> This project has not undergone an independent security audit. It should not be considered certified for production use.

---

## 6. Testing

The Flutter application will use the testing tools provided by the Dart and Flutter ecosystem.

Testing will cover the main architectural layers:

- Domain models and business rules.
- Application use cases.
- Repository implementations.
- Persistence behavior.
- Cryptographic functionality.
- Presentation logic and widgets.
- Platform-specific integrations where applicable.

The objective is to maintain reliable automated verification throughout the migration.

The existing Java tests will remain preserved inside `legacy/java/` as part of the historical implementation.

They will not automatically validate the new Dart application.

---

## 7. Build and execution

The new application will use Flutter tooling.

### Development environment

The development environment requires:

- Flutter SDK.
- Dart SDK included with Flutter.
- IntelliJ IDEA with Flutter and Dart plugins.
- Git.

### Run the application

On Windows desktop, launch the application using:

```bash
flutter run -d windows
```

To build the optimized Windows `release` application:

```bash
flutter build windows --release
```

The standalone executable and runtime assets are generated under `build/windows/x64/runner/Release/password_manager.exe`.

To build the installable Android release package (`.apk`):

```bash
flutter build apk --release
```

The APK package is generated at `build/app/outputs/flutter-apk/app-release.apk`.

### Run automated tests

Run unit and widget tests using:

```bash
flutter test
```

### Analyze the project

Run static analysis using:

```bash
flutter analyze
```

### Build multiplatform applications

Build commands will be documented and validated as each target platform is implemented.

The exact requirements may vary depending on the operating system and target platform.

---

## 8. Development roadmap

The following roadmap describes the planned work for v0.3.0.

| Stage | Description | Status |
|---|---|---|
| 1 | Prepare and validate the Flutter development environment | Completed |
| 2 | Archive the existing Java project under `legacy/java/` | Completed |
| 3 | Create the Flutter project at the repository root | Completed |
| 4 | Establish the new Dart project structure | Completed |
| 5 | Define the Clean Architecture boundaries | Completed |
| 6 | Adapt domain models and business rules | Completed |
| 7 | Implement application use cases and repository contracts | Completed |
| 8 | Evaluate and implement persistence and cryptography | Completed |
| 9 | Develop the new adaptive Flutter interface | Completed |
| 10 | Integrate application functionality with the interface | Completed |
| 11 | Implement automated tests and validation | Completed |
| 12 | Validate supported desktop and mobile platforms | Completed on Windows and Android |
| 13 | Prepare multiplatform builds and packaging | Completed for Windows (`release`) and Android (`.apk`) |
| 14 | Complete documentation and release preparation | Completed |

Roadmap statuses will be updated as development progresses.

---

## 9. Relationship with other versions

| Version | Main focus | Status |
|---|---|---|
| v0.1.0 | Original command-line password manager | Released |
| v0.2.0 | JavaFX desktop application and portable Windows distribution | Released |
| v0.3.0 | Flutter/Dart migration and multiplatform application | Released |
| v0.4.0 | Encrypted image management module | Planned |
| v0.5.0 | Encrypted document management module | Planned |
| v0.6.0 | Private journal and encrypted notes module | Planned |
| v0.7.0 | Encrypted agenda and contacts module | Planned |

### Previous version: v0.2.0

Version 0.2.0 introduced the JavaFX graphical interface, credential management through desktop screens and a portable Windows distribution.

Its implementation is preserved in the `legacy/java/` directory.

See the [v0.2.0 documentation](../v0.2.0/README.md).

### Previous version: v0.1.0

Version 0.1.0 established the original password management functionality, authentication, persistence and cryptographic foundations.

See the [v0.1.0 documentation](../v0.1.0/README.md).

### Future development

The architecture established in v0.3.0 is intended to provide a foundation for future modules:

- v0.4.0: Encrypted image management.
- v0.5.0: Encrypted document management.
- v0.6.0: Private journal and encrypted notes.
- v0.7.0: Encrypted agenda and contacts.

These modules are planned development goals and are not part of the current v0.3.0 implementation.

---

## 10. Project structure

### Current Flutter project structure

The Flutter application is implemented at the repository root following Clean Architecture principles, while preserving the previous Java application under `legacy/java/`.

```text
password-manager/
├── assets/
│   └── images/
├── docs/
│   ├── v0.1.0/
│   ├── v0.2.0/
│   └── v0.3.0/
├── legacy/
│   └── java/
├── lib/
│   ├── domain/
│   │   ├── entities/
│   │   └── repositories/
│   ├── application/
│   │   ├── ports/
│   │   ├── services/
│   │   └── use_cases/
│   ├── infrastructure/
│   │   ├── persistence/
│   │   ├── repositories/
│   │   └── security/
│   ├── config/
│   ├── presentation/
│   │   ├── localization/
│   │   ├── screens/
│   │   ├── theme/
│   │   └── widgets/
│   ├── app.dart
│   └── main.dart
├── test/
├── android/
├── ios/
├── linux/
├── macos/
├── windows/
├── pubspec.yaml
├── README.md
└── README.es.md
```

> This structure is a simplified representation of the repository organization and Clean Architecture layers.

---

## 11. Disclaimer

This project is developed for educational and software engineering purposes.

Although security, maintainability and good development practices are important design priorities, the application has not been independently audited or certified for production use.

The migration to Flutter does not, by itself, guarantee security or compatibility with every target platform.

Users should not rely on an unaudited development project as their only means of protecting critical information.

---

## 12. License

No license has been specified for this project yet. All rights remain with their respective owners unless a license is explicitly added to the repository.