# 🔐 Password Manager

[🇬🇧 English](./README.md) · [🇪🇸 Español](./README.es.md)

A personal password manager developed in Java, focused on secure credential storage, password generation, and a clean, maintainable software architecture.

The project is being developed incrementally, with each version introducing new functionality and improvements to the application.

## 🎯 Project purpose

The purpose of this project is to build a password manager while applying software engineering principles, including:

- Clean Architecture and separation of concerns.
- Secure password handling and cryptographic practices.
- Automated testing and maintainable code.
- Version-controlled development and structured documentation.
- Progressive evolution from a console application towards a graphical interface.

This is an educational and personal development project. It is not currently intended for production use.

## 🚀 Project versions

The application is developed through versioned milestones. Each version has its own documentation describing its objectives, functionality, architecture, and development progress.

| Version | Status | Description | Documentation |
|---|---|---|---|
| **v0.1.0** | Released | Initial functional Java console application. | [English](./docs/v0.1.0/README.md) · [Español](./docs/v0.1.0/README.es.md) |
| **v0.2.0** | In development | JavaFX desktop application, multiple password spaces, and standalone executable packaging. | [English](./docs/v0.2.0/README.md) · [Español](./docs/v0.2.0/README.es.md) |
| **v0.3.0** | Future | Multiplatform graphical interface using Flutter and Dart. | Documentation pending. |

### v0.1.0 — Initial release

The first published release provides a functional Java console application that can be launched from an IDE terminal or through Maven.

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

For complete technical details, setup instructions, application screenshots, security considerations, and implemented functionality, see the [v0.1.0 documentation](./docs/v0.1.0/README.md).

</details>

### v0.2.0 — Desktop application

The second development stage aims to transform the console application into a desktop password manager with a graphical interface built using JavaFX.

Main development objectives:

- Modern desktop graphical interface.
- Mouse and keyboard interaction.
- Multiple independent password spaces.
- Improved credential organization and management.
- Additional password-management features.
- Standalone executable packaging.

<details>
<summary>More about v0.2.0</summary>

The development plan includes reviewing the existing architecture, integrating JavaFX, implementing multiple password spaces, building the graphical interface, expanding functionality, and preparing application distribution.

The existing security foundations and Clean Architecture principles will remain central to the implementation.

See the [v0.2.0 development documentation](./docs/v0.2.0/README.md) for the complete roadmap and technical objectives.

</details>

### v0.3.0 — Multiplatform evolution

The long-term objective is to explore Flutter and Dart to create a more advanced graphical experience across desktop and mobile platforms.

The integration between Flutter and the existing application functionality will be evaluated during this future stage.

## 🏗️ Architecture

The project follows Clean Architecture principles to separate business rules from application services, infrastructure, and user interaction.

The main architectural layers are:

- **Domain:** Core business models, rules, and repository contracts.
- **Application:** Application services and use cases.
- **Infrastructure:** Persistence, cryptographic implementations, and external dependencies.
- **Presentation:** User interface and interaction.

The presentation layer will evolve from the existing console interface towards JavaFX in v0.2.0.

This separation is also intended to facilitate the future integration of a Flutter-based interface without coupling the application's core functionality to a specific presentation technology.

## 🛠️ Technologies

| Technology | Purpose |
|---|---|
| Java 17 | Main programming language |
| JavaFX | Desktop graphical interface planned for v0.2.0 |
| Maven | Build and dependency management |
| JUnit 5 | Automated testing |
| Jackson | JSON serialization and deserialization |
| Java Cryptography APIs | Cryptographic operations |
| Git and GitHub | Version control and project hosting |
| IntelliJ IDEA | Development environment |
| Flutter and Dart | Planned multiplatform interface for v0.3.0 |

JavaFX and Flutter are part of the planned evolution of the project and should not be interpreted as already implemented functionality.

## 🗺️ Development direction

The project is planned to evolve through the following stages:

- **v0.1.0:** Establish the core password-management functionality and console workflows.
- **v0.2.0:** Develop a JavaFX desktop application, introduce multiple password spaces, expand password-management functionality, and provide standalone executable packaging.
- **v0.3.0:** Explore a multiplatform graphical interface using Flutter and Dart.

These are development goals and may evolve as the project progresses.

## 📚 Documentation

The documentation is organized by version under the `docs/` directory.

Each version has its own English and Spanish README files, allowing its implementation details, technical decisions, and development progress to be documented independently.

- [v0.1.0 — English](./docs/v0.1.0/README.md) · [Español](./docs/v0.1.0/README.es.md)
- [v0.2.0 — English](./docs/v0.2.0/README.md) · [Español](./docs/v0.2.0/README.es.md)

## ⚠️ Disclaimer

This project is developed for educational and personal learning purposes.

Although it incorporates cryptographic mechanisms and security-oriented design practices, it has not undergone a professional security audit and should not be used to store real or sensitive credentials.

**Do not use real passwords or confidential information with this application.**

## 📄 License

No open-source license has currently been specified for this project.