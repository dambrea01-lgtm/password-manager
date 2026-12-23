# 🔐 Password Manager

[🇬🇧 English](./README.md) · [🇪🇸 Español](./README.es.md)

A personal information protection application focused on secure password management, encrypted data storage, and a modular architecture designed to support future security-related features.

The project is developed incrementally, with each version introducing new functionality and improvements while maintaining an emphasis on software engineering principles, security, and maintainability.

Starting with v0.3.0, the project is transitioning from Java and JavaFX to Flutter and Dart, with the goal of establishing a multiplatform application for desktop and mobile devices.

## 🎯 Project purpose

The purpose of this project is to develop an application for protecting personal information while applying software engineering principles, including:

- Clean Architecture and separation of concerns.
- Secure data handling and cryptographic practices.
- Automated testing and maintainable code.
- Version-controlled development and structured documentation.
- Progressive evolution towards a multiplatform application.
- Modular design to support different types of encrypted personal information.

This is an educational and personal development project. It is not currently intended for production use.

## 🚀 Project versions

The application is developed through versioned milestones. Each version has its own documentation describing its objectives, functionality, architecture, and development progress.

| Version | Status | Description | Documentation |
|---|---|---|---|
| **v0.1.0** | Released | Initial functional Java console application. | [English](./docs/v0.1.0/README.md) · [Español](./docs/v0.1.0/README.es.md) |
| **v0.2.0** | Released | JavaFX desktop application with password-space management and portable Windows packaging. | [English](./docs/v0.2.0/README.md) · [Español](./docs/v0.2.0/README.es.md) |
| **v0.3.0** | In development | Migration to Flutter and development of a multiplatform application for desktop and mobile devices. | [English](./docs/v0.3.0/README.md) · [Español](./docs/v0.3.0/README.es.md) |
| **v0.4.0** | Planned | Encrypted image storage module. | Documentation pending. |
| **v0.5.0** | Planned | Encrypted document storage module. | Documentation pending. |
| **v0.6.0** | Planned | Private encrypted journal and notes module. | Documentation pending. |
| **v0.7.0** | Planned | Encrypted contacts management module. | Documentation pending. |

### v0.1.0 — Initial release

The first published release provides a functional Java console application.

Its main capabilities include:

- Master password validation and authentication.
- Password-space creation, unlocking, and deletion.
- Encrypted credential storage.
- Credential creation, listing, viewing, editing, and deletion.
- Secure password generation.
- English and Spanish language support.
- Automated tests using JUnit 5.

<details>
<summary>More about v0.1.0</summary>

For complete technical details, setup instructions, security considerations, and implemented functionality, see the [v0.1.0 documentation](./docs/v0.1.0/README.md).

</details>

### v0.2.0 — JavaFX desktop application

This version transforms the original console application into a desktop password manager with a graphical interface built using JavaFX.

Implemented functionality includes:

- Graphical desktop interface.
- Password-space creation, unlocking, and deletion.
- Master password authentication.
- Credential creation and management.
- Password visibility controls.
- Dynamic password requirement indicators.
- English and Spanish language support.
- Portable Windows application packaging with a bundled Java runtime.

The application can be copied to another Windows computer and launched without requiring an IDE, Maven, or a separately installed Java runtime.

<details>
<summary>More about v0.2.0</summary>

For screenshots, setup instructions, technical details, and distribution information, see the [v0.2.0 documentation](./docs/v0.2.0/README.md).

</details>

### v0.3.0 — Multiplatform evolution with Flutter

The third development stage represents a major technological and architectural transition.

The project is moving from Java and JavaFX to Flutter and Dart, establishing a new foundation for desktop and mobile application development.

The main objectives are:

- Replace the JavaFX presentation layer with a Flutter-based interface.
- Develop an adaptive and responsive graphical experience.
- Target Windows, Linux, macOS, Android, and iOS.
- Adapt existing functionality and business rules to Dart.
- Reorganize the application following Clean Architecture principles.
- Reimplement and validate persistence and cryptographic functionality.
- Establish automated tests for the new implementation.
- Preserve the previous Java application under `legacy/java/`.

