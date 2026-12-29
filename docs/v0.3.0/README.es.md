# 🔐 Password Manager — v0.3.0

> **DOCUMENTACIÓN DEL PROYECTO**
>
> [🏠 Página principal del proyecto](../../README.es.md)
>
> **Idioma de documentación:** 🇪🇸 Español · [🇬🇧 English](./README.md)

---

## 1. Descripción general

Password Manager v0.3.0 representa una importante transición tecnológica y arquitectónica del proyecto.

La aplicación pasará de su implementación original en Java y JavaFX a una nueva aplicación multiplataforma desarrollada con Flutter y Dart.

El objetivo principal es establecer una aplicación moderna, adaptable y mantenible, capaz de ofrecer una experiencia de usuario coherente en plataformas de escritorio y dispositivos móviles.

La aplicación Java existente de la v0.2.0 se conservará dentro del directorio `legacy/java/` como referencia histórica.

La nueva aplicación Flutter se desarrollará en la raíz del repositorio.

**Estado de la versión:** Publicada (validada en escritorio Windows y Android APK).

### Objetivos principales

- Migrar la aplicación de Java a Dart.
- Adoptar Flutter como framework principal.
- Desarrollar una nueva interfaz gráfica adaptable.
- Dar soporte a plataformas de escritorio y móviles.
- Reorganizar la aplicación siguiendo los principios de Clean Architecture.
- Adaptar los modelos de dominio y las reglas de negocio existentes.
- Reimplementar la persistencia y la funcionalidad criptográfica en Dart.
- Establecer pruebas automatizadas para la nueva aplicación.
- Conservar la implementación Java anterior.
- Preparar compilaciones para las plataformas previstas.

### Plataformas objetivo

El proyecto tiene como objetivo ofrecer soporte para las siguientes plataformas:

| Plataforma | Objetivo |
|---|---|
| Windows | Escritorio |
| Linux | Escritorio |
| macOS | Escritorio |
| Android | Móvil |
| iOS | Móvil |

La compatibilidad real con cada plataforma se validará progresivamente durante el desarrollo.

### Capturas de la aplicación

Las capturas se añadirán cuando la nueva interfaz Flutter esté implementada y validada.

---

## 2. Alcance de la migración y desarrollo

La v0.3.0 se centra en reconstruir la aplicación utilizando Flutter y Dart, conservando los conceptos funcionales y los requisitos de seguridad establecidos en las versiones anteriores.

No se pretende realizar una traducción mecánica del código fuente Java.

La funcionalidad existente se evaluará y adaptará a la nueva tecnología y arquitectura.

### Migración de Java a Dart

La implementación Java anterior permanecerá disponible en:

```text
legacy/java/
```

Este directorio conserva el código fuente de la v0.2.0, la configuración de Maven, los recursos y las pruebas automatizadas.

La nueva aplicación Flutter se desarrollará de forma independiente en la raíz del repositorio.

La migración incluirá:

- Revisar los modelos de dominio existentes en Java.
- Identificar y adaptar las reglas de negocio.
- Reimplementar los servicios de aplicación y los casos de uso.
- Definir los contratos de repositorio en Dart.
- Adaptar los mecanismos de persistencia.
- Evaluar y reimplementar las operaciones criptográficas.
- Sustituir los componentes JavaFX por widgets de Flutter.
- Crear pruebas automatizadas para la nueva implementación.

### Nueva interfaz gráfica con Flutter

La interfaz JavaFX será sustituida por una nueva interfaz gráfica desarrollada con Flutter.

La nueva interfaz se centrará en:

- Diseños adaptativos y responsivos.
- Navegación coherente.
- Componentes reutilizables.
- Mensajes claros de validación y error.
- Patrones de interacción accesibles.
- Adaptación a diferentes tamaños de pantalla.
- Comportamiento visual coherente entre las plataformas compatibles.

La interfaz se diseñará para adaptarse a entornos de escritorio y móviles, en lugar de limitarse a reproducir las pantallas anteriores de JavaFX.

### Desarrollo multiplataforma

Flutter proporcionará la base para mantener un código de aplicación compartido entre las plataformas objetivo.

El objetivo es reducir la duplicación de código específico de cada plataforma, permitiendo al mismo tiempo implementar comportamientos particulares cuando sean necesarios.

