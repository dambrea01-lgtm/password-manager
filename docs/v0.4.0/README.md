# 🐱🔐 Felink — v0.4.0

> **PROJECT DOCUMENTATION**
>
> [🏠 Main project page](../../README.md)
>
> **Documentation language:** 🇬🇧 English · [🇪🇸 Español](./README.es.md)

---

## 1. Overview

**Felink v0.4.0** marks the evolution from *Password Manager* into **Felink** (*Feline + Link*), under the tagline **"Your secrets, under its protection."**

Felink aims to be an approachable, friendly everyday cybersecurity suite for regular users, combining multiple personal privacy modules inside isolated encrypted vaults.

Starting with this release, the project is licensed under the strong copyleft **GNU General Public License v3.0 (GPLv3)** ([LICENSE](../../LICENSE)): anyone may freely use and share the application, and anyone who modifies and distributes derivative code must publish those modifications to the open-source community under the same license.

**Version status:** Implemented and verified on `develop/v0.4.0`.

---

## 2. Highlights in v0.4.0

### Felink Brand Identity & Animated Mascot
- Complete rebranding to **Felink** across desktop (Windows, macOS, Linux) and mobile (Android, iOS), preserving **100% backward compatibility** with v0.3.0 vaults and `.pmvault.json` encrypted backups.
- Harmonized color palette inspired by the mascot: **tech-blue** (`#2563EB`), **Felink orange** (`#F97316`), **deep navy** (`#102448`), and **validation green** (`#16A34A`).
- Animated orange tabby kitten mascot (`FelinkMascot`) featuring dedicated cybersecurity poses per screen and section:
  - Padlock shield (main screen & official Windows/Android app icon).
  - Paw-print vault safe (vault creation, editing, unlocking, and overview).
  - `**** ✓` password bar (credentials section).
  - Protected photo frame with padlock (private encrypted images section).
  - Detective magnifying glass with glowing pixels (hidden messages section).
  - Sleeping kitten on padlock cushion with `Zzz` (empty states & rest).

### Modular Vault Sections & Feline Footer Bar
Opening or creating a vault lands directly on the **Overview** hub with a **2-per-row** section grid designed to scale across upcoming versions, paired with a fixed 4-icon feline-cybersecurity footer bar (**Home**, **Export Vault**, **Edit Vault**, and **Main Menu / Lock**):
1. **Credentials:** modern encrypted credential cards with password-safe search, sorting, quick copy (30s clipboard auto-clear), configurable 16–64 char generator, and strength meter.
2. **Private Images:** AES-256-GCM encrypted personal photo gallery with strictly encrypted `.flkimg` export and import.
3. **Hidden Messages:** two privacy channels—encrypted `.flkmsg` secret text files and lossless PNG pixel steganography.

### Encrypted Private Images Module
- Native file-picker import for PNG, JPG, and WebP images as well as encrypted **`.flkimg`** files to reconstruct images inside the private gallery.
- Full **AES-256-GCM** encryption using the vault's master key (unique 12-byte random IV + 16-byte authentication tag per encrypted asset):
  - Encrypted metadata index (`images-index.json`, including title, notes, and original filename).
  - Encrypted full binary (`<id>.img.enc`) and encrypted thumbnail (`<id>.thumb.enc`) under `vaults/<vaultId>/images/`.
  - **Zero plaintext images outside Felink:** exporting an image always creates a passphrase-protected **`.flkimg`** encrypted package (PBKDF2-HMAC-SHA-256 + AES-256-GCM) that cannot be opened as a photo outside Felink.
- Built-in zoomable viewer (`InteractiveViewer`), metadata editing, one-click send to steganography, confirmed deletion, and encrypted `.flkimg` export.
- Integrated with **master password rotation** (re-encrypts all images alongside credentials) and **v2 encrypted vault backups** (`.pmvault.json`, backward-compatible with v1 v0.3.0 backups).

### Hidden Messages Module (`.flkmsg` & Pixel Steganography)
- **Channel 1 — Encrypted File (`.flkmsg`):** encrypts secret text with PBKDF2-HMAC-SHA-256 + AES-256-GCM into a portable `.flkmsg` file, and imports/decrypts `.flkmsg` files inside Felink.
- **Channel 2 — Hidden in Image Pixels (PNG LSB + AES-256-GCM):** embeds text inside RGB LSBs of lossless **PNG** images (`FLK1` magic header + length + **CRC-32** + optional passphrase encryption) so only an ordinary photo is visible while Felink can extract and decrypt the hidden text.
- Live pixel capacity calculation based on image dimensions.
- Supports picking cover or target images from either the device or **Private Images**, exporting directly to `.png` or saving encrypted inside the vault.
- Automatic detection and extraction of hidden Felink messages with secure clipboard copy (30-second auto-clear).

> **Sharing tip:** always send steganographic PNGs as a **File / Document** (without JPEG photo compression) on WhatsApp or Telegram so pixel bits remain intact.

---

## 3. Technology stack

| Technology | Purpose |
|---|---|
| Dart & Flutter | Multiplatform language and UI framework |
| `cryptography` | Authenticated AES-256-GCM encryption and PBKDF2-HMAC-SHA-256 key derivation |
| `image` | Image decoding, thumbnail generation, and lossless PNG LSB steganography |
| `file_selector` | Native OS file dialogs for backups and images |
| `path_provider` | Persistent private mobile storage |
| `uuid` | UUID v4 unique identifier generation |
| Flutter Test | Automated unit and widget testing |

---

## 4. Build & Test

```bash
flutter analyze
flutter test
flutter build windows --release
flutter build apk --release
```

---

## 5. Disclaimer

This project is developed for educational and software engineering purposes. Although it implements strong cryptographic primitives and automated testing, it has not undergone an independent security audit and is not certified for critical production use.

---

## 6. License

Felink is free software distributed under the **GNU General Public License v3.0 (GPLv3)**. See [LICENSE](../../LICENSE) for full terms.
