# 🐱🔐 Felink — v0.4.0

> **DOCUMENTACIÓN DEL PROYECTO**
>
> [🏠 Página principal del proyecto](../../README.es.md)
>
> **Idioma de documentación:** 🇪🇸 Español · [🇬🇧 English](./README.md)

---

## 1. Descripción general

**Felink v0.4.0** marca la transformación del antiguo *Password Manager* en **Felink** (*Felino + Link*), bajo el lema **"Tus secretos, bajo su protección"**.

El objetivo de Felink es ofrecer una plataforma cercana, visual y accesible de ciberseguridad cotidiana para cualquier usuario, reuniendo múltiples módulos de protección personal dentro de bóvedas cifradas aisladas.

A partir de esta versión, el proyecto se distribuye bajo la licencia libre copyleft **GNU General Public License v3.0 (GPLv3)** ([LICENSE](../../LICENSE)): cualquiera puede utilizar y compartir la aplicación libremente, y si alguien modifica el código fuente y distribuye su versión derivada, está obligado a publicar dichas modificaciones bajo la misma licencia libre para la comunidad.

**Estado de la versión:** Implementada y verificada en desarrollo (`develop/v0.4.0`).

---

## 2. Novedades principales de la v0.4.0

### Identidad visual Felink y mascota animada
- Rebranding completo a **Felink** en escritorio (Windows, macOS, Linux) y móvil (Android, iOS), conservando **100 % de compatibilidad** con las bóvedas y copias cifradas creadas en v0.3.0.
- Nueva paleta armónica inspirada en la mascota: **azul tecnológico** (`#2563EB`), **naranja Felink** (`#F97316`), **azul marino tinta** (`#102448`) y **verde confirmación** (`#16A34A`).
- Mascota gatito atigrado naranja animado (`FelinkMascot`) con poses e iconos de ciberseguridad propios para cada pantalla y sección:
  - Escudo con candado (menú principal e icono oficial de la aplicación).
  - Caja fuerte azul con huella (creación, edición, desbloqueo y resumen de bóveda).
  - Barra `**** ✓` (sección de credenciales).
  - Galería fotográfica con candado (sección de imágenes privadas).
  - Detective con lupa y píxeles brillantes (sección de mensajes ocultos).
  - Gatito durmiendo sobre candado `Zzz` (estados vacíos y descanso).

### Bóveda modular por secciones y pie de menú felino
Al abrir o crear una bóveda, Felink abre directamente la vista **Inicio** en cuadrícula de **2 secciones por fila**, preparada para ir incorporando nuevos módulos en futuras versiones, acompañada de un **pie de menú fijo** con 4 iconos del mundo felino y la ciberseguridad (**Inicio**, **Exportar bóveda**, **Editar bóveda** y **Menú principal / Bloquear**):
1. **Credenciales:** tarjetas modernas de contraseñas cifradas con búsqueda (sin indexar contraseñas), ordenación, copia rápida (auto-borrado en 30 s), generador configurable (16–64 caracteres) y medidor de fortaleza.
2. **Imágenes privadas:** galería de fotografías cifradas con **AES-256-GCM** y exportación/importación exclusivamente cifrada (`.flkimg`).
3. **Mensajes ocultos:** dos canales de privacidad — archivos de texto cifrados (`.flkmsg`) y esteganografía en píxeles PNG sin pérdida.

### Módulo de Imágenes Privadas Cifradas
- Importación de imágenes (PNG, JPG, WebP) desde el dispositivo y de paquetes cifrados **`.flkimg`** para reconstruir imágenes dentro de la galería privada.
- Cifrado completo con la clave maestra de la bóveda (**AES-256-GCM**, IV aleatorio único de 12 bytes y tag de autenticación de 16 bytes):
  - Metadatos cifrados (`images-index.json`, incluyendo título, notas y nombre original).
  - Imagen completa cifrada (`<id>.img.enc`) y miniatura cifrada (`<id>.thumb.enc`) dentro de `vaults/<vaultId>/images/`.
  - **Cero imágenes visibles fuera de Felink:** al exportar una imagen al exterior se genera siempre un archivo **`.flkimg`** cifrado con PBKDF2-HMAC-SHA-256 + AES-256-GCM y clave secreta, imposible de abrir como fotografía fuera de Felink.
- Visor seguro integrado con zoom (`InteractiveViewer`), edición de título y notas, acceso directo a esteganografía, eliminación con confirmación y exportación cifrada `.flkimg`.
- Totalmente integrado con la **rotación de contraseña maestra** (re-cifra también todas las imágenes) y con las **copias de seguridad cifradas v2** (`.pmvault.json`, retrocompatibles con copias v1 de v0.3.0).

### Módulo de Mensajes Ocultos (`.flkmsg` y Esteganografía en Píxeles)
- **Canal 1 — Archivo cifrado (`.flkmsg`):** crea un texto secreto, lo cifra con PBKDF2-HMAC-SHA-256 + AES-256-GCM y lo exporta como archivo `.flkmsg` ilegible fuera de Felink; permite importar cualquier `.flkmsg` y descifrar el texto con su clave secreta.
- **Canal 2 — Oculto en píxeles de una imagen (PNG LSB + AES-256-GCM):** oculta texto en los bits menos significativos (**LSB**) de los canales RGB sobre formato **PNG sin pérdida** (firma mágica `FLK1` + longitud + **CRC-32** + cifrado opcional con clave secreta) para que solo se vea una imagen normal y Felink pueda descifrar el texto oculto.
- Cálculo en vivo de capacidad máxima en bytes según la resolución de la imagen.
- Posibilidad de elegir imágenes tanto desde el dispositivo como desde tus **Imágenes privadas**, exportar el resultado como `.png` o guardarlo directamente cifrado dentro de la bóveda.
- Detección automática e inspección de mensajes ocultos al importar una imagen PNG, con copia segura del mensaje recuperado (limpieza automática del portapapeles en 30 s).

> **Consejo al compartir imágenes con mensaje oculto:** envíalas siempre como **Archivo / Documento** (sin compresión JPEG) en WhatsApp, Telegram u otras apps de mensajería para mantener intactos los bits de los píxeles.

---

## 3. Tecnologías utilizadas

| Tecnología | Finalidad |
|---|---|
| Dart & Flutter | Lenguaje y framework multiplataforma |
| `cryptography` | Cifrado autenticado AES-256-GCM y derivación PBKDF2-HMAC-SHA-256 |
| `image` | Decodificación de imágenes, generación de miniaturas y esteganografía LSB en PNG |
| `file_selector` | Diálogos nativos del sistema operativo para copias e imágenes |
| `path_provider` | Almacenamiento privado persistente en dispositivos móviles |
| `uuid` | Identificadores únicos UUID v4 |
| Flutter Test | Pruebas automatizadas unitarias y de widgets |

---

## 4. Compilación y pruebas

```bash
flutter analyze
flutter test
flutter build windows --release
flutter build apk --release
```

---

## 5. Aviso legal

Este proyecto se desarrolla con fines educativos y de ingeniería de software. Aunque aplica buenas prácticas criptográficas y pruebas automatizadas, no ha sido sometido a una auditoría de seguridad independiente y no debe considerarse certificado para uso crítico en producción.

---

## 6. Licencia

Felink se distribuye bajo la licencia libre **GNU General Public License v3.0 (GPLv3)**. Consulta el texto completo en [LICENSE](../../LICENSE).
