# Gestor de contraseñas

[🇬🇧 English](./README.md) · [🇪🇸 Español](./README.es.md)

Gestor personal de contraseñas desarrollado en Java, centrado en el almacenamiento seguro de credenciales, la generación de contraseñas y una arquitectura de software limpia y mantenible.

El proyecto se desarrolla progresivamente, incorporando nuevas funcionalidades y mejoras en cada versión.

## 🎯 Propósito del proyecto

El objetivo de este proyecto es desarrollar un gestor de contraseñas aplicando principios de ingeniería del software, entre ellos:

- Clean Architecture y separación de responsabilidades.
- Gestión segura de contraseñas y prácticas criptográficas.
- Pruebas automatizadas y código mantenible.
- Desarrollo controlado mediante versiones y documentación estructurada.
- Evolución progresiva desde una aplicación de consola hacia una interfaz gráfica.

Se trata de un proyecto educativo y de desarrollo personal. Actualmente no está destinado a un uso en producción.

## 🚀 Versiones del proyecto

La aplicación se desarrolla mediante distintas versiones. Cada una dispone de su propia documentación, donde se describen sus funcionalidades, arquitectura y limitaciones.

| Versión | Estado | Descripción | Documentación |
|---|---|---|---|
| **v0.1.0** | Publicada | Primera versión funcional de la aplicación de consola. | [English](./docs/v0.1.0/README.md) · [Español](./docs/v0.1.0/README.es.md) |
| **v0.2.0** | Planificada | Mejora de la interfaz de consola y empaquetado como ejecutable independiente. | La documentación se añadirá durante el desarrollo. |
| **v0.3.0** | Futura | Integración prevista de una interfaz gráfica mediante Flutter y Dart. | La documentación se añadirá cuando comience esta etapa. |

### v0.1.0 — Primera versión

La primera versión de desarrollo publicada proporciona una aplicación funcional de consola desarrollada en Java, que puede ejecutarse desde el terminal de un IDE o mediante Maven.

Sus principales funcionalidades incluyen:

- Validación y autenticación mediante contraseña maestra.
- Creación, desbloqueo y eliminación del espacio de contraseñas.
- Almacenamiento cifrado de credenciales.
- Creación, listado, visualización, edición y eliminación de credenciales.
- Generación segura de contraseñas.
- Compatibilidad con los idiomas inglés y español.
- Pruebas automatizadas mediante JUnit 5.

Para consultar todos los detalles técnicos, instrucciones de instalación y ejecución, capturas de pantalla y funcionalidades implementadas, visita la [documentación de la versión v0.1.0](./docs/v0.1.0/README.es.md).

## 🏗️ Arquitectura

El proyecto sigue los principios de Clean Architecture para separar las reglas de negocio de los servicios de aplicación, la infraestructura y la interacción con el usuario.

Las principales capas arquitectónicas son:

- **Domain:** Modelos principales del negocio, reglas y contratos de repositorio.
- **Application:** Servicios de aplicación y casos de uso.
- **Infrastructure:** Persistencia, implementaciones criptográficas y dependencias externas.
- **Presentation:** Interfaz de consola e interacción con el usuario.

Esta estructura pretende facilitar el mantenimiento, las pruebas y la ampliación de la aplicación a medida que se desarrollen nuevas versiones.

## 🛠️ Tecnologías

| Tecnología | Finalidad |
|---|---|
| Java 17 | Lenguaje principal |
| Maven | Construcción y gestión de dependencias |
| JUnit 5 | Pruebas automatizadas |
| Jackson | Serialización y deserialización JSON |
| Java Cryptography APIs | Operaciones criptográficas |
| Git y GitHub | Control de versiones y alojamiento del proyecto |
| IntelliJ IDEA | Entorno de desarrollo |

## 🗺️ Evolución del proyecto

La evolución prevista del proyecto contempla las siguientes etapas:

- **v0.1.0:** Implementación de las funcionalidades principales de gestión de contraseñas y los flujos de trabajo de consola.
- **v0.2.0:** Mejora de la experiencia en terminal y empaquetado de la aplicación como ejecutable independiente.
- **v0.3.0:** Exploración de una interfaz gráfica para escritorio y dispositivos móviles mediante Flutter y Dart.

Estos objetivos representan la planificación actual y podrán evolucionar durante el desarrollo.

## 📚 Documentación

La documentación está organizada por versiones dentro del directorio `docs/`.

Cada versión dispone de sus propios archivos README en inglés y español. De esta forma, los detalles de implementación pueden documentarse de manera independiente sin sobrecargar la página principal del proyecto.

## ⚠️ Aviso

Este proyecto se desarrolla con fines educativos y de aprendizaje personal.

Aunque incorpora mecanismos criptográficos y prácticas de diseño orientadas a la seguridad, no ha sido sometido a una auditoría profesional de seguridad y no debe utilizarse para almacenar credenciales reales o información sensible.

**No utilices contraseñas reales ni información confidencial con esta aplicación.**

## 📄 Licencia

Actualmente, este proyecto no tiene especificada una licencia de código abierto.