# 🔐 Password Manager

[🇬🇧 English](README.md) · [🇪🇸 Español](README.es.md)

Un gestor de contraseñas multiplataforma que actualmente se desarrolla como una **aplicación de consola en Java 17**. El objetivo a largo plazo es evolucionar hacia una aplicación de escritorio y móvil con una interfaz gráfica compartida, desarrollada con Flutter y Dart.

El proyecto se centra en la gestión segura de credenciales, la separación clara de responsabilidades y una arquitectura que pueda evolucionar sin vincular las reglas de negocio a una interfaz o sistema operativo concretos.

> 🚧 **Estado del proyecto: En desarrollo**
>
> Este es un proyecto educativo. El flujo completo de autenticación del vault y las protecciones específicas de cada plataforma todavía no están implementados. **No lo utilices para almacenar contraseñas reales ni información sensible.**

---

## ✨ El proyecto de un vistazo

| Área | Estado actual |
|---|---|
| Arquitectura | Capas de Clean Architecture y puertos de aplicación |
| Gestión de credenciales | Modelo de dominio, servicio de creación e implementaciones de repositorio |
| Cifrado | AES-256-GCM |
| Derivación de claves | PBKDF2-HMAC-SHA-256 |
| Ciclo de vida del vault | Creación de vault vacío y gestión del estado de sesión |
| Metadatos del vault | Modelo de dominio y puerto de almacenamiento |
| Persistencia | Archivo JSON del vault y repositorio de credenciales cifradas |
| Tests | Tests unitarios con JUnit 5, fakes y archivos temporales |
| Interfaz gráfica | Planificada: Flutter y Dart |

<details>
<summary>✅ Funcionalidades implementadas</summary>

### Fundamentos del proyecto y dominio

- Proyecto Java 17 configurado con Maven.
- Configuración del repositorio Git y GitHub.
- Estructura basada en Clean Architecture.
- Documentación JavaDoc detallada en inglés.
- Entidad de dominio `Credential` con validación, UUID y fecha de creación generados automáticamente.
- Campo opcional de notas y eliminación de espacios externos en los campos de servicio y usuario.
- Contrato `CredentialRepository` con `save()` y `findAll()`.
- Servicio de aplicación `CreateCredentialService` con inyección de dependencias por constructor.

### Capa de aplicación y puertos

- Puerto `VaultStorage` para comprobar la existencia del vault y solicitar la creación de un vault vacío.
- Puerto `SaltGenerator` para solicitar salts criptográficamente seguros.
- Puerto `VaultMetadataStorage` que define `exists()`, `save()` y `load()` para los metadatos de seguridad del vault.
- Servicio `VaultService` para coordinar la creación de un vault vacío mediante puertos de aplicación.
- Comprobación de que no exista ya un vault antes de crearlo.
- Validación de que los salts generados no sean nulos y tengan exactamente 16 bytes.
- Copia defensiva del salt generado antes de entregarlo al almacenamiento.
- Conversión de errores `IOException` del almacenamiento en `UncheckedIOException`, conservando la causa original.
- Implementaciones falsas de los puertos para realizar tests aislados de la capa de aplicación.

### Metadatos de seguridad del dominio

- Record `VaultMetadata` que contiene un salt de 16 bytes y un valor de verificación de contraseña de 32 bytes.
- Validación de valores nulos y longitudes exactas.
- Copias defensivas al construir el objeto y al devolver cualquiera de los dos arrays.
- Tests unitarios de validación, copias defensivas e independencia entre instancias.

**Importante:** actualmente `VaultMetadata` solo representa y valida los datos. El cálculo y la verificación criptográfica del valor de comprobación de la contraseña, así como su integración en la creación y apertura del vault, siguen pendientes.

### Seguridad

