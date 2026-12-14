# 🔐 Gestor de contraseñas

[🇬🇧 English](README.md) · [🇪🇸 Español](README.es.md)

Gestor de contraseñas multiplataforma actualmente en desarrollo como una **aplicación de consola con Java 17**. El objetivo a largo plazo es evolucionar el proyecto hacia una aplicación de escritorio y móvil con una interfaz gráfica compartida desarrollada con Flutter y Dart.

El proyecto se centra en la gestión segura de credenciales, la separación clara de responsabilidades y una arquitectura que pueda evolucionar sin vincular las reglas de negocio a una interfaz o sistema operativo concreto.

> 🚧 **Estado del proyecto: En desarrollo**
>
> Este es un proyecto educativo. El flujo completo de autenticación de la bóveda y las protecciones específicas de cada plataforma todavía no están implementados. **No debe utilizarse para almacenar contraseñas reales ni información sensible.**

---

## ✨ Resumen del proyecto

| Área | Estado actual |
|---|---|
| Arquitectura | Capas de Clean Architecture y puertos de aplicación |
| Gestión de credenciales | Modelo de dominio, servicio de creación e implementaciones de repositorios |
| Cifrado | AES-256-GCM |
| Derivación de claves | PBKDF2-HMAC-SHA-256 |
| Ciclo de vida de la bóveda | Creación de bóvedas vacías y gestión del estado de sesión |
| Metadatos de la bóveda | Modelo de dominio, puerto de aplicación y adaptador de almacenamiento JSON |
| Persistencia | Archivo JSON de la bóveda y repositorio de credenciales cifradas |
| Pruebas | Pruebas unitarias con JUnit 5, implementaciones falsas y directorios temporales |
| Interfaz gráfica | Planificada: Flutter y Dart |

<details>
<summary>✅ Funcionalidades implementadas</summary>

### Fundamentos del proyecto y dominio

- Proyecto Java 17 configurado con Maven.
- Configuración del repositorio Git y GitHub.
- Estructura del proyecto basada en Clean Architecture.
- Documentación JavaDoc detallada en inglés.
- Entidad de dominio `Credential` con validación de entradas, UUID generado automáticamente y fecha de creación.
- Campo de notas opcional y eliminación automática de espacios exteriores en los campos de servicio y nombre de usuario.
- Contrato `CredentialRepository` con los métodos `save()` y `findAll()`.
- `CreateCredentialService` con inyección de dependencias mediante constructor.

### Capa de aplicación y puertos

- Puerto `VaultStorage` para comprobar la existencia de la bóveda y solicitar la creación de una bóveda vacía.
- Puerto `SaltGenerator` para solicitar sales criptográficamente seguras.
- Puerto `VaultMetadataStorage` que define `exists()`, `save()` y `load()` para los metadatos de seguridad de la bóveda.
- `VaultService` para coordinar la creación de una bóveda vacía mediante los puertos de aplicación.
- Validación para evitar sobrescribir una bóveda existente.
- Validación de que las sales generadas no sean nulas y tengan exactamente 16 bytes.
- Copia defensiva de los datos de la sal antes de entregarlos al almacenamiento.
- Conversión de errores de almacenamiento `IOException` en `UncheckedIOException`, conservando la causa original.
- Implementaciones falsas de los puertos para realizar pruebas aisladas de la capa de aplicación.

### Metadatos de seguridad del dominio

- Record `VaultMetadata` que contiene una sal de 16 bytes y un valor de verificador de contraseña de 32 bytes.
- Validación de valores nulos y longitudes exactas de los arrays.
- Copias defensivas durante la construcción y al devolver cualquiera de los dos arrays.
- Pruebas unitarias para validaciones, copias defensivas e instancias de metadatos independientes.

**Importante:** Actualmente, `VaultMetadata` únicamente representa y valida los datos. La generación y verificación criptográfica del verificador de contraseña, así como su integración en los flujos de creación y desbloqueo de la bóveda, siguen pendientes.

### Seguridad

- Cifrado y descifrado autenticado AES-256-GCM mediante `CredentialEncryptor`.
- Generación de IV aleatorios de 12 bytes mediante `SecureRandom`.
- Validación del algoritmo y la longitud de las claves AES.
- Verificación de la etiqueta de autenticación durante el descifrado.
- Derivación de claves maestras mediante PBKDF2-HMAC-SHA-256.
- Claves de cifrado derivadas de 256 bits y generación de sales aleatorias de 16 bytes.
- Validación de las entradas de contraseña y sal.
- `VaultSession` para gestionar los estados bloqueado y desbloqueado y controlar el acceso a la clave derivada.
- `MasterKeyDeriver` implementa el puerto de aplicación `SaltGenerator`.

### Persistencia y gestión de datos

