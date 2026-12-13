
# 🔐 Password Manager

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

Una aplicación multiplataforma para gestionar credenciales de forma segura. El proyecto comienza como una aplicación de consola desarrollada en Java y está diseñado para evolucionar hacia una aplicación gráfica multiplataforma utilizando Flutter y Dart.

El objetivo a largo plazo es proporcionar una experiencia de usuario coherente en plataformas de escritorio y dispositivos móviles, manteniendo la lógica de negocio, la seguridad y la persistencia independientes de la interfaz de usuario.

## 🚀 Funcionalidades

<details>
<summary>✅ Funcionalidades completadas (61)</summary>

- [x] Configuración inicial del proyecto Java con Maven.
- [x] Configuración del repositorio Git y GitHub.
- [x] Menú básico de consola.
- [x] Documentación JavaDoc.
- [x] Estructura del proyecto basada en Clean Architecture.
- [x] Entidad de dominio `Credential` con validaciones.
- [x] Generación automática de UUID y fecha de creación.
- [x] Campo opcional para notas.
- [x] Eliminación automática de espacios iniciales y finales en los campos de servicio y nombre de usuario.
- [x] Configuración de JUnit 5 y tests parametrizados.
- [x] Interfaz `CredentialRepository` con los métodos `save()` y `findAll()`.
- [x] Servicio de aplicación `CreateCredentialService`.
- [x] Inyección de dependencias mediante constructor.
- [x] Tests unitarios para `Credential` y `CreateCredentialService`.
- [x] Implementación de un repositorio falso para las pruebas.
- [x] Cifrado AES-256-GCM y descifrado autenticado.
- [x] Generación de IV aleatorio mediante `SecureRandom`.
- [x] Validación de claves AES-256.
- [x] Derivación de claves maestras mediante PBKDF2-HMAC-SHA-256.
- [x] Generación y validación de salt aleatorio.
- [x] Tests unitarios y de integración para los componentes de seguridad.
- [x] Implementación y tests de `InMemoryCredentialRepository`.
- [x] Dependencia Jackson Databind para el procesamiento JSON.
- [x] Dependencia Jackson Datatype JSR-310 para el soporte de fechas y horas de Java.
- [x] Record `EncryptedCredentialData` con validación y copia defensiva.
- [x] Record `VaultFile` con versión del formato, salt y credenciales cifradas.
- [x] Validación y copia defensiva de `VaultFile`.
- [x] Tests unitarios para `EncryptedCredentialData` y `VaultFile`.
- [x] Modelo de persistencia `CredentialData`.
- [x] Conversión de `Credential` a `CredentialData` mediante `fromCredential()`.
- [x] Conversión de `CredentialData` a `Credential` mediante `toCredential()`.
- [x] Constructor adicional de `Credential` para restaurar credenciales existentes conservando su UUID y fecha de creación originales.
- [x] Tests unitarios para `CredentialData`, incluyendo conversión, validación, serialización y deserialización JSON.
- [x] Test completo de restauración desde JSON hasta el objeto de dominio `Credential`.
- [x] Clase `VaultJsonMapper` con inyección de dependencias mediante constructor.
- [x] Serialización JSON de `VaultFile` mediante `toJson()`.
- [x] Validación de entradas nulas durante la serialización de la bóveda.
- [x] Gestión de errores de serialización mediante `IllegalStateException`.
- [x] Serialización automática en Base64 de datos binarios `byte[]` mediante Jackson.
- [x] Tests unitarios de serialización para `VaultJsonMapper`.
- [x] Deserialización JSON de `VaultFile` mediante `fromJson()`.
- [x] Validación de entradas JSON nulas y vacías durante la deserialización.
- [x] Gestión de errores de deserialización mediante `IllegalArgumentException`.
- [x] Validación de los datos de la bóveda durante la deserialización JSON.
- [x] Tests unitarios de deserialización para `VaultJsonMapper`.
- [x] Clase `VaultFileStorage` con inyección de dependencias mediante constructor.
- [x] Configuración de la ruta del archivo de destino mediante Java NIO `Path`.
- [x] Guardado del archivo JSON de la bóveda mediante `VaultFileStorage.save()`.
- [x] Creación automática de directorios padre inexistentes.
- [x] Creación de archivos temporales para realizar reemplazos más seguros del archivo de la bóveda.
- [x] Intento de reemplazo atómico del archivo, con alternativa de reemplazo normal cuando no se admiten movimientos atómicos.
- [x] Limpieza de archivos temporales después de operaciones de guardado correctas y fallidas.
- [x] Seis tests unitarios para `VaultFileStorage.save()`.
- [x] Carga del archivo JSON de la bóveda mediante `VaultFileStorage.load()`.
- [x] Cinco tests unitarios para `VaultFileStorage.load()`, que comprueban la carga correcta, archivos inexistentes, JSON inválido, bóvedas vacías y múltiples credenciales.
- [x] Clase `VaultSession` para gestionar los estados de bloqueo y desbloqueo de la bóveda y conservar la clave maestra derivada.
- [x] Tests unitarios de `VaultSession`, que comprueban la inicialización, el desbloqueo, el bloqueo, el acceso a la clave, los errores de derivación, las claves derivadas nulas y la coherencia del estado.