- Cifrado y descifrado autenticado AES-256-GCM mediante `CredentialEncryptor`.
- Generación de IV aleatorio de 12 bytes con `SecureRandom`.
- Validación del algoritmo y longitud de la clave AES.
- Verificación de la etiqueta de autenticación durante el descifrado.
- Derivación de la clave maestra mediante PBKDF2-HMAC-SHA-256.
- Claves derivadas de 256 bits y generación de salts aleatorios de 16 bytes.
- Validación de las entradas de contraseña y salt.
- `VaultSession` para gestionar los estados bloqueado y desbloqueado y el acceso controlado a la clave derivada.
- `MasterKeyDeriver` implementa el puerto de aplicación `SaltGenerator`.

### Persistencia y gestión de datos

- Implementación `InMemoryCredentialRepository`.
- Integración de Jackson Databind y Jackson Datatype JSR-310.
- Modelo de persistencia `CredentialData` y conversión hacia y desde `Credential`.
- Restauración de credenciales conservando su UUID y fecha de creación.
- Record `EncryptedCredentialData` con validación y copias defensivas.
- Record `VaultFile` con versión de formato, salt y credenciales cifradas.
- `VaultJsonMapper` para serializar y deserializar el vault y las credenciales en JSON.
- Representación Base64 de los datos binarios en JSON.
- `VaultFileStorage` para persistencia local en JSON; implementa `VaultStorage`.
- Creación automática de directorios padre inexistentes.
- Escritura y limpieza de archivos temporales, con intento de sustitución atómica y alternativa de sustitución normal.
- Carga y validación del archivo del vault.
- `EncryptedCredentialRepository` para guardar y recuperar credenciales cifradas.
- Actualizaciones por UUID que conservan la posición de inserción y eliminan duplicados históricos.
- Incorporación de nuevas credenciales conservando el orden de inserción.
- Limpieza del array temporal de bytes en claro utilizado durante el cifrado.

</details>

<details>
<summary>🧭 Funcionalidades planificadas</summary>

- Implementar `VaultMetadataFileStorage` como adaptador de infraestructura de `VaultMetadataStorage`.
- Definir e implementar la generación y verificación criptográfica del valor de comprobación de la contraseña maestra.
- Integrar la persistencia de metadatos en la creación y apertura del vault.
- Completar los flujos de inicialización, autenticación, desbloqueo y bloqueo del vault.
- Integrar los servicios de aplicación con la interfaz de consola.
- Generador seguro de contraseñas.
- Búsqueda y filtrado de credenciales.
- Otras funciones de seguridad y gestión de credenciales.
- Interfaz gráfica con Flutter y Dart para escritorio y móvil.
- Protección del almacenamiento y gestión de claves específicas de cada plataforma.
- Definir e implementar la estrategia de integración entre el núcleo Java y Flutter.

</details>

---

## 🏗️ Arquitectura

El proyecto sigue los principios de **Clean Architecture**, separando las reglas de negocio de la coordinación de la aplicación, las implementaciones técnicas y la interacción con el usuario.

| Capa | Responsabilidad |
|---|---|
| **Domain** | Entidades, modelos de valor, reglas de negocio y contratos de repositorio. |
| **Application** | Casos de uso, servicios de aplicación y puertos. |
| **Infrastructure** | Implementaciones técnicas, criptografía, JSON y persistencia en archivos. |
| **Presentation** | Interacción con el usuario mediante consola o futuras interfaces gráficas. |

Las dependencias apuntan hacia el interior. El dominio no depende de detalles de infraestructura ni de presentación. Los servicios de aplicación se comunican con las implementaciones técnicas mediante puertos, no mediante clases concretas de infraestructura.

<details>
<summary>🔌 Puertos y adaptadores de aplicación</summary>

| Puerto de aplicación | Responsabilidad | Adaptador actual / estado |
|---|---|---|
| `VaultStorage` | Comprobar la existencia del vault y crear uno vacío. | `VaultFileStorage` |
| `SaltGenerator` | Generar un salt criptográficamente seguro. | `MasterKeyDeriver` |
| `VaultMetadataStorage` | Comprobar, guardar y cargar los metadatos de seguridad. | Adaptador de infraestructura pendiente |