- `InMemoryCredentialRepository`.
- Integración de Jackson Databind y Jackson Datatype JSR-310.
- Modelo de persistencia `CredentialData` y conversión hacia y desde `Credential`.
- Restauración de credenciales conservando el UUID y la fecha de creación.
- Record `EncryptedCredentialData` con validación y copias defensivas.
- Record `VaultFile` que contiene la versión del formato, la sal y las credenciales cifradas.
- `VaultJsonMapper` para la serialización y deserialización JSON de la bóveda y las credenciales.
- Representación Base64 de datos binarios en JSON.
- `VaultFileStorage` para la persistencia local de archivos JSON; implementa `VaultStorage`.
- `VaultMetadataFileStorage` para la persistencia local de metadatos JSON; implementa `VaultMetadataStorage`.
- Creación automática de directorios padre que no existan.
- Escritura mediante archivos temporales y limpieza posterior, con intento de reemplazo atómico y alternativa de reemplazo normal.
- Carga y validación de archivos de bóveda.
- `EncryptedCredentialRepository` para guardar y recuperar credenciales cifradas.
- Actualizaciones basadas en UUID que conservan la posición de inserción y eliminan entradas duplicadas históricas.
- Adición de nuevas credenciales conservando el orden de inserción.
- Limpieza del array temporal de bytes en texto plano utilizado durante el cifrado.

</details>

<details>
<summary>🧭 Funcionalidades planificadas</summary>

- Definir e implementar el proceso criptográfico de generación y verificación del verificador de contraseña.
- Integrar la persistencia de metadatos en la creación y apertura de la bóveda.
- Completar los flujos de inicialización, autenticación, desbloqueo y bloqueo de la bóveda.
- Integrar los servicios de aplicación con la interfaz de consola.
- Generación segura de contraseñas.
- Búsqueda y filtrado de credenciales.
- Funcionalidades adicionales de seguridad y gestión de credenciales.
- Interfaz gráfica con Flutter y Dart para escritorio y dispositivos móviles.
- Protección del almacenamiento y gestión de claves específica para cada plataforma.
- Decidir e implementar la estrategia de integración entre el núcleo Java de la aplicación y Flutter.

</details>

---

## 🏗️ Arquitectura

El proyecto sigue los principios de **Clean Architecture**, separando las reglas de negocio de la coordinación de la aplicación, las implementaciones técnicas y la interacción con el usuario.

| Capa | Responsabilidad |
|---|---|
| **Domain** | Entidades, modelos de valor, reglas de negocio y contratos de repositorios. |
| **Application** | Casos de uso, servicios de aplicación y puertos. |
| **Infrastructure** | Implementaciones técnicas, criptografía, JSON y persistencia de archivos. |
| **Presentation** | Interacción con el usuario mediante consola o futuras interfaces gráficas. |

Las dependencias apuntan hacia el interior. El dominio no depende de detalles de infraestructura ni de presentación. Los servicios de aplicación se comunican con las implementaciones técnicas mediante puertos, en lugar de depender de clases concretas de infraestructura.

<details>
<summary>🔌 Puertos y adaptadores de aplicación</summary>

| Puerto de aplicación | Responsabilidad | Adaptador actual |
|---|---|---|
| `VaultStorage` | Comprobar la existencia de la bóveda y crear una bóveda vacía. | `VaultFileStorage` |
| `SaltGenerator` | Generar una sal criptográficamente segura. | `MasterKeyDeriver` |
| `VaultMetadataStorage` | Comprobar, guardar y cargar los metadatos de seguridad de la bóveda. | `VaultMetadataFileStorage` |

</details>

<details>
<summary>🌍 Orientación multiplataforma</summary>

Las plataformas objetivo a largo plazo son:

- Windows
- Linux
- macOS
- Android
- iOS

Flutter y Dart están previstos para desarrollar una interfaz gráfica compartida para escritorio y dispositivos móviles. El núcleo actual de la aplicación está escrito en Java. La integración entre Java y Flutter, especialmente en plataformas móviles, sigue siendo una decisión arquitectónica pendiente para una fase futura.

Principios fundamentales:

- Mantener las reglas de negocio independientes de las API del sistema operativo.
- Mantener el dominio independiente de Flutter, Dart y los mecanismos de almacenamiento específicos de cada plataforma.
- Aislar el acceso a archivos, los permisos y los servicios de plataforma mediante abstracciones adecuadas.
- Aplicar principios de seguridad coherentes en todas las plataformas compatibles.
- Mantener la lógica de negocio y criptográfica fuera de la interfaz gráfica.

</details>

---

## 💾 Persistencia

La capa de infraestructura es responsable de transformar los datos de aplicación y dominio en representaciones persistentes.

El proyecto utiliza archivos JSON para almacenar la bóveda y sus metadatos, Jackson para la serialización y deserialización, y clases específicas para mantener las responsabilidades de persistencia separadas de los modelos del dominio.

