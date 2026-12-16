# 🔐 Password Manager

[🇬🇧 English](./README.md) · [🇪🇸 Español](./README.es.md)

Gestor de contraseñas multiplataforma actualmente en desarrollo como una **aplicación Java 17**.

La implementación inicial se centra en un núcleo de aplicación seguro y una interfaz de línea de comandos interactiva (CLI). La CLI admite inglés y español, selección inicial del idioma, cambio de idioma durante la ejecución, un menú principal, generación de contraseñas y creación de la contraseña maestra.

El objetivo a largo plazo es evolucionar el proyecto hacia una aplicación de escritorio y móvil con una interfaz gráfica compartida mediante Flutter y Dart.

El proyecto prioriza la gestión segura de credenciales, Clean Architecture, la separación de responsabilidades y un diseño de software mantenible.

> 🚧 **Estado del proyecto: En desarrollo**
>
> Este es un proyecto educativo y no está preparado para producción.
> No debe utilizarse para almacenar contraseñas reales ni información sensible.

---

## ✨ Descripción general del proyecto

| Área | Estado actual |
|---|---|
| Lenguaje | Java 17 |
| Arquitectura | Clean Architecture |
| Cifrado | AES-256-GCM |
| Derivación de claves | PBKDF2-HMAC-SHA-256 |
| Verificación de contraseñas | Implementada |
| Validación de contraseña maestra | Implementada |
| Servicio de generación de contraseña maestra | Implementado |
| Generación segura de contraseñas | Implementada |
| Creación y autenticación de espacios de contraseñas | Implementadas a nivel de aplicación |
| Gestión de sesiones | Implementada |
| Persistencia del espacio y sus metadatos | Implementada |
| Persistencia de credenciales cifradas | Implementada |
| Servicios de creación, eliminación, búsqueda, consulta y actualización de credenciales | Implementados |
| Operaciones del repositorio de credenciales | Guardar, recuperar todas, buscar por UUID, actualizar y eliminar |
| Selección del idioma en consola | Implementada |
| Cambio de idioma durante la ejecución | Implementado |
| Traducciones de consola | Inglés y español |
| Menú principal de consola | Implementado |
| Generación de contraseñas desde consola | Implementada |
| Menú de contraseña maestra en consola | Implementado |
| Creación manual y confirmación de contraseña maestra | Implementadas |
| Generación automática de contraseña maestra | Implementada |
| Información sobre errores de validación de contraseña maestra | Implementada |
| Flujos de creación y apertura del espacio desde consola | En desarrollo |
| Flujos de gestión de credenciales desde consola | Pendientes |
| Testing | JUnit 5 |
| Interfaz gráfica multiplataforma | Flutter y Dart previstos |

<details>
<summary>✅ Funcionalidades implementadas</summary>

### Arquitectura y dominio

- Proyecto Java 17 configurado con Maven.
- Estructura de paquetes basada en Clean Architecture.
- Modelos de dominio con validación de entradas.
- Entidad `Credential` con UUID y fecha de creación.
- Record `VaultMetadata` con copias defensivas.
- `VaultSession` para gestionar los estados bloqueado y desbloqueado.
- Contratos de repositorios y puertos de aplicación.
- Inyección de dependencias mediante constructores.

### Capa de aplicación

- `VaultService` para la creación y apertura del espacio de contraseñas.
- `MasterPasswordService` para coordinar la generación y validación de contraseñas maestras.
- Validación de contraseñas maestras mediante un puerto de aplicación.
- Generación de contraseñas maestras mediante un puerto de aplicación.
- Generación segura de salts y verificadores de contraseña.
- Persistencia de metadatos de seguridad.
- Creación coordinada del espacio y sus metadatos.
- Eliminación compensatoria de metadatos si falla la creación del espacio.
- Autenticación de contraseña frente a los metadatos almacenados.
- Derivación de la clave maestra únicamente después de verificar correctamente la contraseña.
- Creación de `VaultSession` después de una autenticación satisfactoria.
- `CreateCredentialService` para crear credenciales.
- `DeleteCredentialService` para eliminar credenciales.
- `FindCredentialByIdService` para recuperar credenciales por UUID.
- `FindAllCredentialsService` para recuperar todas las credenciales almacenadas.
- `UpdateCredentialService` para actualizar credenciales existentes conservando su UUID y fecha de creación original.
- Propagación de excepciones del repositorio por parte de los servicios de aplicación de credenciales.
- Conversión de errores de almacenamiento en excepciones de aplicación no comprobadas cuando corresponde.