The new application will be developed at the root of the repository, while the Java implementation remains available as a historical reference.

The migration is not intended to be a mechanical translation of Java source code. Existing functionality and architectural responsibilities will be evaluated and adapted to Flutter and Dart conventions.

The objective is to establish a maintainable multiplatform foundation that can support the future expansion of the project.

<details>
<summary>More about v0.3.0</summary>

For the migration plan, architectural objectives, technology stack, development roadmap, and implementation details, see the [v0.3.0 documentation](./docs/v0.3.0/README.md).

</details>

## 🔮 Future modules

After the multiplatform foundation is established, the project is expected to expand beyond password management.

Each module may be introduced in a separate version, sharing the application's security foundations while providing independent functionality.

Planned modules include:

- **Image encryption:** Protect personal images through encryption.
- **Document encryption:** Secure private documents and files.
- **Private journal:** Store personal notes and journal entries in encrypted form.
- **Encrypted contacts:** Manage and protect personal contact information.

These modules represent the initial development roadmap and may evolve as the project progresses.

## 🏗️ Architecture

The project follows Clean Architecture principles to separate business rules from application services, infrastructure, and user interaction.

The main architectural responsibilities are:

- **Domain:** Core business models, rules, and repository contracts.
- **Application:** Application services and use cases.
- **Infrastructure:** Persistence, cryptographic implementations, and external dependencies.
- **Presentation:** User interface and interaction.
- **Configuration:** Dependency creation and application initialization.

The original implementation uses Java and JavaFX. Starting with v0.3.0, the application is being migrated to Dart and Flutter.

The new architecture will adapt the existing responsibilities to the conventions of the Dart and Flutter ecosystem.

The architectural goal is to keep core business logic independent of the graphical interface and facilitate the gradual integration of new modules.

## 🛠️ Technologies

| Technology | Purpose |
|---|---|
| Java 17 | Existing application implementation |
| JavaFX | Desktop graphical interface in v0.2.0 |
| Dart | Main programming language for v0.3.0 |
| Flutter | Multiplatform application framework |
| Maven | Java build and dependency management |
| JUnit 5 | Automated testing for the Java implementation |
| Flutter Test | Automated testing for the Flutter application |
| Jackson | JSON serialization and deserialization in the Java implementation |
| Java Cryptography APIs | Cryptographic operations in the Java implementation |
| Pub | Dart and Flutter dependency management |
| Git and GitHub | Version control and project hosting |
| IntelliJ IDEA | Development environment |

The technology stack will evolve as the application is migrated to Flutter.

## 🗺️ Development direction

The current development roadmap is:

- **v0.1.0:** Establish the core password-management functionality and console workflows.
- **v0.2.0:** Develop the JavaFX desktop application and provide portable Windows packaging.
- **v0.3.0:** Migrate the application to Flutter and Dart, develop an adaptive multiplatform interface, and establish the new architecture.
- **v0.4.0:** Introduce encrypted image management.
- **v0.5.0:** Introduce encrypted document management.
- **v0.6.0:** Introduce a private encrypted journal and notes.
- **v0.7.0:** Introduce encrypted contact management.

The roadmap is a preliminary plan and may change as development progresses.

## 📚 Documentation

The documentation is organized by version under the `docs/` directory.

Each version has its own English and Spanish README files, allowing implementation details, technical decisions, and development progress to be documented independently.

- [v0.1.0 — English](./docs/v0.1.0/README.md) · [Español](./docs/v0.1.0/README.es.md)
- [v0.2.0 — English](./docs/v0.2.0/README.md) · [Español](./docs/v0.2.0/README.es.md)
- [v0.3.0 — English](./docs/v0.3.0/README.md) · [Español](./docs/v0.3.0/README.es.md)

## ⚠️ Disclaimer

This project is developed for educational and personal learning purposes.

Although it incorporates cryptographic mechanisms and security-oriented design practices, it has not undergone a professional security audit and should not be used to store real or sensitive information.

**Do not use real passwords or confidential information with this application.**

## 📄 License

No open-source license has currently been specified for this project.