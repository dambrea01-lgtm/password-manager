# 🔐 Password Manager

[🇬🇧 English](./README.md) · [🇪🇸 Español](./README.es.md)

Una aplicación personal de protección de información centrada en la gestión segura de contraseñas, el almacenamiento cifrado de datos y una arquitectura modular preparada para incorporar futuras funcionalidades relacionadas con la seguridad.

El proyecto se desarrolla de forma incremental, introduciendo nuevas funcionalidades y mejoras en cada versión, manteniendo el enfoque en los principios de ingeniería del software, la seguridad y la facilidad de mantenimiento.

## 🎯 Propósito del proyecto

El objetivo de este proyecto es desarrollar una aplicación para proteger información personal aplicando principios de ingeniería del software, entre ellos:

- Clean Architecture y separación de responsabilidades.
- Gestión segura de datos y prácticas criptográficas.
- Pruebas automatizadas y código mantenible.
- Desarrollo mediante control de versiones y documentación estructurada.
- Evolución progresiva hacia una aplicación multiplataforma.
- Diseño modular para admitir diferentes tipos de información personal cifrada.

Este es un proyecto educativo y de desarrollo personal. Actualmente no está destinado a un uso en producción.

## 🚀 Versiones del proyecto

La aplicación se desarrolla mediante hitos organizados por versiones. Cada versión dispone de su propia documentación, donde se describen sus objetivos, funcionalidades, arquitectura y progreso de desarrollo.

| Versión | Estado | Descripción | Documentación |
|---|---|---|---|
| **v0.1.0** | Publicada | Primera aplicación funcional de consola desarrollada en Java. | [English](./docs/v0.1.0/README.md) · [Español](./docs/v0.1.0/README.es.md) |
| **v0.2.0** | Completada | Aplicación de escritorio con JavaFX, gestión del espacio de contraseñas y distribución portable para Windows. | [English](./docs/v0.2.0/README.md) · [Español](./docs/v0.2.0/README.es.md) |
| **v0.3.0** | En desarrollo | Migración a Flutter y desarrollo de una aplicación gráfica multiplataforma. | Documentación pendiente. |
| **v0.4.0** | Planificada | Módulo de cifrado y almacenamiento de imágenes. | Documentación pendiente. |
| **v0.5.0** | Planificada | Módulo de cifrado y almacenamiento de documentos. | Documentación pendiente. |
| **v0.6.0** | Planificada | Módulo de diario privado y notas cifradas. | Documentación pendiente. |
| **v0.7.0** | Planificada | Módulo de gestión de contactos cifrados. | Documentación pendiente. |

### v0.1.0 — Primera versión

La primera versión publicada proporciona una aplicación funcional de consola desarrollada en Java.

Sus principales funcionalidades incluyen:

- Validación y autenticación mediante contraseña maestra.
- Creación, desbloqueo y eliminación del espacio de contraseñas.
- Almacenamiento cifrado de credenciales.
- Creación, listado, visualización, edición y eliminación de credenciales.
- Generación segura de contraseñas.
- Soporte para los idiomas inglés y español.
- Pruebas automatizadas mediante JUnit 5.

<details>
<summary>Más información sobre v0.1.0</summary>

Para consultar los detalles técnicos, instrucciones de configuración, consideraciones de seguridad y funcionalidades implementadas, visita la [documentación de v0.1.0](./docs/v0.1.0/README.md).

</details>

### v0.2.0 — Aplicación de escritorio con JavaFX

Esta versión transforma la aplicación original de consola en un gestor de contraseñas de escritorio con una interfaz gráfica desarrollada mediante JavaFX.

Las funcionalidades implementadas incluyen:

- Interfaz gráfica de escritorio.
- Creación, desbloqueo y eliminación del espacio de contraseñas.
- Autenticación mediante contraseña maestra.
- Creación y gestión de credenciales.
- Controles para mostrar y ocultar contraseñas.
- Indicadores dinámicos de requisitos de contraseña.
- Soporte para los idiomas inglés y español.
- Generación de una aplicación portable para Windows con Java Runtime incluido.

La aplicación puede copiarse a otro equipo Windows y ejecutarse sin necesidad de un IDE, Maven o una instalación independiente de Java.

<details>
<summary>Más información sobre v0.2.0</summary>

Para consultar capturas de pantalla, instrucciones de uso, detalles técnicos e información sobre la distribución, visita la [documentación de v0.2.0](./docs/v0.2.0/README.md).

</details>

### v0.3.0 — Evolución multiplataforma con Flutter

La tercera etapa del desarrollo se centra en adaptar la aplicación existente a Flutter y Dart.

Los principales objetivos son:

- Sustituir la capa de presentación JavaFX por una interfaz desarrollada con Flutter.
- Adaptar las funcionalidades existentes a la nueva arquitectura.
- Mantener, siempre que sea posible, las reglas de negocio y las bases de seguridad ya establecidas.
- Desarrollar una experiencia gráfica coherente en las plataformas compatibles.
- Preparar la arquitectura para incorporar futuros módulos independientes.

El objetivo es evolucionar desde una aplicación de escritorio para Windows hacia una aplicación multiplataforma, manteniendo una separación clara entre presentación, lógica de negocio e infraestructura.

La documentación de esta versión se incorporará conforme avance el desarrollo.

## 🔮 Módulos futuros

Una vez establecida la base multiplataforma, el proyecto pretende ampliar sus funcionalidades más allá de la gestión de contraseñas.

Cada módulo podrá incorporarse en una versión independiente, compartiendo las bases de seguridad de la aplicación y ofreciendo funcionalidades específicas.

Los módulos previstos inicialmente son:

- **Cifrado de imágenes:** Protección de imágenes personales mediante cifrado.
- **Cifrado de documentos:** Protección de documentos y archivos privados.
- **Diario privado:** Almacenamiento cifrado de notas personales y entradas de diario.
- **Contactos cifrados:** Gestión y protección de información personal de contactos.

Estos módulos representan la planificación inicial y podrán evolucionar conforme avance el proyecto.

## 🏗️ Arquitectura

El proyecto sigue los principios de Clean Architecture para separar las reglas de negocio de los servicios de aplicación, la infraestructura y la interacción con el usuario.

Las principales capas arquitectónicas son:

- **Domain:** Modelos, reglas de negocio y contratos de repositorios.
- **Application:** Servicios de aplicación y casos de uso.
- **Infrastructure:** Persistencia, implementaciones criptográficas y dependencias externas.
- **Presentation:** Interfaz de usuario e interacción.

La implementación original utiliza Java y JavaFX. A partir de v0.3.0, la capa de presentación se adaptará a Flutter.

El objetivo arquitectónico es mantener la lógica de negocio independiente de la interfaz gráfica y facilitar la incorporación progresiva de nuevos módulos.

## 🛠️ Tecnologías

| Tecnología | Propósito |
|---|---|
| Java 17 | Implementación actual de la aplicación |
| JavaFX | Interfaz gráfica de escritorio en v0.2.0 |
| Flutter y Dart | Desarrollo multiplataforma en v0.3.0 |
| Maven | Construcción y gestión de dependencias de Java |
| JUnit 5 | Pruebas automatizadas |
| Jackson | Serialización y deserialización JSON |
| Java Cryptography APIs | Operaciones criptográficas de la implementación Java |
| Git y GitHub | Control de versiones y alojamiento del proyecto |
| IntelliJ IDEA | Entorno de desarrollo |

La pila tecnológica evolucionará conforme la aplicación se adapte a Flutter.

## 🗺️ Dirección del desarrollo

La hoja de ruta actual del proyecto es la siguiente:

- **v0.1.0:** Establecer las funcionalidades principales de gestión de contraseñas y los flujos de trabajo mediante consola.
- **v0.2.0:** Desarrollar la aplicación de escritorio con JavaFX y proporcionar una distribución portable para Windows.
- **v0.3.0:** Adaptar la aplicación existente a Flutter y desarrollar una interfaz gráfica multiplataforma.
- **v0.4.0:** Incorporar la gestión y el cifrado de imágenes.
- **v0.5.0:** Incorporar la gestión y el cifrado de documentos.
- **v0.6.0:** Incorporar un diario privado y notas cifradas.
- **v0.7.0:** Incorporar la gestión de contactos cifrados.

Esta hoja de ruta es una planificación inicial y puede modificarse conforme avance el desarrollo.

## 📚 Documentación

La documentación está organizada por versiones dentro del directorio `docs/`.

Cada versión dispone de sus propios archivos README en inglés y español, lo que permite documentar de forma independiente los detalles de implementación, las decisiones técnicas y el progreso del desarrollo.

- [v0.1.0 — English](./docs/v0.1.0/README.md) · [Español](./docs/v0.1.0/README.es.md)
- [v0.2.0 — English](./docs/v0.2.0/README.md) · [Español](./docs/v0.2.0/README.es.md)
- v0.3.0 — Documentación pendiente.

## ⚠️ Aviso

Este proyecto se desarrolla con fines educativos y de aprendizaje personal.

Aunque incorpora mecanismos criptográficos y prácticas de diseño orientadas a la seguridad, no ha sido sometido a una auditoría profesional de seguridad y no debe utilizarse para almacenar información real o sensible.

**No utilices contraseñas reales ni información confidencial con esta aplicación.**

## 📄 Licencia

Actualmente, este proyecto no tiene especificada ninguna licencia de código abierto.