### Seguridad

- Cifrado autenticado AES-256-GCM.
- Vectores de inicialización aleatorios de 12 bytes.
- Derivación de la clave maestra mediante PBKDF2-HMAC-SHA-256.
- Claves de cifrado derivadas de 256 bits.
- Generación criptográficamente segura de salts de 16 bytes.
- Generación y verificación independientes del verificador de contraseña.
- 600.000 iteraciones PBKDF2 y salida del verificador de 256 bits.
- Etiqueta específica de separación de dominio para la verificación de contraseñas.
- Comparación mediante `MessageDigest.isEqual()`.
- Generación segura de contraseñas mediante `SecureRandom`.
- Categorías configurables de mayúsculas, minúsculas, números y símbolos.
- Garantía de al menos un carácter de cada categoría seleccionada.
- Validación de contraseña maestra mediante longitud mínima y requisitos de categorías de caracteres.
- Copias defensivas y limpieza de arrays temporales sensibles cuando es posible.

### Persistencia

- Serialización y deserialización JSON mediante Jackson.
- `CredentialData` para transferir información de credenciales entre las representaciones del dominio y de persistencia.
- `EncryptedCredentialData` para almacenar entradas de credenciales cifradas.
- `VaultFile` para representar la estructura persistida del espacio.
- `VaultFileStorage` para las operaciones sobre el archivo del espacio.
- `VaultMetadataFileStorage` para las operaciones sobre los metadatos de seguridad.
- `InMemoryCredentialRepository`.
- `EncryptedCredentialRepository`.
- Creación, recuperación, búsqueda por UUID, actualización y eliminación de credenciales.
- Comprobación de existencia, creación, carga y eliminación de archivos.
- Creación de directorios padre inexistentes.
- Escritura y limpieza de archivos temporales.
- Intentos de reemplazo atómico cuando el sistema de archivos lo permite.

### Presentación en consola

- Enumeración `Language` para definir los idiomas admitidos.
- Selección inicial del idioma mediante `LanguageSelector`.
- `MessageProvider` para centralizar las traducciones al inglés y español.
- `ConsoleMenu` para mostrar el menú principal traducido.
- Cambio de idioma durante la ejecución.
- `PasswordGeneratorConsole` para la generación interactiva de contraseñas.
- `MasterPasswordMenu` para elegir entre generación automática y creación manual.
- `MasterPasswordConsole` para los flujos de generación y creación de contraseñas maestras.
- Confirmación de contraseñas maestras introducidas manualmente.
- Visualización de requisitos y mensajes de validación de contraseña maestra.
- Validación de la longitud de contraseña y de la selección de categorías de caracteres.
- Integración de los flujos de generación de contraseñas y de contraseña maestra en `Main`.
- Instancia compartida de `Scanner` entre los componentes de consola.
- Limpieza del array de caracteres de la contraseña maestra después de utilizarlo en el flujo actual del menú principal.
- Paquete de presentación en consola separado de las capas de aplicación y dominio.

</details>

<details>
<summary>🔒 Diseño de seguridad</summary>

### Derivación de la clave maestra

`MasterKeyDeriver` deriva una clave de cifrado de 256 bits a partir de la contraseña maestra mediante PBKDF2-HMAC-SHA-256.

Parámetros actuales:

