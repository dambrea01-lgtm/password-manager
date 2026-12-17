# 🔐 Gestor de contraseñas — v0.2.0

> **DOCUMENTACIÓN DEL PROYECTO**
>
> [🏠 Página principal del proyecto](../../README.es.md)
>
> **Idioma de documentación:** 🇪🇸 Español · [🇬🇧 English](./README.md)

---

## 1. Descripción general

Password Manager v0.2.0 representa la siguiente etapa de desarrollo del proyecto.

Mientras que v0.1.0 introdujo un gestor de contraseñas funcional mediante línea de comandos, esta versión pretende transformarlo en una aplicación de escritorio con una interfaz gráfica desarrollada con JavaFX.

Los objetivos principales son ofrecer una experiencia más accesible, permitir gestionar varios espacios de contraseñas independientes, incorporar nuevas funcionalidades y distribuir la aplicación como un ejecutable independiente.

**Estado de la versión:** En desarrollo.

## 2. Objetivos principales

El desarrollo se organiza en torno a cuatro objetivos principales.

### Interfaz gráfica de escritorio

Sustituir la experiencia basada exclusivamente en línea de comandos por una aplicación de escritorio desarrollada con JavaFX.

La interfaz prevista incluirá:

- Una ventana principal con navegación interactiva.
- Formularios para crear, consultar, editar y eliminar credenciales.
- Controles para mostrar y ocultar contraseñas.
- Diálogos de confirmación, validaciones y mensajes de error.
- Interacción mediante ratón y teclado.
- Un diseño visual coherente entre las distintas pantallas.

La capa de presentación permanecerá separada de las reglas de negocio y de la funcionalidad de la aplicación.

### Múltiples espacios de contraseñas

Ampliar la implementación actual, que utiliza un único espacio, para permitir gestionar varios espacios independientes.

El usuario podrá crear, identificar, seleccionar, desbloquear, bloquear y eliminar espacios individuales. Cada espacio deberá mantener una separación adecuada de sus credenciales y datos de autenticación.

La estructura de almacenamiento, el mecanismo de identificación, el modelo de autenticación y la estrategia de migración se definirán antes de su implementación. La compatibilidad con los datos existentes de v0.1.0 deberá evaluarse, no darse por supuesta.

### Nuevas funcionalidades de gestión

La nueva interfaz permitirá mejorar la organización y gestión de las credenciales.

Entre las posibles incorporaciones se encuentran:

- Búsqueda de credenciales.
- Categorías, etiquetas y favoritos.
- Indicadores de fortaleza de contraseñas.
- Mejor integración del generador de contraseñas.
- Portapapeles con borrado automático cuando sea técnicamente viable.
- Mejor organización y presentación de las credenciales.

La selección definitiva de funcionalidades se realizará durante el desarrollo, teniendo en cuenta la complejidad, la seguridad y los requisitos de pruebas.

### Ejecutable independiente y distribución

La aplicación deberá poder iniciarse sin necesidad de abrir un IDE ni ejecutar manualmente comandos de Maven.

Los objetivos de distribución son:

- Proporcionar una aplicación de escritorio independiente.
- Permitir su ejecución directa.
- Evaluar herramientas de empaquetado de Java como `jpackage`.
- Investigar los requisitos específicos de cada plataforma.

Los sistemas operativos y formatos de distribución compatibles se determinarán durante la implementación y las pruebas.

## 3. Tecnologías

| Tecnología | Finalidad |
|---|---|
| Java 17 | Lenguaje principal |
| JavaFX | Interfaz gráfica de escritorio |
| Maven | Gestión de dependencias y construcción |
| JUnit 5 | Pruebas automatizadas |
| Jackson | Serialización y deserialización JSON |
| APIs criptográficas de Java | Cifrado, derivación de claves y generación aleatoria segura |
| Git | Control de versiones |
| GitHub | Alojamiento del código y gestión de versiones |
| `jpackage` | Empaquetado de la aplicación (en evaluación) |

Las dependencias y versiones de JavaFX se seleccionarán y configurarán durante la fase inicial de implementación.

## 4. Arquitectura y principios de diseño

El proyecto continuará siguiendo los principios de Clean Architecture.

La interfaz gráfica no deberá contener reglas de negocio ni implementar directamente operaciones criptográficas. Los controladores y las vistas de JavaFX se comunicarán con la capa de aplicación, manteniendo la persistencia y las implementaciones criptográficas detrás de los límites correspondientes.

Las responsabilidades principales seguirán siendo:

- **Domain:** Modelos principales, reglas de negocio y contratos de repositorios.
- **Application:** Casos de uso y servicios de aplicación.
- **Infrastructure:** Persistencia, criptografía e implementaciones técnicas externas.
- **Presentation:** Vistas JavaFX, controladores e interacción con el usuario.

Siempre que sea posible, se reutilizará la funcionalidad existente de las capas de dominio y aplicación.

Esta separación también facilitará la evolución a largo plazo del proyecto. Flutter está previsto para v0.3.0, pero no se dará por supuesta la reutilización directa de clases Java desde Dart. El mecanismo de integración se evaluará en esa futura etapa.

## 5. Objetivos de seguridad

La seguridad seguirá siendo un requisito fundamental durante esta versión.

Se deberán preservar y revisar los fundamentos de seguridad establecidos en v0.1.0. Entre ellos se encuentran el cifrado AES-256-GCM, la derivación de claves PBKDF2-HMAC-SHA-256, la autenticación mediante contraseña maestra, la generación aleatoria segura y la protección de datos sensibles durante las sesiones.

