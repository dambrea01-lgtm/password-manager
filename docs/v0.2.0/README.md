# 🔐 Password Manager — v0.2.0

> **PROJECT DOCUMENTATION**
>
> [🏠 Main project page](../../README.md)
>
> **Documentation language:** 🇬🇧 English · [🇪🇸 Español](./README.es.md)

---

## 1. Overview

Password Manager v0.2.0 is the next development stage of the project.

While v0.1.0 introduced a functional command-line password manager, v0.2.0 focuses on transforming it into a desktop application with a graphical user interface built with JavaFX.

The main objectives are to provide a more accessible experience, support multiple independent password spaces, introduce additional password management features and distribute the application as a standalone application package.

**Version status:** In development.

### Current implementation status

The initial JavaFX desktop application and its main password management workflows have been implemented.

Completed work includes:

- JavaFX 21.0.6 integration with Maven.
- JavaFX application entry point.
- Main application window implemented with FXML.
- Application dependency creation through `ApplicationFactory`.
- Centralized application dependencies through `ApplicationDependencies`.
- Navigation between the main screen and password management screens.
- Password space creation.
- Master password authentication and password space unlocking.
- Password space deletion with confirmation.
- Password visibility controls.
- Dynamic password requirement indicators.
- Bilingual graphical interface supporting English and Spanish.
- Dynamic language selection.
- Shared localization components using `LanguageManager` and `MessageProvider`.
- Credential creation.
- Credential editing.
- Credential password viewing.
- Credential deletion with confirmation.
- Credential list presentation and selection.
- JavaFX controller tests using JUnit 5.
- Successful execution of the Maven verification lifecycle during development.

The current implementation supports one password space. Multiple independent password spaces, additional password management features and standalone packaging remain pending.

## 2. Main objectives

Development is organized around four main objectives.

### Desktop graphical interface

Replace the command-line-only experience with a JavaFX desktop application.

The interface includes:

- A main application window with interactive navigation.
- A password space creation screen.
- Password space unlocking and deletion screens.
- Credential creation and editing forms.
- Credential viewing and deletion workflows.
- Password visibility controls.
- Confirmation dialogs, validation and error messages.
- Mouse and keyboard interaction.
- English and Spanish localization.

The main application window and the password management screens have been implemented.

The application currently supports creating, unlocking and deleting a password space, as well as creating, viewing, editing and deleting credentials.

The presentation layer remains separate from business rules and application functionality.

### Multiple password spaces

Extend the current single-space implementation to support multiple independent password spaces.

Users should be able to create, identify, select, unlock, lock and delete individual spaces. Each space must maintain appropriate separation of its credentials and authentication data.

The storage structure, identification mechanism, authentication model and migration strategy must be defined before implementation.

Compatibility with existing v0.1.0 data will be evaluated rather than assumed.

This functionality remains pending and is a required objective for the v0.2.0 release.

### Additional password management features

The new interface provides a foundation for improving how credentials are organized and managed.

Potential additions include:

- Credential search.
- Categories, tags and favorites.
- Password strength indicators.
- Improved password generation integration.
- Clipboard support with automatic clearing where technically feasible.
- Improved credential organization and presentation.

The final feature set will be selected during development, taking implementation complexity, security and testing requirements into account.

These additions have not yet been finalized as release requirements.

### Standalone executable and distribution

The application should be launchable without opening an IDE or manually executing Maven commands.

The packaging objectives are to:

- Provide a standalone desktop application.
- Allow users to launch it directly.
- Evaluate Java packaging tools such as `jpackage`.
- Include an appropriate Java runtime when required.
- Investigate platform-specific packaging requirements.

Supported operating systems and distribution formats will be determined during implementation and testing.

Standalone packaging remains pending.

## 3. Technology stack

| Technology | Purpose |
|---|---|
| Java 17 | Main programming language |
| JavaFX 21.0.6 | Desktop graphical user interface |
| FXML | JavaFX view definition |
| Maven 3.8.6 | Dependency and build management |
| JUnit 5.10.2 | Automated testing |
| Jackson 2.20.1 | JSON serialization and deserialization |
| Java Cryptography APIs | Encryption, key derivation and secure random generation |
| Git | Version control |
| GitHub | Source code hosting and release management |
| `jpackage` | Standalone application packaging (pending) |

JavaFX dependencies are configured through Maven, including JavaFX Controls and FXML support.

## 4. Architecture and design principles

The project continues following Clean Architecture principles.

The graphical interface does not contain business rules or directly implement cryptographic operations. JavaFX controllers and views communicate with the application layer, keeping persistence and cryptographic implementations behind the appropriate boundaries.

The main responsibilities are:

- **Domain:** Core models, business rules and repository contracts.
- **Application:** Use cases, application services and ports.
- **Infrastructure:** Persistence, cryptography and technical implementations.
- **Presentation:** JavaFX views, controllers, localization and user interaction.
- **Configuration:** Application dependency creation and wiring.

The JavaFX application entry point initializes the application dependencies and provides the required application services to the presentation layer.

`ApplicationFactory` centralizes the creation and configuration of application dependencies. `ApplicationDependencies` provides the required services to the presentation layer.

Existing domain and application functionality is reused wherever possible.

### Localization architecture

The graphical interface supports English and Spanish.

Localization is managed through two shared components:

- `LanguageManager`: Maintains the currently selected application language and notifies interested components when it changes.
- `MessageProvider`: Retrieves translated messages using localization keys.

JavaFX controllers use these components to update visible interface texts dynamically without duplicating translation logic.

The localization mechanism keeps language management separate from the application's business logic.

### Future architecture

This separation will also support the project's long-term evolution.