- 600.000 iteraciones.
- Salt aleatorio de 16 bytes.
- Clave derivada de 256 bits.

El salt se genera al crear un espacio de contraseñas y se almacena en sus metadatos. El mismo salt debe reutilizarse al derivar la clave durante futuras operaciones de apertura.

### Verificación de contraseña

`PasswordVerifier` genera y verifica un valor independiente para la verificación de contraseñas.

Utiliza:

- PBKDF2-HMAC-SHA-256.
- 600.000 iteraciones.
- Salida de 256 bits.
- Una etiqueta específica de separación de dominio para autenticación.

La derivación independiente diferencia la verificación de contraseña de la derivación de la clave maestra.

Durante la apertura del espacio, el verificador almacenado se comprueba antes de derivar la clave maestra de cifrado.

### Validación de contraseña maestra

`MasterPasswordValidator` valida las contraseñas maestras introducidas manualmente.

Los requisitos actuales son:

- Al menos 16 caracteres.
- Al menos una letra mayúscula ASCII.
- Al menos una letra minúscula ASCII.
- Al menos un número.
- Al menos un símbolo.
- No comenzar ni terminar con espacios en blanco.

Se permiten espacios en blanco internos.

La consola muestra los requisitos e informa cuando una contraseña introducida manualmente no los cumple. La creación manual también requiere una confirmación.

### Generación de contraseña maestra

`MasterPasswordService` proporciona una interfaz a nivel de aplicación para la generación y validación de contraseñas maestras.

Delega la generación en `MasterPasswordGenerator` y la validación en `MasterPasswordValidation`, manteniendo los flujos de aplicación independientes de las implementaciones de infraestructura.

La consola permite generar automáticamente una contraseña maestra o crearla manualmente.

### Generación segura de contraseñas

`PasswordGenerator` genera contraseñas aleatorias utilizando `SecureRandom` de Java.

Implementa el puerto de aplicación `MasterPasswordGenerator`.

Características actuales:

- Longitud mínima de 16 caracteres.
- Letras mayúsculas, letras minúsculas, números y símbolos configurables.
- Al menos un carácter de cada categoría seleccionada.
- Orden aleatorio de los caracteres.

### Cifrado de credenciales

`CredentialEncryptor` utiliza AES-256-GCM para proporcionar confidencialidad y protección de integridad.

Cada operación de cifrado utiliza un vector de inicialización (IV) único de 12 bytes.

### Gestión de datos sensibles

El proyecto aplica prácticas defensivas como:

- Utilización de `char[]` para introducir contraseñas maestras cuando corresponde.
- Limpieza de arrays temporales cuando es posible.
- Uso de copias defensivas para arrays de bytes mutables.
- Evitar la persistencia directa de credenciales en texto plano.
- Separación de las responsabilidades de cifrado y autenticación.

Estas prácticas reducen la exposición innecesaria, pero no pueden garantizar la eliminación completa de datos sensibles de la memoria de Java.

</details>

<details>
<summary>🏗️ Arquitectura</summary>

El proyecto sigue **Clean Architecture**, separando las reglas de negocio de la coordinación de la aplicación, las implementaciones técnicas y la interacción con el usuario.

| Capa | Responsabilidad |
|---|---|
| Domain | Modelos de negocio, validaciones y contratos de repositorios. |
| Application | Servicios de aplicación, casos de uso y puertos. |
| Infrastructure | Criptografía, serialización JSON y persistencia en archivos. |
| Presentation | Interacción con el usuario e integración de interfaces. |

### Puertos y adaptadores

Los puertos de aplicación definen las operaciones que necesita la aplicación sin exponer detalles de implementación.

Los adaptadores de infraestructura implementan esos contratos.