<details>
<summary>📁 Persistencia del archivo de la bóveda</summary>

### VaultFile

`VaultFile` es un record inmutable que representa la estructura persistida de la bóveda.

Contiene:

- `formatVersion`: versión del formato del archivo de la bóveda.
- `salt`: sal utilizada para la derivación de la clave maestra.
- `credentials`: lista de entradas de credenciales cifradas.

El record valida sus datos durante la construcción:

- La versión del formato debe ser positiva.
- La sal no puede ser nula y debe contener exactamente 16 bytes.
- La lista de credenciales no puede ser nula.
- La sal se copia defensivamente.
- La lista de credenciales se convierte en inmodificable mediante `List.copyOf()`.

El método de acceso `salt()` devuelve una copia defensiva para evitar modificaciones externas.

### VaultFileStorage

`VaultFileStorage` es el adaptador de sistema de archivos que implementa el puerto de aplicación `VaultStorage`.

Sus responsabilidades incluyen:

- Comprobar si existe el archivo de la bóveda.
- Crear una bóveda vacía utilizando una sal proporcionada.
- Serializar y guardar una bóveda.
- Cargar y deserializar una bóveda existente.
- Crear los directorios padre que falten cuando sea necesario.

La operación `save()` utiliza un archivo temporal en el directorio de destino antes de reemplazar el archivo original.

El proceso de reemplazo:

1. Convierte la bóveda a JSON.
2. Crea el directorio de destino si es necesario.
3. Crea un archivo temporal.
4. Escribe el contenido JSON en el archivo temporal.
5. Intenta reemplazar el archivo de destino utilizando `ATOMIC_MOVE` y `REPLACE_EXISTING`.
6. Utiliza un reemplazo normal como alternativa si los movimientos atómicos no son compatibles.
7. Intenta eliminar el archivo temporal dentro de un bloque `finally`.

Este enfoque reduce el riesgo de dejar un archivo de bóveda escrito parcialmente. Sin embargo, el reemplazo alternativo no ofrece la misma garantía de atomicidad.

### VaultStorage

`VaultStorage` es un puerto de la capa de aplicación que define las operaciones necesarias para gestionar el archivo de la bóveda.

Expone los siguientes métodos:

- `exists()`
- `createEmptyVault(byte[] salt)`

La capa de aplicación depende de esta abstracción en lugar de acceder directamente al sistema de archivos.

</details>

<details>
<summary>🗂️ Persistencia de los metadatos de la bóveda</summary>

### VaultMetadata

`VaultMetadata` es un record del dominio que representa los metadatos de seguridad asociados a una bóveda.

Contiene:

- Una sal de 16 bytes.
- Un valor de verificador de contraseña de 32 bytes.

El record valida ambos valores y utiliza copias defensivas para evitar modificaciones externas de sus arrays internos.

Los métodos de acceso de la sal y del verificador devuelven copias en lugar de referencias a los arrays internos.

Actualmente, el campo del verificador de contraseña es únicamente una estructura de datos. Su generación y verificación criptográfica todavía no están integradas en el flujo de autenticación de la bóveda.

### VaultMetadataStorage

`VaultMetadataStorage` es un puerto de la capa de aplicación que define las operaciones necesarias para persistir los metadatos de seguridad de la bóveda.

Expone los siguientes métodos:

- `exists()`
- `save(VaultMetadata metadata)`
- `load()`

Esta abstracción mantiene la capa de aplicación independiente del mecanismo de almacenamiento elegido.

### VaultMetadataFileStorage

`VaultMetadataFileStorage` es el adaptador de sistema de archivos que implementa `VaultMetadataStorage`.

Sus responsabilidades incluyen:

- Comprobar si existe el archivo de metadatos.
- Serializar los metadatos en formato JSON.
- Guardar los metadatos en un archivo local.
- Cargar los metadatos desde un archivo local.
- Deserializar el JSON en un objeto `VaultMetadata`.
- Crear los directorios padre que falten al guardar los metadatos.

El adaptador recibe sus dependencias mediante el constructor:

- Un `Path` que identifica el archivo de metadatos.
- Un `ObjectMapper` responsable de la serialización y deserialización JSON.

Ambas dependencias se validan durante la construcción.

La operación `save()` sigue una estrategia de reemplazo mediante archivo temporal:

1. Valida que el objeto de metadatos no sea nulo.
2. Serializa los metadatos en formato JSON.
3. Crea los directorios padre que falten.
4. Crea un archivo temporal en el directorio de destino.
5. Escribe el contenido JSON en el archivo temporal.
6. Intenta realizar un reemplazo atómico utilizando `ATOMIC_MOVE` y `REPLACE_EXISTING`.
7. Utiliza un reemplazo normal como alternativa si los movimientos atómicos no están soportados.
8. Intenta eliminar el archivo temporal dentro de un bloque `finally`.

