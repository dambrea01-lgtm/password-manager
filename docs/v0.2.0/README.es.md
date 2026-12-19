# 🔐 Password Manager — v0.2.0

> **DOCUMENTACIÓN DEL PROYECTO**
>
> [🏠 Página principal del proyecto](../../README.md)
>
> **Idioma de documentación:** [🇬🇧 English](./README.md) · 🇪🇸 Español

---

## 1. Descripción general

Password Manager v0.2.0 representa la siguiente etapa de desarrollo del proyecto.

Mientras que v0.1.0 introdujo un gestor de contraseñas funcional mediante línea de comandos, v0.2.0 se centra en transformarlo en una aplicación de escritorio con una interfaz gráfica desarrollada con JavaFX.

Los principales objetivos son ofrecer una experiencia más accesible, permitir la gestión de múltiples espacios de contraseñas independientes, incorporar nuevas funcionalidades y distribuir la aplicación como un ejecutable independiente.

**Estado de la versión:** En desarrollo.

### Estado actual de implementación

Se han implementado la integración inicial de JavaFX y las primeras pantallas interactivas de la aplicación de escritorio.

El trabajo completado incluye:

- Integración de JavaFX 21.0.6 con Maven.
- Punto de entrada de la aplicación JavaFX.
- Ventana principal implementada mediante FXML.
- Controlador principal conectado con la capa de servicios de aplicación.
- Pantalla de creación de espacios de contraseñas.
- Navegación entre la pantalla principal y la pantalla de creación.
- Controles para mostrar y ocultar la contraseña maestra.
- Indicadores visuales dinámicos de los requisitos de contraseña.
- Interfaz gráfica bilingüe en inglés y español.
- Selección dinámica del idioma mediante un selector.
- Componentes compartidos de localización mediante `LanguageManager` y `MessageProvider`.
- Creación de dependencias mediante `ApplicationFactory`.
- Tests unitarios de controladores JavaFX con JUnit 5.
- Ejecución satisfactoria del ciclo completo de verificación de Maven.

La gestión de múltiples espacios de contraseñas, las pantallas de administración de credenciales, las funcionalidades adicionales y el empaquetado independiente continúan en desarrollo.

## 2. Objetivos principales

El desarrollo se organiza en torno a cuatro objetivos principales.

### Interfaz gráfica de escritorio

Sustituir la experiencia basada exclusivamente en línea de comandos por una aplicación de escritorio desarrollada con JavaFX.

La interfaz prevista incluirá:

- Una ventana principal con navegación interactiva.
- Formularios para crear, consultar, modificar y eliminar credenciales.
- Controles de visibilidad de contraseñas.
- Diálogos de confirmación, validación y mensajes de error.
- Interacción mediante ratón y teclado.
- Un diseño visual coherente entre las distintas pantallas.

La ventana principal y la pantalla de creación de espacios de contraseñas ya están implementadas.

La pantalla de creación incluye confirmación de contraseña maestra, controles de visibilidad e indicadores visuales de los requisitos de contraseña.

Las pantallas de administración de credenciales y los componentes restantes de la interfaz siguen pendientes.

La capa de presentación permanecerá separada de las reglas de negocio y de la funcionalidad de aplicación.

### Múltiples espacios de contraseñas

Ampliar la implementación actual, basada en un único espacio, para permitir la gestión de múltiples espacios independientes.

Los usuarios deberán poder crear, identificar, seleccionar, desbloquear, bloquear y eliminar espacios individuales. Cada espacio deberá mantener una separación adecuada de sus credenciales y datos de autenticación.

La estructura de almacenamiento, el mecanismo de identificación, el modelo de autenticación y la estrategia de migración se definirán antes de su implementación.

La compatibilidad con los datos existentes de v0.1.0 será evaluada, no asumida.

### Funcionalidades adicionales de gestión de contraseñas

La nueva interfaz permitirá mejorar la organización y administración de credenciales.

Entre las posibles incorporaciones se encuentran:

- Búsqueda de credenciales.
- Categorías, etiquetas y favoritos.
- Indicadores de fortaleza de contraseñas.
- Integración mejorada del generador de contraseñas.
- Compatibilidad con el portapapeles y borrado automático cuando sea técnicamente viable.
- Mejoras en la organización y presentación de credenciales.

El conjunto definitivo de funcionalidades se seleccionará durante el desarrollo, teniendo en cuenta la complejidad, la seguridad y los requisitos de pruebas.

### Ejecutable independiente y distribución

La aplicación deberá poder iniciarse sin necesidad de abrir un IDE ni ejecutar manualmente comandos de Maven.

Los objetivos de empaquetado son:

- Proporcionar una aplicación de escritorio independiente.
- Permitir su ejecución directa.
- Evaluar herramientas de empaquetado de Java como `jpackage`.
- Investigar los requisitos específicos de distribución de cada plataforma.

Los sistemas operativos y formatos de distribución compatibles se determinarán durante la implementación y las pruebas.

## 3. Tecnologías utilizadas

