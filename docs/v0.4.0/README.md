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
Opening or creating a vault lands directly on the **Overview** hub with a **2-per-row** section grid designed to scale across upcoming versions, paired with a fixed 4-icon feline-cybersecurity footer bar (**Home**, **Export Vault** without re-entering the master password while unlocked, **Edit Vault**, and **Main Menu** with explicit Yes/No exit confirmation before locking):
1. **Credentials:** modern encrypted credential cards with an in-memory **password health banner**, per-card **strength & reused-password badges**, one-click **quick view**, password-safe search, sorting, quick copy (30s clipboard auto-clear), and configurable 16–64 char generator.
2. **Private Images:** AES-256-GCM encrypted personal photo gallery with optional **EXIF & GPS metadata stripping** on import, interactive **carousel viewer** (Previous/Next + keyboard arrows), and vault-bound encrypted `.flkimg` export/import.
3. **Hidden Messages:** two color-coded privacy channels with numbered steps—encrypted `.flkmsg` secret text files and lossless PNG pixel steganography with integrated strong-key generator, post-embed integrity verification, and one-tap result clearing.

### Encrypted Private Images Module
- Native file-picker import for PNG, JPG, and WebP images (with **EXIF/GPS location metadata stripping** enabled by default and automatic orientation baking) as well as encrypted **`.flkimg`** files to reconstruct images inside the private gallery.
- Full **AES-256-GCM** encryption using the vault's master key (unique 12-byte random IV + 16-byte authentication tag per encrypted asset):
  - Encrypted metadata index (`images-index.json`, including title, notes, and original filename).
  - Encrypted full binary (`<id>.img.enc`) and encrypted thumbnail (`<id>.thumb.enc`) under `vaults/<vaultId>/images/`.
  - **Vault-bound `.flkimg` v2 export:** exporting an image encrypts all pixels and metadata directly with the **originating vault's master key and KDF salt** (PBKDF2-HMAC-SHA-256, 600,000 iterations + AES-256-GCM). External image viewers cannot open `.flkimg` files, and importing one into any vault always requires the **master password of the vault that encrypted it**.
- Built-in zoomable **carousel viewer** (`InteractiveViewer` + Previous/Next buttons + keyboard Left/Right arrows + automatic memory zeroing), metadata editing, one-click send to steganography, confirmed deletion, and vault-bound `.flkimg` export.
- Integrated with **master password rotation** (re-encrypts all images alongside credentials) and **v2 encrypted vault backups** (`.pmvault.json`, backward-compatible with v1 v0.3.0 backups).

### Hidden Messages Module (`.flkmsg` & Pixel Steganography)
- **Channel 1 — Secret File (`.flkmsg`):** encrypts secret text with PBKDF2-HMAC-SHA-256 + AES-256-GCM into a portable `.flkmsg` file, and imports/decrypts `.flkmsg` files inside Felink.
- **Channel 2 — Text in Image (PNG LSB + AES-256-GCM):** embeds text inside RGB LSBs of lossless **PNG** images (`FLK1` magic header + length + **CRC-32** + recommended AES-256-GCM encryption) so only an ordinary photo is visible while Felink can extract and decrypt the hidden text.
- **Integrated strong-key generator wand**, secure clipboard copy for sharing keys out-of-band, live pixel capacity bar, **post-embed integrity verification**, and one-click **Clear** for recovered secrets.
- Supports picking cover or target images from either the device or **Private Images**, exporting directly to `.png` or saving encrypted inside the vault.

### Platform Security Controls
- **Android `FLAG_SECURE`:** blocks screenshots, screen recording, and sensitive app-switcher previews on Android devices.
- **Desktop minimum window size:** enforces a `400×680` logical pixel minimum on Windows so layouts stay clean and legible.
- **Session hygiene:** 5-minute inactivity auto-lock, confirmed exit lock dialog, 30-second clipboard auto-clear, and progressive brute-force cooldown.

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