</details>

<details>
<summary>📋 Funcionalidades planificadas (6)</summary>

- [ ] Integrar la carga de la bóveda y la persistencia cifrada mediante `JsonCredentialRepository`.
- [ ] Integrar la verificación de la contraseña maestra y el desbloqueo con los datos persistidos de la bóveda.
- [ ] Desarrollar un generador seguro de contraseñas.
- [ ] Implementar la búsqueda y el filtrado de credenciales.
- [ ] Desarrollar una interfaz gráfica multiplataforma utilizando Flutter y Dart.
- [ ] Incorporar nuevas funcionalidades de seguridad y gestión de credenciales.

</details>

## 🏗️ Arquitectura del proyecto

El proyecto sigue los principios de **Clean Architecture**, separando las responsabilidades en cuatro capas:

| Capa | Responsabilidad |
|---|---|
| Domain | Entidades, reglas de negocio e interfaces de repositorio. |
| Application | Casos de uso y lógica de aplicación. |
| Infrastructure | Implementaciones técnicas, cifrado y persistencia. |
| Presentation | Interacción con el usuario e interfaces gráficas o de consola. |

Las dependencias apuntan hacia el interior: la capa de dominio no depende de los detalles de infraestructura ni de presentación.

La arquitectura está diseñada para mantener las reglas de negocio independientes del sistema operativo y de la interfaz de usuario.

### Estrategia de arquitectura multiplataforma

El objetivo a largo plazo es ofrecer soporte para las siguientes plataformas:

- Windows.
- Linux.
- macOS.
- Android.
- iOS.

**Flutter y Dart están previstos para desarrollar la interfaz gráfica tanto en plataformas de escritorio como en dispositivos móviles.**

La intención es mantener una interfaz compartida y una experiencia de aplicación coherente en todas estas plataformas, en lugar de desarrollar interfaces independientes para escritorio y dispositivos móviles.

La implementación actual está desarrollada en Java. La integración entre el núcleo de la aplicación Java y la futura interfaz Flutter, especialmente en plataformas móviles, sigue siendo una decisión arquitectónica pendiente.

**Principios arquitectónicos importantes:**

- Las reglas de negocio deben permanecer independientes de las API específicas de cada sistema operativo.
- La capa de dominio no debe depender de Flutter, Dart ni de mecanismos de almacenamiento específicos de una plataforma.
- Los componentes de infraestructura deben aislar los detalles técnicos, como el acceso a archivos y los permisos de almacenamiento.
- Las funcionalidades específicas de cada plataforma deben introducirse mediante abstracciones adecuadas cuando sea necesario.
- Los mismos principios de seguridad deben aplicarse en todas las plataformas compatibles.
- La interfaz gráfica no debe contener lógica de negocio ni lógica criptográfica que corresponda al núcleo de la aplicación.

El objetivo es evitar construir una solución que funcione únicamente en un sistema operativo y que posteriormente requiera modificaciones importantes para admitir otras plataformas.

## 💾 Estrategia de persistencia

La persistencia se está desarrollando de forma incremental. Las implementaciones actuales establecen el contrato del repositorio, las estructuras de datos necesarias para el almacenamiento cifrado, la conversión JSON y las operaciones sobre el sistema de archivos local.

### Repositorio en memoria

`InMemoryCredentialRepository` implementa `CredentialRepository` utilizando un `ArrayList` interno.

<details>
<summary>📦 Características del repositorio en memoria</summary>

- `save()` añade una credencial no nula a la colección.
- `findAll()` devuelve una instantánea no modificable mediante `List.copyOf()`.
- Un repositorio vacío devuelve una lista vacía, nunca `null`.
- Se conserva el orden de inserción.
- El repositorio no proporciona almacenamiento permanente.
- Los datos se pierden cuando termina la ejecución de la aplicación.
- No es seguro para uso concurrente (*thread-safe*).

</details>

### Funcionamiento del método `save()`

<details>
<summary>➕ Mostrar el flujo de save() en memoria</summary>

1. `CreateCredentialService` crea una `Credential` de dominio.
2. El servicio llama a `save()` mediante la interfaz `CredentialRepository`.
3. `InMemoryCredentialRepository` rechaza una credencial nula.
4. La credencial se añade a su `ArrayList` interno.
5. La credencial permanece disponible a través de esa instancia del repositorio mientras la aplicación está en ejecución.

**Importante:** esta implementación almacena los objetos únicamente en memoria. No los cifra ni los escribe en un archivo permanente.

</details>

### Funcionamiento del método `findAll()`

<details>
<summary>📥 Mostrar el flujo de findAll()</summary>