| Tecnología | Finalidad |
|---|---|
| Java 17 | Lenguaje principal de programación |
| JavaFX 21.0.6 | Interfaz gráfica de escritorio |
| FXML | Definición de vistas JavaFX |
| Maven 3.8.6 | Gestión de dependencias y construcción |
| JUnit 5.10.2 | Pruebas automatizadas |
| Jackson 2.20.1 | Serialización y deserialización JSON |
| Java Cryptography APIs | Cifrado, derivación de claves y generación aleatoria segura |
| Git | Control de versiones |
| GitHub | Alojamiento del código y gestión de versiones |
| `jpackage` | Empaquetado de aplicación independiente (en evaluación) |

Las dependencias de JavaFX se han configurado mediante Maven, incluyendo JavaFX Controls y el soporte FXML.

## 4. Arquitectura y principios de diseño

El proyecto continúa siguiendo los principios de Clean Architecture.

La interfaz gráfica no debe contener reglas de negocio ni implementar directamente operaciones criptográficas. Los controladores y las vistas JavaFX se comunican con la capa de aplicación, manteniendo las implementaciones de persistencia y criptografía detrás de los límites arquitectónicos correspondientes.

Las principales responsabilidades se mantienen:

- **Domain:** Modelos principales, reglas de negocio y contratos de repositorio.
- **Application:** Casos de uso, servicios de aplicación y puertos.
- **Infrastructure:** Persistencia, criptografía e implementaciones técnicas externas.
- **Presentation:** Vistas JavaFX, controladores, localización e interacción con el usuario.
- **Configuration:** Creación y conexión de dependencias de la aplicación.

El punto de entrada de JavaFX inicializa las dependencias de la aplicación y proporciona los servicios necesarios a la capa de presentación.

Siempre que sea posible, se reutilizará la funcionalidad existente de las capas de dominio y aplicación.

### Arquitectura de localización

La interfaz gráfica admite inglés y español.

La localización se gestiona mediante dos componentes compartidos:

- `LanguageManager`: Mantiene el idioma seleccionado de la aplicación y notifica a los componentes interesados cuando cambia.
- `MessageProvider`: Recupera los mensajes traducidos mediante claves de localización.

Los controladores JavaFX utilizan estos componentes para actualizar dinámicamente los textos visibles de la interfaz sin duplicar la lógica de traducción.

Este mecanismo mantiene la gestión de idiomas separada de la lógica de negocio de la aplicación.

### Arquitectura futura

Esta separación también permitirá facilitar la evolución del proyecto a largo plazo.

Flutter está previsto para v0.3.0, pero no se asumirá la reutilización directa de clases Java desde Dart. El mecanismo de integración se evaluará durante esa futura etapa.

## 5. Objetivos de seguridad

La seguridad continúa siendo un requisito fundamental durante esta versión.

Los fundamentos de seguridad establecidos en v0.1.0 deberán conservarse y revisarse a medida que evolucione la aplicación. Entre ellos se encuentran el cifrado AES-256-GCM, la derivación de claves PBKDF2-HMAC-SHA-256, la autenticación mediante contraseña maestra, la generación aleatoria segura y la protección de datos sensibles durante las sesiones de aplicación.

Se prestará especial atención a:

- Aislamiento entre espacios de contraseñas.
- Autenticación y gestión de sesiones al cambiar de espacio.
- Tratamiento de datos sensibles en los controles gráficos.
- Exposición de información mediante el portapapeles.
- Consistencia de persistencia y gestión de errores.

Las nuevas funcionalidades no deberán debilitar el modelo de seguridad existente. Los cambios relacionados con la seguridad requerirán pruebas automatizadas adecuadas.

## 6. Hoja de ruta de desarrollo

Las etapas de desarrollo se organizan de la siguiente manera:

| Etapa | Descripción | Estado |
|---|---|---|
| 1 | Revisión de arquitectura e integración de JavaFX | Completada |
| 2 | Ventana inicial de JavaFX e integración de controladores | Completada |
| 3 | Interfaz de creación de espacios de contraseñas y navegación | Completada |
| 4 | Interfaz bilingüe y selección dinámica de idioma | Completada |
| 5 | Múltiples espacios de contraseñas y ciclo de autenticación | Pendiente |
| 6 | Pantallas de gestión de credenciales y navegación | Pendiente |
| 7 | Funcionalidades adicionales de gestión de contraseñas | Pendiente |
| 8 | Empaquetado independiente y distribución | Pendiente |
| 9 | Validación final, documentación y lanzamiento | Pendiente |

### Trabajo completado

La implementación inicial de JavaFX ha establecido los fundamentos de la aplicación de escritorio:

- Configuración de JavaFX 21.0.6 y soporte FXML.
- Creación del punto de entrada de la aplicación JavaFX.
- Implementación de la ventana principal mediante FXML.
- Creación e integración del controlador principal.
- Conexión del controlador con `VaultService`.
- Incorporación de `ApplicationFactory` para crear las dependencias de aplicación.
- Implementación de la pantalla de creación de espacios de contraseñas.
- Incorporación de navegación entre la pantalla principal y la pantalla de creación.
- Implementación de controles para mostrar y ocultar la contraseña maestra.
- Incorporación de indicadores dinámicos de requisitos de contraseña.
- Integración de la localización en inglés y español.
- Implementación de la selección dinámica de idioma.
- Incorporación de los componentes compartidos `LanguageManager` y `MessageProvider`.
- Incorporación de pruebas unitarias para los controladores JavaFX.
- Ejecución satisfactoria de `mvn clean verify`.

