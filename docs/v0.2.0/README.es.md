# 🔐 Password Manager — v0.2.0

> **DOCUMENTACIÓN DEL PROYECTO**
>
> [🏠 Página principal del proyecto](../../README.md)
>
> **Idioma de la documentación:** [🇬🇧 English](./README.md) · 🇪🇸 Español

---

## 1. Descripción general

Password Manager v0.2.0 representa la siguiente etapa de desarrollo del proyecto.

Mientras que v0.1.0 introdujo un gestor de contraseñas funcional mediante línea de comandos, v0.2.0 tiene como objetivo transformarlo en una aplicación de escritorio con una interfaz gráfica desarrollada con JavaFX.

Los principales objetivos son ofrecer una experiencia más accesible, permitir múltiples espacios de contraseñas independientes, incorporar nuevas funcionalidades de gestión de credenciales y distribuir la aplicación como un ejecutable independiente.

**Estado de la versión:** En desarrollo.

### Estado actual de la implementación

La integración inicial de JavaFX y la primera pantalla principal de la aplicación ya están implementadas.

Trabajo completado:

- Integración de JavaFX 21.0.6 con Maven.
- Punto de entrada de la aplicación JavaFX.
- Primera ventana principal implementada mediante FXML.
- Controlador principal conectado con la capa de servicios de aplicación.
- Creación de dependencias mediante `ApplicationFactory`.
- Tests unitarios iniciales del controlador utilizando JUnit 5.
- Ejecución satisfactoria del ciclo completo de verificación de Maven.

La implementación de múltiples espacios de contraseñas, las pantallas de gestión de credenciales, las funcionalidades adicionales y el empaquetado independiente continúan pendientes.

## 2. Objetivos principales

El desarrollo se organiza en torno a cuatro objetivos principales.

### Interfaz gráfica de escritorio

Sustituir la experiencia basada exclusivamente en línea de comandos por una aplicación de escritorio JavaFX.

La interfaz prevista incluirá:

- Una ventana principal con navegación interactiva.
- Formularios para crear, consultar, editar y eliminar credenciales.
- Controles para mostrar y ocultar contraseñas.
- Diálogos de confirmación, validaciones y mensajes de error.
- Interacción mediante ratón y teclado.
- Un diseño visual coherente entre las distintas pantallas.

La ventana principal inicial y su controlador ya están implementados. Las pantallas de gestión de credenciales y el resto de componentes de la interfaz siguen pendientes.

La capa de presentación permanecerá separada de las reglas de negocio y de la funcionalidad de aplicación.

### Múltiples espacios de contraseñas

Ampliar la implementación actual, basada en un único espacio, para permitir múltiples espacios de contraseñas independientes.

Los usuarios deberán poder crear, identificar, seleccionar, desbloquear, bloquear y eliminar espacios individuales. Cada espacio deberá mantener una separación adecuada de sus credenciales y datos de autenticación.

La estructura de almacenamiento, el mecanismo de identificación, el modelo de autenticación y la estrategia de migración se definirán antes de su implementación.

La compatibilidad con los datos existentes de v0.1.0 será evaluada, no asumida.

### Funcionalidades adicionales de gestión de contraseñas

La nueva interfaz permitirá mejorar la organización y gestión de las credenciales.

Entre las posibles incorporaciones se encuentran:

- Búsqueda de credenciales.
- Categorías, etiquetas y favoritos.
- Indicadores de fortaleza de contraseñas.
- Mayor integración con el generador de contraseñas.
- Compatibilidad con el portapapeles y borrado automático cuando sea técnicamente viable.
- Mejoras en la organización y presentación de credenciales.

El conjunto definitivo de funcionalidades se seleccionará durante el desarrollo, teniendo en cuenta la complejidad de implementación, la seguridad y los requisitos de pruebas.

### Ejecutable independiente y distribución

La aplicación deberá poder iniciarse sin necesidad de abrir un IDE ni ejecutar manualmente comandos de Maven.

Los objetivos de empaquetado son:

- Proporcionar una aplicación de escritorio independiente.
- Permitir su ejecución directa.
- Evaluar herramientas de empaquetado Java como `jpackage`.
- Investigar los requisitos específicos de empaquetado de cada plataforma.

