# 🔐 Gestor de contraseñas — v0.2.0

> **DOCUMENTACIÓN DEL PROYECTO**
>
> [🏠 Página principal del proyecto](../../README.md)
>
> **Idioma de documentación:** 🇪🇸 Español · [🇬🇧 English](./README.md)

---

## 1. Descripción general

Password Manager v0.2.0 representa la siguiente etapa de desarrollo del proyecto.

Mientras que la versión v0.1.0 introdujo un gestor de contraseñas funcional mediante línea de comandos, la versión v0.2.0 se centra en transformarlo en una aplicación de escritorio con una interfaz gráfica desarrollada con JavaFX.

Los objetivos principales son ofrecer una experiencia más accesible, permitir gestionar múltiples espacios de contraseñas independientes, incorporar funcionalidades adicionales de gestión y distribuir la aplicación como un paquete independiente.

**Estado de la versión:** En desarrollo.

### Estado actual de la implementación

La aplicación de escritorio JavaFX inicial y sus principales flujos de gestión de contraseñas ya están implementados.

El trabajo completado incluye:

- Integración de JavaFX 21.0.6 con Maven.
- Punto de entrada de la aplicación JavaFX.
- Ventana principal implementada con FXML.
- Creación de dependencias de aplicación mediante `ApplicationFactory`.
- Centralización de dependencias mediante `ApplicationDependencies`.
- Navegación entre la pantalla principal y las pantallas de gestión de contraseñas.
- Creación del espacio de contraseñas.
- Autenticación mediante contraseña maestra y desbloqueo del espacio.
- Eliminación del espacio de contraseñas con confirmación.
- Controles para mostrar y ocultar contraseñas.
- Indicadores dinámicos de requisitos de contraseña.
- Interfaz gráfica bilingüe en español e inglés.
- Selección dinámica del idioma.
- Componentes compartidos de localización mediante `LanguageManager` y `MessageProvider`.
- Creación de credenciales.
- Edición de credenciales.
- Visualización de contraseñas guardadas.
- Eliminación de credenciales con confirmación.
- Presentación y selección de credenciales en la interfaz.
- Pruebas de controladores JavaFX con JUnit 5.
- Ejecución satisfactoria del ciclo de verificación de Maven durante el desarrollo.

La implementación actual permite gestionar un único espacio de contraseñas. La gestión de múltiples espacios independientes, las funcionalidades adicionales y el empaquetado independiente continúan pendientes.

## 2. Objetivos principales

El desarrollo se organiza en torno a cuatro objetivos principales.

### Interfaz gráfica de escritorio

Sustituir la experiencia basada exclusivamente en línea de comandos por una aplicación de escritorio desarrollada con JavaFX.

La interfaz incluye:

- Una ventana principal con navegación interactiva.
- Una pantalla de creación del espacio de contraseñas.
- Pantallas para desbloquear y eliminar el espacio.
- Formularios para crear y editar credenciales.
- Flujos para consultar y eliminar credenciales.
- Controles para mostrar y ocultar contraseñas.
- Diálogos de confirmación, validaciones y mensajes de error.
- Interacción mediante ratón y teclado.
- Localización en español e inglés.

La ventana principal y las pantallas de gestión de contraseñas ya están implementadas.

Actualmente, la aplicación permite crear, desbloquear y eliminar un espacio de contraseñas, así como crear, consultar, editar y eliminar credenciales.

La capa de presentación permanece separada de las reglas de negocio y de la funcionalidad de la aplicación.

### Múltiples espacios de contraseñas

Ampliar la implementación actual, que utiliza un único espacio, para permitir gestionar múltiples espacios independientes.

El usuario podrá crear, identificar, seleccionar, desbloquear, bloquear y eliminar espacios individuales. Cada espacio deberá mantener una separación adecuada de sus credenciales y datos de autenticación.

La estructura de almacenamiento, el mecanismo de identificación, el modelo de autenticación y la estrategia de migración deberán definirse antes de su implementación.

La compatibilidad con los datos existentes de v0.1.0 se evaluará, no se dará por supuesta.

Esta funcionalidad sigue pendiente y constituye uno de los objetivos obligatorios para el lanzamiento de v0.2.0.