### Próximos objetivos de desarrollo

Las siguientes etapas se centrarán en definir e implementar múltiples espacios de contraseñas, incluyendo su estructura de almacenamiento, identificación, autenticación y gestión de sesiones.

Una vez establecida esta funcionalidad, el desarrollo continuará con el flujo gráfico de gestión de credenciales y las demás funcionalidades previstas para la interfaz.

## 7. Estrategia de pruebas

Las pruebas continúan utilizando JUnit 5.

El alcance de las pruebas incluye:

- Pruebas unitarias de dominio y aplicación.
- Pruebas de persistencia.
- Aislamiento entre múltiples espacios.
- Autenticación y gestión de sesiones.
- Pruebas de controladores e interacción JavaFX cuando corresponda.
- Pruebas de localización y selección de idioma.
- Pruebas de integración de flujos completos.

Las pruebas de los controladores JavaFX cubren comportamientos importantes de la aplicación, incluyendo la gestión de dependencias de servicios, la inicialización de pantallas, la validación durante la creación de espacios y los indicadores de requisitos de contraseña.

El ciclo completo de verificación de Maven se ha ejecutado satisfactoriamente después de la última integración de localización.

Cuando el empaquetado independiente esté disponible, también se realizarán pruebas manuales fuera del entorno de desarrollo.

Las pruebas existentes deberán continuar pasando, salvo que un cambio arquitectónico deliberado requiera adaptarlas. La versión no se considerará terminada hasta completar las validaciones automatizadas y manuales correspondientes.

## 8. Relación con otras versiones

| Versión | Enfoque principal | Estado |
|---|---|---|
| v0.1.0 | Gestor de contraseñas mediante línea de comandos con un único espacio | Publicada |
| v0.2.0 | Aplicación de escritorio JavaFX, múltiples espacios y empaquetado independiente | En desarrollo |
| v0.3.0 | Interfaz multiplataforma basada en Flutter | Futura |

### Versión anterior: v0.1.0

La primera versión estableció la funcionalidad principal de gestión de contraseñas, cifrado, autenticación, persistencia e interfaz bilingüe mediante línea de comandos.

Consulta la [documentación de v0.1.0](../v0.1.0/README.md).

### Desarrollo futuro: v0.3.0

El objetivo a largo plazo es explorar una experiencia multiplataforma utilizando Flutter y Dart, incluyendo interfaces de escritorio y dispositivos móviles.

La arquitectura de integración se evaluará cuando comience el desarrollo de v0.3.0.

## 9. Estructura del proyecto

La estructura del proyecto está evolucionando a medida que se incorporan JavaFX, la localización y la funcionalidad de múltiples espacios.

Las principales áreas arquitectónicas actuales incluyen:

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
│   │   │           ├── controller/
│   │   │           ├── view/
│   │   │           └── PasswordManagerApplication.java
│   │   └── resources/
│   └── test/
│       └── java/com/passwordmanager/
│           └── presentation/javafx/controller/
├── docs/
│   ├── v0.1.0/
│   └── v0.2.0/
├── pom.xml
├── README.md
└── README.es.md
```

<details>
<summary>Notas sobre la estructura del proyecto</summary>

Esta representación muestra las principales áreas arquitectónicas, no un listado exhaustivo de todos los archivos fuente.

Los directorios, paquetes y recursos pueden evolucionar a medida que avance la implementación.

</details>

## 10. Criterios de lanzamiento

La versión v0.2.0 se considerará preparada cuando:

- La aplicación de escritorio JavaFX sea funcional.
- Se puedan gestionar múltiples espacios de contraseñas de forma segura.
- La funcionalidad existente de gestión de contraseñas esté disponible mediante la interfaz gráfica.
- Las funcionalidades adicionales seleccionadas estén implementadas y probadas.
- La interfaz bilingüe funcione correctamente.
- Exista un ejecutable independiente o un paquete de aplicación compatible.
- La aplicación haya sido probada fuera del entorno de desarrollo.
- La documentación y la información de lanzamiento estén completas.

Estos son requisitos previstos para el lanzamiento, no afirmaciones sobre funcionalidades actualmente implementadas.

## 11. Aviso legal

Este proyecto se desarrolla con fines educativos y de ingeniería de software.

Aunque la seguridad y las buenas prácticas de desarrollo son prioridades fundamentales, la aplicación no ha sido auditada ni certificada de forma independiente para uso en producción. Los usuarios no deberían confiar en un proyecto de desarrollo no auditado como único medio para proteger credenciales críticas.

## 12. Licencia

Este proyecto todavía no tiene una licencia especificada. Todos los derechos permanecen con sus respectivos propietarios, salvo que se añada explícitamente una licencia al repositorio.