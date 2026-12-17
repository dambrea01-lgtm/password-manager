# 🔐 Gestor de contraseñas

[🇬🇧 English](./README.md) · [🇪🇸 Español](./README.es.md)

Gestor personal de contraseñas desarrollado en Java, centrado en el almacenamiento seguro de credenciales, la generación de contraseñas y una arquitectura de software limpia y mantenible.

El proyecto se desarrolla de forma incremental, incorporando nuevas funcionalidades y mejoras en cada versión.

## 🎯 Propósito del proyecto

El objetivo de este proyecto es desarrollar un gestor de contraseñas aplicando principios de ingeniería del software, entre ellos:

- Clean Architecture y separación de responsabilidades.
- Gestión segura de contraseñas y buenas prácticas criptográficas.
- Testing automatizado y código mantenible.
- Desarrollo controlado mediante versiones y documentación estructurada.
- Evolución progresiva desde una aplicación de consola hacia una interfaz gráfica.

Se trata de un proyecto educativo y de desarrollo personal. Actualmente no está destinado a un uso en producción.

## 🚀 Versiones del proyecto

La aplicación evoluciona mediante versiones que representan distintas etapas de desarrollo. Cada versión dispone de su propia documentación, donde se describen sus objetivos, funcionalidades, arquitectura y progreso.

| Versión | Estado | Descripción | Documentación |
|---|---|---|---|
| **v0.1.0** | Publicada | Primera aplicación funcional de consola desarrollada en Java. | [English](./docs/v0.1.0/README.md) · [Español](./docs/v0.1.0/README.es.md) |
| **v0.2.0** | En desarrollo | Aplicación de escritorio JavaFX, múltiples espacios de contraseñas y empaquetado como ejecutable independiente. | [English](./docs/v0.2.0/README.md) · [Español](./docs/v0.2.0/README.es.md) |
| **v0.3.0** | Futura | Interfaz gráfica multiplataforma mediante Flutter y Dart. | Documentación pendiente. |

### v0.1.0 — Primera versión

La primera versión publicada ofrece una aplicación funcional de consola desarrollada en Java, que puede ejecutarse desde el terminal de un IDE o mediante Maven.

Sus principales funcionalidades incluyen:

- Validación y autenticación mediante contraseña maestra.
- Creación, desbloqueo y eliminación de un espacio de contraseñas.
- Almacenamiento cifrado de credenciales.
- Creación, listado, visualización, edición y eliminación de credenciales.
- Generación segura de contraseñas.
- Soporte para inglés y español.
- Pruebas automatizadas mediante JUnit 5.

<details>
<summary>Más información sobre v0.1.0</summary>

Para consultar los detalles técnicos, instrucciones de configuración, capturas de la aplicación, consideraciones de seguridad y funcionalidades implementadas, visita la [documentación de v0.1.0](./docs/v0.1.0/README.es.md).

</details>

### v0.2.0 — Aplicación de escritorio

La segunda etapa de desarrollo pretende transformar la aplicación de consola en un gestor de contraseñas de escritorio con una interfaz gráfica desarrollada mediante JavaFX.

Principales objetivos de desarrollo:

- Interfaz gráfica moderna de escritorio.
- Interacción mediante ratón y teclado.
- Múltiples espacios de contraseñas independientes.
- Mejor organización y gestión de credenciales.
- Nuevas funcionalidades para el gestor de contraseñas.
- Empaquetado como ejecutable independiente.

<details>
<summary>Más información sobre v0.2.0</summary>

El plan de desarrollo incluye revisar la arquitectura existente, integrar JavaFX, implementar múltiples espacios de contraseñas, construir la interfaz gráfica, ampliar las funcionalidades y preparar la distribución de la aplicación.

Los fundamentos de seguridad y los principios de Clean Architecture seguirán siendo elementos centrales de la implementación.

Consulta la [documentación de desarrollo de v0.2.0](./docs/v0.2.0/README.es.md) para conocer la hoja de ruta y los objetivos técnicos completos.

</details>

### v0.3.0 — Evolución multiplataforma

El objetivo a largo plazo es explorar Flutter y Dart para desarrollar una experiencia gráfica más avanzada y adaptable a diferentes plataformas de escritorio y dispositivos móviles.

La integración entre Flutter y la funcionalidad existente de la aplicación se evaluará durante esta futura etapa.

## 🏗️ Arquitectura

El proyecto sigue los principios de Clean Architecture para separar las reglas de negocio de los servicios de aplicación, la infraestructura y la interacción con el usuario.

Las principales capas arquitectónicas son:

- **Domain:** Modelos principales, reglas de negocio y contratos de repositorio.
- **Application:** Servicios de aplicación y casos de uso.
- **Infrastructure:** Persistencia, implementaciones criptográficas y dependencias externas.
- **Presentation:** Interfaz de usuario e interacción.

La capa de presentación evolucionará desde la actual interfaz de consola hacia JavaFX en v0.2.0.

Esta separación también pretende facilitar la futura integración de una interfaz desarrollada con Flutter sin acoplar la funcionalidad principal de la aplicación a una tecnología de presentación concreta.

## 🛠️ Tecnologías

| Tecnología | Finalidad |
|---|---|
| Java 17 | Lenguaje principal |
| JavaFX | Interfaz gráfica de escritorio prevista para v0.2.0 |
| Maven | Construcción y gestión de dependencias |
| JUnit 5 | Testing automatizado |
| Jackson | Serialización y deserialización JSON |
| APIs criptográficas de Java | Operaciones criptográficas |
| Git y GitHub | Control de versiones y alojamiento del proyecto |
| IntelliJ IDEA | Entorno de desarrollo |
| Flutter y Dart | Interfaz multiplataforma prevista para v0.3.0 |

JavaFX y Flutter forman parte de la evolución planificada del proyecto y no deben interpretarse como funcionalidades ya implementadas.

## 🗺️ Dirección de desarrollo

El proyecto tiene previsto evolucionar a través de las siguientes etapas:

- **v0.1.0:** Establecer las funcionalidades principales de gestión de contraseñas y los flujos de trabajo mediante consola.
- **v0.2.0:** Desarrollar una aplicación de escritorio JavaFX, introducir múltiples espacios de contraseñas, ampliar las funcionalidades del gestor y ofrecer un ejecutable independiente.
- **v0.3.0:** Explorar una interfaz gráfica multiplataforma mediante Flutter y Dart.

Estos objetivos podrán evolucionar a medida que avance el proyecto.

## 📚 Documentación

La documentación está organizada por versiones dentro del directorio `docs/`.

Cada versión dispone de sus propios archivos README en inglés y español, lo que permite documentar de forma independiente los detalles de implementación, las decisiones técnicas y el progreso del desarrollo.

- [v0.1.0 — English](./docs/v0.1.0/README.md) · [Español](./docs/v0.1.0/README.es.md)
- [v0.2.0 — English](./docs/v0.2.0/README.md) · [Español](./docs/v0.2.0/README.es.md)

## ⚠️ Aviso legal y de seguridad

Este proyecto se desarrolla con fines educativos y de aprendizaje personal.

Aunque incorpora mecanismos criptográficos y prácticas de diseño orientadas a la seguridad, no ha sido sometido a una auditoría profesional de seguridad y no debe utilizarse para almacenar credenciales reales o sensibles.

**No utilices contraseñas reales ni información confidencial con esta aplicación.**

## 📄 Licencia

Actualmente no se ha especificado ninguna licencia de código abierto para este proyecto.