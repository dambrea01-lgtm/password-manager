# 🔐 Password Manager

[🇬🇧 English](./README.md) · [🇪🇸 Español](./README.es.md)

Un gestor de contraseñas multiplataforma que actualmente se encuentra en desarrollo como una **aplicación de consola escrita en Java 17**.

El objetivo a largo plazo es evolucionar el proyecto hacia una aplicación de escritorio y móvil con una interfaz gráfica compartida mediante Flutter y Dart.

El proyecto se centra en la gestión segura de credenciales, Clean Architecture, separación de responsabilidades y un diseño de software fácil de mantener.

> 🚧 **Estado del proyecto: En desarrollo**
>
> Este es un proyecto educativo y todavía no está preparado para producción.
> No lo utilices para almacenar contraseñas reales ni información sensible.

---

## ✨ Resumen del proyecto

| Área | Estado actual |
|---|---|
| Lenguaje | Java 17 |
| Arquitectura | Clean Architecture |
| Cifrado | AES-256-GCM |
| Derivación de claves | PBKDF2-HMAC-SHA-256 |
| Verificación de contraseña | Implementada e integrada en la creación del vault |
| Metadatos del vault | Persistencia JSON implementada |
| Persistencia del vault | Almacenamiento en archivos JSON |
| Persistencia de credenciales | Repositorio de credenciales cifradas implementado |
| Testing | JUnit 5 |
| Interfaz de usuario | Interfaz de consola planificada |
| Interfaz gráfica multiplataforma | Flutter y Dart planificados |

<details>
<summary>✅ Funcionalidades implementadas</summary>

### Arquitectura y dominio

- Proyecto Java 17 configurado con Maven.
- Estructura de paquetes basada en Clean Architecture.
- Modelos de dominio con validación de entradas.
- Entidad `Credential` con UUID y fecha de creación.
- Record `VaultMetadata` con copias defensivas.
- `VaultSession` para gestionar los estados bloqueado y desbloqueado.
- Contratos de repositorio y puertos de aplicación.
- Inyección de dependencias mediante constructores.

### Capa de aplicación

- `VaultService` para coordinar la creación del vault.
- Validación de contraseñas maestras y salts generados.
- Generación del verificador de contraseña durante la creación del vault mediante contraseña maestra.
- Persistencia de los metadatos de seguridad.
- Eliminación compensatoria de los metadatos cuando falla la creación del vault.
- Conversión de errores de almacenamiento en excepciones no comprobadas de aplicación.

### Seguridad

- Cifrado autenticado AES-256-GCM.
- Vectores de inicialización aleatorios de 12 bytes.
- Derivación de la clave maestra mediante PBKDF2-HMAC-SHA-256.
- Claves de cifrado derivadas de 256 bits.
- Generación criptográficamente segura de salts de 16 bytes.
- Generación y verificación de verificadores de contraseña.
- 600.000 iteraciones PBKDF2 y una salida de verificación de 256 bits.
- Etiqueta específica de separación de dominios para la verificación de contraseñas.
- Comparación mediante `MessageDigest.isEqual()`.
- Gestión defensiva y limpieza de arrays temporales sensibles cuando es posible.

### Persistencia

- Serialización y deserialización JSON mediante Jackson.
- `CredentialData` para transferir información entre el dominio y las representaciones de persistencia.
- `EncryptedCredentialData` para almacenar entradas de credenciales cifradas.
- `VaultFile` para representar la estructura persistida del vault.
- `VaultFileStorage` para las operaciones sobre el archivo del vault.
- `VaultMetadataFileStorage` para las operaciones sobre los metadatos de seguridad.
- `InMemoryCredentialRepository`.
- `EncryptedCredentialRepository`.
- Comprobación de existencia, creación, carga y eliminación de archivos.
- Creación automática de directorios padre.
- Escritura y limpieza de archivos temporales.
- Intentos de reemplazo atómico cuando el sistema de archivos lo permite.

</details>

<details>
<summary>🔒 Diseño de seguridad</summary>

### Derivación de la clave maestra

`MasterKeyDeriver` deriva una clave de cifrado de 256 bits a partir de la contraseña maestra mediante PBKDF2-HMAC-SHA-256.

Parámetros actuales:

- 600.000 iteraciones.
- Salt aleatorio de 16 bytes.
- Clave derivada de 256 bits.

El salt se genera al crear un vault y debe reutilizarse cuando se derive la clave durante futuros desbloqueos.

### Verificación de contraseña