La operación `load()` lee el contenido del archivo y lo deserializa en una instancia de `VaultMetadata`.

Por defecto, Jackson serializa los arrays binarios como cadenas Base64.

**Nota de seguridad:** El archivo de metadatos contiene la sal y el valor del verificador de contraseña. No contiene la contraseña maestra original ni la clave de cifrado derivada. El flujo completo de verificación de contraseña todavía debe implementarse.

### VaultMetadataFileStorageTest

El adaptador está cubierto por `VaultMetadataFileStorageTest`, que contiene 16 pruebas.

Las pruebas cubren:

- Comprobación de la existencia del archivo.
- Guardado y carga de metadatos.
- Reemplazo de metadatos existentes.
- Archivos de metadatos inexistentes.
- Validación de metadatos nulos.
- JSON no válido.
- JSON sin los campos obligatorios de los metadatos.
- Creación de directorios padre.
- Limpieza del archivo temporal después de un guardado correcto.
- Longitud no válida de la sal.
- Longitud no válida del verificador.
- Intentos de cargar un directorio en lugar de un archivo.
- Rutas padre que corresponden a archivos existentes.
- Directorios padre inexistentes.

Se utilizan directorios temporales para aislar las pruebas del sistema de archivos y evitar modificar datos reales del usuario.

</details>

<details>
<summary>🔄 Serialización JSON y transferencia de datos</summary>

### VaultJsonMapper

`VaultJsonMapper` centraliza la serialización y deserialización JSON de los datos de persistencia de la bóveda y las credenciales.

Proporciona operaciones para:

- Convertir un `VaultFile` a JSON.
- Restaurar un `VaultFile` desde JSON.
- Convertir un `CredentialData` a JSON.
- Restaurar un `CredentialData` desde JSON.

El mapper recibe un `ObjectMapper` mediante inyección por constructor.

Valida las entradas nulas y vacías y transforma los errores de procesamiento de Jackson en las excepciones no comprobadas correspondientes.

### CredentialData

`CredentialData` es una clase orientada a la persistencia que se utiliza para transferir información de credenciales entre el dominio y las representaciones JSON.

Contiene:

- `UUID id`
- `String service`
- `String username`
- `String password`
- `String notes`
- `LocalDateTime createdAt`

Proporciona un constructor sin argumentos y métodos getter y setter para permitir la deserialización mediante Jackson.

Los métodos de conversión son:

- `fromCredential(Credential credential)`: crea una representación de persistencia a partir de una credencial del dominio.
- `toCredential()`: restaura una credencial del dominio a partir de la representación de persistencia.

La conversión conserva el UUID original y la fecha de creación.

La validación del dominio se aplica al restaurar el objeto `Credential`.

**Nota de seguridad:** `CredentialData` contiene información de credenciales en texto plano mientras existe en memoria. No debe escribirse directamente en el archivo de la bóveda. Se serializa en una representación JSON temporal que posteriormente se cifra antes de persistirse.

### EncryptedCredentialData

`EncryptedCredentialData` es un record inmutable que contiene:

- El UUID de la credencial.
- Los datos cifrados de la credencial en forma de array de bytes.

Valida que ninguno de los campos sea nulo y utiliza copias defensivas para el array de bytes cifrados.

El método de acceso devuelve una copia para impedir modificaciones externas de los datos internos.

</details>

<details>
<summary>🧠 Persistencia de credenciales en memoria</summary>

### InMemoryCredentialRepository

`InMemoryCredentialRepository` es una implementación sencilla de `CredentialRepository` que almacena credenciales en una colección en memoria.

Su comportamiento incluye:

- Rechazar credenciales nulas.
- Conservar el orden de inserción.
- Devolver una instantánea no modificable mediante `findAll()`.
- Mantener la implementación del repositorio independiente de la colección interna de entidades del dominio.

La lista devuelta es una instantánea superficial: la estructura de la lista no puede modificarse, pero los objetos `Credential` contenidos en ella no se copian en profundidad.

Esta implementación resulta útil durante el desarrollo y las pruebas, pero no proporciona almacenamiento permanente. Su contenido se pierde cuando termina la aplicación.

No está diseñada para el acceso concurrente.

</details>

<details>
<summary>🔐 Repositorio de credenciales cifradas</summary>

### EncryptedCredentialRepository

`EncryptedCredentialRepository` es la implementación de infraestructura responsable de almacenar credenciales dentro de la bóveda cifrada.

Implementa `CredentialRepository` y coordina los siguientes componentes:

- `VaultFileStorage`
- `VaultJsonMapper`
- `CredentialEncryptor`
- `VaultSession`

#### Guardado de credenciales

La operación `save()`:

1. Valida la credencial.
2. Obtiene la clave maestra de la sesión desbloqueada de la bóveda.
3. Carga el archivo actual de la bóveda.
4. Convierte la credencial del dominio en `CredentialData`.
5. Serializa la representación de persistencia en JSON.
6. Convierte el JSON en bytes UTF-8.
7. Cifra los bytes mediante `CredentialEncryptor`.
8. Limpia el array temporal de bytes en texto plano dentro de un bloque `finally`.
9. Crea una entrada `EncryptedCredentialData`.
10. Actualiza una entrada existente con el mismo UUID o añade una nueva.
11. Persiste la bóveda actualizada.

Al actualizar una credencial existente, se conserva su posición original de inserción.

Las entradas duplicadas históricas con el mismo UUID se eliminan durante la actualización.

#### Recuperación de credenciales

La operación `findAll()`:

1. Requiere que la sesión de la bóveda esté desbloqueada.
2. Carga el archivo actual de la bóveda.
3. Recorre las entradas de credenciales cifradas.
4. Descifra cada entrada utilizando la clave maestra actual.
5. Restaura el objeto `CredentialData` correspondiente.
6. Convierte el objeto de persistencia de nuevo en una credencial del dominio.
7. Valida que el identificador de la credencial restaurada coincida con el identificador de la entrada cifrada.
8. Devuelve las credenciales en el orden en que están almacenadas.

La lista devuelta no puede modificarse.

#### Gestión de errores

Los errores del sistema de archivos se transforman en `UncheckedIOException`.

Los errores criptográficos y de serialización se representan mediante excepciones no comprobadas apropiadas para cada fallo.

El repositorio no expone la persistencia de credenciales en texto plano como una operación admitida.

</details>

---

## 🔒 Seguridad

La seguridad es uno de los aspectos centrales del proyecto. La implementación actual incluye cifrado autenticado, derivación de claves basada en contraseña y gestión del estado de las sesiones de la bóveda.

Los componentes de seguridad se encuentran en la capa de infraestructura y están diseñados para ser independientes de la capa de presentación.

<details>
<summary>🔑 Derivación de la clave maestra</summary>

### MasterKeyDeriver

`MasterKeyDeriver` deriva una clave maestra criptográfica a partir de una contraseña proporcionada por el usuario utilizando:

- PBKDF2-HMAC-SHA-256.
- 600.000 iteraciones.
- Una sal aleatoria criptográficamente segura de 16 bytes.
- Una clave derivada de 256 bits.

La clase implementa el puerto de aplicación `SaltGenerator`.

#### Generación de la sal

El método `generateSalt()` genera una nueva sal de 16 bytes utilizando `SecureRandom`.

La sal se genera al crear una nueva bóveda y debe almacenarse junto a ella para poder reutilizar la misma sal al derivar la clave maestra durante los siguientes desbloqueos.

No debe generarse una nueva sal cada vez que se desbloquea una bóveda existente.

#### Derivación de claves

El método `deriveKey(char[] password, byte[] salt)`:

1. Valida que la contraseña no sea nula, esté vacía o contenga únicamente espacios en blanco.
2. Valida que la sal no sea nula y contenga exactamente 16 bytes.
3. Crea un `PBEKeySpec` utilizando la contraseña y la sal proporcionadas.
4. Deriva una clave de 256 bits mediante PBKDF2-HMAC-SHA-256.
5. Envuelve los bytes derivados en una clave `SecretKey` de tipo AES.
6. Limpia la copia interna de la contraseña mantenida por `PBEKeySpec`.
7. Limpia el array temporal de bytes de la clave derivada.

El array original de la contraseña pertenece al código que realiza la llamada. Este es responsable de limpiarlo cuando deje de necesitarlo.

La implementación no modifica el array original de la contraseña.

**Exportabilidad de la clave:** La implementación utiliza el material codificado de la clave para construir la clave AES. Por tanto, necesita que la clave derivada pueda obtenerse mediante `SecretKey.getEncoded()`.

</details>

<details>
<summary>🛡️ Cifrado autenticado</summary>

### CredentialEncryptor

`CredentialEncryptor` proporciona operaciones de cifrado y descifrado autenticado utilizando:

- AES-256.
- Galois/Counter Mode (GCM).
- `AES/GCM/NoPadding`.
- Un vector de inicialización (IV) de 12 bytes.
- Una etiqueta de autenticación de 128 bits.
- `SecureRandom` para generar los IV.

#### Cifrado

La operación `encrypt(byte[] plaintext, SecretKey key)`:

1. Valida la clave de cifrado.
2. Genera un nuevo IV aleatorio de 12 bytes.
3. Inicializa el cifrado AES-GCM.
4. Cifra los datos originales.
5. Produce el texto cifrado y la etiqueta de autenticación.
6. Combina el IV y el resultado cifrado en un único array de bytes.