Flutter is planned for v0.3.0, but direct reuse of Java classes from Dart will not be assumed. The integration mechanism will be evaluated as part of that future stage.

## 5. Security objectives

Security remains a fundamental requirement throughout this release.

The security foundations established in v0.1.0 must be preserved and reviewed as the application evolves. These include AES-256-GCM encryption, PBKDF2-HMAC-SHA-256 key derivation, master password authentication, secure random generation and protection of sensitive data during application sessions.

Particular attention will be given to:

- Isolation between password spaces.
- Authentication and session management when switching spaces.
- Sensitive data handling in graphical controls.
- Clipboard exposure.
- Persistence consistency and error handling.
- Correct session locking and cleanup.
- Protection of sensitive information when displaying or editing credentials.

New functionality must not weaken the existing security model. Security-related changes require appropriate automated tests.

## 6. Development roadmap

The development stages are organized as follows:

| Stage | Description | Status |
|---|---|---|
| 1 | Architecture review and JavaFX integration | Completed |
| 2 | JavaFX application window and controller integration | Completed |
| 3 | Password space creation, unlocking and deletion | Completed |
| 4 | Bilingual interface and dynamic language selection | Completed |
| 5 | Credential creation, viewing, editing and deletion | Completed |
| 6 | Multiple password spaces and authentication lifecycle | Pending |
| 7 | Additional password management features | Pending |
| 8 | Standalone packaging and distribution | Pending |
| 9 | Final validation, documentation and release | Pending |

### Completed work

The initial JavaFX implementation established the foundation for the desktop application:

- Configured JavaFX 21.0.6 and FXML support.
- Created the JavaFX application entry point.
- Implemented the main window using FXML.
- Created and integrated the JavaFX controllers.
- Connected the presentation layer to application services.
- Introduced `ApplicationFactory` for application dependency creation.
- Introduced `ApplicationDependencies` for centralized dependency access.
- Implemented password space creation.
- Implemented password space unlocking.
- Implemented password space deletion with confirmation.
- Added navigation between application screens.
- Implemented master password visibility controls.
- Added dynamic password requirement indicators.
- Integrated English and Spanish localization.
- Implemented dynamic language selection.
- Introduced shared `LanguageManager` and `MessageProvider` components.
- Implemented credential creation.
- Implemented credential editing.
- Implemented credential password viewing.
- Implemented credential deletion with confirmation.
- Added JavaFX controller tests using JUnit 5.
- Successfully executed the Maven verification lifecycle during development.

### Next development objectives

The next stages will focus on:

1. Defining and implementing multiple independent password spaces.
2. Designing the corresponding storage, identification and authentication mechanisms.
3. Reviewing session management and isolation between spaces.
4. Selecting and implementing additional password management features.
5. Improving the visual consistency and usability of the desktop interface.
6. Configuring `jpackage` and generating a standalone application package.
7. Completing automated and manual validation before release.

## 7. Testing strategy

Testing continues to use JUnit 5.

The testing scope includes:

- Domain and application unit tests.
- Persistence tests.
- Multiple-space isolation.
- Authentication and session management.
- JavaFX controller and interaction tests where appropriate.
- Localization and language selection tests.
- Integration tests for complete application workflows.

The implemented JavaFX workflows have been tested during development, including password space management and credential management.

The Maven verification lifecycle has been executed successfully during development.

Additional tests will be required for multiple password spaces, their isolation and authentication lifecycle.

The application will also be tested manually outside the development environment when standalone packaging becomes available.

Existing tests must continue passing unless a deliberate architectural change requires their adaptation.

The release will not be considered complete until the relevant automated and manual validation has been performed.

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

The project structure has evolved to incorporate JavaFX, localization and the desktop application.

The main architectural areas include:

```text
password-manager/
├── src/
│   ├── main/
│   │   ├── java/com/passwordmanager/
│   │   │   ├── application/
│   │   │   │   ├── port/
│   │   │   │   └── service/
│   │   │   ├── config/
│   │   │   ├── domain/
│   │   │   │   ├── model/
│   │   │   │   └── repository/
│   │   │   ├── infrastructure/
│   │   │   │   ├── persistence/
│   │   │   │   └── security/
│   │   │   └── presentation/
│   │   │       ├── console/
│   │   │       ├── localization/
│   │   │       └── javafx/
│   │   │           ├── controller/
│   │   │           ├── view/
│   │   │           └── PasswordManagerApplication.java
│   │   └── resources/
│   └── test/
│       └── java/com/passwordmanager/
├── docs/
│   ├── v0.1.0/
│   └── v0.2.0/
├── pom.xml
├── README.md
└── README.es.md
```

<details>
<summary>Project structure notes</summary>

This is a representation of the main architectural areas, not an exhaustive listing of every source file.

Directories, packages and resources may evolve as implementation progresses.

</details>

## 10. Release criteria

The v0.2.0 release will be considered ready when:

- The JavaFX desktop application is functional.
- Multiple password spaces can be managed securely.
- Existing password management functionality is available through the graphical interface.
- The selected additional features are implemented and tested.
- The bilingual interface works correctly.
- A standalone executable or supported application package is available.
- The application has been tested outside the development environment.
- Automated and manual validation has been completed.
- Documentation and release information are complete.

These are planned release requirements, not claims about currently implemented functionality.

## 11. Disclaimer

This project is developed for educational and software engineering purposes.

Although security and good development practices are important design priorities, the application has not been independently audited or certified for production use. Users should not rely on an unaudited development project as their only means of protecting critical credentials.

## 12. License

No license has been specified for this project yet. All rights remain with their respective owners unless a license is explicitly added to the repository.