### Nuevas funcionalidades de gestión

La nueva interfaz proporciona una base para mejorar la organización y gestión de las credenciales.

Entre las posibles incorporaciones se encuentran:

- Búsqueda de credenciales.
- Categorías, etiquetas y favoritos.
- Indicadores de fortaleza de contraseñas.
- Mejor integración del generador de contraseñas.
- Portapapeles con borrado automático cuando sea técnicamente viable.
- Mejor organización y presentación de las credenciales.

La selección definitiva de funcionalidades se realizará durante el desarrollo, teniendo en cuenta la complejidad, la seguridad y los requisitos de pruebas.

Estas incorporaciones todavía no se han definido como requisitos definitivos del lanzamiento.

### Ejecutable independiente y distribución

La aplicación deberá poder iniciarse sin necesidad de abrir un IDE ni ejecutar manualmente comandos de Maven.

Los objetivos de empaquetado son:

- Proporcionar una aplicación de escritorio independiente.
- Permitir su ejecución directa.
- Evaluar herramientas de empaquetado de Java como `jpackage`.
- Incluir un entorno de ejecución Java adecuado cuando sea necesario.
- Investigar los requisitos específicos de cada plataforma.

Los sistemas operativos y formatos de distribución compatibles se determinarán durante la implementación y las pruebas.

El empaquetado independiente sigue pendiente.

## 3. Tecnologías

| Tecnología | Finalidad |
|---|---|
| Java 17 | Lenguaje principal |
| JavaFX 21.0.6 | Interfaz gráfica de escritorio |
| FXML | Definición de vistas JavaFX |
| Maven 3.8.6 | Gestión de dependencias y construcción |
| JUnit 5.10.2 | Pruebas automatizadas |
| Jackson 2.20.1 | Serialización y deserialización JSON |
| APIs criptográficas de Java | Cifrado, derivación de claves y generación aleatoria segura |
| Git | Control de versiones |
| GitHub | Alojamiento del código y gestión de versiones |
| `jpackage` | Empaquetado independiente de la aplicación (pendiente) |

Las dependencias de JavaFX están configuradas mediante Maven, incluyendo JavaFX Controls y FXML.

## 4. Arquitectura y principios de diseño

El proyecto continúa siguiendo los principios de Clean Architecture.

La interfaz gráfica no contiene reglas de negocio ni implementa directamente operaciones criptográficas. Los controladores y las vistas de JavaFX se comunican con la capa de aplicación, manteniendo la persistencia y las implementaciones criptográficas detrás de los límites correspondientes.

Las principales responsabilidades son:

- **Domain:** Modelos principales, reglas de negocio y contratos de repositorios.
- **Application:** Casos de uso, servicios de aplicación y puertos.
- **Infrastructure:** Persistencia, criptografía e implementaciones técnicas.
- **Presentation:** Vistas JavaFX, controladores, localización e interacción con el usuario.
- **Configuration:** Creación y configuración de las dependencias de la aplicación.

El punto de entrada de JavaFX inicializa las dependencias de la aplicación y proporciona los servicios necesarios a la capa de presentación.

`ApplicationFactory` centraliza la creación y configuración de las dependencias de aplicación. `ApplicationDependencies` proporciona los servicios necesarios a la capa de presentación.

Siempre que es posible, se reutiliza la funcionalidad existente de las capas de dominio y aplicación.

### Arquitectura de localización

La interfaz gráfica admite español e inglés.

La localización se gestiona mediante dos componentes compartidos:

- `LanguageManager`: Mantiene el idioma seleccionado de la aplicación y notifica a los componentes interesados cuando cambia.
- `MessageProvider`: Recupera los mensajes traducidos mediante claves de localización.

Los controladores JavaFX utilizan estos componentes para actualizar dinámicamente los textos visibles de la interfaz sin duplicar la lógica de traducción.

El mecanismo de localización mantiene la gestión de idiomas separada de la lógica de negocio de la aplicación.

### Arquitectura futura

Esta separación también facilitará la evolución del proyecto a largo plazo.