La representación binaria almacenada es:

`[IV de 12 bytes][Texto cifrado + Etiqueta de autenticación de 128 bits]`

Se genera un nuevo IV en cada operación de cifrado.

#### Descifrado

La operación `decrypt(byte[] encryptedData, SecretKey key)`:

1. Valida la clave de cifrado.
2. Comprueba que los datos cifrados tengan una longitud suficiente para contener el IV y la etiqueta de autenticación.
3. Extrae el IV.
4. Extrae el texto cifrado y la etiqueta de autenticación.
5. Inicializa el descifrado AES-GCM.
6. Verifica la etiqueta de autenticación.
7. Devuelve el texto plano únicamente si la autenticación se realiza correctamente.

Si el texto cifrado ha sido modificado o se proporciona una clave incorrecta, la autenticación falla.

#### Validación de la clave

La implementación valida que:

- La clave no sea nula.
- El algoritmo de la clave sea AES.
- El material codificado de la clave esté disponible.
- La clave codificada contenga exactamente 32 bytes.

Las claves que no permiten acceder a su material codificado no son compatibles con esta implementación.

</details>

<details>
<summary>🔓 Gestión de sesiones de la bóveda</summary>

### VaultSession

`VaultSession` gestiona el estado en memoria de una bóveda abierta y proporciona acceso controlado a su clave maestra derivada.

Sus responsabilidades incluyen:

- Derivar una clave maestra cuando se solicita una operación de desbloqueo.
- Almacenar la clave derivada mientras la bóveda está desbloqueada.
- Proporcionar la clave a los componentes de infraestructura autorizados.
- Impedir el acceso a la clave mientras la bóveda está bloqueada.
- Eliminar la referencia a la clave almacenada cuando se bloquea la bóveda.

#### Desbloqueo

La operación `unlock()` recibe la contraseña y la sal de la bóveda.

Delega la derivación de la clave en `MasterKeyDeriver` y almacena el resultado en la sesión.

Si la derivación de la clave falla, se conserva el estado de sesión anterior.

#### Acceso a la clave maestra

`getMasterKey()` devuelve la clave maestra actual únicamente cuando la sesión está desbloqueada.

La llamada a este método mientras la bóveda está bloqueada provoca una excepción `IllegalStateException`.

#### Bloqueo

La operación `lock()`:

- Establece a `null` la referencia a la clave maestra almacenada.
- Cambia el estado de la sesión a bloqueado.

El método `isUnlocked()` indica si la sesión mantiene actualmente una clave maestra activa.

**Limitación de seguridad importante:** Establecer la referencia a `null` no garantiza que el material de la clave subyacente haya sido eliminado físicamente de la memoria. Java y la JVM no proporcionan una garantía general de borrado completo de la memoria.

#### Limitación de autenticación

Actualmente, `VaultSession` deriva y almacena una clave, pero no autentica la contraseña proporcionada comparándola con los metadatos persistidos del verificador de contraseña.

El flujo completo de autenticación, incluida la generación y verificación del verificador de contraseña, todavía debe implementarse.

</details>

<details>
<summary>⚠️ Limitaciones de seguridad actuales</summary>

El proyecto todavía está en desarrollo. Deben tenerse en cuenta las siguientes limitaciones:

- La generación y verificación del verificador de contraseña todavía no están implementadas.
- La autenticación de la bóveda todavía no está integrada con la persistencia de metadatos.
- El flujo completo de creación y desbloqueo de la bóveda no está terminado.
- La implementación actual de la sesión no garantiza la eliminación física del material de la clave de la memoria.
- `SecretKey.getEncoded()` requiere que el material de la clave sea exportable.
- Los metadatos JSON contienen la sal y el valor del verificador de contraseña en formato legible.
- Se intenta realizar un reemplazo atómico de los archivos, pero la operación alternativa no garantiza atomicidad.
- La aplicación todavía no integra almacenamiento seguro específico de cada plataforma ni protección de claves respaldada por hardware.

Por tanto, la implementación actual debe considerarse una base de desarrollo y no un gestor de contraseñas terminado y preparado para producción.

</details>

---

## 🧪 Pruebas

El proyecto utiliza **JUnit 5** para realizar pruebas unitarias.

Las pruebas están organizadas para validar componentes individuales de forma independiente, incluidos los modelos del dominio, los servicios de aplicación, los componentes de seguridad y los adaptadores de infraestructura.

La estrategia de pruebas incluye:

- Pruebas unitarias de validación del dominio y reglas de negocio.
- Pruebas de servicios de aplicación utilizando implementaciones falsas de puertos y repositorios.
- Pruebas de seguridad para el cifrado, descifrado y derivación de claves.
- Pruebas de persistencia utilizando directorios y archivos temporales.
- Pruebas de serialización y deserialización JSON.
- Validación de entradas no válidas y condiciones excepcionales.
- Verificación de copias defensivas e inmutabilidad.
- Verificación de que las operaciones de persistencia fallidas no modifican innecesariamente los datos existentes de la bóveda.