Se prestará especial atención a:

- El aislamiento entre espacios de contraseñas.
- La autenticación y gestión de sesiones al cambiar de espacio.
- El tratamiento de datos sensibles en los controles gráficos.
- La exposición de información mediante el portapapeles.
- La consistencia de la persistencia y el tratamiento de errores.

Las nuevas funcionalidades no deberán debilitar el modelo de seguridad existente. Los cambios relacionados con la seguridad requerirán las correspondientes pruebas automatizadas.

## 6. Hoja de ruta

El desarrollo previsto se organizará en las siguientes etapas:

1. **Arquitectura e integración de JavaFX:** Revisar la arquitectura actual, configurar JavaFX, establecer el punto de entrada de escritorio y conectar la interfaz con los servicios de aplicación.
2. **Múltiples espacios:** Definir el modelo de dominio, la estrategia de almacenamiento e identificación, la autenticación y la gestión de sesiones; implementar el ciclo de vida de los espacios y evaluar la compatibilidad con los datos de v0.1.0.
3. **Interfaz gráfica:** Construir la ventana principal, la navegación, las pantallas de gestión de espacios y los formularios de credenciales; integrar el generador de contraseñas y los mecanismos de validación y comunicación con el usuario.
4. **Funcionalidades adicionales:** Priorizar las mejoras seleccionadas e implementar sus correspondientes pruebas.
5. **Empaquetado y distribución:** Configurar el empaquetado, generar ejecutables independientes y probar la aplicación fuera del IDE.
6. **Validación final y lanzamiento:** Ejecutar las pruebas automatizadas y manuales, revisar las funcionalidades sensibles desde el punto de vista de la seguridad, actualizar la documentación y preparar el lanzamiento de v0.2.0.

## 7. Estrategia de pruebas

Las pruebas continuarán realizándose con JUnit 5.

El alcance previsto incluye pruebas unitarias de dominio y aplicación, pruebas de persistencia, aislamiento entre espacios, autenticación y gestión de sesiones, controladores e interacciones JavaFX cuando corresponda y pruebas de integración de los flujos completos de uso.

También se probará manualmente la aplicación empaquetada fuera del entorno de desarrollo.

Las pruebas existentes deberán seguir pasando, salvo que un cambio arquitectónico deliberado requiera adaptarlas. La versión no se considerará terminada hasta completar las validaciones automatizadas y manuales correspondientes.

## 8. Relación con otras versiones

| Versión | Objetivo principal | Estado |
|---|---|---|
| v0.1.0 | Gestor de contraseñas mediante línea de comandos con un único espacio | Publicada |
| v0.2.0 | Aplicación de escritorio JavaFX, múltiples espacios y empaquetado independiente | En desarrollo |
| v0.3.0 | Interfaz multiplataforma basada en Flutter | Futura |

### Versión anterior: v0.1.0

La primera versión estableció la funcionalidad principal de gestión de contraseñas, el cifrado, la autenticación, la persistencia y la interfaz bilingüe mediante línea de comandos.

Consulta la [documentación de v0.1.0](../v0.1.0/README.es.md).

### Desarrollo futuro: v0.3.0

El objetivo a largo plazo es explorar una experiencia multiplataforma mediante Flutter y Dart, incluyendo interfaces de escritorio y dispositivos móviles.

La arquitectura de integración se evaluará cuando comience el desarrollo de v0.3.0.

## 9. Estructura del proyecto

La estructura actual evolucionará a medida que se incorporen JavaFX y la funcionalidad de múltiples espacios. Las principales áreas arquitectónicas se mantendrán:

```text
password-manager/
├── src/
│   ├── main/java/com/passwordmanager/
│   │   ├── domain/
│   │   ├── application/
│   │   ├── infrastructure/
│   │   └── presentation/
│   └── test/java/com/passwordmanager/
├── docs/
│   ├── v0.1.0/
│   └── v0.2.0/
├── pom.xml
├── README.md
└── README.es.md
```

<details>
<summary>Notas sobre la estructura</summary>

Esta representación es una simplificación de la arquitectura prevista. Los paquetes y directorios concretos podrán cambiar a medida que avance la implementación.

</details>

## 10. Criterios de lanzamiento

La versión v0.2.0 se considerará preparada cuando:

- La aplicación de escritorio JavaFX sea funcional.
- Se puedan gestionar varios espacios de contraseñas de forma segura.
- Las funcionalidades existentes de gestión de contraseñas estén disponibles mediante la interfaz gráfica.
- Las funcionalidades adicionales seleccionadas estén implementadas y probadas.
- Exista un ejecutable independiente o un paquete de aplicación compatible.
- La aplicación haya sido probada fuera del entorno de desarrollo.
- La documentación y la información del lanzamiento estén completas.

Estos puntos son requisitos previstos para el lanzamiento, no afirmaciones sobre funcionalidades implementadas actualmente.

## 11. Aviso legal y de seguridad

Este proyecto se desarrolla con fines educativos y de ingeniería de software.

Aunque la seguridad y las buenas prácticas de desarrollo son prioridades de diseño, la aplicación no ha sido auditada ni certificada de forma independiente para su uso en producción. No se debe depender de un proyecto en desarrollo y sin auditar como único medio para proteger credenciales críticas.

## 12. Licencia

Este proyecto todavía no tiene una licencia especificada. Todos los derechos permanecen en sus respectivos titulares mientras no se añada explícitamente una licencia al repositorio.