Los requisitos específicos de cada plataforma, incluidos almacenamiento, permisos, acceso a archivos y empaquetado de aplicaciones, se evaluarán durante la implementación.

---

## 3. Tecnologías utilizadas

El stack tecnológico utilizado en la v0.3.0 es:

| Tecnología | Finalidad |
|---|---|
| Dart | Lenguaje de programación principal |
| Flutter | Framework de desarrollo multiplataforma |
| Flutter SDK | Herramientas de desarrollo y compilación |
| Dart SDK | Herramientas del lenguaje y desarrollo |
| `cryptography` | Cifrado autenticado AES-256-GCM y derivación PBKDF2-HMAC-SHA-256 |
| `uuid` | Generación de identificadores únicos UUID v4 |
| `file_selector` | Diálogos nativos del sistema operativo para exportar e importar copias cifradas |
| `path_provider` | Almacenamiento privado persistente en Android e iOS |
| Flutter Test | Pruebas automatizadas unitarias y de widgets |
| Pub | Gestión de dependencias y paquetes |
| Git | Control de versiones |
| GitHub | Alojamiento del código y gestión de versiones |
| IntelliJ IDEA | Entorno de desarrollo |

---

## 4. Arquitectura y principios de diseño

La nueva aplicación seguirá los principios de Clean Architecture.

El objetivo es mantener una separación clara entre las reglas de negocio, la lógica de aplicación, las integraciones externas y los componentes de interfaz de usuario.

Las responsabilidades arquitectónicas previstas son:

- **Domain:** Entidades principales, reglas de negocio y contratos de repositorio.
- **Application:** Casos de uso y coordinación específica de la aplicación.
- **Infrastructure:** Persistencia, criptografía e implementaciones técnicas externas.
- **Presentation:** Pantallas Flutter, widgets, navegación e interacción con el usuario.
- **Configuration:** Creación de dependencias e inicialización de la aplicación.

### Migración de arquitectura

La arquitectura Java existente servirá como referencia para identificar responsabilidades y reglas de negocio.

Sin embargo, la implementación en Dart se diseñará siguiendo las convenciones propias de Flutter y Dart.

Las clases Java existentes no tendrán necesariamente una equivalencia directa, una por una, en la nueva aplicación.

### Gestión de dependencias

Las dependencias se organizarán para mantener la separación entre el dominio y las implementaciones externas.

La capa de presentación no deberá implementar directamente la persistencia ni las operaciones criptográficas.

---

## 5. Seguridad

La seguridad seguirá siendo un requisito fundamental durante toda la v0.3.0.

La migración revisará los mecanismos de seguridad implementados en las versiones anteriores antes de adaptarlos a Dart y Flutter.

Las áreas que requieren especial atención incluyen:

- Autenticación mediante contraseña maestra.
- Derivación de claves criptográficas.
- Cifrado y protección autenticada de datos.
- Generación de valores aleatorios seguros.
- Persistencia segura de información sensible.
- Protección de los datos durante las sesiones de aplicación.
- Tratamiento de información sensible en memoria.
- Capacidades de almacenamiento seguro específicas de cada plataforma.

La implementación en Dart incluye y valida mediante pruebas los siguientes mecanismos de seguridad:

- **Derivación de clave maestra (`MasterKeyDeriver`):** PBKDF2-HMAC-SHA-256 con 600 000 iteraciones, salt aleatorio de 16 bytes (`Random.secure()`) y clave de 256 bits.
- **Verificación de contraseña maestra (`PasswordVerifier`):** PBKDF2-HMAC-SHA-256 con 600 000 iteraciones, separación de dominios (`PASSWORD_MANAGER_AUTH_VERIFIER_V1`) respecto a la clave de cifrado y comparación en tiempo constante.
- **Cifrado autenticado (`CredentialEncryptor`):** AES-256-GCM con IV aleatorio único de 12 bytes por operación (`Random.secure()`) y tag de autenticación de 16 bytes.
- **Persistencia multi-bóveda y compatibilidad:** soporte para múltiples bóvedas independientes con nombre personalizado (almacenadas en `vaults/<id>/` e indexadas en `vaults-index.json`), migración automática sin pérdida de datos desde el formato de bóveda única anterior, escritura mediante archivo temporal y reemplazo, permisos restrictivos de propietario (`chmod 600`) en sistemas POSIX (Linux/macOS), limpieza de buffers temporales de texto plano en memoria (`Uint8List`) y compatibilidad de lectura con bóvedas JSON creadas en Java v0.2.0.
- **Edición y eliminación segura de bóvedas:** renombrado y rotación opcional de contraseña maestra (re-cifrando todas las credenciales con nuevo salt, verificador y clave AES-256-GCM) previa autenticación, más eliminación autenticada y eliminación forzada confirmando el nombre exacto de la bóveda si se olvidó la contraseña maestra.
- **Protección de sesión y uso diario (`VaultSession`, `InactivityMonitor`, `SecureClipboardService`, `AuthenticationThrottler`):** bloqueo automático al salir del espacio de contraseñas o tras 5 minutos de inactividad, borrado automático del portapapeles a los 30 segundos (y al bloquear la sesión), retardo progresivo tras 3 intentos fallidos consecutivos de contraseña maestra y validación de coincidencia de identificadores tras el descifrado.