### Cobertura de pruebas por componente

La siguiente tabla resume las principales clases de pruebas implementadas en el proyecto.

| Componente | Clase de pruebas | Objetivo |
|---|---|---|
| `Credential` | `CredentialTest` | Validación y restauración del dominio |
| `CreateCredentialService` | `CreateCredentialServiceTest` | Creación de credenciales e interacción con el repositorio |
| `InMemoryCredentialRepository` | `InMemoryCredentialRepositoryTest` | Almacenamiento y recuperación en memoria |
| `CredentialEncryptor` | `CredentialEncryptorTest` | Cifrado y descifrado AES-GCM |
| `MasterKeyDeriver` | `MasterKeyDeriverTest` | Generación de sales y derivación de claves |
| `VaultSession` | `VaultSessionTest` | Estado de sesión y acceso a la clave |
| `VaultFile` | `VaultFileTest` | Validación y copias defensivas |
| `CredentialData` | `CredentialDataTest` | Conversión entre dominio y persistencia |
| `VaultJsonMapper` | `VaultJsonMapperTest` | Serialización y deserialización JSON |
| `VaultFileStorage` | `VaultFileStorageTest` | Persistencia del archivo de la bóveda |
| `EncryptedCredentialRepository` | `EncryptedCredentialRepositoryTest` | Almacenamiento y recuperación de credenciales cifradas |
| `VaultService` | `VaultServiceTest` | Coordinación de la creación de la bóveda |
| `VaultMetadata` | `VaultMetadataTest` | Validación de metadatos y copias defensivas |
| `VaultMetadataFileStorage` | `VaultMetadataFileStorageTest` | Persistencia de archivos de metadatos |

La batería de pruebas evoluciona junto con la implementación. La tabla enumera las principales clases de pruebas y sus responsabilidades, sin afirmar un porcentaje de cobertura global concreto.

### Ejecución de las pruebas

Ejecutar todas las pruebas:

    mvn test

Ejecutar las pruebas de una clase específica:

    mvn -Dtest=VaultMetadataFileStorageTest test

Compilar el proyecto sin ejecutar las pruebas:

    mvn -DskipTests compile

---

## 🛠️ Tecnologías y herramientas

### Tecnologías principales

| Tecnología | Finalidad |
|---|---|
| Java 17 | Lenguaje de programación principal |
| Maven 3.8.6 | Gestión de compilación y dependencias |
| JUnit 5.10.2 | Pruebas unitarias |
| Jackson Databind 2.20.1 | Serialización y deserialización JSON |
| Jackson Datatype JSR-310 2.20.1 | Compatibilidad con fechas y horas de Java |
| Java Cryptography Architecture | Operaciones criptográficas |
| Git | Control de versiones |
| GitHub | Alojamiento del código fuente |
| IntelliJ IDEA | Entorno de desarrollo |

### Algoritmos criptográficos

| Algoritmo | Finalidad |
|---|---|
| AES-256-GCM | Cifrado autenticado de los datos de las credenciales |
| PBKDF2-HMAC-SHA-256 | Derivación de la clave maestra de cifrado |
| SecureRandom | Generación de sales y vectores de inicialización |

---

## 📂 Estructura del proyecto

El código fuente está organizado siguiendo los principios de Clean Architecture.

    password-manager/
    │
    ├── src/
    │   ├── main/
    │   │   └── java/
    │   │       └── com/
    │   │           └── passwordmanager/
    │   │               │
    │   │               ├── domain/
    │   │               │   ├── model/
    │   │               │   │   ├── Credential.java
    │   │               │   │   └── VaultMetadata.java
    │   │               │   │
    │   │               │   └── repository/
    │   │               │       └── CredentialRepository.java
    │   │               │
    │   │               ├── application/
    │   │               │   ├── port/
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
    │   │               │       └── VaultSession.java
    │   │               │
    │   │               └── presentation/
    │   │                   └── console/
    │   │
    │   └── test/
    │       └── java/
    │           └── com/
    │               └── passwordmanager/
    │                   ├── application/
    │                   ├── domain/
    │                   └── infrastructure/
    │
    ├── README.md
    ├── README.es.md
    └── pom.xml

El árbol muestra la organización arquitectónica principal. Pueden existir paquetes y clases de pruebas adicionales a medida que evolucione el proyecto.

---

## 🚀 Primeros pasos

### Requisitos previos

Antes de compilar el proyecto, asegúrate de tener instaladas las siguientes herramientas:

- Java Development Kit (JDK) 17.
- Apache Maven 3.8.6 o una versión compatible.
- Git.
- Un entorno de desarrollo como IntelliJ IDEA (opcional).

