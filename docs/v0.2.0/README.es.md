# 🔐 Password Manager — v0.2.0

> **DOCUMENTACIÓN DEL PROYECTO**
>
> [🏠 Página principal del proyecto](../../README.md)
>
> **Idioma de la documentación:** 🇪🇸 Español · [🇬🇧 English](./README.md)

---

## 1. Descripción general

Password Manager v0.2.0 transforma la aplicación original de línea de comandos en una aplicación de escritorio con interfaz gráfica desarrollada mediante JavaFX.

Esta versión se centra en mejorar la accesibilidad y la experiencia de usuario, conservando las bases de seguridad y los principios de Clean Architecture del proyecto.

La aplicación proporciona un entorno gráfico para crear y gestionar un único espacio de contraseñas y las credenciales almacenadas en él.

**Estado de la versión:** Preparación de la publicación.

### Características principales

- Interfaz gráfica de escritorio con JavaFX.
- Creación, desbloqueo y eliminación de un único espacio de contraseñas.
- Autenticación mediante contraseña maestra.
- Creación, consulta, edición y eliminación de credenciales.
- Controles para mostrar y ocultar contraseñas.
- Indicadores dinámicos de requisitos de contraseña.
- Interfaz en inglés y español.
- Selección dinámica del idioma.
- Aplicación portable para Windows con runtime de Java incluido.
- Tests automatizados con JUnit 5.

### Capturas de la aplicación

| Pantalla principal | Espacio de contraseñas |
|---|---|
| ![Pantalla principal](./images/main-screen.png) | ![Espacio de contraseñas](./images/password-space.png) |

| Crear credencial | Gestión de credenciales |
|---|---|
| ![Crear credencial](./images/create-credential.png) | ![Gestión de credenciales](./images/credential-management.png) |

## 2. Funcionalidades

### Interfaz gráfica de escritorio

La aplicación utiliza JavaFX y FXML para proporcionar una experiencia de escritorio.

Las funcionalidades implementadas incluyen:

- Ventana principal y navegación entre pantallas.
- Creación del espacio de contraseñas.
- Desbloqueo del espacio mediante contraseña maestra.
- Eliminación del espacio de contraseñas con confirmación.
- Creación y edición de credenciales.
- Consulta y eliminación de credenciales con confirmación.
- Controles para mostrar y ocultar contraseñas.
- Indicadores dinámicos de requisitos de contraseña.
- Validaciones y mensajes de error.
- Interacción mediante ratón y teclado.

### Gestión del espacio de contraseñas

La versión 0.2.0 admite **un único espacio de contraseñas**.

El usuario puede:

- Crear su espacio de contraseñas.
- Desbloquearlo mediante su contraseña maestra.
- Acceder a las credenciales almacenadas después de autenticarse correctamente.
- Eliminar el espacio de contraseñas con confirmación.

La gestión de varios espacios independientes no forma parte de esta versión.

### Gestión de credenciales

Las credenciales se gestionan desde la interfaz gráfica.

Las operaciones implementadas incluyen:

- Crear credenciales.
- Consultar credenciales almacenadas.
- Editar credenciales existentes.
- Eliminar credenciales con confirmación.

### Internacionalización

La interfaz gráfica admite dos idiomas:

- Inglés.
- Español.

La selección del idioma es dinámica y se gestiona mediante:

- `LanguageManager`
- `MessageProvider`

### Aplicación portable para Windows

La versión 0.2.0 incluye una aplicación portable para Windows generada mediante `jpackage`.

La aplicación portable incorpora su propio runtime de Java. Por tanto, el usuario no necesita instalar Java ni abrir un IDE para ejecutarla.

Para utilizarla:

1. Copiar la carpeta completa `PasswordManager` en la ubicación deseada.
2. Abrir la carpeta.
3. Ejecutar `PasswordManager.exe`.

La aplicación portable contiene:

```text
PasswordManager/
├── PasswordManager.exe
├── PasswordManager.ico
├── app/
└── runtime/
```

**Importante:** Es necesario copiar la carpeta completa, no solamente el archivo `.exe`. Los directorios `app/` y `runtime/` son necesarios.

No se necesita IntelliJ IDEA, Maven ni una instalación independiente de Java.

La aplicación portable se ha probado fuera del directorio del proyecto de desarrollo.

Los datos de la aplicación se almacenan de forma independiente a los archivos ejecutables, en el directorio de datos de aplicaciones del usuario actual.

## 3. Tecnologías utilizadas

| Tecnología | Finalidad |
|---|---|
| Java 17 | Lenguaje principal |
| JavaFX 21.0.6 | Interfaz gráfica de escritorio |
| FXML | Definición de vistas JavaFX |
| Maven 3.8.6 | Gestión de dependencias y construcción |
| JUnit 5.10.2 | Tests automatizados |
| Jackson 2.20.1 | Serialización y deserialización JSON |
| Java Cryptography APIs | Cifrado y derivación de claves |
| Git | Control de versiones |
| GitHub | Alojamiento del código y gestión de publicaciones |
| `jpackage` | Generación de la aplicación portable para Windows |

## 4. Arquitectura y principios de diseño

El proyecto continúa siguiendo los principios de Clean Architecture.

La capa de presentación está separada de las reglas de negocio, la persistencia y las implementaciones criptográficas.

Las principales responsabilidades arquitectónicas son:

- **Domain:** Modelos principales, reglas de negocio y contratos de repositorio.
- **Application:** Casos de uso, servicios de aplicación y puertos.
- **Infrastructure:** Persistencia, criptografía e implementaciones técnicas.
- **Presentation:** Vistas JavaFX, controladores, internacionalización e interacción con el usuario.
- **Configuration:** Creación y conexión de dependencias de la aplicación.

### Configuración de la aplicación