Actualmente `VaultMetadataStorage` es únicamente una interfaz. Su contrato se prueba mediante una implementación falsa; todavía no existe persistencia de metadatos en archivos.

</details>

<details>
<summary>🌍 Estrategia multiplataforma</summary>

Los sistemas objetivo a largo plazo son:

- Windows
- Linux
- macOS
- Android
- iOS

Flutter y Dart están previstos para desarrollar una interfaz gráfica compartida entre escritorio y móvil. El núcleo actual de la aplicación está escrito en Java. La integración entre Java y Flutter, especialmente en plataformas móviles, sigue siendo una decisión arquitectónica pendiente.

Principios que guiarán su desarrollo:

- Mantener las reglas de negocio independientes de las APIs del sistema operativo.
- Mantener el dominio independiente de Flutter, Dart y los mecanismos de almacenamiento específicos de cada plataforma.
- Aislar el acceso a archivos, permisos y servicios de plataforma detrás de abstracciones adecuadas.
- Aplicar los mismos principios de seguridad en todas las plataformas compatibles.
- Mantener la lógica de negocio y criptográfica fuera de la interfaz gráfica.

</details>

---

## 💾 Persistencia

El diseño de persistencia separa los objetos de dominio, los puertos de aplicación, las representaciones de persistencia, los datos cifrados, la conversión JSON y las operaciones del sistema de archivos.

<details>
<summary>🗃️ Modelo de datos del vault</summary>

### `VaultFile`

Es la representación raíz de un vault persistido. Contiene:

- `formatVersion`: identifica el formato de almacenamiento del vault.
- `salt`: salt criptográfico utilizado para derivar la clave maestra.
- `credentials`: colección de registros de credenciales cifradas.

El modelo valida sus campos, realiza una copia defensiva del salt y almacena una copia no modificable de la lista de credenciales. Se admite una lista vacía para representar un vault recién creado.

### `CredentialData`

Representación intermedia entre el objeto de dominio `Credential` y el procesamiento JSON de Jackson. Contiene el UUID, servicio, usuario, contraseña, notas y fecha de creación.

- `fromCredential()` crea la representación de persistencia.
- `toCredential()` reconstruye el objeto de dominio conservando su UUID y fecha de creación.

`CredentialData` contiene información sensible legible. Solo debe utilizarse temporalmente en memoria antes del cifrado o después del descifrado; nunca debe escribirse directamente en el archivo del vault.

### `EncryptedCredentialData`

Record que contiene el UUID de una credencial y sus bytes cifrados. Valida sus entradas y realiza una copia defensiva del array. El cifrado propiamente dicho corresponde a `CredentialEncryptor`.

### `VaultMetadata`

Record de dominio que contiene:

- Un salt de 16 bytes.
- Un valor de verificación de contraseña de 32 bytes.

Valida ambos arrays y los protege mediante copias defensivas. El cálculo y la comparación criptográfica del verificador todavía no están implementados.

</details>

<details>
<summary>📦 Creación del vault y puertos de metadatos</summary>

### `VaultService`

Coordina la creación de un vault vacío mediante `VaultStorage` y `SaltGenerator`. Su flujo actual de `createVault()` es:

1. Comprueba si ya existe un vault.
2. Rechaza la creación si ya existe, evitando sobrescrituras accidentales.
3. Solicita un nuevo salt.
4. Rechaza un salt nulo o que no tenga exactamente 16 bytes.
5. Entrega una copia defensiva del salt al puerto de almacenamiento.
6. Convierte los errores `IOException` del almacenamiento en `UncheckedIOException`, conservando la causa.

Este flujo crea un vault vacío. Todavía no completa la configuración de la contraseña maestra ni la autenticación mediante metadatos.

### `VaultStorage`

Define `exists()` y `createEmptyVault(byte[] salt)`. `VaultFileStorage` implementa este puerto sin exponer `VaultFile` a la capa de aplicación.

### `SaltGenerator`

Define `generateSalt()`. `MasterKeyDeriver` implementa este puerto.

### `VaultMetadataStorage`

Define tres operaciones:

- `exists()` comprueba si existen metadatos.
- `save(VaultMetadata metadata)` guarda los metadatos.
- `load()` recupera los metadatos.

El puerto está implementado y su contrato se ha probado mediante una implementación falsa. Todavía están pendientes el adaptador real de infraestructura y el archivo persistente de metadatos.

</details>

<details>
<summary>📄 Conversión JSON y almacenamiento local en archivos</summary>

### `VaultJsonMapper`

Recibe un `ObjectMapper` de Jackson mediante inyección por constructor. Actualmente permite:

- `toJson()` y `fromJson()` para `VaultFile`.
- `credentialDataToJson()` y `credentialDataFromJson()` para `CredentialData`.
- Validación de entradas nulas y vacías.
- Conversión de errores de procesamiento JSON en excepciones documentadas.
- Gestión Base64 de arrays binarios mediante Jackson.

`JavaTimeModule` de Jackson permite procesar `LocalDateTime`.

### `VaultFileStorage`

Recibe un `Path` de destino y un `VaultJsonMapper`. Implementa `VaultStorage`.

- `save()` serializa el vault, crea los directorios padre necesarios, escribe en un archivo temporal e intenta sustituir el destino de forma atómica. Si no se admite el movimiento atómico, utiliza una sustitución normal.
- `load()` lee el archivo JSON y reconstruye un `VaultFile`.
- `exists()` comprueba si existe el archivo configurado.
- `createEmptyVault()` persiste un vault de versión 1 con el salt recibido y una lista vacía de credenciales.

El uso de archivos temporales ayuda a reducir el riesgo de escrituras parciales. La sustitución atómica no está garantizada en todos los sistemas de archivos.

</details>

<details>
<summary>🔐 Repositorio de credenciales cifradas</summary>

`EncryptedCredentialRepository` implementa `CredentialRepository` utilizando `VaultFileStorage`, `VaultJsonMapper`, `CredentialEncryptor` y `VaultSession`.

**`save(Credential)`**:

1. Valida la credencial y obtiene la clave de la sesión desbloqueada.
2. Carga el vault existente.
3. Convierte la credencial a `CredentialData`, la serializa a JSON y la codifica en UTF-8.
4. Cifra los bytes y crea un registro `EncryptedCredentialData`.
5. Sustituye una entrada existente con el mismo UUID conservando su posición y elimina duplicados históricos adicionales; si no existe, añade la nueva entrada al final.
6. Guarda el vault actualizado.

El array temporal de bytes en claro se sobrescribe en un bloque `finally`. Es una medida de limpieza limitada: no garantiza que se borren todas las copias sensibles, incluidas las instancias inmutables de `String` de Java.

**`findAll()`** comprueba que la sesión esté desbloqueada, carga el vault, descifra y reconstruye cada credencial, y devuelve una lista no modificable.

El repositorio no autentica por sí mismo la contraseña maestra. Depende de la clave disponible en ese momento a través de `VaultSession`.

</details>

<details>
<summary>🧠 Repositorio en memoria</summary>

`InMemoryCredentialRepository` implementa `CredentialRepository` mediante un `ArrayList` interno.

- `save()` añade una credencial no nula.
- `findAll()` devuelve una instantánea no modificable mediante `List.copyOf()`.
- Un repositorio vacío devuelve una lista vacía, no `null`.
- Se conserva el orden de inserción.
- La instantánea es superficial: la estructura de la lista es independiente, pero los objetos `Credential` individuales no se clonan.
- Los datos se pierden al terminar el proceso.
- La implementación no es segura para acceso concurrente.

</details>

---

## 🔒 Seguridad

El proyecto implementa actualmente cifrado autenticado de credenciales, derivación de claves basada en contraseña y gestión en memoria del estado de la sesión del vault.

<details>
<summary>🛡️ Cifrado AES-256-GCM</summary>

`CredentialEncryptor` utiliza cifrado autenticado para proporcionar confidencialidad y detectar modificaciones no autorizadas.