| Puerto | Adaptador | Responsabilidad |
|---|---|---|
| `VaultStorage` | `VaultFileStorage` | Operaciones sobre el archivo del espacio. |
| `SaltGenerator` | `MasterKeyDeriver` | Generación segura de salts. |
| `MasterKeyDerivation` | `MasterKeyDeriver` | Derivación de la clave maestra. |
| `PasswordVerifierGenerator` | `PasswordVerifier` | Generación del verificador de contraseña. |
| `PasswordVerification` | `PasswordVerifier` | Verificación de contraseña. |
| `VaultMetadataStorage` | `VaultMetadataFileStorage` | Persistencia de metadatos de seguridad. |
| `MasterPasswordGenerator` | `PasswordGenerator` | Generación segura de contraseñas maestras. |
| `MasterPasswordValidation` | `MasterPasswordValidator` | Validación de contraseñas maestras. |

`MasterPasswordService` coordina las operaciones relacionadas con la contraseña maestra mediante puertos de aplicación, sin depender directamente de las clases de infraestructura.

La capa de presentación contiene los componentes de consola responsables de la selección del idioma, los mensajes traducidos, la navegación por menús, la generación de contraseñas y los flujos de contraseña maestra.

`MessageProvider` centraliza las traducciones mostradas al usuario, mientras que `LanguageSelector` gestiona la selección del idioma.

Esta separación permite probar los servicios de aplicación mediante implementaciones simuladas y mantiene las reglas de negocio independientes del sistema de archivos y de las implementaciones criptográficas.

</details>

<details>
<summary>💾 Almacenamiento de datos</summary>

### Archivo del espacio

`VaultFile` representa el espacio de contraseñas persistido y contiene:

- Versión del formato.
- Salt para la derivación de la clave maestra.
- Entradas de credenciales cifradas.

Los datos binarios se representan en JSON mediante codificación Base64.

### Metadatos del espacio

`VaultMetadata` almacena:

- Un salt de 16 bytes.
- Un valor verificador de contraseña de 32 bytes.

El archivo de metadatos no almacena la contraseña maestra original ni la clave de cifrado derivada.

### Persistencia de credenciales

`EncryptedCredentialRepository` coordina la conversión de credenciales, serialización, cifrado y persistencia del espacio.

La información de las credenciales se convierte a una representación de persistencia, se serializa a JSON, se cifra y se almacena como una entrada cifrada.

El repositorio admite:

- Guardar nuevas credenciales.
- Actualizar credenciales existentes utilizando su UUID.
- Recuperar todas las credenciales.
- Buscar una credencial por UUID.
- Eliminar credenciales por UUID.

Los datos de credenciales en texto plano no deben escribirse directamente en el archivo del espacio.

### Operaciones con archivos

Los adaptadores del sistema de archivos admiten creación, carga, guardado y eliminación.

El guardado utiliza archivos temporales e intenta realizar un reemplazo atómico cuando es compatible. Si los movimientos atómicos no están disponibles, se utiliza un reemplazo convencional.

Esto reduce el riesgo de archivos escritos parcialmente, pero la alternativa no ofrece la misma garantía de atomicidad.

</details>

<details>
<summary>🧪 Testing</summary>

El proyecto utiliza **JUnit 5** para pruebas unitarias y validación de componentes.

Los tests siguen el patrón **Arrange – Act – Assert (AAA)**:

1. **Arrange:** Preparar las dependencias y los datos de prueba.
2. **Act:** Ejecutar la operación.
3. **Assert:** Verificar el resultado o la excepción esperada.

### Cobertura de pruebas

La suite de tests cubre los principales componentes de dominio, aplicación, seguridad, persistencia y presentación, incluyendo:

- Validación de modelos de dominio y copias defensivas.
- Creación, apertura y autenticación del espacio.
- Gestión de errores y escenarios de rollback a nivel de aplicación.
- Servicios de generación y validación de contraseñas maestras.
- Creación, eliminación, búsqueda por UUID, recuperación de credenciales y actualizaciones.
- Operaciones de los repositorios de credenciales.
- Derivación de la clave maestra y generación de salts.
- Generación y verificación de verificadores de contraseña.
- Validación de contraseñas maestras.
- Generación segura de contraseñas.
- Limpieza de arrays temporales sensibles.
- Cifrado y descifrado AES-GCM.
- Serialización y deserialización JSON.
- Operaciones con archivos del espacio y sus metadatos.
- Persistencia y recuperación de credenciales cifradas.
- Bloqueo y desbloqueo de sesiones.
- Selección del idioma en consola y cambio de idioma durante la ejecución.
- Recuperación de mensajes en inglés y español.
- Presentación del menú principal.
- Flujos de generación de contraseñas desde consola y validación de entradas.
- Menú y flujos de contraseña maestra.
- Confirmación manual de contraseñas maestras y mensajes de validación.
- Navegación del menú principal de la aplicación.

Los tests del sistema de archivos utilizan directorios temporales para evitar modificar datos reales del usuario.

### Ejecución de los tests

Ejecutar toda la suite de tests:

```bash
mvn clean test
```

Ejecutar una clase de test individual:

```bash
mvn -Dtest=PasswordVerifierTest test
```

Ejecutar un método de test específico:

```bash
mvn -Dtest=PasswordVerifierTest#shouldReturnTrueWhenPasswordMatchesVerifier test
```

Ejecutar los tests de consola:

```bash
mvn -Dtest=MessageProviderTest,LanguageSelectorTest,ConsoleMenuTest,PasswordGeneratorConsoleTest,MasterPasswordMenuTest,MasterPasswordConsoleTest,MainTest test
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

La integración entre el núcleo Java de la aplicación y Flutter sigue siendo una decisión arquitectónica futura.

Los principios principales son:

- Mantener las reglas de negocio independientes de las API del sistema operativo.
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

Las operaciones criptográficas utilizan las API de seguridad estándar de Java.

---

## 📂 Estructura del proyecto

<details>
<summary>Ver estructura del proyecto</summary>

```text
password-manager/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── passwordmanager/
│   │               ├── Main.java
│   │               │
│   │               ├── domain/
│   │               │   ├── model/
│   │               │   │   ├── Credential.java
│   │               │   │   └── VaultMetadata.java
│   │               │   └── repository/
│   │               │       └── CredentialRepository.java
│   │               │
│   │               ├── application/
│   │               │   ├── port/
│   │               │   │   ├── MasterKeyDerivation.java
│   │               │   │   ├── MasterPasswordGenerator.java
│   │               │   │   ├── MasterPasswordValidation.java
│   │               │   │   ├── PasswordVerification.java
│   │               │   │   ├── PasswordVerifierGenerator.java
│   │               │   │   ├── SaltGenerator.java
│   │               │   │   ├── VaultMetadataStorage.java
│   │               │   │   └── VaultStorage.java
│   │               │   └── service/
│   │               │       ├── CreateCredentialService.java
│   │               │       ├── DeleteCredentialService.java
│   │               │       ├── FindAllCredentialsService.java
│   │               │       ├── FindCredentialByIdService.java
│   │               │       ├── MasterPasswordService.java
│   │               │       ├── UpdateCredentialService.java
│   │               │       ├── VaultService.java
│   │               │       └── VaultSession.java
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
│   │               │   └── security/
│   │               │       ├── CredentialEncryptor.java
│   │               │       ├── MasterKeyDeriver.java
│   │               │       ├── MasterPasswordValidator.java
│   │               │       ├── PasswordGenerator.java
│   │               │       └── PasswordVerifier.java
│   │               │
│   │               └── presentation/
│   │                   └── console/
│   │                       ├── ConsoleMenu.java
│   │                       ├── Language.java
│   │                       ├── LanguageSelector.java
│   │                       ├── MasterPasswordConsole.java
│   │                       ├── MasterPasswordMenu.java
│   │                       ├── MessageProvider.java
│   │                       └── PasswordGeneratorConsole.java
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── passwordmanager/
│                   ├── MainTest.java
│                   ├── presentation/
│                   │   └── console/
│                   │       ├── ConsoleMenuTest.java
│                   │       ├── LanguageSelectorTest.java
│                   │       ├── MasterPasswordConsoleTest.java
│                   │       ├── MasterPasswordMenuTest.java
│                   │       ├── MessageProviderTest.java
│                   │       └── PasswordGeneratorConsoleTest.java
│                   ├── domain/
│                   │   └── model/
│                   │       ├── CredentialTest.java
│                   │       └── VaultMetadataTest.java
│                   ├── application/
│                   │   └── service/
│                   │       ├── CreateCredentialServiceTest.java
│                   │       ├── DeleteCredentialServiceTest.java
│                   │       ├── FindAllCredentialsServiceTest.java
│                   │       ├── FindCredentialByIdServiceTest.java
│                   │       ├── MasterPasswordServiceTest.java
│                   │       ├── UpdateCredentialServiceTest.java
│                   │       ├── VaultServiceTest.java
│                   │       └── VaultSessionTest.java
│                   └── infrastructure/
│                       ├── persistence/
│                       │   ├── EncryptedCredentialRepositoryTest.java
│                       │   ├── InMemoryCredentialRepositoryTest.java
│                       │   ├── VaultFileStorageTest.java
│                       │   ├── VaultFileTest.java
│                       │   ├── VaultJsonMapperTest.java
│                       │   └── VaultMetadataFileStorageTest.java
│                       └── security/
│                           ├── CredentialEncryptorTest.java
│                           ├── MasterKeyDeriverTest.java
│                           ├── MasterPasswordValidatorTest.java
│                           ├── PasswordGeneratorTest.java
│                           └── PasswordVerifierTest.java
│
├── pom.xml
├── README.md
└── README.es.md
```

</details>

**Nota:** Este árbol refleja la estructura del proyecto identificada durante el desarrollo. Debe comprobarse con el repositorio actual si se han producido cambios en archivos o paquetes.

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
mvn clean test
```