1. Un componente solicita todas las credenciales almacenadas mediante `CredentialRepository.findAll()`.
2. El repositorio consulta su colección interna.
3. `List.copyOf()` crea una instantánea no modificable.
4. El método devuelve esa instantánea, que permite recorrer sus elementos.
5. Los cambios posteriores en el repositorio no modifican la lista que se devolvió anteriormente.

Si no existen credenciales, se devuelve una lista vacía.

**Importante:** se trata de una copia superficial. La estructura de la lista es independiente y no modificable, pero los objetos `Credential` individuales no se clonan.

</details>

### Concepto de bóveda

Una **bóveda** (*vault*) es un contenedor lógico que organiza la información necesaria para gestionar de forma segura una colección de credenciales.

La estructura de la bóveda contiene:

- `formatVersion`: identifica la versión del formato de almacenamiento.
- `salt`: el salt criptográfico utilizado para derivar la clave maestra.
- `credentials`: una colección de registros de credenciales cifradas.

La bóveda nunca debe almacenar la contraseña maestra ni la clave de cifrado derivada.

<details>
<summary>🗄️ Flujo previsto de la bóveda</summary>

1. **Creación:** generar un salt aleatorio de 16 bytes para la nueva bóveda.
2. **Contraseña maestra:** el usuario proporciona la contraseña que protege la bóveda.
3. **Derivación de clave:** `MasterKeyDeriver` deriva una clave AES-256 utilizando PBKDF2-HMAC-SHA-256 y el salt de la bóveda.
4. **Cifrado:** `CredentialEncryptor` cifra la información de las credenciales.
5. **Almacenamiento:** la bóveda contiene el salt y los registros de credenciales cifradas.
6. **Desbloqueo:** la aplicación lee el salt existente y vuelve a derivar la clave a partir de la contraseña maestra proporcionada.
7. **Descifrado:** la clave derivada se utiliza para descifrar las credenciales almacenadas.

Debe reutilizarse el mismo salt al desbloquear una bóveda existente. Generar un salt nuevo produciría una clave derivada diferente.

</details>

### Modelo de almacenamiento de credenciales cifradas

`EncryptedCredentialData` es un record de Java que representa una credencial cifrada.

<details>
<summary>🔐 Características de EncryptedCredentialData</summary>

- Almacena el UUID original de la credencial.
- Almacena los datos cifrados mediante un `byte[]`.
- Los datos cifrados incluyen el IV necesario para el descifrado.
- Rechaza identificadores nulos y datos cifrados nulos.
- Copia el array cifrado durante la construcción.
- Devuelve una copia defensiva mediante `encryptedData()`.
- No realiza el cifrado por sí mismo; esa responsabilidad corresponde a `CredentialEncryptor`.

</details>

### Modelo de datos del archivo de la bóveda

`VaultFile` representa la estructura completa de la bóveda y está diseñado para ser el modelo de datos raíz de la persistencia JSON.

<details>
<summary>🗄️ Características de VaultFile</summary>

- Almacena una versión de formato positiva.
- Almacena un salt criptográfico de 16 bytes.
- Almacena una lista de registros `EncryptedCredentialData`.
- Rechaza salts nulos, longitudes de salt incorrectas, listas nulas y elementos nulos.
- Copia el salt durante la construcción y mediante el método `salt()`.
- Utiliza `List.copyOf()` para proteger la colección de credenciales.
- Permite una lista de credenciales vacía para una bóveda nueva.
- No realiza operaciones JSON ni operaciones sobre archivos directamente.

</details>

### Modelo de persistencia de credenciales

`CredentialData` es una representación intermedia entre el modelo de dominio `Credential` y el proceso de serialización JSON de Jackson.

Contiene los mismos seis campos que `Credential`: UUID, servicio, nombre de usuario, contraseña, notas y fecha de creación.

Sus dos métodos de conversión tienen responsabilidades complementarias:

- `fromCredential()`: copia la información de una credencial de dominio a un objeto `CredentialData`.
- `toCredential()`: reconstruye una credencial de dominio a partir de la representación de persistencia.

La credencial reconstruida utiliza el constructor adicional de `Credential`, conservando su UUID y fecha de creación originales en lugar de generar valores nuevos.

**Nota de seguridad:** `CredentialData` contiene información sensible en texto legible. Está destinado al procesamiento temporal en memoria antes del cifrado o después del descifrado. Nunca debe escribirse directamente en el archivo de la bóveda.

### Conversión JSON de la bóveda

`VaultJsonMapper` se encarga de convertir los objetos de datos de la bóveda a JSON y reconstruirlos a partir de JSON.

La clase recibe un `ObjectMapper` de Jackson mediante inyección de dependencias por constructor. Esto mantiene la configuración JSON fuera del mapper y facilita las pruebas del componente.

<details>
<summary>📝 Funcionalidades actuales de VaultJsonMapper</summary>

**Implementado:**

