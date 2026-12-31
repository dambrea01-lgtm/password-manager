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
Al abrir o crear una bóveda, Felink abre directamente la vista **Inicio** en cuadrícula de **2 secciones por fila**, preparada para incorporar nuevos módulos en futuras versiones, acompañada de un **pie de menú fijo** con 4 iconos del mundo felino y la ciberseguridad (**Inicio**, **Exportar bóveda** sin volver a pedir clave al estar ya desbloqueada, **Editar bóveda** y **Menú principal** con confirmación Sí/No antes de bloquear la sesión):
1. **Credenciales:** tarjetas modernas de contraseñas cifradas con **banner de salud de contraseñas**, insignias de **fortaleza y contraseñas repetidas**, **vista rápida** en cada tarjeta, búsqueda (sin indexar contraseñas), ordenación, copia rápida (auto-borrado en 30 s) y generador configurable (16–64 caracteres).
2. **Imágenes privadas:** galería de fotografías cifradas con **AES-256-GCM**, **limpieza automática de metadatos EXIF/GPS** al importar, **visor tipo carrusel** (Anterior/Siguiente y teclas de dirección) y exportación/importación cifrada `.flkimg` vinculada a la clave maestra de la bóveda origen.
3. **Mensajes ocultos:** dos canales diferenciados por color con pasos numerados — archivos secretos cifrados (`.flkmsg`) y texto oculto en píxeles PNG con generador de claves, verificación automática de integridad y botón de limpieza rápida.

### Módulo de Imágenes Privadas Cifradas
- Importación de imágenes (PNG, JPG, WebP) desde el dispositivo con **eliminación de metadatos EXIF y ubicación GPS** activada por defecto (horneando la orientación para conservar fotos verticales intactas), así como importación de paquetes cifrados **`.flkimg`** para reconstruir imágenes en la galería privada.
- Cifrado completo con la clave maestra de la bóveda (**AES-256-GCM**, IV aleatorio único de 12 bytes y tag de autenticación de 16 bytes):
  - Metadatos cifrados (`images-index.json`, incluyendo título, notas y nombre original).
  - Imagen completa cifrada (`<id>.img.enc`) y miniatura cifrada (`<id>.thumb.enc`) dentro de `vaults/<vaultId>/images/`.
  - **Exportación `.flkimg` v2 vinculada a la bóveda:** cifra píxeles y metadatos directamente con la **clave maestra y el *salt* de la bóveda origen** (PBKDF2-HMAC-SHA-256, 600 000 iteraciones + AES-256-GCM). Ningún visor externo puede abrir el archivo `.flkimg`, e importarlo en cualquier bóveda siempre exige **la contraseña maestra de la bóveda que cifró la imagen**.
- Visor seguro integrado tipo **carrusel** con zoom (`InteractiveViewer`, botones Anterior/Siguiente, flechas de teclado y borrado de memoria al cambiar o cerrar), edición de título y notas, acceso directo a esteganografía, eliminación con confirmación y exportación cifrada `.flkimg`.
- Totalmente integrado con la **rotación de contraseña maestra** (re-cifra también todas las imágenes) y con las **copias de seguridad cifradas v2** (`.pmvault.json`, retrocompatibles con copias v1 de v0.3.0).

### Módulo de Mensajes Ocultos (`.flkmsg` y Esteganografía en Píxeles)
- **Canal 1 — Archivo secreto (`.flkmsg`):** crea un texto secreto, lo cifra con PBKDF2-HMAC-SHA-256 + AES-256-GCM y lo exporta como archivo `.flkmsg` ilegible fuera de Felink; permite importar cualquier `.flkmsg` y descifrarlo con su clave secreta.
- **Canal 2 — Texto en imagen (PNG LSB + AES-256-GCM):** oculta texto en los bits menos significativos (**LSB**) de los canales RGB sobre formato **PNG sin pérdida** (firma mágica `FLK1` + longitud + **CRC-32** + cifrado AES-256-GCM recomendado) para que solo se vea una foto normal y Felink pueda descifrar el texto oculto.
- **Generador de clave fuerte integrado**, copia rápida de clave con auto-borrado de 30 s, barra de capacidad en píxeles en vivo, **verificación automática de integridad tras generar el PNG** y botón **Limpiar** para borrar el resultado recuperado.
- Permite elegir imágenes desde el dispositivo o desde tus **Imágenes privadas**, exportar el resultado como `.png` o guardarlo directamente cifrado dentro de la bóveda.

### Protecciones de plataforma y sesión
- **Android `FLAG_SECURE`:** bloquea capturas de pantalla, grabación de pantalla y vistas previas sensibles en el selector de apps recientes de Android.
- **Tamaño mínimo de ventana en escritorio:** mínimo de `400×680` píxeles lógicos en Windows para mantener toda la interfaz legible y sin recortes.
- **Higiene de sesión:** bloqueo automático por 5 minutos de inactividad, diálogo de confirmación al salir, limpieza del portapapeles en 30 s y retardo progresivo ante intentos fallidos.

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