`ApplicationFactory` centraliza la creación y configuración de las dependencias de la aplicación.

`ApplicationDependencies` proporciona los servicios necesarios a la capa de presentación.

El punto de entrada de JavaFX inicializa las dependencias y ejecuta la interfaz gráfica.

### Arquitectura de internacionalización

La internacionalización se gestiona mediante dos componentes compartidos:

- `LanguageManager`: Mantiene el idioma seleccionado y notifica a los componentes interesados cuando cambia.
- `MessageProvider`: Recupera los mensajes traducidos mediante claves de internacionalización.

## 5. Seguridad

La seguridad continúa siendo un requisito fundamental del proyecto.

Se conservan las bases de seguridad establecidas en la versión v0.1.0, entre ellas:

- Cifrado AES-256-GCM.
- Derivación de claves mediante PBKDF2-HMAC-SHA-256.
- Autenticación mediante contraseña maestra.
- Generación de números aleatorios seguros.
- Protección de los datos sensibles durante las sesiones de la aplicación.

La interfaz gráfica incorpora también controles de visibilidad de contraseñas e indicadores de validación.

Los cambios relacionados con la seguridad cuentan con tests automatizados.

> Este proyecto no ha sido sometido a una auditoría de seguridad independiente. No debe considerarse certificado para su uso en producción.

## 6. Tests

El proyecto utiliza JUnit 5 para realizar tests automatizados.

Las pruebas abarcan el dominio, los servicios de aplicación, la persistencia y la funcionalidad JavaFX.

El ciclo de verificación de Maven se utiliza para compilar el proyecto y ejecutar los tests automatizados.

La aplicación portable también se ha ejecutado correctamente desde su directorio de generación y desde una ubicación independiente del proyecto.

## 7. Construcción y ejecución

### Ejecutar desde el entorno de desarrollo

Requisitos:

- Java 17.
- Maven 3.8.6.

Ejecutar la aplicación mediante:

```bash
mvn javafx:run
```

### Ejecutar los tests automatizados

Ejecutar:

```bash
mvn clean verify
```

### Generar la aplicación portable para Windows

En un entorno de desarrollo Windows compatible con JDK 17, ejecutar:

```bash
mvn clean verify
```

La aplicación portable se genera en:

```text
target/portable/PasswordManager/
```

Para ejecutar la aplicación:

```text
PasswordManager.exe
```

Para distribuir o trasladar la aplicación portable, copia la carpeta completa `PasswordManager`.

## 8. Hoja de ruta de desarrollo

| Etapa | Descripción | Estado |
|---|---|---|
| 1 | Integración de JavaFX y configuración de la aplicación | Completada |
| 2 | Ventana principal y navegación entre pantallas | Completada |
| 3 | Creación, desbloqueo y eliminación del espacio de contraseñas | Completada |
| 4 | Internacionalización en inglés y español | Completada |
| 5 | Creación, consulta, edición y eliminación de credenciales | Completada |
| 6 | Controles de visibilidad e indicadores de validación | Completada |
| 7 | Generación de la aplicación portable para Windows | Completada |
| 8 | Validación automatizada y manual | Completada |
| 9 | Documentación y preparación de la publicación | En curso |

## 9. Relación con otras versiones

| Versión | Objetivo principal | Estado |
|---|---|---|
| v0.1.0 | Gestor de contraseñas mediante línea de comandos | Publicada |
| v0.2.0 | Aplicación de escritorio JavaFX y distribución portable para Windows | Preparación de publicación |
| v0.3.0 | Interfaz gráfica multiplataforma basada en Flutter | Planificada |

### Versión anterior: v0.1.0

La primera versión estableció las funcionalidades principales de gestión de contraseñas, cifrado, autenticación, persistencia e interfaz de línea de comandos.

Consulta la [documentación de v0.1.0](../v0.1.0/README.md).

### Desarrollo futuro: v0.3.0

La siguiente etapa del desarrollo explorará la adaptación de la interfaz gráfica a Flutter.

El objetivo será proporcionar una experiencia multiplataforma para dispositivos de escritorio y móviles.

La arquitectura y la estrategia de integración se evaluarán durante el desarrollo de v0.3.0.

## 10. Estructura del proyecto

El proyecto sigue una arquitectura por capas organizada según las principales responsabilidades de la aplicación.

```text
password-manager/
├── src/
│   ├── main/
│   │   ├── java/com/passwordmanager/
│   │   │   ├── application/
│   │   │   │   ├── port/
│   │   │   │   └── service/
│   │   │   ├── config/
│   │   │   ├── domain/
│   │   │   │   ├── model/
│   │   │   │   └── repository/
│   │   │   ├── infrastructure/
│   │   │   │   ├── persistence/
│   │   │   │   └── security/
│   │   │   └── presentation/
│   │   │       ├── console/
│   │   │       ├── localization/
│   │   │       └── javafx/
│   │   └── resources/
│   └── test/
├── docs/
│   ├── v0.1.0/
│   └── v0.2.0/
│       ├── images/
│       ├── README.md
│       └── README.es.md
├── pom.xml
├── README.md
└── README.es.md
```

> Esta es una representación simplificada de la estructura principal del proyecto, no un listado exhaustivo de todos los archivos.

## 11. Aviso legal

Este proyecto se desarrolla con fines educativos y de ingeniería de software.

Aunque la seguridad y las buenas prácticas de desarrollo son prioridades importantes, la aplicación no ha sido auditada ni certificada de forma independiente. Los usuarios no deberían confiar en un proyecto de desarrollo sin auditar como único medio para proteger credenciales críticas.

## 12. Licencia

Este proyecto todavía no tiene una licencia especificada. Todos los derechos permanecen con sus respectivos propietarios mientras no se añada explícitamente una licencia al repositorio.