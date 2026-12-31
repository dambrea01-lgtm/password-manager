# 🐱🔐 Felink (antes Password Manager)

[🇬🇧 English](./README.md) · [🇪🇸 Español](./README.es.md)

**Felink** (*"Tus secretos, bajo su protección"*) es una plataforma libre (**GNU GPLv3**) de ciberseguridad personal pensada para acercar la privacidad digital a cualquier usuario: bóvedas cifradas de contraseñas, galería de imágenes privadas cifradas con AES-256-GCM y esteganografía de mensajes ocultos en píxeles PNG.

El proyecto se desarrolla de forma incremental, introduciendo nuevas funcionalidades y mejoras en cada versión, manteniendo el enfoque en los principios de ingeniería de software, la seguridad y la mantenibilidad.

A partir de la v0.3.0, el proyecto está realizando una transición de Java y JavaFX a Flutter y Dart, con el objetivo de establecer una aplicación multiplataforma para dispositivos de escritorio y móviles.

## 🎯 Propósito del proyecto

El propósito de este proyecto es desarrollar una aplicación para proteger información personal aplicando principios de ingeniería de software, entre ellos:

- Clean Architecture y separación de responsabilidades.
- Tratamiento seguro de datos y prácticas criptográficas.
- Pruebas automatizadas y código mantenible.
- Desarrollo con control de versiones y documentación estructurada.
- Evolución progresiva hacia una aplicación multiplataforma.
- Diseño modular para admitir diferentes tipos de información personal cifrada.

Este es un proyecto educativo y de desarrollo personal. Actualmente no está destinado a un uso en producción.

## 🚀 Versiones del proyecto

La aplicación se desarrolla mediante hitos organizados por versiones. Cada versión dispone de su propia documentación, donde se describen sus objetivos, funcionalidades, arquitectura y progreso de desarrollo.

| Versión | Estado | Descripción | Documentación |
|---|---|---|---|
| **v0.1.0** | Publicada | Aplicación Java funcional con interfaz de consola. | [English](./docs/v0.1.0/README.md) · [Español](./docs/v0.1.0/README.es.md) |
| **v0.2.0** | Publicada | Aplicación de escritorio JavaFX con gestión de espacios de contraseñas y distribución portable para Windows. | [English](./docs/v0.2.0/README.md) · [Español](./docs/v0.2.0/README.es.md) |
| **v0.3.0** | Publicada | Gestor de contraseñas multiplataforma en Flutter/Dart con soporte multi-bóveda, seguridad de sesión, copias cifradas y compilaciones para Windows y Android. | [English](./docs/v0.3.0/README.md) · [Español](./docs/v0.3.0/README.es.md) |
| **v0.4.0** | En desarrollo | Evolución a **Felink** (GNU GPLv3), mascota animada de ciberseguridad, bóveda modular por secciones, imágenes privadas cifradas AES-256-GCM y mensajes ocultos en píxeles PNG. | [English](./docs/v0.4.0/README.md) · [Español](./docs/v0.4.0/README.es.md) |
| **v0.5.0** | Planificada | Módulo de almacenamiento de documentos cifrados. | Documentación pendiente. |
| **v0.6.0** | Planificada | Módulo de diario privado y notas cifradas. | Documentación pendiente. |
| **v0.7.0** | Planificada | Módulo de gestión de contactos cifrados. | Documentación pendiente. |

### v0.1.0 — Primera versión

La primera versión publicada proporciona una aplicación Java funcional con interfaz de consola.

Sus principales funcionalidades incluyen:

- Validación y autenticación mediante contraseña maestra.
- Creación, desbloqueo y eliminación de espacios de contraseñas.
- Almacenamiento cifrado de credenciales.
- Creación, listado, visualización, edición y eliminación de credenciales.
- Generación segura de contraseñas.
- Soporte para inglés y español.
- Pruebas automatizadas con JUnit 5.

<details>
<summary>Más información sobre v0.1.0</summary>

Para consultar los detalles técnicos, instrucciones de configuración, consideraciones de seguridad y funcionalidades implementadas, visita la [documentación de la v0.1.0](./docs/v0.1.0/README.es.md).

</details>

### v0.2.0 — Aplicación de escritorio JavaFX

Esta versión transforma la aplicación original de consola en un gestor de contraseñas de escritorio con una interfaz gráfica desarrollada mediante JavaFX.

Las funcionalidades implementadas incluyen:

- Interfaz gráfica de escritorio.
- Creación, desbloqueo y eliminación de espacios de contraseñas.
- Autenticación mediante contraseña maestra.
- Creación y gestión de credenciales.
- Controles de visibilidad de contraseñas.
- Indicadores dinámicos de requisitos de contraseña.
- Soporte para inglés y español.
- Empaquetado de una aplicación portable para Windows con runtime Java incluido.