| Parámetro | Configuración actual |
|---|---|
| Transformación | `AES/GCM/NoPadding` |
| Clave | AES de 256 bits (32 bytes) |
| IV | 96 bits (12 bytes), generado con `SecureRandom` |
| Etiqueta de autenticación | 128 bits |
| Política de IV | Nuevo IV aleatorio en cada operación de cifrado |

Formato binario cifrado:

```text
[IV de 12 bytes][Texto cifrado + etiqueta de autenticación de 128 bits]
```

El IV se almacena junto al texto cifrado porque es necesario para descifrarlo. No es secreto.

</details>

<details>
<summary>🔑 Derivación de claves PBKDF2-HMAC-SHA-256</summary>

`MasterKeyDeriver` deriva una clave AES de 256 bits a partir de la contraseña maestra.

| Parámetro | Configuración actual |
|---|---|
| Algoritmo | `PBKDF2WithHmacSHA256` |
| Iteraciones | 600.000 |
| Salt | 16 bytes aleatorios |
| Clave derivada | 256 bits |

La implementación valida las entradas de contraseña y salt, limpia la copia interna de la contraseña mantenida por `PBEKeySpec` y sobrescribe el array temporal de bytes de la clave derivada después de crear la clave AES.

**Ciclo de vida del salt:**

- Generar un salt nuevo al crear un vault.
- Persistirlo junto al vault.
- Reutilizar ese mismo salt al derivar la clave para abrir el vault existente.

Las 600.000 iteraciones son la configuración actual del proyecto; todavía no se han evaluado mediante pruebas de rendimiento para establecerlas como configuración definitiva. El llamador sigue siendo responsable de limpiar el `char[]` original de la contraseña. Limpiar arrays temporales no garantiza que se hayan borrado todas las copias internas.

</details>

<details>
<summary>🔐 Estado de la sesión y verificación de contraseña</summary>

`VaultSession` gestiona los estados bloqueado y desbloqueado y proporciona acceso controlado a la clave maestra derivada.

Comportamiento implementado:

- Comienza bloqueada.
- Deriva una clave cuando se llama a `unlock()` con una contraseña y un salt.
- Rechaza una clave derivada nula.
- Proporciona la clave mediante `getMasterKey()` solo mientras está desbloqueada.
- Limpia su referencia a la clave y vuelve al estado bloqueado mediante `lock()`.
- Expone su estado mediante `isUnlocked()`.

Limitaciones de seguridad:

- La sesión todavía no verifica la contraseña proporcionada frente a los metadatos almacenados del vault.
- PBKDF2 deriva una clave; por sí solo no autentica una contraseña frente a un vault existente.
- `lock()` elimina la referencia de la sesión a la clave, pero no puede garantizar el borrado físico del material criptográfico de la memoria.
- La sesión no persiste la contraseña maestra ni la clave derivada.
- El llamador sigue siendo responsable de limpiar el array original de la contraseña.

El modelo `VaultMetadata` y el puerto `VaultMetadataStorage` ya existen, pero la generación del verificador, su comprobación y su integración en el flujo de desbloqueo siguen pendientes.

</details>

<details>
<summary>🖥️ Protección del almacenamiento multiplataforma</summary>

| Plataforma | Protección prevista |
|---|---|
| Windows | Permisos de archivos y listas de control de acceso (ACL). |
| Linux | Permisos POSIX de archivos y directorios cuando estén disponibles. |
| macOS | Permisos POSIX y mecanismos de seguridad propios de la plataforma. |
| Android | Almacenamiento privado de la aplicación y Android Keystore para material criptográfico protegido. |
| iOS | Almacenamiento privado de la aplicación y Keychain para material criptográfico protegido. |

Estas protecciones son objetivos arquitectónicos, no funcionalidades implementadas. La implementación Java actual todavía no configura estos mecanismos específicos. Los permisos del sistema operativo son una capa adicional, no un sustituto del cifrado.

</details>

---

## 🧪 Tests

El proyecto utiliza **JUnit 5** y sigue el patrón **Arrange–Act–Assert (AAA)**:

1. **Arrange** — preparar los datos y objetos de prueba.
2. **Act** — ejecutar el comportamiento.
3. **Assert** — comprobar el resultado esperado.

Los tests utilizan datos ficticios. Las dependencias falsas aíslan la lógica de aplicación y los directorios temporales aíslan las pruebas del sistema de archivos.

<details>
<summary>📊 Cobertura por clase de test</summary>

| Clase de test | Cobertura principal |
|---|---|
| `CredentialTest` | Creación de credenciales, metadatos generados, validación y notas opcionales |
| `CreateCredentialServiceTest` | Creación de credenciales, interacción con repositorio y entradas o dependencias no válidas |
| `CredentialEncryptorTest` | Cifrado, descifrado, generación de IV, validación de claves y fallos de autenticación |
| `MasterKeyDeriverTest` | Generación de salt, validación de contraseña y derivación de claves |
| `VaultSessionTest` | Estados bloqueado y desbloqueado, acceso a clave y fallos de derivación |
| `InMemoryCredentialRepositoryTest` | Guardado, recuperación, orden, resultados vacíos e instantáneas no modificables |
| `EncryptedCredentialDataTest` | Validación de identificador y copias defensivas |
| `VaultFileTest` | Versión de formato, validación de salt, copias defensivas y colección de credenciales |
| `CredentialDataTest` | Conversión de dominio, validación, procesamiento JSON y restauración |
| `VaultJsonMapperTest` | Serialización y deserialización JSON del vault y de las credenciales |
| `VaultFileStorageTest` | Guardado, sustitución, limpieza, carga, existencia, creación de vault vacío y gestión de errores |
| `EncryptedCredentialRepositoryTest` | Guardado y recuperación cifrados, actualizaciones por UUID, orden, limpieza de duplicados, rechazo con vault bloqueado y fallos de persistencia |
| `VaultServiceTest` | Validación de dependencias, creación de vault, rechazo de vault existente, validación de salt y fallos de almacenamiento |
| `VaultMetadataTest` | Validación de metadatos, longitudes exactas y copias defensivas |
| `VaultMetadataStorageTest` | Contrato del puerto probado con un fake en memoria: existencia, guardado, carga, sustitución y rechazo de valores nulos |

`VaultMetadataStorageTest` prueba la implementación falsa del contrato del puerto. Todavía no prueba un adaptador real de metadatos basado en archivos.

</details>

<details>
<summary>▶️ Ejecutar los tests</summary>

Ejecutar todos los tests:

```bash
mvn clean test
```

Ejecutar una clase de test concreta:

```bash
mvn -Dtest=CredentialTest test
mvn -Dtest=CredentialEncryptorTest test
mvn -Dtest=MasterKeyDeriverTest test
mvn -Dtest=VaultSessionTest test
mvn -Dtest=InMemoryCredentialRepositoryTest test
mvn -Dtest=CredentialDataTest test
mvn -Dtest=VaultJsonMapperTest test
mvn -Dtest=VaultFileStorageTest test
mvn -Dtest=EncryptedCredentialRepositoryTest test
mvn -Dtest=VaultServiceTest test
mvn -Dtest=VaultMetadataTest test
mvn -Dtest=VaultMetadataStorageTest test
```

Ejecutar un método de test concreto:

```bash
mvn -Dtest=VaultMetadataTest#shouldCreateVaultMetadataWithValidValues test
mvn -Dtest=VaultMetadataStorageTest#shouldReturnFalseWhenMetadataDoesNotExist test
```

</details>

<details>
<summary>⚙️ Compilar el proyecto</summary>

Compilar el código de producción sin ejecutar tests:

```bash
mvn compile
```

Compilar tanto el código de producción como el de tests sin ejecutarlos:

```bash
mvn test-compile
```

El proyecto utiliza Java 17.

</details>

---

## 📁 Estructura del proyecto

<details>
<summary>Desplegar el árbol de directorios</summary>