### Ejecutar la aplicación de consola

La aplicación puede iniciarse mediante Maven:

```bash
mvn exec:java -Dexec.mainClass="com.passwordmanager.Main"
```

La consola admite inglés y español, incluyendo la selección inicial del idioma y su cambio durante la ejecución.

El menú principal permite acceder a la generación de contraseñas y a la creación de la contraseña maestra.

El flujo de contraseña maestra permite generar una contraseña automáticamente o introducirla manualmente, confirmarla y recibir información sobre los errores de validación.

La creación y apertura completas del espacio de contraseñas desde consola, así como la gestión de credenciales desde el menú, continúan en desarrollo.

---

## 🗺️ Hoja de ruta

El proyecto se desarrolla de forma incremental, siguiendo un enfoque centrado en la seguridad.

<details>
<summary>✅ Trabajo completado</summary>

- [x] Configurar Java y Maven.
- [x] Establecer la estructura de paquetes de Clean Architecture.
- [x] Implementar los modelos de dominio y los contratos de repositorios.
- [x] Definir los puertos y servicios de aplicación.
- [x] Implementar el almacenamiento de archivos del espacio y sus metadatos.
- [x] Implementar la serialización JSON con Jackson.
- [x] Implementar la persistencia cifrada de credenciales.
- [x] Implementar el cifrado autenticado AES-256-GCM.
- [x] Implementar la derivación de la clave maestra mediante PBKDF2-HMAC-SHA-256.
- [x] Implementar la generación y verificación del verificador de contraseña.
- [x] Introducir separación de dominio para la verificación de contraseñas.
- [x] Implementar la creación del espacio y la persistencia de metadatos criptográficos.
- [x] Implementar rollback compensatorio cuando falla la creación del espacio.
- [x] Implementar la autenticación de contraseña maestra frente a los metadatos almacenados.
- [x] Implementar la validación de contraseñas maestras.
- [x] Implementar el servicio de generación de contraseñas maestras.
- [x] Implementar la generación segura de contraseñas mediante `SecureRandom`.
- [x] Definir puertos de aplicación para la generación y validación de contraseñas maestras.
- [x] Implementar la apertura del espacio y la creación de sesiones después de la autenticación.
- [x] Implementar el bloqueo del espacio y la gestión de sesiones.
- [x] Implementar operaciones de eliminación del espacio y sus metadatos.
- [x] Implementar operaciones de guardado, recuperación, búsqueda y eliminación en el repositorio de credenciales.
- [x] Implementar servicios de creación y eliminación de credenciales.
- [x] Implementar la búsqueda de credenciales por UUID.
- [x] Implementar el servicio de recuperación de todas las credenciales.
- [x] Implementar el servicio de actualización de credenciales.
- [x] Añadir tests unitarios para los componentes implementados.
- [x] Crear el paquete de presentación en consola.
- [x] Implementar la enumeración `Language`.
- [x] Implementar las traducciones centralizadas al inglés y español.
- [x] Implementar el selector inicial de idioma en consola.
- [x] Implementar el menú principal traducido de consola.
- [x] Implementar el cambio de idioma durante la ejecución.
- [x] Implementar el generador de contraseñas en consola.
- [x] Integrar la generación de contraseñas en `Main`.
- [x] Implementar el menú de contraseña maestra.
- [x] Implementar la generación automática de contraseña maestra desde consola.
- [x] Implementar la creación manual y confirmación de contraseña maestra.
- [x] Mostrar los requisitos de contraseña maestra en consola.
- [x] Implementar información detallada de los errores de validación de contraseña maestra.
- [x] Integrar los flujos de contraseña maestra en `Main`.
- [x] Añadir tests unitarios para los componentes de consola y la navegación de menús.