- `toJson(VaultFile)`: convierte un `VaultFile` válido en una cadena JSON.
- Rechaza objetos de bóveda nulos mediante `IllegalArgumentException`.
- Convierte los errores de serialización de Jackson en `IllegalStateException`.
- Utiliza la representación Base64 predeterminada de Jackson para los campos `byte[]` de Java.
- `fromJson(String)`: reconstruye un `VaultFile` a partir de una cadena JSON.
- Rechaza entradas JSON nulas o vacías mediante `IllegalArgumentException`.
- Convierte los errores de deserialización de Jackson en `IllegalArgumentException`, conservando la excepción original como causa.
- Depende de las validaciones de `VaultFile` para rechazar versiones de formato incorrectas, longitudes de salt inválidas y colecciones de credenciales no válidas.

**Tests implementados:**

- Serialización correcta de una bóveda válida.
- Rechazo de una bóveda nula.
- Comprobación de la codificación Base64 de los datos binarios.
- Deserialización correcta de una bóveda válida.
- Rechazo de una entrada JSON nula.
- Rechazo de una entrada JSON vacía.
- Rechazo de JSON malformado.
- Rechazo de versiones de formato de bóveda no válidas.
- Rechazo de longitudes de salt incorrectas.
- Rechazo de elementos de credenciales nulos.

</details>

### Persistencia en archivos JSON locales

La persistencia basada en archivos se implementa en un componente independiente para mantener separadas la conversión JSON y las operaciones sobre el sistema de archivos.

Se utilizan Jackson Databind y Jackson Datatype JSR-310 para el procesamiento JSON y el soporte de fechas y horas de Java.

#### VaultFileStorage

`VaultFileStorage` es responsable de guardar y cargar la representación cifrada de la bóveda desde un archivo JSON local.

Recibe dos dependencias mediante su constructor:

- `Path`: representa la ubicación del archivo de destino.
- `VaultJsonMapper`: convierte entre el objeto `VaultFile` y JSON.

<details>
<summary>💾 Funcionalidades actuales de VaultFileStorage</summary>

**Implementado:**

- Inyección de dependencias por constructor para el `Path` de destino y `VaultJsonMapper`.
- Validación de que ambas dependencias del constructor no sean nulas.
- `save(VaultFile)`: serializa y guarda el JSON de la bóveda en el destino configurado.
- Rechaza un `VaultFile` nulo mediante `IllegalArgumentException`.
- Crea automáticamente los directorios padre inexistentes mediante `Files.createDirectories()`.
- Crea un archivo temporal en el directorio de destino antes de reemplazar el archivo de la bóveda.
- Escribe el JSON serializado en el archivo temporal.
- Intenta reemplazar el destino mediante `StandardCopyOption.ATOMIC_MOVE` y `StandardCopyOption.REPLACE_EXISTING`.
- Utiliza una operación de reemplazo normal como alternativa cuando los movimientos atómicos no están disponibles.
- Intenta eliminar el archivo temporal dentro de un bloque `finally`, tanto si el guardado tiene éxito como si falla.
- `load()`: lee el archivo JSON desde la ruta configurada mediante `Files.readString()`.
- Convierte el contenido JSON en un `VaultFile` mediante `VaultJsonMapper.fromJson()`.
- Comunica los errores del sistema de archivos mediante `IOException`.
- El mapper JSON rechaza los contenidos JSON no válidos mediante `IllegalArgumentException`.

**Tests implementados:**

- `shouldSaveVaultFileToDisk`: comprueba que el archivo JSON se crea y contiene el contenido esperado.
- `shouldRejectNullVaultFileWhenSaving`: comprueba la validación de entradas nulas y confirma que no se crea ningún archivo de destino.
- `shouldCreateVaultFileWhenParentDirectoryDoesNotExist`: comprueba la creación automática de directorios padre inexistentes.
- `shouldReplaceExistingVaultFileWhenSavingNewVault`: comprueba que una nueva bóveda reemplaza el contenido del archivo anterior.
- `shouldDeleteTemporaryFileWhenSavingFails`: comprueba que los archivos temporales se eliminan después de un fallo durante el guardado.
- `shouldNotLeaveTemporaryFilesAfterSuccessfulSave`: comprueba que no quedan archivos temporales después de un guardado correcto.
- `shouldLoadVaultFileFromDisk`: comprueba que una bóveda guardada puede cargarse y reconstruirse.
- `shouldThrowIOExceptionWhenLoadingNonExistentVaultFile`: comprueba el comportamiento cuando el archivo de destino no existe.
- `shouldThrowIllegalArgumentExceptionWhenLoadingInvalidJson`: comprueba que se rechaza el JSON no válido.
- `shouldLoadVaultFileWithEmptyCredentials`: comprueba que puede cargarse una bóveda con una lista de credenciales vacía.
- `shouldLoadVaultFileWithMultipleCredentials`: comprueba que puede cargarse una bóveda que contiene varios registros de credenciales cifradas.

</details>

### Almacenamiento y seguridad multiplataforma

La arquitectura de almacenamiento debe tener en cuenta las diferencias entre los sistemas operativos de escritorio y móviles.