```text
password-manager/
├── src/
│   ├── main/
│   │   └── java/com/passwordmanager/
│   │       ├── Main.java
│   │       ├── domain/
│   │       │   ├── model/
│   │       │   │   ├── Credential.java
│   │       │   │   └── VaultMetadata.java
│   │       │   └── repository/
│   │       │       └── CredentialRepository.java
│   │       ├── application/
│   │       │   ├── port/
│   │       │   │   ├── SaltGenerator.java
│   │       │   │   ├── VaultStorage.java
│   │       │   │   └── VaultMetadataStorage.java
│   │       │   └── service/
│   │       │       ├── CreateCredentialService.java
│   │       │       └── VaultService.java
│   │       ├── infrastructure/
│   │       │   ├── persistence/
│   │       │   │   ├── CredentialData.java
│   │       │   │   ├── EncryptedCredentialData.java
│   │       │   │   ├── EncryptedCredentialRepository.java
│   │       │   │   ├── InMemoryCredentialRepository.java
│   │       │   │   ├── VaultFile.java
│   │       │   │   ├── VaultFileStorage.java
│   │       │   │   └── VaultJsonMapper.java
│   │       │   └── security/
│   │       │       ├── CredentialEncryptor.java
│   │       │       ├── MasterKeyDeriver.java
│   │       │       └── VaultSession.java
│   │       └── presentation/
│   │           └── console/
│   └── test/
│       └── java/com/passwordmanager/
│           ├── domain/model/
│           │   └── VaultMetadataTest.java
│           ├── application/
│           │   ├── port/
│           │   │   └── VaultMetadataStorageTest.java
│           │   └── service/
│           │       └── VaultServiceTest.java
│           └── infrastructure/
├── .gitignore
├── pom.xml
├── README.md
└── README.es.md
```

</details>

---

## 🛠️ Tecnologías

- **Java 17** — lenguaje principal de desarrollo.
- **Maven** — gestión de dependencias y construcción del proyecto.
- **Jackson Databind** — serialización y deserialización JSON.
- **Jackson Datatype JSR-310** — soporte para fechas y horas de Java.
- **JUnit 5** — tests unitarios y de integración.
- **Java Cryptography Architecture (JCA)** — APIs criptográficas de Java.
- **AES-256-GCM** — cifrado autenticado.
- **PBKDF2-HMAC-SHA-256** — derivación de claves basada en contraseña.
- **Git y GitHub** — control de versiones y alojamiento del repositorio.
- **IntelliJ IDEA** — entorno de desarrollo integrado.
- **Flutter y Dart** — interfaz gráfica planificada.

## 📚 Documentación

El código fuente incluye JavaDoc detallado en inglés: clases, métodos, parámetros, valores de retorno, excepciones y decisiones relevantes de implementación.

Generar la documentación de la API:

```bash
mvn clean javadoc:javadoc
```

## 🎯 Objetivos de aprendizaje

Este proyecto permite adquirir experiencia práctica en:

- Clean Architecture, principios SOLID y separación de responsabilidades.
- Diseño orientado a objetos, inyección de dependencias e inversión de dependencias.
- Puertos y adaptadores de aplicación.
- Tests unitarios y de integración mediante fakes.
- Programación segura y criptografía aplicada.
- Derivación de claves basada en contraseñas y cifrado autenticado.
- Serialización JSON, persistencia y copias defensivas.
- Operaciones de archivos con Java NIO, archivos temporales y estrategias de sustitución.
- Arquitectura multiplataforma y consideraciones de almacenamiento específicas de cada sistema.
- Flujos de trabajo con Git y GitHub.
- Desarrollo multiplataforma con Flutter y Dart.

---

## ⚠️ Aviso de seguridad

Este proyecto está en desarrollo activo y tiene fines educativos. El flujo completo de verificación de la contraseña maestra y desbloqueo del vault, así como las protecciones de almacenamiento específicas de cada plataforma, todavía no están implementados ni han sido revisados de forma independiente.

**No utilices esta aplicación para almacenar contraseñas reales, credenciales ni otra información sensible.**