</details>

<details>
<summary>🚧 Trabajo actual y planificado</summary>

### Aplicación e interfaz de usuario

- [ ] Completar el flujo de creación del espacio desde consola y conectarlo con el almacenamiento persistente.
- [ ] Completar el flujo de apertura del espacio desde consola.
- [ ] Implementar el menú privado del espacio de contraseñas.
- [ ] Añadir flujos para consultar, crear, actualizar y eliminar credenciales.
- [ ] Implementar la eliminación del espacio de contraseñas con autenticación y confirmación.
- [ ] Mejorar la validación de entradas y el tratamiento de errores en consola.
- [ ] Completar las pruebas end-to-end de los flujos de consola.

### Desarrollo multiplataforma

- [ ] Evaluar la integración de Java y Flutter.
- [ ] Diseñar la interfaz compartida para escritorio y dispositivos móviles.
- [ ] Evaluar el almacenamiento seguro específico de cada plataforma.
- [ ] Implementar compatibilidad con plataformas de escritorio y móviles.

### Refuerzo de seguridad y preparación para publicación

- [ ] Realizar una revisión de seguridad independiente.
- [ ] Revisar el ciclo de vida de los datos sensibles.
- [ ] Implementar flujos de copia de seguridad y recuperación.
- [ ] Mejorar el tratamiento de errores y el registro de eventos.
- [ ] Ampliar las pruebas de integración.
- [ ] Preparar la documentación para producción.

</details>

---

## ⚠️ Aviso legal y de seguridad

Este es un proyecto educativo en desarrollo activo.

**No es un gestor de contraseñas preparado para producción.**

No debe utilizarse para almacenar contraseñas reales, información financiera ni otros datos sensibles.

Su flujo de autenticación, mecanismos de seguridad e integraciones de plataforma requieren más desarrollo, pruebas y una revisión de seguridad independiente.

---

## 📄 Licencia

La licencia del proyecto todavía no ha sido definida.

Hasta que se añada una licencia al repositorio, todos los derechos permanecen en manos del titular de los derechos de autor. No debe suponerse que existen permisos para redistribución, modificación o uso comercial.