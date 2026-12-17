# Password Manager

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

The application is developed through versioned milestones. Each version has its own documentation describing its functionality, architecture, and limitations.

| Version | Status | Description | Documentation |
|---|---|---|---|
| **v0.1.0** | Released | Initial functional console application. | [English](./docs/v0.1.0/README.md) · [Español](./docs/v0.1.0/README.es.md) |
| **v0.2.0** | Planned | Improved command-line interface and standalone executable packaging. | Documentation will be added as development progresses. |
| **v0.3.0** | Future | Planned graphical interface using Flutter and Dart. | Documentation will be added when this stage begins. |

### v0.1.0 — Initial release

The first published development release provides a functional Java console application that can be launched from an IDE terminal or through Maven.

Its main capabilities include:

- Master password validation and authentication.
- Password-space creation, unlocking, and deletion.
- Encrypted credential storage.
- Credential creation, listing, viewing, editing, and deletion.
- Secure password generation.
- English and Spanish language support.
- Automated tests using JUnit 5.

For complete technical details, setup instructions, application screenshots, and the implemented functionality, see the [v0.1.0 documentation](./docs/v0.1.0/README.md).

## 🏗️ Architecture

The project follows Clean Architecture principles to separate business rules from application services, infrastructure, and user interaction.

The main architectural layers are:

- **Domain:** Core business models, rules, and repository contracts.
- **Application:** Application services and use cases.
- **Infrastructure:** Persistence, cryptographic implementations, and external dependencies.
- **Presentation:** Console interface and user interaction.

This structure is intended to make the application easier to maintain, test, and extend as new versions are developed.

## 🛠️ Technologies

| Technology | Purpose |
|---|---|
| Java 17 | Main programming language |
| Maven | Build and dependency management |
| JUnit 5 | Automated testing |
| Jackson | JSON serialization and deserialization |
| Java Cryptography APIs | Cryptographic operations |
| Git and GitHub | Version control and project hosting |
| IntelliJ IDEA | Development environment |

## 🗺️ Development direction

The project is planned to evolve through the following stages:

- **v0.1.0:** Establish the core password-management functionality and console workflows.
- **v0.2.0:** Improve the terminal experience and package the application as a standalone executable.
- **v0.3.0:** Explore a graphical desktop and mobile interface using Flutter and Dart.

These are development goals and may evolve as the project progresses.

## 📚 Documentation

The documentation is organized by version under the `docs/` directory.

Each version has its own English and Spanish README files, allowing its implementation details to be documented independently without making the main project page unnecessarily long.

## ⚠️ Disclaimer

This project is developed for educational and personal learning purposes.

Although it incorporates cryptographic mechanisms and security-oriented design practices, it has not undergone a professional security audit and should not be used to store real or sensitive credentials.

**Do not use real passwords or confidential information with this application.**

## 📄 License

No open-source license has currently been specified for this project.