Flutter está previsto para v0.3.0, pero no se dará por supuesta la reutilización directa de clases Java desde Dart. El mecanismo de integración se evaluará durante esa futura etapa.

## 5. Objetivos de seguridad

La seguridad seguirá siendo un requisito fundamental durante esta versión.

Se deberán preservar y revisar los fundamentos de seguridad establecidos en v0.1.0. Entre ellos se encuentran el cifrado AES-256-GCM, la derivación de claves PBKDF2-HMAC-SHA-256, la autenticación mediante contraseña maestra, la generación aleatoria segura y la protección de datos sensibles durante las sesiones de la aplicación.

Se prestará especial atención a:

- El aislamiento entre espacios de contraseñas.
- La autenticación y gestión de sesiones al cambiar de espacio.
- El tratamiento de datos sensibles en los controles gráficos.
- La exposición de información mediante el portapapeles.
- La consistencia de la persistencia y el tratamiento de errores.
- El bloqueo y la limpieza adecuados de las sesiones.
- La protección de información sensible al consultar o editar credenciales.

Las nuevas funcionalidades no deberán debilitar el modelo de seguridad existente. Los cambios relacionados con la seguridad requerirán las correspondientes pruebas automatizadas.

## 6. Hoja de ruta

El desarrollo se organiza en las siguientes etapas:

| Etapa | Descripción | Estado |
|---|---|---|
| 1 | Revisión de arquitectura e integración de JavaFX | Completada |
| 2 | Ventana principal JavaFX e integración de controladores | Completada |
| 3 | Creación, desbloqueo y eliminación del espacio de contraseñas | Completada |
| 4 | Interfaz bilingüe y selección dinámica del idioma | Completada |
| 5 | Creación, consulta, edición y eliminación de credenciales | Completada |
| 6 | Múltiples espacios de contraseñas y ciclo de autenticación | Pendiente |
| 7 | Funcionalidades adicionales de gestión de contraseñas | Pendiente |
| 8 | Empaquetado independiente y distribución | Pendiente |
| 9 | Validación final, documentación y lanzamiento | Pendiente |

### Trabajo completado

La implementación inicial de JavaFX ha establecido los fundamentos de la aplicación de escritorio:

- Configuración de JavaFX 21.0.6 y soporte FXML.
- Creación del punto de entrada de la aplicación JavaFX.
- Implementación de la ventana principal mediante FXML.
- Creación e integración de los controladores JavaFX.
- Conexión de la capa de presentación con los servicios de aplicación.
- Incorporación de `ApplicationFactory` para crear las dependencias de aplicación.
- Incorporación de `ApplicationDependencies` para centralizar el acceso a las dependencias.
- Implementación de la creación del espacio de contraseñas.
- Implementación del desbloqueo del espacio de contraseñas.
- Implementación de la eliminación del espacio con confirmación.
- Incorporación de la navegación entre pantallas.
- Implementación de controles para mostrar y ocultar la contraseña maestra.
- Incorporación de indicadores dinámicos de requisitos de contraseña.
- Integración de la localización en español e inglés.
- Implementación de la selección dinámica del idioma.
- Incorporación de los componentes compartidos `LanguageManager` y `MessageProvider`.
- Implementación de la creación de credenciales.
- Implementación de la edición de credenciales.
- Implementación de la visualización de contraseñas guardadas.
- Implementación de la eliminación de credenciales con confirmación.
- Incorporación de pruebas de controladores JavaFX con JUnit 5.
- Ejecución satisfactoria del ciclo de verificación de Maven durante el desarrollo.

### Próximos objetivos de desarrollo

Las siguientes etapas se centrarán en:

1. Definir e implementar múltiples espacios de contraseñas independientes.
2. Diseñar los mecanismos correspondientes de almacenamiento, identificación y autenticación.
3. Revisar la gestión de sesiones y el aislamiento entre espacios.
4. Seleccionar e implementar funcionalidades adicionales de gestión de contraseñas.
5. Mejorar la coherencia visual y la usabilidad de la interfaz de escritorio.
6. Configurar `jpackage` y generar un paquete de aplicación independiente.
7. Completar la validación automatizada y manual antes del lanzamiento.

## 7. Estrategia de pruebas