- **Bóvedas y gestión diaria:** buscador en tiempo real (sin indexar contraseñas), ordenación, copia rápida de usuario y contraseña, generador configurable de contraseñas (16–64 caracteres), indicador de fortaleza y exportación/importación de copias de seguridad cifradas (`.pmvault.json`) con selector nativo de archivos y autorización mediante contraseña maestra (disponible tanto desde el menú principal como desde dentro de la bóveda).

> Este proyecto no ha sido sometido a una auditoría de seguridad independiente. No debe considerarse certificado para su uso en producción.

---

## 6. Pruebas

La aplicación Flutter utilizará las herramientas de pruebas proporcionadas por el ecosistema de Dart y Flutter.

Las pruebas cubrirán las principales capas arquitectónicas:

- Modelos de dominio y reglas de negocio.
- Casos de uso de aplicación.
- Implementaciones de repositorios.
- Comportamiento de la persistencia.
- Funcionalidad criptográfica.
- Lógica de presentación y widgets.
- Integraciones específicas de plataforma cuando corresponda.

El objetivo es mantener una verificación automatizada fiable durante toda la migración.

Las pruebas Java existentes permanecerán conservadas dentro de `legacy/java/` como parte de la implementación histórica.

Estas pruebas no validarán automáticamente la nueva aplicación Dart.

---

## 7. Compilación y ejecución

La nueva aplicación utilizará las herramientas de Flutter.

### Entorno de desarrollo

El entorno de desarrollo requiere:

- Flutter SDK.
- Dart SDK incluido con Flutter.
- IntelliJ IDEA con los plugins de Flutter y Dart.
- Git.

### Ejecutar la aplicación

En escritorio Windows, la aplicación se ejecuta mediante:

```bash
flutter run -d windows
```

Para compilar la versión `release` optimizada en Windows:

```bash
flutter build windows --release
```

El ejecutable final se genera en `build/windows/x64/runner/Release/password_manager.exe` junto con sus bibliotecas y recursos.

Para generar el paquete instalable Android (`.apk`) en modo `release`:

```bash
flutter build apk --release
```

El paquete se genera en `build/app/outputs/flutter-apk/app-release.apk`.

### Ejecutar pruebas automatizadas

Las pruebas unitarias y de widgets se ejecutan mediante:

```bash
flutter test
```

### Analizar el proyecto

El análisis estático se realiza mediante:

```bash
flutter analyze
```

### Generar aplicaciones multiplataforma

Los comandos de compilación se documentarán y validarán conforme se implemente cada plataforma objetivo.

Los requisitos exactos podrán variar dependiendo del sistema operativo y de la plataforma de destino.

---

## 8. Hoja de ruta de desarrollo

La siguiente hoja de ruta describe el trabajo previsto para la v0.3.0.

| Etapa | Descripción | Estado |
|---|---|---|
| 1 | Preparar y validar el entorno de desarrollo Flutter | Completada |
| 2 | Archivar el proyecto Java existente en `legacy/java/` | Completada |
| 3 | Crear el proyecto Flutter en la raíz del repositorio | Completada |
| 4 | Establecer la nueva estructura del proyecto Dart | Completada |
| 5 | Definir los límites de Clean Architecture | Completada |
| 6 | Adaptar los modelos de dominio y las reglas de negocio | Completada |
| 7 | Implementar los casos de uso y contratos de repositorio | Completada |
| 8 | Evaluar e implementar la persistencia y la criptografía | Completada |
| 9 | Desarrollar la nueva interfaz adaptable con Flutter | Completada |
| 10 | Integrar la funcionalidad de la aplicación con la interfaz | Completada |
| 11 | Implementar pruebas automatizadas y validaciones | Completada |
| 12 | Validar las plataformas de escritorio y móviles | Completada en Windows y Android |
| 13 | Preparar compilaciones y empaquetado multiplataforma | Completada para Windows (`release`) y Android (`.apk`) |
| 14 | Completar la documentación y preparar la publicación | Completada |