Los sistemas operativos y formatos de distribución compatibles se determinarán durante la implementación y las pruebas.

## 3. Tecnologías utilizadas

| Tecnología | Propósito |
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
| `jpackage` | Empaquetado de la aplicación independiente (en evaluación) |

Las dependencias de JavaFX se han configurado mediante Maven, incluyendo JavaFX Controls y el soporte para FXML.

## 4. Arquitectura y principios de diseño

El proyecto continúa siguiendo los principios de Clean Architecture.

La interfaz gráfica no debe contener reglas de negocio ni implementar directamente operaciones criptográficas. Los controladores y las vistas JavaFX se comunican con la capa de aplicación, manteniendo la persistencia y las implementaciones criptográficas detrás de los límites arquitectónicos correspondientes.

Las principales responsabilidades son:

- **Domain:** Modelos principales, reglas de negocio y contratos de repositorio.
- **Application:** Casos de uso, servicios de aplicación y puertos.
- **Infrastructure:** Persistencia, criptografía e implementaciones técnicas externas.
- **Presentation:** Vistas JavaFX, controladores e interacción con el usuario.
- **Configuration:** Creación y conexión de las dependencias de la aplicación.

El punto de entrada de JavaFX inicializa las dependencias de la aplicación y proporciona el servicio correspondiente a la capa de presentación.

Siempre que sea posible, se reutilizará la funcionalidad existente de las capas de dominio y aplicación.

Esta separación también permitirá la evolución futura del proyecto. Flutter está previsto para v0.3.0, pero no se asumirá la reutilización directa de clases Java desde Dart. El mecanismo de integración se evaluará durante esa futura etapa.

## 5. Objetivos de seguridad

La seguridad continúa siendo un requisito fundamental durante toda esta versión.

Los fundamentos de seguridad establecidos en v0.1.0 deberán conservarse y revisarse a medida que evolucione la aplicación. Entre ellos se encuentran el cifrado AES-256-GCM, la derivación de claves PBKDF2-HMAC-SHA-256, la autenticación mediante contraseña maestra, la generación aleatoria segura y la protección de los datos sensibles durante las sesiones de la aplicación.

Se prestará especial atención a:

- El aislamiento entre espacios de contraseñas.
- La autenticación y la gestión de sesiones al cambiar de espacio.
- El tratamiento de datos sensibles en los controles gráficos.
- La exposición de información mediante el portapapeles.
- La consistencia de la persistencia y el tratamiento de errores.

Las nuevas funcionalidades no deberán debilitar el modelo de seguridad existente. Los cambios relacionados con la seguridad requerirán las correspondientes pruebas automatizadas.

## 6. Hoja de ruta del desarrollo

Las etapas de desarrollo se organizan de la siguiente manera:

| Etapa | Descripción | Estado |
|---|---|---|
| 1 | Revisión de arquitectura e integración de JavaFX | Completada |
| 2 | Ventana inicial de JavaFX e integración del controlador | Completada |
| 3 | Múltiples espacios de contraseñas y ciclo de autenticación | Pendiente |
| 4 | Pantallas de gestión de credenciales y navegación | Pendiente |
| 5 | Funcionalidades adicionales de gestión de contraseñas | Pendiente |
| 6 | Empaquetado y distribución independiente | Pendiente |
| 7 | Validación final, documentación y publicación | Pendiente |

### Trabajo completado

La integración inicial de JavaFX ha establecido los fundamentos de la aplicación de escritorio:

- Configuración de JavaFX 21.0.6 y soporte FXML.
- Creación del punto de entrada de la aplicación JavaFX.
- Implementación de la ventana principal inicial mediante FXML.
- Creación del controlador principal.
- Conexión del controlador con `VaultService`.
- Incorporación de `ApplicationFactory` para crear las dependencias de la aplicación.
- Incorporación de tests unitarios del controlador para comprobar su inicialización y la gestión de dependencias.
- Ejecución satisfactoria de `mvn clean verify`.

### Próximos objetivos de desarrollo

Las siguientes etapas se centrarán en definir e implementar múltiples espacios de contraseñas, incluyendo su estructura de almacenamiento, identificación, autenticación y gestión de sesiones.