La implementación actual de `VaultFileStorage` recibe el destino mediante un `Path` de Java NIO. Esto permite configurar la ubicación del archivo y evita establecer una ruta fija específica de un sistema operativo.

Sin embargo, los permisos del sistema de archivos y los mecanismos de almacenamiento seguro varían entre plataformas.

**Consideraciones previstas para cada plataforma:**

| Plataforma | Protección de almacenamiento prevista |
|---|---|
| Windows | Permisos de archivos de Windows y listas de control de acceso (ACL). |
| Linux | Permisos POSIX de archivos y directorios cuando estén disponibles. |
| macOS | Permisos POSIX y mecanismos de seguridad específicos de la plataforma. |
| Android | Almacenamiento privado de la aplicación y Android Keystore para proteger material criptográfico. |
| iOS | Almacenamiento privado de la aplicación y Keychain para proteger material criptográfico. |

**Decisiones arquitectónicas:**

1. `VaultFileStorage` debe permanecer independiente de las API de seguridad específicas de cada plataforma.
2. En el futuro podrá introducirse una abstracción para gestionar la protección del almacenamiento por separado de la lectura y escritura de archivos.
3. Las implementaciones específicas de cada plataforma deben aislarse en la capa de infraestructura.
4. La aplicación debe utilizar almacenamiento privado siempre que la plataforma lo proporcione.
5. Los permisos del sistema operativo constituyen una capa de seguridad adicional, no un sustituto del cifrado.
6. AES-256-GCM sigue siendo responsable de proteger la confidencialidad y la integridad de los datos de credenciales cifradas.

**Estado actual de implementación:**

Estas protecciones de almacenamiento específicas de cada plataforma son objetivos arquitectónicos, no funcionalidades implementadas. El componente actual de almacenamiento Java todavía no configura permisos POSIX, ACL de Windows, Android Keystore ni iOS Keychain.

La integración entre el núcleo Java de la aplicación y Flutter, especialmente en plataformas móviles, también debe evaluarse antes de seleccionar las implementaciones definitivas de almacenamiento específicas de cada plataforma.

**Pendiente de implementar:**

- `JsonCredentialRepository`: implementar el contrato `CredentialRepository` utilizando persistencia JSON local cifrada.
- Integrar la carga y el guardado de la bóveda con el repositorio de credenciales.
- Introducir protección del almacenamiento adaptada a cada plataforma cuando se diseñe la integración multiplataforma.

#### Estructura JSON prevista

La estructura JSON prevista es:

```json
{
  "formatVersion": 1,
  "salt": "BASE64_ENCODED_SALT",
  "credentials": [
    {
      "id": "CREDENTIAL_UUID",
      "encryptedData": "BASE64_ENCODED_ENCRYPTED_DATA"
    }
  ]
}
```

El servicio, nombre de usuario, contraseña, notas y fecha de creación de cada credencial se serializarán en una representación temporal, se convertirán a bytes y se cifrarán antes de almacenarse.

El formato binario cifrado es:

```text
[12-byte IV][Ciphertext + 128-bit Authentication Tag]
```

Base64 permite representar datos binarios de forma segura dentro de JSON. No proporciona cifrado; la confidencialidad la proporciona AES-256-GCM.

**Estado actual:** los modelos de datos, las operaciones de conversión de credenciales, `VaultJsonMapper.toJson()`, `VaultJsonMapper.fromJson()`, los métodos `VaultFileStorage.save()` y `VaultFileStorage.load()`, y el componente de gestión de estado `VaultSession` están implementados y probados. La integración con un repositorio de credenciales persistente y el flujo completo de autenticación siguen pendientes.

## 🔒 Seguridad y cifrado

El proyecto implementa tres componentes de seguridad complementarios.

<details>
<summary>🔐 Cifrado AES-256-GCM</summary>

`CredentialEncryptor` utiliza cifrado autenticado para proporcionar confidencialidad y detectar modificaciones no autorizadas.

- AES-256 con una clave de 32 bytes.
- Transformación `AES/GCM/NoPadding`.
- IV aleatorio de 96 bits (12 bytes) generado mediante `SecureRandom`.
- Etiqueta de autenticación de 128 bits.
- Un IV nuevo para cada operación de cifrado.
- Rechaza claves que no sean AES-256.
- Detecta datos cifrados modificados y claves incorrectas.

Formato de los datos cifrados:

```text
[12-byte IV][Ciphertext + 128-bit Authentication Tag]
```

</details>

<details>
<summary>🔑 Derivación de claves PBKDF2-HMAC-SHA-256</summary>

`MasterKeyDeriver` deriva una clave AES de 256 bits a partir de una contraseña maestra.

- Utiliza `PBKDF2WithHmacSHA256`.
- Utiliza 600.000 iteraciones.
- Genera salts aleatorios de 16 bytes.
- Rechaza contraseñas nulas, vacías y compuestas únicamente por espacios en blanco.
- Valida que los salts tengan exactamente 16 bytes.
- Utiliza `PBEKeySpec`, `SecretKeyFactory` y `SecretKeySpec`.
- Limpia la copia interna de la contraseña mantenida por `PBEKeySpec`.
- Sobrescribe el array temporal de bytes de la clave derivada después de crear la clave AES.

