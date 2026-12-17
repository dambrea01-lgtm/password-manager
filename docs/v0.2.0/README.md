# 🔐 Password Manager — v0.2.0

> **PROJECT DOCUMENTATION**
>
> [🏠 Main project page](../../README.md)
>
> **Documentation language:** 🇬🇧 English · [🇪🇸 Español](./README.es.md)

---

## 1. Overview

Password Manager v0.2.0 is the next development stage of the project.

While v0.1.0 introduced a functional command-line password manager, this release aims to transform it into a desktop application with a graphical user interface built with JavaFX.

The main goals are to provide a more accessible experience, support multiple independent password spaces, introduce additional password management features and distribute the application as a standalone executable.

**Version status:** In development.

## 2. Main objectives

Development is organized around four main objectives.

### Desktop graphical interface

Replace the command-line-only experience with a JavaFX desktop application.

The planned interface will include:

- A main application window with interactive navigation.
- Forms for creating, viewing, editing and deleting credentials.
- Password visibility controls.
- Confirmation dialogs, validation and error messages.
- Mouse and keyboard interaction.
- A consistent visual design across application screens.

The presentation layer will remain separate from business rules and application functionality.

### Multiple password spaces

Extend the current single-space implementation to support multiple independent password spaces.

Users should be able to create, identify, select, unlock, lock and delete individual spaces. Each space must maintain appropriate separation of its credentials and authentication data.

The storage structure, identification mechanism, authentication model and migration strategy will be defined before implementation. Compatibility with existing v0.1.0 data will be evaluated rather than assumed.

### Additional password management features

The new interface will provide an opportunity to improve how credentials are organized and managed.

Potential additions include:

- Credential search.
- Categories, tags and favorites.
- Password strength indicators.
- Improved password generation integration.
- Clipboard support with automatic clearing where technically feasible.
- Improved credential organization and presentation.

The final feature set will be selected during development, taking implementation complexity, security and testing requirements into account.

### Standalone executable and distribution

The application should be launchable without opening an IDE or manually executing Maven commands.

The packaging objectives are to:

- Provide a standalone desktop application.
- Allow users to launch it directly.
- Evaluate Java packaging tools such as `jpackage`.
- Investigate platform-specific packaging requirements.

Supported operating systems and distribution formats will be determined during implementation and testing.

## 3. Technology stack

| Technology | Purpose |
|---|---|
| Java 17 | Main programming language |
| JavaFX | Desktop graphical user interface |
| Maven | Dependency and build management |
| JUnit 5 | Automated testing |
| Jackson | JSON serialization and deserialization |
| Java Cryptography APIs | Encryption, key derivation and secure random generation |
| Git | Version control |
| GitHub | Source code hosting and release management |
| `jpackage` | Standalone application packaging (under evaluation) |

JavaFX dependencies and versions will be selected and configured during the initial implementation stage.

## 4. Architecture and design principles

The project will continue following Clean Architecture principles.

The graphical interface must not contain business rules or directly implement cryptographic operations. JavaFX controllers and views will communicate with the application layer, keeping persistence and cryptographic implementations behind the appropriate boundaries.

The main responsibilities will remain:

- **Domain:** Core models, business rules and repository contracts.
- **Application:** Use cases and application services.
- **Infrastructure:** Persistence, cryptography and external technical implementations.
- **Presentation:** JavaFX views, controllers and user interaction.

Existing domain and application functionality should be reused wherever possible.

This separation will also support the project's long-term evolution. Flutter is planned for v0.3.0, but direct reuse of Java classes from Dart will not be assumed. The integration mechanism will be evaluated as part of that future stage.

## 5. Security objectives

Security remains a fundamental requirement throughout this release.

The security foundations established in v0.1.0 must be preserved and reviewed as the application evolves. These include AES-256-GCM encryption, PBKDF2-HMAC-SHA-256 key derivation, master password authentication, secure random generation and protection of sensitive data during application sessions.

Particular attention will be given to:

- Isolation between password spaces.
- Authentication and session management when switching spaces.
- Sensitive data handling in graphical controls.
- Clipboard exposure.
- Persistence consistency and error handling.

New functionality must not weaken the existing security model. Security-related changes will require appropriate automated tests.

## 6. Development roadmap

The planned development stages are:

1. **Architecture and JavaFX integration:** Review the existing architecture, configure JavaFX, establish the desktop entry point and connect the interface to application services.
2. **Multiple password spaces:** Define the domain model, storage and identification strategy, authentication and session management; implement the space lifecycle and evaluate v0.1.0 data compatibility.
3. **Desktop interface:** Build the main window, navigation, password-space screens and credential management forms; integrate password generation and user feedback.
4. **Additional features:** Prioritize selected improvements and implement the corresponding tests.
5. **Packaging and distribution:** Configure packaging, generate standalone packages and test the application outside the IDE.
6. **Final validation and release:** Run automated and manual tests, review security-sensitive functionality, update documentation and prepare the v0.2.0 release.

## 7. Testing strategy

Testing will continue to use JUnit 5.

The planned testing scope includes domain and application unit tests, persistence tests, multiple-space isolation, authentication and session management, JavaFX controllers and interactions where appropriate, and integration tests for complete workflows.

The packaged application will also be tested manually outside the development environment.

Existing tests must continue passing unless a deliberate architectural change requires their adaptation. The release will not be considered complete until the relevant automated and manual validation has been performed.

## 8. Relationship with other versions

| Version | Main focus | Status |
|---|---|---|
| v0.1.0 | Command-line password manager with one password space | Released |
| v0.2.0 | JavaFX desktop application, multiple password spaces and standalone packaging | In development |
| v0.3.0 | Flutter-based multiplatform user interface | Future |

### Previous release: v0.1.0

The first release established the core password management functionality, encryption, authentication, persistence and bilingual command-line interface.

See the [v0.1.0 documentation](../v0.1.0/README.md).

### Future development: v0.3.0

The long-term objective is to explore a multiplatform user experience using Flutter and Dart, including desktop and mobile interfaces.

The integration architecture will be evaluated when development of v0.3.0 begins.

## 9. Project structure

The existing project structure will evolve as JavaFX and multiple-space functionality are introduced. The main architectural areas will remain:

```text
password-manager/
├── src/
│   ├── main/java/com/passwordmanager/
│   │   ├── domain/
│   │   ├── application/
│   │   ├── infrastructure/
│   │   └── presentation/
│   └── test/java/com/passwordmanager/
├── docs/
│   ├── v0.1.0/
│   └── v0.2.0/
├── pom.xml
├── README.md
└── README.es.md
```

<details>
<summary>Project structure notes</summary>

This is a simplified representation of the intended architecture. Exact packages and directories may change as implementation progresses.

</details>

## 10. Release criteria

The v0.2.0 release will be considered ready when:

- The JavaFX desktop application is functional.
- Multiple password spaces can be managed securely.
- Existing password management functionality is available through the graphical interface.
- The selected additional features are implemented and tested.
- A standalone executable or supported application package is available.
- The application has been tested outside the development environment.
- Documentation and release information are complete.

These are planned release requirements, not claims about currently implemented functionality.

## 11. Disclaimer

This project is developed for educational and software engineering purposes.

Although security and good development practices are important design priorities, the application has not been independently audited or certified for production use. Users should not rely on an unaudited development project as their only means of protecting critical credentials.

## 12. License

No license has been specified for this project yet. All rights remain with their respective owners unless a license is explicitly added to the repository.