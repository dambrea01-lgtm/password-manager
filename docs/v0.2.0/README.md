# 🔐 Password Manager — v0.2.0

> **PROJECT DOCUMENTATION**
>
> [🏠 Main project page](../../README.md)
>
> **Documentation language:** 🇬🇧 English · [🇪🇸 Español](./README.es.md)

---

## 1. Overview

Password Manager v0.2.0 transforms the original command-line application into a desktop application with a graphical user interface built using JavaFX.

This version focuses on improving accessibility and usability while preserving the project's security foundations and Clean Architecture principles.

The application provides a graphical environment to create and manage a single password space and its stored credentials.

**Version status:** Release preparation.

### Main features

- JavaFX desktop graphical interface.
- Single password space creation, unlocking and deletion.
- Master password authentication.
- Credential creation, viewing, editing and deletion.
- Password visibility controls.
- Dynamic password requirement indicators.
- English and Spanish interface.
- Dynamic language selection.
- Portable Windows application with bundled Java runtime.
- Automated tests using JUnit 5.

### Application screenshots

| Main screen | Password space |
|---|---|
| ![Main screen](./images/main-screen.png) | ![Password space](./images/password-space.png) |

| Create credential | Credential management |
|---|---|
| ![Create credential](./images/create-credential.png) | ![Credential management](./images/credential-management.png) |

## 2. Features

### Desktop graphical interface

The application uses JavaFX and FXML to provide a desktop experience.

Implemented functionality includes:

- Main application window and screen navigation.
- Password space creation.
- Password space unlocking using the master password.
- Password space deletion with confirmation.
- Credential creation and editing.
- Credential viewing and deletion with confirmation.
- Password visibility controls.
- Dynamic password requirement indicators.
- Validation and error messages.
- Mouse and keyboard interaction.

### Password space management

Version 0.2.0 supports **one password space**.

Users can:

- Create their password space.
- Unlock it using their master password.
- Access stored credentials after successful authentication.
- Delete the password space with confirmation.

Multiple independent password spaces are not supported in this version.

### Credential management

Credentials can be managed through the graphical interface.

Implemented operations include:

- Creating credentials.
- Viewing stored credentials.
- Editing existing credentials.
- Deleting credentials with confirmation.

### Localization

The graphical interface supports two languages:

- English.
- Spanish.

Language selection is dynamic and managed through:

- `LanguageManager`
- `MessageProvider`

### Portable Windows application

Version 0.2.0 includes a portable Windows application generated using `jpackage`.

The portable application bundles its own Java runtime. Users do not need to install Java or open an IDE to run it.

To use the application:

1. Copy the complete `PasswordManager` folder to the desired location.
2. Open the folder.
3. Execute `PasswordManager.exe`.

The portable application contains:

```text
PasswordManager/
├── PasswordManager.exe
├── PasswordManager.ico
├── app/
└── runtime/
```

**Important:** Copy the entire folder, not only the `.exe` file. The `app/` and `runtime/` directories are required.

No IDE, Maven installation or separate Java installation is required.

The portable application has been tested outside the development project directory.

Application data is stored separately from the executable files, in the current user's application data directory.

## 3. Technology stack

| Technology | Purpose |
|---|---|
| Java 17 | Main programming language |
| JavaFX 21.0.6 | Desktop graphical interface |
| FXML | JavaFX view definition |
| Maven 3.8.6 | Dependency and build management |
| JUnit 5.10.2 | Automated testing |
| Jackson 2.20.1 | JSON serialization and deserialization |
| Java Cryptography APIs | Encryption and key derivation |
| Git | Version control |
| GitHub | Source code hosting and release management |
| `jpackage` | Portable Windows application generation |

## 4. Architecture and design principles

The project continues following Clean Architecture principles.

The presentation layer is separated from business rules, persistence and cryptographic implementations.

The main architectural responsibilities are:

- **Domain:** Core models, business rules and repository contracts.
- **Application:** Use cases, application services and ports.
- **Infrastructure:** Persistence, cryptography and technical implementations.
- **Presentation:** JavaFX views, controllers, localization and user interaction.
- **Configuration:** Application dependency creation and wiring.

### Application configuration

`ApplicationFactory` centralizes the creation and configuration of application dependencies.

`ApplicationDependencies` provides the required services to the presentation layer.

The JavaFX application entry point initializes the dependencies and launches the graphical interface.

### Localization architecture

Localization is managed through two shared components:

- `LanguageManager`: Maintains the currently selected language and notifies interested components when it changes.
- `MessageProvider`: Retrieves translated messages using localization keys.

## 5. Security

Security remains a fundamental requirement throughout the project.

The security foundations established in v0.1.0 are preserved, including:

- AES-256-GCM encryption.
- PBKDF2-HMAC-SHA-256 key derivation.
- Master password authentication.
- Secure random generation.
- Protection of sensitive data during application sessions.

The graphical interface also incorporates password visibility controls and validation indicators.

Security-related changes are supported by automated tests.

> This project has not undergone an independent security audit. It should not be considered certified for production use.

## 6. Testing

The project uses JUnit 5 for automated testing.

Testing covers the application's domain, application services, persistence and JavaFX functionality.

The Maven verification lifecycle is used to compile the project and execute automated tests.

The portable application has also been launched successfully from its generated directory and from a separate location outside the project.

## 7. Build and execution

### Run from the development environment

Requirements:

- Java 17.
- Maven 3.8.6.

Run the application using:

```bash
mvn javafx:run
```

### Run automated tests

Execute:

```bash
mvn clean verify
```

### Generate the portable Windows application

On a compatible Windows development environment with JDK 17, execute:

```bash
mvn clean verify
```

The portable application is generated in:

```text
target/portable/PasswordManager/
```

Run the application using:

```text
PasswordManager.exe
```

Copy the complete `PasswordManager` folder when distributing or moving the portable application.

## 8. Development roadmap

| Stage | Description | Status |
|---|---|---|
| 1 | JavaFX integration and application configuration | Completed |
| 2 | Main window and screen navigation | Completed |
| 3 | Password space creation, unlocking and deletion | Completed |
| 4 | English and Spanish localization | Completed |
| 5 | Credential creation, viewing, editing and deletion | Completed |
| 6 | Password visibility and validation indicators | Completed |
| 7 | Portable Windows application generation | Completed |
| 8 | Automated and manual validation | Completed |
| 9 | Documentation and release preparation | In progress |

## 9. Relationship with other versions

| Version | Main focus | Status |
|---|---|---|
| v0.1.0 | Command-line password manager | Released |
| v0.2.0 | JavaFX desktop application and portable Windows distribution | Release preparation |
| v0.3.0 | Flutter-based multiplatform graphical interface | Planned |

### Previous release: v0.1.0

The first version established the core password management functionality, encryption, authentication, persistence and command-line interface.

See the [v0.1.0 documentation](../v0.1.0/README.md).

### Future development: v0.3.0

The next development stage will explore adapting the graphical interface to Flutter.

The objective is to provide a multiplatform user experience for desktop and mobile devices.

The architecture and integration strategy will be evaluated during v0.3.0 development.

## 10. Project structure

The project follows a layered architecture organized around the main application responsibilities.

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
│   │   └── resources/
│   └── test/
├── docs/
│   ├── v0.1.0/
│   └── v0.2.0/
│       ├── images/
│       ├── README.md
│       └── README.es.md
├── pom.xml
├── README.md
└── README.es.md
```

> This is a simplified representation of the main project structure, not an exhaustive listing of every source file.

## 11. Disclaimer

This project is developed for educational and software engineering purposes.

Although security and good development practices are important design priorities, the application has not been independently audited or certified for production use. Users should not rely on an unaudited development project as their only means of protecting critical credentials.

## 12. License

No license has been specified for this project yet. All rights remain with their respective owners unless a license is explicitly added to the repository.