**Gestión del salt:** generar un salt nuevo al crear una bóveda y reutilizar el salt almacenado al desbloquear esa misma bóveda.

**Nota sobre la configuración:** 600.000 iteraciones es la configuración actual del proyecto. Todavía no se ha evaluado su rendimiento para establecerla como configuración definitiva.

**Datos sensibles:** el código que proporciona la contraseña maestra sigue siendo responsable de limpiar el `char[]` original cuando ya no lo necesite. La limpieza de arrays temporales no garantiza que todas las copias internas hayan sido eliminadas.

</details>

<details>
<summary>🔐 VaultSession</summary>

`VaultSession` gestiona el estado de seguridad actual de la bóveda y proporciona acceso controlado a la clave maestra derivada.

**Funcionalidades implementadas:**

- Recibe una dependencia `MasterKeyDeriver` mediante inyección por constructor.
- Comienza en estado bloqueado.
- Deriva la clave maestra de cifrado cuando se llama a `unlock()`.
- Utiliza el salt existente de la bóveda para derivar la clave.
- Rechaza una clave derivada nula.
- Conserva la clave derivada mientras la bóveda permanece desbloqueada.
- Proporciona acceso a la clave maestra mediante `getMasterKey()`.
- Impide acceder a la clave maestra cuando la bóveda está bloqueada.
- Elimina la referencia a la clave maestra y vuelve al estado bloqueado mediante `lock()`.
- Permite consultar el estado actual mediante `isUnlocked()`.

**Consideraciones de seguridad:**

- La contraseña maestra se recibe como un `char[]`.
- Los arrays originales de contraseña y salt no son modificados por `VaultSession`.
- El código que proporciona la contraseña sigue siendo responsable de limpiar el array original cuando ya no lo necesite.
- Establecer la referencia de la clave maestra a `null` no garantiza que el material de la clave haya sido eliminado físicamente de la memoria.
- La sesión no persiste ni la contraseña maestra ni la clave derivada.

**Alcance actual:**

`VaultSession` gestiona el estado de desbloqueo en memoria y la clave derivada. La integración con la carga de la bóveda persistida, el descifrado de credenciales y la verificación efectiva de la contraseña maestra siguen pendientes dentro del flujo general de la aplicación.

</details>

## 🧪 Tests

El proyecto utiliza **JUnit 5** y sigue el patrón **Arrange-Act-Assert (AAA)**:

1. **Arrange:** preparar los datos y objetos necesarios para la prueba.
2. **Act:** ejecutar el comportamiento que se desea comprobar.
3. **Assert:** verificar que el resultado es el esperado.

<details>
<summary>🧪 CredentialTest y CreateCredentialServiceTest</summary>

- Creación válida de credenciales y generación automática de metadatos.
- Validación de campos obligatorios y notas opcionales.
- Creación de credenciales e interacción con el repositorio.
- Rechazo de entradas no válidas y repositorios nulos.

</details>

<details>
<summary>🧪 CredentialEncryptorTest</summary>

- Cifrado y descifrado correctos.
- Generación de IV aleatorio.
- Rechazo de entradas nulas y claves no válidas.
- Rechazo de claves AES-128 y AES-192.
- Detección de datos cifrados modificados y claves incorrectas.

</details>

<details>
<summary>🧪 MasterKeyDeriverTest</summary>

- Generación y validación del salt.
- Validación de contraseñas.
- Longitud de clave y derivación determinista.
- Comprobación de que diferentes salts producen claves derivadas diferentes.
- Integración con `CredentialEncryptor`.
- Conservación del array de contraseña original proporcionado por el código que realiza la llamada.

</details>

<details>
<summary>🧪 VaultSessionTest</summary>

La clase `VaultSessionTest` contiene **13 tests** que comprueban la gestión del estado de la sesión de la bóveda y el tratamiento de la clave maestra.

**Inicialización y validación de dependencias:**

- Comprueba que una sesión nueva comienza bloqueada.
- Comprueba que se rechaza una dependencia `MasterKeyDeriver` nula.

**Desbloqueo y acceso a la clave maestra:**

- Comprueba que el desbloqueo almacena la clave maestra derivada.
- Comprueba que la contraseña maestra y el salt proporcionados se transmiten a `MasterKeyDeriver`.
- Comprueba que se rechaza el acceso a la clave maestra cuando la bóveda está bloqueada.
- Comprueba que la bóveda puede volver a desbloquearse después de haber sido bloqueada.

**Comportamiento del bloqueo:**

- Comprueba que bloquear la bóveda impide seguir accediendo a la clave maestra.
- Comprueba que bloquear una bóveda que ya está bloqueada mantiene ese estado.

**Gestión de errores y coherencia del estado:**

