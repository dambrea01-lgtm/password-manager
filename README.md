# 🐱🔐 Felink (formerly Password Manager)

[🇬🇧 English](./README.md) · [🇪🇸 Español](./README.es.md)

**Felink** (*"Your secrets, under its protection"*) is an open-source (**GNU GPLv3**) personal cybersecurity platform designed to make everyday digital privacy simple and approachable: encrypted multi-vault password management, AES-256-GCM encrypted private image storage, and lossless PNG pixel steganography.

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
| **v0.3.0** | Released | Multiplatform Flutter/Dart password manager with multi-vault support, runtime security controls, encrypted backups, and Windows/Android builds. | [English](./docs/v0.3.0/README.md) · [Español](./docs/v0.3.0/README.es.md) |
| **v0.4.0** | In development | Rebrand to **Felink** (GNU GPLv3), animated cybersecurity kitten mascot, modular vault sections, AES-256-GCM encrypted private images, and PNG pixel steganography. | [English](./docs/v0.4.0/README.md) · [Español](./docs/v0.4.0/README.es.md) |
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

This release completes the technological and architectural transition from Java and JavaFX to Flutter and Dart, establishing a maintainable multiplatform foundation for desktop and mobile devices while preserving the previous Java implementation under `legacy/java/`.

Implemented functionality includes:

- Complete Flutter and Dart migration organized around Clean Architecture.
- Multi-vault management with custom vault names, cryptographic isolation per vault, automatic migration from legacy single-vault files, vault renaming, optional master password rotation, and confirmed name-match force-deletion.
- Real-time credential search (without indexing passwords), sorting, credential counters, and one-click username/password copy.
- Configurable password generator (16–64 characters) and live password strength indicator.
- Encrypted vault backup export and import (`.pmvault.json`) with master password authorization and native OS file pickers (accessible from both the main menu and inside an unlocked vault).
- Runtime security protections: 5-minute inactivity auto-lock, 30-second clipboard auto-clear (and clear on lock), progressive cooldown after 3 consecutive failed master password attempts, and owner-only POSIX file permissions (`chmod 600`).
- Live English and Spanish localization and automated unit and widget tests (`flutter test`).
- Release builds validated for Windows desktop (`flutter build windows --release`) and Android (`flutter build apk --release`).

<details>
<summary>More about v0.3.0</summary>

For the migration details, architecture, security model, technology stack, build instructions, and roadmap, see the [v0.3.0 documentation](./docs/v0.3.0/README.md).

</details>

### v0.4.0 — Felink (GNU GPLv3), Encrypted Images & Hidden Messages

This milestone evolves the project into **Felink** (*"Your secrets, under its protection"*) under **GNU GPLv3**, introducing a modular personal cybersecurity hub with an articulated orange-tabby mascot and two new protection modules:

- **Credentials enhancements:** in-memory password health banner (detecting weak and reused passwords), per-card strength & reused badges, and one-click quick password viewing.
- **Encrypted Private Images:** AES-256-GCM encrypted photos and thumbnails on disk, default EXIF/GPS metadata stripping on import, zoomable carousel viewer with keyboard navigation, and vault-bound `.flkimg` export/import requiring the originating vault's master password.
- **Hidden Messages:** color-coded guided workspace supporting both AES-256-GCM encrypted `.flkmsg` secret text files and lossless PNG pixel steganography (`FLK1` + CRC-32 + AES-256-GCM), complete with key generator, post-embed integrity verification, and one-tap result clearing.
- **Platform security & UX:** Android `FLAG_SECURE` screenshot/recents protection, 4-icon feline footer bar, passwordless backup export while unlocked, confirmed exit-to-menu dialog, and Windows `400×680` minimum window size.

<details>
<summary>More about v0.4.0</summary>

For full v0.4.0 technical details, security design, and build commands, see the [v0.4.0 documentation](./docs/v0.4.0/README.md).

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
| Dart | Main programming language for v0.3.0 |
| Flutter | Multiplatform application framework |
| `cryptography` | Authenticated AES-256-GCM encryption and PBKDF2-HMAC-SHA-256 in Dart |
| `image` | Image decoding, thumbnail generation, and lossless PNG LSB pixel steganography |
| `uuid` | UUID v4 unique identifier generation in Dart |
| `file_selector` | Native OS file dialogs for encrypted backup export and import |
| `path_provider` | Persistent platform-specific application storage on mobile devices |
| Flutter Test | Automated unit and widget testing |
| Pub | Dart and Flutter dependency management |
| Java 17 / JavaFX | Legacy implementation preserved in `legacy/java/` (v0.1.0–v0.2.0) |
| Maven / JUnit 5 / Jackson | Legacy Java build, testing, and JSON tools |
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
- [v0.4.0 — English](./docs/v0.4.0/README.md) · [Español](./docs/v0.4.0/README.es.md)

## ⚠️ Disclaimer

This project is developed for educational and personal learning purposes.

Although it incorporates cryptographic mechanisms and security-oriented design practices, it has not undergone a professional security audit and should not be used to store real or sensitive information.

**Do not use real passwords or confidential information with this application.**

## 📄 License

This project is free software licensed under the **GNU General Public License v3.0 (GPLv3)**. You are free to use and share it; if you modify and distribute the code, you must release your modifications under the same free license. See [LICENSE](./LICENSE) for details.