Los estados de la hoja de ruta se actualizarán conforme avance el desarrollo.

---

## 9. Relación con otras versiones

| Versión | Enfoque principal | Estado |
|---|---|---|
| v0.1.0 | Gestor de contraseñas original con interfaz de consola | Publicada |
| v0.2.0 | Aplicación de escritorio JavaFX y distribución portable para Windows | Publicada |
| v0.3.0 | Migración a Flutter/Dart y aplicación multiplataforma | Publicada |
| v0.4.0 | Módulo de gestión de imágenes cifradas | Planificada |
| v0.5.0 | Módulo de gestión de documentos cifrados | Planificada |
| v0.6.0 | Diario privado y notas cifradas | Planificada |
| v0.7.0 | Agenda y contactos cifrados | Planificada |

### Versión anterior: v0.2.0

La v0.2.0 incorporó la interfaz gráfica JavaFX, la gestión de credenciales mediante pantallas de escritorio y una distribución portable para Windows.

Su implementación se conserva en el directorio `legacy/java/`.

Consulta la [documentación de la v0.2.0](../v0.2.0/README.es.md).

### Versión anterior: v0.1.0

La v0.1.0 estableció la funcionalidad original de gestión de contraseñas, autenticación, persistencia y fundamentos criptográficos.

Consulta la [documentación de la v0.1.0](../v0.1.0/README.es.md).

### Desarrollo futuro

La arquitectura establecida en la v0.3.0 pretende proporcionar una base para los siguientes módulos:

- v0.4.0: Gestión de imágenes cifradas.
- v0.5.0: Gestión de documentos cifrados.
- v0.6.0: Diario privado y notas cifradas.
- v0.7.0: Agenda y contactos cifrados.

Estos módulos son objetivos de desarrollo futuros y no forman parte de la implementación actual de la v0.3.0.

---

## 10. Estructura del proyecto

### Estructura actual del proyecto Flutter

El proyecto Flutter se encuentra implementado en la raíz del repositorio siguiendo Clean Architecture, conservando la aplicación Java anterior en `legacy/java/`.

```text
password-manager/
├── assets/
│   └── images/
├── docs/
│   ├── v0.1.0/
│   ├── v0.2.0/
│   └── v0.3.0/
├── legacy/
│   └── java/
├── lib/
│   ├── domain/
│   │   ├── entities/
│   │   └── repositories/
│   ├── application/
│   │   ├── ports/
│   │   ├── services/
│   │   └── use_cases/
│   ├── infrastructure/
│   │   ├── persistence/
│   │   ├── repositories/
│   │   └── security/
│   ├── config/
│   ├── presentation/
│   │   ├── localization/
│   │   ├── screens/
│   │   ├── theme/
│   │   └── widgets/
│   ├── app.dart
│   └── main.dart
├── test/
├── android/
├── ios/
├── linux/
├── macos/
├── windows/
├── pubspec.yaml
├── README.md
└── README.es.md
```

> Esta estructura es una representación simplificada de la organización real del repositorio y de las capas de Clean Architecture.

---

## 11. Aviso legal

Este proyecto se desarrolla con fines educativos y de ingeniería de software.

Aunque la seguridad, la mantenibilidad y las buenas prácticas de desarrollo son prioridades importantes, la aplicación no ha sido auditada de forma independiente ni certificada para su uso en producción.

La migración a Flutter no garantiza por sí misma la seguridad ni la compatibilidad con todas las plataformas objetivo.

Los usuarios no deben depender de un proyecto de desarrollo no auditado como único medio para proteger información crítica.

---

## 12. Licencia

Este proyecto todavía no tiene una licencia especificada. Todos los derechos permanecen en manos de sus respectivos propietarios, salvo que se añada explícitamente una licencia al repositorio.