- Comprueba que la bóveda permanece bloqueada cuando falla la derivación de la clave.
- Comprueba que una clave maestra existente se conserva cuando falla un intento posterior de desbloqueo.
- Comprueba que la bóveda permanece bloqueada cuando la derivación devuelve una clave nula.
- Comprueba que las operaciones repetidas de bloqueo y desbloqueo mantienen un estado coherente.

**Conservación de los datos de entrada:**

- Comprueba que los arrays originales de contraseña maestra y salt no se modifican durante el desbloqueo.

</details>

<details>
<summary>🧪 InMemoryCredentialRepositoryTest</summary>

- Comportamiento del repositorio vacío.
- Almacenamiento de una o varias credenciales.
- Conservación del orden de inserción.
- Rechazo de credenciales nulas.
- Instantáneas no modificables y estructura de lista independiente.

</details>

<details>
<summary>🧪 EncryptedCredentialDataTest y VaultFileTest</summary>

- Validación de identificadores, datos cifrados, versiones de formato y salts.
- Copia defensiva de arrays de bytes mutables.
- Colección de credenciales no modificable.
- Compatibilidad con una bóveda vacía.

</details>

<details>
<summary>🧪 CredentialDataTest</summary>

La clase `CredentialDataTest` comprueba las conversiones, las validaciones y el procesamiento JSON.

**Tests de conversión:**

- Copia los seis campos al convertir de `Credential` a `CredentialData`.
- Restaura los seis campos al convertir de `CredentialData` a `Credential`.
- Rechaza una `Credential` nula durante `fromCredential()`.

**Tests de validación:**

- Rechaza un UUID nulo al convertir a una credencial de dominio.
- Rechaza una fecha de creación nula.
- Rechaza valores de servicio nulos o vacíos.
- Rechaza nombres de usuario nulos o vacíos.
- Rechaza contraseñas nulas o vacías.

**Tests de procesamiento JSON:**

- Serializa `CredentialData` en JSON.
- Deserializa JSON en `CredentialData`.
- Restaura una `Credential` de dominio desde JSON conservando sus seis campos.

Jackson está configurado con `JavaTimeModule` para proporcionar soporte a `LocalDateTime`. La opción de serialización `WRITE_DATES_AS_TIMESTAMPS` está desactivada para utilizar la representación de fecha y hora como cadena ISO-8601.

</details>

<details>
<summary>🧪 VaultJsonMapperTest</summary>

La clase `VaultJsonMapperTest` contiene **10 tests** que comprueban la serialización y deserialización JSON.

**Tests de serialización:**

- Serializa correctamente un `VaultFile` válido en JSON.
- Rechaza una bóveda nula.
- Comprueba que Jackson representa los datos binarios `byte[]` mediante codificación Base64.

**Tests de deserialización:**

- Deserializa correctamente una cadena JSON válida en un `VaultFile`.
- Rechaza una entrada JSON nula.
- Rechaza una entrada JSON vacía.
- Rechaza JSON malformado.
- Rechaza versiones de formato de bóveda no válidas.
- Rechaza longitudes de salt incorrectas.
- Rechaza elementos de credenciales nulos.

</details>

<details>
<summary>🧪 VaultFileStorageTest</summary>

La clase `VaultFileStorageTest` contiene actualmente **11 tests** que comprueban las operaciones `save()` y `load()`.

**Tests de guardado:**

- Comprueba que se crea un archivo JSON de la bóveda y que contiene el contenido serializado esperado.
- Comprueba que se rechaza una bóveda nula.
- Comprueba que los directorios padre inexistentes se crean automáticamente.
- Comprueba que un archivo de bóveda existente se reemplaza por el nuevo contenido.
- Comprueba que los archivos temporales se limpian cuando falla el guardado.
- Comprueba que no quedan archivos temporales después de un guardado correcto.

**Tests de carga:**

- Comprueba que un archivo de bóveda se lee y reconstruye correctamente.
- Comprueba que cargar un archivo inexistente lanza `IOException`.
- Comprueba que se rechaza JSON no válido.
- Comprueba que puede cargarse una bóveda con una lista de credenciales vacía.
- Comprueba que puede cargarse una bóveda que contiene varios registros de credenciales cifradas.

Los tests utilizan la anotación `@TempDir` de JUnit 5 para aislar las operaciones del sistema de archivos dentro de directorios temporales.

</details>

### Ejecución de los tests

Ejecutar todos los tests:

```bash
mvn clean test
```

Ejecutar una clase de tests específica:

```bash
mvn -Dtest=CredentialTest test
mvn -Dtest=CreateCredentialServiceTest test
mvn -Dtest=CredentialEncryptorTest test
mvn -Dtest=MasterKeyDeriverTest test
mvn -Dtest=VaultSessionTest test
mvn -Dtest=InMemoryCredentialRepositoryTest test
mvn -Dtest=EncryptedCredentialDataTest test
mvn -Dtest=VaultFileTest test
mvn -Dtest=CredentialDataTest test
mvn -Dtest=VaultJsonMapperTest test
mvn -Dtest=VaultFileStorageTest test
```