La aplicación puede copiarse a otro equipo Windows y ejecutarse sin necesidad de un IDE, Maven o una instalación independiente de Java.

<details>
<summary>Más información sobre v0.2.0</summary>

Para consultar capturas, instrucciones de configuración, detalles técnicos e información sobre su distribución, visita la [documentación de la v0.2.0](./docs/v0.2.0/README.es.md).

</details>

### v0.3.0 — Evolución multiplataforma con Flutter

Esta versión completa la transición tecnológica y arquitectónica de Java y JavaFX a Flutter y Dart, estableciendo una base multiplataforma mantenible para escritorio y móvil mientras conserva la implementación Java anterior dentro de `legacy/java/`.

Las funcionalidades implementadas incluyen:

- Migración completa a Flutter y Dart organizada siguiendo Clean Architecture.
- Gestión multi-bóveda con nombres personalizados, aislamiento criptográfico por bóveda, migración automática desde el formato anterior de bóveda única, renombrado, rotación opcional de contraseña maestra y eliminación forzada confirmando el nombre exacto.
- Búsqueda de credenciales en tiempo real (sin indexar contraseñas), ordenación, contador de credenciales y copia rápida de usuario y contraseña.
- Generador configurable de contraseñas (16–64 caracteres) e indicador de fortaleza en vivo.
- Exportación e importación de copias de seguridad cifradas (`.pmvault.json`) con autorización mediante contraseña maestra y explorador nativo de archivos (disponible tanto desde el menú principal como desde dentro de la bóveda).
- Protecciones de seguridad en ejecución: bloqueo automático tras 5 minutos de inactividad, limpieza automática del portapapeles a los 30 segundos (y al bloquear la sesión), retardo progresivo tras 3 intentos fallidos consecutivos de contraseña maestra y permisos restrictivos POSIX (`chmod 600`).
- Localización en vivo en español e inglés y suite de pruebas unitarias y de widgets (`flutter test`).
- Compilaciones `release` validadas para escritorio Windows (`flutter build windows --release`) y Android (`flutter build apk --release`).

<details>
<summary>Más información sobre v0.3.0</summary>

Para consultar los detalles técnicos, arquitectura, seguridad, tecnologías, instrucciones de compilación y hoja de ruta, visita la [documentación de la v0.3.0](./docs/v0.3.0/README.es.md).

</details>

### v0.4.0 — Felink (GNU GPLv3), Imágenes Cifradas y Mensajes Ocultos

Este hito transforma el proyecto en **Felink** (*"Tus secretos, bajo su protección"*) bajo licencia libre **GNU GPLv3**, estrenando una bóveda modular con mascota animada de ciberseguridad y dos nuevos módulos de privacidad:

- **Mejoras en Credenciales:** banner de salud de contraseñas en memoria (detecta contraseñas débiles y repetidas), insignias de fortaleza y reutilización en cada tarjeta, y vista rápida de contraseña con un clic.
- **Imágenes privadas cifradas:** fotos y miniaturas cifradas con AES-256-GCM en disco, limpieza de metadatos EXIF/GPS activada por defecto al importar, visor tipo carrusel con zoom y navegación por teclado, y exportación/importación `.flkimg` vinculada a la clave maestra de la bóveda origen.
- **Mensajes ocultos:** espacio guiado por pasos y colores con soporte para archivos cifrados `.flkmsg` y esteganografía en píxeles PNG sin pérdida (`FLK1` + CRC-32 + AES-256-GCM), con generador de clave fuerte, verificación automática de integridad tras incrustar y botón de limpieza rápida.
- **Seguridad de plataforma y UX:** protección anti-capturas `FLAG_SECURE` en Android, pie de menú felino de 4 iconos, exportación de bóveda sin volver a pedir clave estando desbloqueada, confirmación al volver al menú principal y tamaño mínimo de `400×680` en Windows.

<details>
<summary>Más información sobre v0.4.0</summary>

Para consultar todos los detalles técnicos, diseño criptográfico y compilación de la versión, visita la [documentación de la v0.4.0](./docs/v0.4.0/README.es.md).

</details>

## 🔮 Módulos futuros

Una vez establecida la base multiplataforma, se espera que el proyecto amplíe su alcance más allá de la gestión de contraseñas.

Cada módulo podrá incorporarse en una versión independiente, compartiendo los fundamentos de seguridad de la aplicación y ofreciendo funcionalidades específicas.

Los módulos previstos incluyen:

- **Cifrado de imágenes:** Protección de imágenes personales mediante cifrado.
- **Cifrado de documentos:** Protección de documentos y archivos privados.
- **Diario privado:** Almacenamiento cifrado de notas personales y entradas de diario.
- **Contactos cifrados:** Gestión y protección de información de contactos personales.

