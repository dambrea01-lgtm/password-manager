# 🔐 Password Manager

[🇬🇧 English](./README.md) · [🇪🇸 Español](./README.es.md)

Una aplicación de protección de información personal centrada en la gestión segura de contraseñas, el almacenamiento de datos cifrados y una arquitectura modular diseñada para incorporar futuras funcionalidades relacionadas con la seguridad.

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
| **v0.3.0** | En desarrollo | Migración a Flutter y desarrollo de una aplicación multiplataforma para escritorio y dispositivos móviles. | [English](./docs/v0.3.0/README.md) · [Español](./docs/v0.3.0/README.es.md) |
| **v0.4.0** | Planificada | Módulo de almacenamiento de imágenes cifradas. | Documentación pendiente. |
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

La tercera etapa de desarrollo representa una importante transición tecnológica y arquitectónica.

El proyecto está migrando de Java y JavaFX a Flutter y Dart, estableciendo una nueva base para el desarrollo de aplicaciones de escritorio y dispositivos móviles.

Los principales objetivos son:

- Sustituir la capa de presentación JavaFX por una interfaz desarrollada con Flutter.
- Desarrollar una experiencia gráfica adaptable y responsiva.
- Tener como objetivo Windows, Linux, macOS, Android e iOS.
- Adaptar la funcionalidad existente y las reglas de negocio a Dart.
- Reorganizar la aplicación siguiendo los principios de Clean Architecture.
- Reimplementar y validar la persistencia y la funcionalidad criptográfica.
- Establecer pruebas automatizadas para la nueva implementación.
- Conservar la aplicación Java anterior dentro de `legacy/java/`.

La nueva aplicación se desarrollará en la raíz del repositorio, mientras que la implementación Java permanecerá disponible como referencia histórica.

La migración no pretende ser una traducción mecánica del código fuente Java. La funcionalidad existente y las responsabilidades arquitectónicas se evaluarán y adaptarán a las convenciones de Flutter y Dart.

El objetivo es establecer una base multiplataforma mantenible que permita la futura ampliación del proyecto.

<details>
<summary>Más información sobre v0.3.0</summary>

Para consultar el plan de migración, los objetivos arquitectónicos, las tecnologías, la hoja de ruta y los detalles de implementación, visita la [documentación de la v0.3.0](./docs/v0.3.0/README.es.md).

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
| Java 17 | Implementación existente de la aplicación |
| JavaFX | Interfaz gráfica de escritorio en v0.2.0 |
| Dart | Lenguaje de programación principal de v0.3.0 |
| Flutter | Framework de desarrollo multiplataforma |
| Maven | Compilación y gestión de dependencias Java |
| JUnit 5 | Pruebas automatizadas de la implementación Java |
| Flutter Test | Pruebas automatizadas de la aplicación Flutter |
| Jackson | Serialización y deserialización JSON en la implementación Java |
| Java Cryptography APIs | Operaciones criptográficas de la implementación Java |
| Pub | Gestión de dependencias de Dart y Flutter |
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

## ⚠️ Aviso legal

Este proyecto se desarrolla con fines educativos y de aprendizaje personal.

Aunque incorpora mecanismos criptográficos y prácticas de diseño orientadas a la seguridad, no ha sido sometido a una auditoría de seguridad profesional y no debe utilizarse para almacenar información real o sensible.

**No utilices contraseñas reales ni información confidencial con esta aplicación.**

## 📄 Licencia

Actualmente, este proyecto no tiene especificada ninguna licencia de código abierto.