Ejecutar un test específico de `VaultSession`:

```bash
mvn -Dtest=VaultSessionTest#shouldRemainLockedWhenKeyDerivationReturnsNull test
```

Ejecutar un test específico de `VaultFileStorage`:

```bash
mvn -Dtest=VaultFileStorageTest#shouldLoadVaultFileFromDisk test
```

### Compilación del proyecto

```bash
mvn clean compile
```

El proyecto utiliza Java 17.

## 📁 Estructura del proyecto

<details>
<summary>📂 Mostrar estructura de directorios</summary>

```text
password-manager/
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/passwordmanager/
│   │           ├── Main.java
│   │           ├── domain/
│   │           │   ├── model/
│   │           │   │   └── Credential.java
│   │           │   └── repository/
│   │           │       └── CredentialRepository.java
│   │           ├── application/
│   │           │   └── service/
│   │           │       └── CreateCredentialService.java
│   │           ├── infrastructure/
│   │           │   ├── persistence/
│   │           │   │   ├── CredentialData.java
│   │           │   │   ├── EncryptedCredentialData.java
│   │           │   │   ├── InMemoryCredentialRepository.java
│   │           │   │   ├── VaultFile.java
│   │           │   │   ├── VaultJsonMapper.java
│   │           │   │   └── VaultFileStorage.java
│   │           │   └── security/
│   │           │       ├── CredentialEncryptor.java
│   │           │       ├── MasterKeyDeriver.java
│   │           │       └── VaultSession.java
│   │           └── presentation/
│   │               └── console/
│   └── test/
│       └── java/
│           └── com/passwordmanager/
│               ├── domain/model/
│               │   └── CredentialTest.java
│               ├── application/service/
│               │   └── CreateCredentialServiceTest.java
│               └── infrastructure/
│                   ├── persistence/
│                   │   ├── CredentialDataTest.java
│                   │   ├── EncryptedCredentialDataTest.java
│                   │   ├── InMemoryCredentialRepositoryTest.java
│                   │   ├── VaultFileTest.java
│                   │   ├── VaultJsonMapperTest.java
│                   │   └── VaultFileStorageTest.java
│                   └── security/
│                       ├── CredentialEncryptorTest.java
│                       ├── MasterKeyDeriverTest.java
│                       └── VaultSessionTest.java
│
├── .gitignore
├── pom.xml
├── README.md
└── README.es.md
```

</details>

## 🛠️ Tecnologías

<details>
<summary>🧰 Tecnologías y herramientas utilizadas</summary>

- **Java 17:** lenguaje principal de desarrollo.
- **Maven:** gestión de dependencias y construcción del proyecto.
- **Jackson Databind:** serialización y deserialización JSON.
- **Jackson Datatype JSR-310:** soporte de Jackson para los tipos de la API de fechas y horas de Java, incluyendo `LocalDateTime`.
- **JUnit 5:** framework de pruebas unitarias.
- **Java Cryptography Architecture (JCA):** API criptográfica de Java.
- **PBKDF2-HMAC-SHA-256:** derivación de claves basada en contraseñas.
- **AES-256-GCM:** cifrado autenticado.
- **Git y GitHub:** control de versiones y alojamiento del repositorio.
- **IntelliJ IDEA:** entorno de desarrollo integrado.
- **Flutter y Dart:** interfaz gráfica multiplataforma prevista para escritorio y dispositivos móviles.

</details>

## 📚 Documentación

El código fuente incluye documentación JavaDoc detallada en inglés, que cubre clases, métodos, parámetros, valores de retorno, excepciones y decisiones de implementación relevantes.

Los miembros privados también se incluyen en la documentación JavaDoc generada.

Generar la documentación mediante:

```bash
mvn clean javadoc:javadoc
```

Ubicación del resultado:

```text
target/reports/apidocs/index.html
```

## 🎯 Objetivos de aprendizaje

<details>
<summary>📖 Conceptos y habilidades desarrollados</summary>

- Arquitectura de software y separación de responsabilidades.
- Principios SOLID y diseño orientado a objetos.
- Inyección de dependencias mediante constructor.
- Tests unitarios y parametrizados.
- Programación segura y criptografía aplicada.
- Derivación de claves basada en contraseñas.
- Serialización y deserialización JSON.
- Persistencia de datos y copias defensivas.
- Operaciones del sistema de archivos mediante Java NIO.
- Gestión de archivos temporales y operaciones de movimiento atómico.
- Arquitectura multiplataforma y consideraciones de almacenamiento específicas de cada plataforma.
- Flujos de trabajo con Git y GitHub.
- Desarrollo multiplataforma con Flutter y Dart.

</details>

## ⚠️ Aviso de seguridad

Este proyecto tiene fines educativos. No debe utilizarse para almacenar contraseñas reales ni información sensible hasta que se hayan implementado, probado y revisado todas las medidas de seguridad necesarias.

---

**Estado del proyecto:** En desarrollo 🚧