`PasswordVerifier` genera y verifica un valor independiente para la comprobación de contraseñas.

Utiliza:

- PBKDF2-HMAC-SHA-256.
- 600.000 iteraciones.
- Salida de 256 bits.
- Una etiqueta específica de separación de dominios para autenticación.

La derivación independiente distingue la verificación de contraseña de la derivación de la clave maestra.

### Cifrado de credenciales

`CredentialEncryptor` utiliza AES-256-GCM para proporcionar confidencialidad y protección de integridad.

Cada operación de cifrado utiliza un vector de inicialización (IV) único de 12 bytes.

### Gestión de datos sensibles

El proyecto aplica prácticas defensivas como:

- Uso de `char[]` para las contraseñas maestras cuando corresponde.
- Limpieza de arrays temporales cuando es posible.
- Copias defensivas de arrays de bytes mutables.
- Evitar la persistencia directa de credenciales en texto plano.
- Separar las responsabilidades de cifrado y autenticación.

Estas prácticas reducen la exposición innecesaria, pero no garantizan la eliminación completa de los datos sensibles de la memoria de Java.

</details>

<details>
<summary>🏗️ Arquitectura</summary>

El proyecto sigue los principios de **Clean Architecture**, separando las reglas de negocio de la coordinación de operaciones, las implementaciones técnicas y la interacción con el usuario.

| Capa | Responsabilidad |
|---|---|
| Domain | Modelos de negocio, validaciones y contratos de repositorio. |
| Application | Servicios de aplicación, casos de uso y puertos. |
| Infrastructure | Criptografía, serialización JSON y persistencia en archivos. |
| Presentation | Interacción con el usuario e integración de interfaces. |

### Puertos y adaptadores

Los puertos de aplicación definen las operaciones que necesita la aplicación sin exponer los detalles de implementación.

Los adaptadores de infraestructura implementan esos contratos.

| Puerto | Adaptador | Responsabilidad |
|---|---|---|
| `VaultStorage` | `VaultFileStorage` | Operaciones sobre el archivo del vault. |
| `SaltGenerator` | `MasterKeyDeriver` | Generación segura de salts. |
| `PasswordVerifierGenerator` | `PasswordVerifier` | Generación del verificador de contraseña. |
| `VaultMetadataStorage` | `VaultMetadataFileStorage` | Persistencia de metadatos de seguridad. |

Esta separación permite probar los servicios de aplicación mediante implementaciones falsas y mantiene las reglas de negocio independientes del sistema de archivos y de las implementaciones criptográficas.

</details>

<details>
<summary>💾 Almacenamiento de datos</summary>

### Archivo del vault

`VaultFile` representa el vault persistido y contiene:

- Versión del formato.
- Salt para la derivación de la clave maestra.
- Entradas de credenciales cifradas.

Los datos binarios se representan en JSON mediante codificación Base64.

### Metadatos del vault

`VaultMetadata` almacena:

- Un salt de 16 bytes.
- Un valor de verificación de contraseña de 32 bytes.

El archivo de metadatos no almacena la contraseña maestra original ni la clave de cifrado derivada.

### Persistencia de credenciales

`EncryptedCredentialRepository` coordina la conversión, serialización, encriptación y persistencia de credenciales.

La información de una credencial se convierte a una representación de persistencia, se serializa en JSON, se cifra y se almacena como una entrada cifrada.

Los datos de credenciales en texto plano no deben escribirse directamente en el archivo del vault.

### Operaciones con archivos

Los adaptadores de sistema de archivos permiten crear, cargar, guardar y eliminar archivos.

El guardado utiliza archivos temporales e intenta realizar un reemplazo atómico cuando el sistema lo permite. Si los movimientos atómicos no están disponibles, utiliza un reemplazo convencional.

Este enfoque reduce el riesgo de dejar archivos escritos parcialmente, pero el mecanismo alternativo no ofrece la misma garantía de atomicidad.

</details>

<details>
<summary>🧪 Testing</summary>

El proyecto utiliza **JUnit 5** para realizar pruebas unitarias y validar el comportamiento de sus componentes.

Los tests siguen el patrón **Arrange – Act – Assert (AAA)**:

1. **Arrange:** Preparar las dependencias y los datos de prueba.
2. **Act:** Ejecutar la operación que se desea comprobar.
3. **Assert:** Verificar el resultado o la excepción esperada.

### Cobertura de los tests

La suite cubre los principales componentes del dominio, la aplicación, la seguridad y la persistencia, incluyendo:

- Validación de modelos de dominio y copias defensivas.
- Creación del vault y gestión de errores en la capa de aplicación.
- Derivación de claves y generación de salts.
- Generación y verificación de contraseñas.
- Cifrado y descifrado AES-GCM.
- Serialización y deserialización JSON.
- Operaciones sobre los archivos del vault y sus metadatos.
- Persistencia y recuperación de credenciales cifradas.

Los tests del sistema de archivos utilizan directorios temporales para evitar modificar datos reales del usuario.

### Ejecutar los tests

Ejecutar toda la suite:

```bash
mvn test
```

Ejecutar una clase de test:

```bash
mvn -Dtest=PasswordVerifierTest test
```

Ejecutar un método de test concreto:

```bash
mvn -Dtest=PasswordVerifierTest#shouldReturnTrueWhenPasswordMatchesVerifier test
```

</details>

<details>
<summary>🌍 Orientación multiplataforma</summary>

Las plataformas objetivo a largo plazo son:

- Windows
- Linux
- macOS
- Android
- iOS

Flutter y Dart están previstos para desarrollar una interfaz gráfica compartida entre escritorio y dispositivos móviles.

La integración entre el núcleo de la aplicación Java y Flutter sigue siendo una decisión arquitectónica pendiente.

Los principios principales son:

- Mantener las reglas de negocio independientes de las APIs del sistema operativo.
- Mantener el dominio independiente de Flutter y Dart.
- Aislar el almacenamiento y los servicios específicos de cada plataforma.
- Mantener la lógica de negocio y criptográfica fuera de la interfaz gráfica.

</details>

---

## 🛠️ Tecnologías

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 17 | Lenguaje principal |
| Maven | 3.8.6 | Construcción y gestión de dependencias |
| JUnit | 5.10.2 | Testing |
| Jackson Databind | 2.20.1 | Procesamiento JSON |
| Jackson JSR-310 | 2.20.1 | Compatibilidad con fechas y horas de Java |
| IntelliJ IDEA | — | Entorno de desarrollo |
| Git | — | Control de versiones |
| GitHub | — | Alojamiento del repositorio |

Las operaciones criptográficas utilizan las APIs de seguridad estándar de Java.

---

## 📂 Estructura del proyecto

## 📂 Estructura del proyecto

```text
password-manager/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── passwordmanager/
│   │               ├── domain/
│   │               │   ├── model/
│   │               │   │   ├── Credential.java
│   │               │   │   ├── VaultMetadata.java
│   │               │   │   └── VaultSession.java
│   │               │   │
│   │               │   └── repository/
│   │               │       └── CredentialRepository.java
│   │               │
│   │               ├── application/
│   │               │   ├── port/
│   │               │   │   ├── PasswordVerifierGenerator.java
│   │               │   │   ├── SaltGenerator.java
│   │               │   │   ├── VaultMetadataStorage.java
│   │               │   │   └── VaultStorage.java
│   │               │   │
│   │               │   └── service/
│   │               │       ├── CreateCredentialService.java
│   │               │       └── VaultService.java
│   │               │
│   │               ├── infrastructure/
│   │               │   ├── persistence/
│   │               │   │   ├── CredentialData.java
│   │               │   │   ├── EncryptedCredentialData.java
│   │               │   │   ├── EncryptedCredentialRepository.java
│   │               │   │   ├── InMemoryCredentialRepository.java
│   │               │   │   ├── VaultFile.java
│   │               │   │   ├── VaultFileStorage.java
│   │               │   │   ├── VaultJsonMapper.java
│   │               │   │   └── VaultMetadataFileStorage.java
│   │               │   │
│   │               │   └── security/
│   │               │       ├── CredentialEncryptor.java
│   │               │       ├── MasterKeyDeriver.java
│   │               │       └── PasswordVerifier.java
│   │               │
│   │               └── presentation/
│   │                   └── console/
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── passwordmanager/
│                   ├── domain/
│                   │   └── model/
│                   │       ├── CredentialTest.java
│                   │       ├── VaultMetadataTest.java
│                   │       └── VaultSessionTest.java
│                   │
│                   ├── application/
│                   │   └── service/
│                   │       └── VaultServiceTest.java
│                   │
│                   └── infrastructure/
│                       ├── persistence/
│                       │   ├── EncryptedCredentialRepositoryTest.java
│                       │   ├── InMemoryCredentialRepositoryTest.java
│                       │   ├── VaultFileStorageTest.java
│                       │   ├── VaultFileTest.java
│                       │   ├── VaultJsonMapperTest.java
│                       │   └── VaultMetadataFileStorageTest.java
│                       │
│                       └── security/
│                           ├── CredentialEncryptorTest.java
│                           ├── MasterKeyDeriverTest.java
│                           └── PasswordVerifierTest.java
│
├── pom.xml
├── README.md
└── README.es.md
```