Una vez establecida esta funcionalidad, el desarrollo continuará con el flujo gráfico de gestión de credenciales y el resto de funcionalidades previstas para la interfaz.

## 7. Estrategia de pruebas

Las pruebas continúan utilizando JUnit 5.

El alcance de las pruebas incluye:

- Tests unitarios de dominio y aplicación.
- Pruebas de persistencia.
- Aislamiento entre múltiples espacios.
- Autenticación y gestión de sesiones.
- Tests de controladores e interacciones JavaFX cuando corresponda.
- Pruebas de integración de flujos completos.

La suite inicial de `MainController` comprueba actualmente:

- El mensaje de estado inicial.
- El rechazo de un `VaultService` nulo.
- El rechazo del acceso al servicio antes de su inicialización.
- La correcta inyección y recuperación de la instancia del servicio.

El ciclo completo de verificación de Maven se ha ejecutado satisfactoriamente después de la implementación inicial de JavaFX.

La aplicación empaquetada también deberá probarse manualmente fuera del entorno de desarrollo.

Los tests existentes deberán seguir pasando, salvo que un cambio arquitectónico deliberado requiera su adaptación. La versión no se considerará terminada hasta completar las validaciones automatizadas y manuales correspondientes.

## 8. Relación con otras versiones

| Versión | Enfoque principal | Estado |
|---|---|---|
| v0.1.0 | Gestor de contraseñas mediante línea de comandos con un único espacio | Publicada |
| v0.2.0 | Aplicación de escritorio JavaFX, múltiples espacios y empaquetado independiente | En desarrollo |
| v0.3.0 | Interfaz multiplataforma basada en Flutter | Futura |

### Versión anterior: v0.1.0

La primera versión estableció la funcionalidad principal de gestión de contraseñas, el cifrado, la autenticación, la persistencia y la interfaz de línea de comandos bilingüe.

Consulta la [documentación de v0.1.0](../v0.1.0/README.es.md).

### Desarrollo futuro: v0.3.0

El objetivo a largo plazo es explorar una experiencia multiplataforma mediante Flutter y Dart, incluyendo interfaces de escritorio y dispositivos móviles.

La arquitectura de integración se evaluará cuando comience el desarrollo de v0.3.0.

## 9. Estructura del proyecto

La estructura del proyecto está evolucionando a medida que se incorporan JavaFX y las funcionalidades de múltiples espacios.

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
│   │   │       └── javafx/
│   │   │           ├── controller/
│   │   │           ├── view/
│   │   │           └── PasswordManagerApplication.java
│   │   └── resources/
│   │       └── com/passwordmanager/presentation/javafx/view/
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

Esta representación muestra las principales áreas arquitectónicas actuales, no un listado exhaustivo de todos los archivos fuente.

Los directorios y paquetes podrán evolucionar a medida que avance la implementación.

</details>

## 10. Criterios de publicación

La versión v0.2.0 se considerará preparada para su publicación cuando:

- La aplicación de escritorio JavaFX sea funcional.
- Se puedan gestionar múltiples espacios de contraseñas de forma segura.
- La funcionalidad existente de gestión de contraseñas esté disponible mediante la interfaz gráfica.
- Las funcionalidades adicionales seleccionadas estén implementadas y probadas.
- Exista un ejecutable independiente o un paquete de aplicación compatible.
- La aplicación haya sido probada fuera del entorno de desarrollo.
- La documentación y la información de publicación estén completas.

Estos son requisitos previstos para la publicación, no afirmaciones sobre funcionalidades implementadas actualmente.

## 11. Aviso legal y de seguridad

Este proyecto se desarrolla con fines educativos y de ingeniería de software.

Aunque la seguridad y las buenas prácticas de desarrollo son prioridades fundamentales, la aplicación no ha sido auditada ni certificada de forma independiente para su uso en producción. Los usuarios no deberían confiar en un proyecto de desarrollo no auditado como único medio para proteger credenciales críticas.

## 12. Licencia

Este proyecto todavía no tiene una licencia especificada. Todos los derechos permanecen en manos de sus respectivos propietarios salvo que se añada explícitamente una licencia al repositorio.