Comprueba las versiones instaladas:

    java -version
    mvn -version
    git --version

### Clonar el repositorio

    git clone https://github.com/dambrea01-lgtm/password-manager.git

Accede al directorio del proyecto:

    cd password-manager

### Compilar el proyecto

    mvn compile

### Ejecutar las pruebas

    mvn test

### Generar el paquete del proyecto

    mvn package

---

## 🗺️ Hoja de ruta del desarrollo

El proyecto se está desarrollando de forma incremental.

<details>
<summary>Fase 1 — Fundamentos del proyecto y arquitectura</summary>

- [x] Configurar Java y Maven.
- [x] Establecer el repositorio Git.
- [x] Definir la estructura de paquetes de Clean Architecture.
- [x] Implementar el modelo inicial del dominio.
- [x] Definir el contrato del repositorio de credenciales.
- [x] Implementar el servicio de creación de credenciales.

</details>

<details>
<summary>Fase 2 — Fundamentos criptográficos</summary>

- [x] Implementar el cifrado y descifrado AES-256-GCM.
- [x] Implementar la derivación de claves PBKDF2-HMAC-SHA-256.
- [x] Implementar la generación segura de sales.
- [x] Implementar la gestión del estado de sesión de la bóveda.
- [x] Añadir pruebas unitarias para los componentes de seguridad.

</details>

<details>
<summary>Fase 3 — Persistencia de la bóveda</summary>

- [x] Definir el modelo de datos de la bóveda.
- [x] Implementar la conversión de datos de persistencia de credenciales.
- [x] Implementar la serialización y deserialización JSON.
- [x] Implementar el almacenamiento del archivo de la bóveda.
- [x] Implementar el repositorio de credenciales cifradas.
- [x] Añadir pruebas de persistencia y del repositorio.

</details>

<details>
<summary>Fase 4 — Metadatos de la bóveda</summary>

- [x] Definir el modelo de dominio `VaultMetadata`.
- [x] Definir el puerto de aplicación `VaultMetadataStorage`.
- [x] Implementar `VaultMetadataFileStorage`.
- [x] Añadir pruebas para la persistencia de metadatos.
- [ ] Implementar la generación criptográfica del verificador de contraseña.
- [ ] Implementar la verificación del verificador de contraseña.
- [ ] Integrar los metadatos en la creación y el desbloqueo de la bóveda.

</details>

<details>
<summary>Fase 5 — Flujos de aplicación</summary>

- [ ] Completar la inicialización de la bóveda.
- [ ] Completar la autenticación mediante contraseña.
- [ ] Integrar el desbloqueo y bloqueo de la bóveda.
- [ ] Integrar la gestión de credenciales en el flujo de la aplicación.
- [ ] Implementar la interfaz de usuario de consola.
- [ ] Añadir generación de contraseñas y búsqueda de credenciales.

</details>

<details>
<summary>Fase 6 — Interfaz gráfica y compatibilidad multiplataforma</summary>

- [ ] Definir la arquitectura de integración entre Java y Flutter.
- [ ] Desarrollar la interfaz gráfica compartida con Flutter y Dart.
- [ ] Añadir compatibilidad con escritorio.
- [ ] Añadir compatibilidad con Android.
- [ ] Añadir compatibilidad con iOS.
- [ ] Integrar almacenamiento seguro específico de cada plataforma cuando corresponda.

</details>

---

## 🤝 Contribuciones

Este proyecto se encuentra actualmente en desarrollo activo.

Las sugerencias, los informes de errores y los comentarios constructivos son bienvenidos.

Antes de enviar cambios:

1. Mantén las reglas de dependencias de Clean Architecture.
2. Añade o actualiza las pruebas unitarias para los comportamientos modificados.
3. Conserva los requisitos de validación y seguridad existentes.
4. Documenta las clases y métodos públicos mediante JavaDoc.
5. Ejecuta las pruebas correspondientes antes de enviar los cambios.

---

## ⚠️ Aviso legal y de seguridad

Este proyecto es un proyecto educativo de desarrollo de software y todavía no es un gestor de contraseñas preparado para producción.

Aunque incluye componentes criptográficos y de persistencia, el flujo completo de autenticación y las protecciones de seguridad específicas de cada plataforma todavía no están implementados.

No utilices la aplicación actual para almacenar contraseñas reales, información financiera ni otros datos sensibles.

---

## 📄 Licencia

Actualmente no se ha especificado ninguna licencia para este repositorio.

Hasta que se añada una licencia, todos los derechos permanecen en manos del titular de los derechos de autor. No debe asumirse que el código está disponible para su redistribución o reutilización.

---

**Desarrollado con Java 17 y con especial atención a Clean Architecture, la seguridad y la mantenibilidad.**