Estos módulos representan la hoja de ruta inicial de desarrollo y podrán evolucionar conforme avance el proyecto.

## 🏗️ Arquitectura

El proyecto sigue los principios de Clean Architecture para separar las reglas de negocio de los servicios de aplicación, la infraestructura y la interacción con el usuario.

Las principales responsabilidades arquitectónicas son:

- **Domain:** Modelos principales del negocio, reglas y contratos de repositorio.
- **Application:** Servicios de aplicación y casos de uso.
- **Infrastructure:** Persistencia, implementaciones criptográficas y dependencias externas.
- **Presentation:** Interfaz de usuario e interacción.
- **Configuration:** Creación de dependencias e inicialización de la aplicación.

La implementación original utiliza Java y JavaFX. A partir de la v0.3.0, la aplicación está migrando a Dart y Flutter.

La nueva arquitectura adaptará las responsabilidades existentes a las convenciones del ecosistema Dart y Flutter.

El objetivo arquitectónico es mantener la lógica de negocio independiente de la interfaz gráfica y facilitar la integración progresiva de nuevos módulos.

## 🛠️ Tecnologías

| Tecnología | Finalidad |
|---|---|
| Dart | Lenguaje de programación principal de v0.3.0 |
| Flutter | Framework de desarrollo multiplataforma |
| `cryptography` | Cifrado autenticado AES-256-GCM y PBKDF2-HMAC-SHA-256 en Dart |
| `image` | Decodificación de imágenes, miniaturas y esteganografía LSB en PNG sin pérdida |
| `uuid` | Generación de identificadores únicos UUID v4 en Dart |
| `file_selector` | Diálogos nativos del sistema operativo para exportar e importar copias cifradas |
| `path_provider` | Almacenamiento persistente específico de plataforma en dispositivos móviles |
| Flutter Test | Pruebas automatizadas unitarias y de widgets |
| Pub | Gestión de dependencias de Dart y Flutter |
| Java 17 / JavaFX | Implementación histórica conservada en `legacy/java/` (v0.1.0–v0.2.0) |
| Maven / JUnit 5 / Jackson | Herramientas y pruebas de la implementación Java heredada |
| Git y GitHub | Control de versiones y alojamiento del proyecto |
| IntelliJ IDEA | Entorno de desarrollo |

El stack tecnológico evolucionará conforme avance la migración de la aplicación a Flutter.

## 🗺️ Dirección de desarrollo

La hoja de ruta actual del proyecto es:

- **v0.1.0:** Establecer la funcionalidad principal de gestión de contraseñas y los flujos de trabajo mediante consola.
- **v0.2.0:** Desarrollar la aplicación de escritorio JavaFX y proporcionar un empaquetado portable para Windows.
- **v0.3.0:** Migrar la aplicación a Flutter y Dart, desarrollar una interfaz gráfica adaptable y multiplataforma, y establecer la nueva arquitectura.
- **v0.4.0:** Incorporar la gestión de imágenes cifradas.
- **v0.5.0:** Incorporar la gestión de documentos cifrados.
- **v0.6.0:** Incorporar un diario privado y notas cifradas.
- **v0.7.0:** Incorporar la gestión de contactos cifrados.

La hoja de ruta es un plan preliminar y podrá modificarse conforme avance el desarrollo.

## 📚 Documentación

La documentación está organizada por versiones dentro del directorio `docs/`.

Cada versión dispone de sus propios archivos README en inglés y español, lo que permite documentar de forma independiente los detalles de implementación, las decisiones técnicas y el progreso del desarrollo.

- [v0.1.0 — English](./docs/v0.1.0/README.md) · [Español](./docs/v0.1.0/README.es.md)
- [v0.2.0 — English](./docs/v0.2.0/README.md) · [Español](./docs/v0.2.0/README.es.md)
- [v0.3.0 — English](./docs/v0.3.0/README.md) · [Español](./docs/v0.3.0/README.es.md)
- [v0.4.0 — English](./docs/v0.4.0/README.md) · [Español](./docs/v0.4.0/README.es.md)

## ⚠️ Aviso legal

Este proyecto se desarrolla con fines educativos y de aprendizaje personal.

Aunque incorpora mecanismos criptográficos y prácticas de diseño orientadas a la seguridad, no ha sido sometido a una auditoría de seguridad profesional y no debe utilizarse para almacenar información real o sensible.

**No utilices contraseñas reales ni información confidencial con esta aplicación.**

## 📄 Licencia

Este proyecto es software libre distribuido bajo la licencia **GNU General Public License v3.0 (GPLv3)**. Puedes usarlo y compartirlo libremente; si modificas el código y distribuyes tu versión, debes publicar tus cambios bajo la misma licencia libre. Consulta [LICENSE](./LICENSE) para más detalles.