Las pruebas continúan realizándose con JUnit 5.

El alcance de las pruebas incluye:

- Pruebas unitarias de dominio y aplicación.
- Pruebas de persistencia.
- Aislamiento entre múltiples espacios.
- Autenticación y gestión de sesiones.
- Pruebas de controladores e interacciones JavaFX cuando corresponda.
- Pruebas de localización y selección de idioma.
- Pruebas de integración de los flujos completos de la aplicación.

Los flujos JavaFX implementados se han probado durante el desarrollo, incluyendo la gestión del espacio de contraseñas y la gestión de credenciales.

El ciclo de verificación de Maven se ha ejecutado satisfactoriamente durante el desarrollo.

Será necesario incorporar pruebas adicionales para los múltiples espacios de contraseñas, su aislamiento y su ciclo de autenticación.

La aplicación también se probará manualmente fuera del entorno de desarrollo cuando el empaquetado independiente esté disponible.

Las pruebas existentes deberán seguir pasando, salvo que un cambio arquitectónico deliberado requiera adaptarlas.

La versión no se considerará terminada hasta completar las validaciones automatizadas y manuales correspondientes.

## 8. Relación con otras versiones

| Versión | Objetivo principal | Estado |
|---|---|---|
| v0.1.0 | Gestor de contraseñas mediante línea de comandos con un único espacio | Publicada |
| v0.2.0 | Aplicación de escritorio JavaFX, múltiples espacios y empaquetado independiente | En desarrollo |
| v0.3.0 | Interfaz multiplataforma basada en Flutter | Futura |

### Versión anterior: v0.1.0

La primera versión estableció la funcionalidad principal de gestión de contraseñas, el cifrado, la autenticación, la persistencia y la interfaz bilingüe mediante línea de comandos.

Consulta la [documentación de v0.1.0](../v0.1.0/README.md).

### Desarrollo futuro: v0.3.0

El objetivo a largo plazo es explorar una experiencia multiplataforma mediante Flutter y Dart, incluyendo interfaces de escritorio y dispositivos móviles.

La arquitectura de integración se evaluará cuando comience el desarrollo de v0.3.0.

## 9. Estructura del proyecto

La estructura del proyecto ha evolucionado para incorporar JavaFX, la localización y la aplicación de escritorio.

Las principales áreas arquitectónicas incluyen:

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
├── docs/
│   ├── v0.1.0/
│   └── v0.2.0/
├── pom.xml
├── README.md
└── README.es.md
```

<details>
<summary>Notas sobre la estructura del proyecto</summary>

Esta representación muestra las principales áreas arquitectónicas, no un listado exhaustivo de todos los archivos del proyecto.

Los directorios, paquetes y recursos podrán evolucionar a medida que avance la implementación.

</details>

## 10. Criterios de lanzamiento

La versión v0.2.0 se considerará preparada cuando:

- La aplicación de escritorio JavaFX sea funcional.
- Se puedan gestionar múltiples espacios de contraseñas de forma segura.
- Las funcionalidades existentes de gestión de contraseñas estén disponibles mediante la interfaz gráfica.
- Las funcionalidades adicionales seleccionadas estén implementadas y probadas.
- La interfaz bilingüe funcione correctamente.
- Exista un ejecutable independiente o un paquete de aplicación compatible.
- La aplicación haya sido probada fuera del entorno de desarrollo.
- Se hayan completado las validaciones automatizadas y manuales.
- La documentación y la información del lanzamiento estén completas.

Estos puntos son requisitos previstos para el lanzamiento, no afirmaciones sobre funcionalidades implementadas actualmente.

## 11. Aviso legal y de seguridad

Este proyecto se desarrolla con fines educativos y de ingeniería de software.

Aunque la seguridad y las buenas prácticas de desarrollo son prioridades de diseño, la aplicación no ha sido auditada ni certificada de forma independiente para su uso en producción. No se debe depender de un proyecto en desarrollo y sin auditar como único medio para proteger credenciales críticas.

## 12. Licencia

Este proyecto todavía no tiene una licencia especificada. Todos los derechos permanecen en sus respectivos titulares mientras no se añada explícitamente una licencia al repositorio.