**Nota:** Este árbol muestra las principales clases y clases de test identificadas actualmente en el proyecto. La estructura exacta de directorios puede evolucionar a medida que avance el desarrollo.

La estructura de paquetes separa los modelos de negocio, los flujos de aplicación, las implementaciones técnicas y la interacción con el usuario.

---

## 🚀 Primeros pasos

### Requisitos previos

- JDK 17.
- Apache Maven 3.8.6 o compatible.
- Git.

### Clonar el repositorio

```bash
git clone https://github.com/dambrea01-lgtm/password-manager.git
```

### Acceder al directorio del proyecto

```bash
cd password-manager
```

### Compilar el proyecto

```bash
mvn clean compile
```

### Ejecutar los tests

```bash
mvn test
```

---

## 🗺️ Roadmap

El proyecto se desarrolla progresivamente siguiendo un enfoque centrado en la seguridad.

<details>
<summary>✅ Trabajo completado</summary>

- [x] Configurar Java y Maven.
- [x] Establecer la estructura de paquetes de Clean Architecture.
- [x] Implementar los modelos iniciales del dominio.
- [x] Definir contratos de repositorio y puertos de aplicación.
- [x] Implementar el almacenamiento de archivos del vault y metadatos.
- [x] Implementar la serialización JSON mediante Jackson.
- [x] Implementar la persistencia de credenciales cifradas.
- [x] Implementar cifrado AES-256-GCM.
- [x] Implementar derivación de la clave maestra mediante PBKDF2.
- [x] Implementar generación y verificación de contraseñas.
- [x] Introducir separación de dominios para la verificación de contraseñas.
- [x] Implementar la creación inicial del vault y la persistencia de metadatos.
- [x] Añadir operaciones de eliminación del vault y sus metadatos.
- [x] Añadir tests unitarios para los componentes implementados.

</details>

<details>
<summary>🚧 Trabajo actual y planificado</summary>

### Ciclo de vida y autenticación del vault

- [ ] Completar la creación coordinada del vault y sus metadatos.
- [ ] Completar la gestión de errores y los escenarios de rollback.
- [ ] Implementar la autenticación mediante los metadatos almacenados.
- [ ] Completar el desbloqueo del vault.
- [ ] Integrar la autenticación correcta con `VaultSession`.
- [ ] Implementar el bloqueo y cierre seguro de las sesiones.

### Aplicación e interfaz de usuario

- [ ] Completar los flujos de aplicación.
- [ ] Implementar la interfaz de consola.
- [ ] Añadir comandos de creación y desbloqueo del vault.
- [ ] Añadir comandos de gestión de credenciales.
- [ ] Implementar generación segura de contraseñas y búsqueda de credenciales.

### Desarrollo multiplataforma

- [ ] Evaluar la integración de Java y Flutter.
- [ ] Diseñar la interfaz compartida para escritorio y dispositivos móviles.
- [ ] Evaluar el almacenamiento seguro específico de cada plataforma.
- [ ] Implementar soporte para escritorio y dispositivos móviles.

### Refuerzo de seguridad y preparación para producción

- [ ] Realizar una revisión de seguridad.
- [ ] Revisar el ciclo de vida de los datos sensibles.
- [ ] Implementar copias de seguridad y recuperación.
- [ ] Mejorar la gestión de errores y los registros.
- [ ] Ampliar las pruebas de integración.
- [ ] Preparar la documentación para producción.

</details>

---

## ⚠️ Aviso

Este es un proyecto educativo que se encuentra en desarrollo activo.

**Todavía no es un gestor de contraseñas preparado para producción.**

No lo utilices para almacenar contraseñas reales, información financiera ni otros datos sensibles.

Su flujo de autenticación, mecanismos de seguridad e integraciones multiplataforma requieren más desarrollo, pruebas y una revisión de seguridad independiente.

---

## 📄 Licencia

La licencia del proyecto todavía no ha sido definida.

Hasta que se añada una licencia al repositorio, todos los derechos permanecen en manos del titular de los derechos de autor. No debe suponerse ningún permiso de redistribución, modificación o uso comercial.