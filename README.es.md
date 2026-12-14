# 🔐 Gestor de Contraseñas

[🇬🇧 English](./README.md) · [🇪🇸 Español](./README.es.md)

Gestor de contraseñas multiplataforma actualmente en desarrollo como una **aplicación de línea de comandos en Java 17**. El objetivo a largo plazo es evolucionar el proyecto hacia una aplicación de escritorio y móvil con una interfaz gráfica compartida desarrollada con Flutter y Dart.

El proyecto se centra en la gestión segura de credenciales, la separación clara de responsabilidades y una arquitectura que pueda evolucionar sin vincular las reglas de negocio a una interfaz o sistema operativo concreto.

> 🚧 **Estado del proyecto: En desarrollo**
>
> Este es un proyecto educativo. El flujo completo de autenticación del vault y las protecciones específicas de cada plataforma todavía no están implementados. **No lo utilices para almacenar contraseñas reales ni información sensible.**

---

## ✨ Resumen del proyecto

| Área | Estado actual |
|---|---|
| Arquitectura | Capas de Clean Architecture y puertos de aplicación |
| Gestión de credenciales | Modelo de dominio, servicio de creación e implementaciones de repositorios |
| Cifrado | AES-256-GCM |
| Derivación de claves | PBKDF2-HMAC-SHA-256 |
| Verificación de contraseñas | Generación y verificación del password verifier implementadas, todavía no integradas en los flujos del vault |
| Ciclo de vida del vault | Creación de vault vacío y gestión del estado de sesión |
| Metadatos del vault | Modelo de dominio, puerto de aplicación y adaptador de almacenamiento JSON |
| Persistencia | Archivo JSON del vault y repositorio de credenciales cifradas |
| Gestión de archivos | Creación, lectura y eliminación de archivos del vault y sus metadatos |
| Pruebas | Tests unitarios con JUnit 5, implementaciones fake y directorios temporales |
| Interfaz gráfica | Planificada: Flutter y Dart |

<details>
<summary>✅ Funcionalidades implementadas</summary>

### Fundamentos del proyecto y dominio

- Proyecto Java 17 configurado con Maven.
- Configuración del repositorio Git y GitHub.
- Estructura del proyecto basada en Clean Architecture.
- Documentación JavaDoc detallada en inglés.
- Entidad de dominio `Credential` con validación de datos, UUID generado automáticamente y fecha de creación.
- Notas opcionales y eliminación automática de espacios sobrantes en los campos de servicio y nombre de usuario.
- Contrato `CredentialRepository` con los métodos `save()` y `findAll()`.
- `CreateCredentialService` con inyección de dependencias mediante constructor.

### Capa de aplicación y puertos

- Puerto `VaultStorage` para comprobar la existencia del vault y solicitar su creación y eliminación.
- Puerto `SaltGenerator` para solicitar salts criptográficamente seguros.
- Puerto `PasswordVerifierGenerator` para solicitar la generación del verificador de contraseña.
- Puerto `VaultMetadataStorage`, que define `exists()`, `save()`, `load()` y `delete()` para gestionar los metadatos de seguridad del vault.
- `VaultService` para coordinar la creación de un vault vacío mediante puertos de aplicación.
- Validación para impedir la creación de un vault cuando ya existe.
- Validación de que los salts generados no sean nulos y tengan exactamente 16 bytes.
- Copia defensiva de los salts generados antes de entregarlos al almacenamiento.
- Conversión de errores `IOException` del almacenamiento en `UncheckedIOException`, conservando la causa original.
- Implementaciones fake de los puertos para realizar pruebas aisladas de la capa de aplicación.

### Metadatos de seguridad del dominio

- Record `VaultMetadata` que contiene un salt de 16 bytes y un valor de verificación de contraseña de 32 bytes.
- Validación de valores nulos y de las longitudes exactas de los arrays.
- Copias defensivas durante la construcción y al devolver cualquiera de los dos arrays.
- Tests unitarios para validaciones, copias defensivas e independencia entre instancias de metadatos.

### Seguridad

- Cifrado y descifrado autenticado AES-256-GCM mediante `CredentialEncryptor`.
- Generación aleatoria de IV de 12 bytes mediante `SecureRandom`.
- Validación del algoritmo y la longitud de las claves AES.
- Verificación de la etiqueta de autenticación durante el descifrado.
- Derivación de la clave maestra mediante PBKDF2-HMAC-SHA-256.
- Claves de cifrado derivadas de 256 bits y generación de salts aleatorios de 16 bytes.
- Validación de las contraseñas y los salts de entrada.
- `PasswordVerifier` para generar y verificar valores de verificación de contraseña mediante PBKDF2-HMAC-SHA-256.
- 600.000 iteraciones de PBKDF2 y una salida de verificación de 256 bits.
- Etiqueta específica de separación de dominio de autenticación para distinguir la derivación del verificador de la derivación de la clave maestra.
- Comparación de verificadores mediante `MessageDigest.isEqual()`.
- Limpieza de datos temporales utilizados durante la derivación de contraseñas cuando corresponde.
- `VaultSession` para gestionar los estados bloqueado y desbloqueado y controlar el acceso a la clave derivada.
- `MasterKeyDeriver` implementa el puerto de aplicación `SaltGenerator`.
- `PasswordVerifier` implementa el puerto de aplicación `PasswordVerifierGenerator`.

**Importante:** La generación y verificación del password verifier ya están implementadas como componente de seguridad, pero todavía no se han integrado en la creación, autenticación ni desbloqueo del vault. Actualmente, `VaultSession` no autentica las contraseñas utilizando los metadatos persistidos.

### Persistencia y gestión de datos

- `InMemoryCredentialRepository`.
- Integración de Jackson Databind y Jackson Datatype JSR-310.
- Modelo de persistencia `CredentialData` y conversión entre este modelo y `Credential`.
- Restauración de credenciales conservando su UUID y fecha de creación.
- Record `EncryptedCredentialData` con validación y copias defensivas.
- Record `VaultFile` que contiene la versión del formato, el salt y las credenciales cifradas.
- `VaultJsonMapper` para serializar y deserializar JSON del vault y las credenciales.
- Representación Base64 de los datos binarios en JSON.
- `VaultFileStorage` para la persistencia local en JSON; implementa `VaultStorage`.
- `VaultMetadataFileStorage` para la persistencia local de metadatos en JSON; implementa `VaultMetadataStorage`.
- Operaciones de comprobación de existencia, creación, lectura y eliminación de archivos del vault y sus metadatos.
- Creación automática de directorios padre inexistentes al guardar archivos.
- Escritura mediante archivos temporales y limpieza posterior, con intento de sustitución atómica y alternativa de sustitución normal.
- Lectura y validación del vault.
- `EncryptedCredentialRepository` para guardar y recuperar credenciales cifradas.
- Actualizaciones basadas en UUID que conservan la posición de inserción y eliminan entradas duplicadas anteriores.
- Incorporación de nuevas credenciales conservando el orden de inserción.
- Limpieza del array temporal de bytes en texto plano utilizado durante el cifrado.

</details>

<details>
<summary>🧭 Funcionalidades planificadas</summary>

- Integrar la generación del password verifier en la creación del vault.
- Integrar la verificación del password verifier en la autenticación del vault.
- Coordinar la persistencia del vault y sus metadatos mediante `VaultService`.
- Completar los flujos de inicialización, autenticación, desbloqueo y bloqueo del vault.
- Integrar los servicios de aplicación con la interfaz de línea de comandos.
- Generación segura de contraseñas.
- Búsqueda y filtrado de credenciales.
- Funcionalidades adicionales de seguridad y gestión de credenciales.
- Interfaz gráfica con Flutter y Dart para escritorio y dispositivos móviles.
- Protección del almacenamiento e integración con mecanismos de gestión de claves específicos de cada plataforma.
- Definir e implementar la estrategia de integración entre el núcleo Java de la aplicación y Flutter.

</details>

---

## 🏗️ Arquitectura

El proyecto sigue los principios de **Clean Architecture**, separando las reglas de negocio de la coordinación de operaciones, las implementaciones técnicas y la interacción con el usuario.

| Capa | Responsabilidad |
|---|---|
| **Domain (Dominio)** | Entidades, modelos de valor, reglas de negocio y contratos de repositorios. |
| **Application (Aplicación)** | Casos de uso, servicios de aplicación y puertos. |
| **Infrastructure (Infraestructura)** | Implementaciones técnicas, criptografía, JSON y persistencia en archivos. |
| **Presentation (Presentación)** | Interacción con el usuario mediante la línea de comandos o futuras interfaces gráficas. |

Las dependencias apuntan hacia el interior de la arquitectura. El dominio no depende de detalles de infraestructura ni de presentación. Los servicios de aplicación se comunican con las implementaciones técnicas mediante puertos, en lugar de depender de clases concretas de infraestructura.

<details>
<summary>🔌 Puertos de aplicación y adaptadores</summary>

Los puertos de aplicación definen las operaciones que necesita la capa de aplicación sin exponer los detalles técnicos de sus implementaciones.

Los adaptadores de infraestructura implementan estos contratos y proporcionan la funcionalidad correspondiente.

| Puerto de aplicación | Responsabilidad | Adaptador actual |
|---|---|---|
| `VaultStorage` | Comprobar la existencia del vault y solicitar su creación y eliminación. | `VaultFileStorage` |
| `SaltGenerator` | Generar un salt criptográficamente seguro. | `MasterKeyDeriver` |
| `PasswordVerifierGenerator` | Generar un valor de verificación de contraseña. | `PasswordVerifier` |
| `VaultMetadataStorage` | Comprobar, guardar, cargar y eliminar los metadatos de seguridad del vault. | `VaultMetadataFileStorage` |

La capa de aplicación depende de estas abstracciones, en lugar de instanciar o acceder directamente a las implementaciones de infraestructura.

Este enfoque facilita las pruebas de los servicios de aplicación mediante implementaciones fake y permite sustituir los adaptadores técnicos sin modificar las reglas de negocio.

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

El núcleo actual de la aplicación está desarrollado en Java. La integración entre Java y Flutter, especialmente en plataformas móviles, sigue siendo una decisión arquitectónica pendiente para una fase futura.

Principios de diseño:

- Mantener las reglas de negocio independientes de las API del sistema operativo.
- Mantener el dominio independiente de Flutter, Dart y los sistemas de almacenamiento específicos de cada plataforma.
- Aislar el acceso a archivos, los permisos y los servicios de plataforma mediante abstracciones adecuadas.
- Aplicar principios de seguridad coherentes en todas las plataformas compatibles.
- Mantener la lógica de negocio y criptográfica fuera de la interfaz gráfica.

</details>

---

## 💾 Persistencia

La capa de infraestructura es responsable de transformar los datos de aplicación y dominio en representaciones persistentes.

El proyecto utiliza archivos JSON para almacenar el vault y sus metadatos, Jackson para la serialización y deserialización, y clases específicas para mantener las responsabilidades de persistencia separadas de los modelos de dominio.

<details>
<summary>📁 Persistencia del archivo del vault</summary>

### VaultFile

`VaultFile` es un record inmutable que representa la estructura persistida del vault.

Contiene:

- `formatVersion`: la versión del formato del archivo del vault.
- `salt`: el salt utilizado para derivar la clave maestra.
- `credentials`: la lista de entradas de credenciales cifradas.

El record valida sus datos durante la construcción:

- La versión del formato debe ser positiva.
- El salt no puede ser nulo y debe contener exactamente 16 bytes.
- La lista de credenciales no puede ser nula.
- El salt se copia defensivamente.
- La lista de credenciales se convierte en inmodificable mediante `List.copyOf()`.

El accesor `salt()` devuelve una copia defensiva para evitar modificaciones externas.

### VaultFileStorage

`VaultFileStorage` es el adaptador del sistema de archivos que implementa el puerto de aplicación `VaultStorage`.

Sus responsabilidades incluyen:

- Comprobar si existe el archivo del vault.
- Crear un vault vacío utilizando un salt proporcionado.
- Serializar y guardar un vault.
- Cargar y deserializar un vault existente.
- Eliminar el archivo del vault cuando se solicita.
- Crear los directorios padre que no existan cuando sea necesario.

El adaptador recibe sus dependencias mediante el constructor:

- Un `Path` que identifica el archivo del vault.
- Un `VaultJsonMapper` responsable de la serialización y deserialización del vault.

La operación `save()` utiliza un archivo temporal en el directorio de destino antes de sustituir el archivo original.

El proceso de sustitución es el siguiente:

1. Convierte el vault a JSON.
2. Crea el directorio de destino si es necesario.
3. Crea un archivo temporal.
4. Escribe el contenido JSON en el archivo temporal.
5. Intenta sustituir el archivo de destino utilizando `ATOMIC_MOVE` y `REPLACE_EXISTING`.
6. Utiliza una sustitución normal como alternativa si no se admiten los movimientos atómicos.
7. Intenta eliminar el archivo temporal dentro de un bloque `finally`.

Este enfoque reduce el riesgo de dejar un archivo del vault escrito parcialmente. Sin embargo, la sustitución alternativa no ofrece la misma garantía de atomicidad.

### VaultStorage

`VaultStorage` es un puerto de la capa de aplicación que define las operaciones necesarias para gestionar el archivo del vault.

Expone los siguientes métodos:

- `exists()`
- `createEmptyVault(byte[] salt)`
- `delete()`

La operación `delete()` solicita la eliminación del archivo del vault. El adaptador del sistema de archivos utiliza `Files.deleteIfExists()`, por lo que solicitar la eliminación cuando el archivo ya no existe no provoca un error.

La capa de aplicación depende de esta abstracción en lugar de acceder directamente al sistema de archivos.

### VaultFileStorageTest

`VaultStorage` está cubierto por la clase de pruebas `VaultFileStorageTest`.

Los tests validan la persistencia del archivo del vault, incluyendo las comprobaciones de existencia, creación, carga, guardado, sustitución, gestión de datos no válidos y eliminación.

Las pruebas del sistema de archivos utilizan directorios temporales para evitar modificar datos reales del usuario.

</details>

<details>
<summary>🗂️ Persistencia de los metadatos del vault</summary>

### VaultMetadata

`VaultMetadata` es un record del dominio que representa los metadatos de seguridad asociados a un vault.

Contiene:

- Un salt de 16 bytes.
- Un valor de verificación de contraseña de 32 bytes.

El record valida ambos valores y utiliza copias defensivas para impedir modificaciones externas de sus arrays internos.

El salt y el verificador se devuelven como copias, en lugar de referencias a los arrays internos.

El password verifier se genera y comprueba mediante el componente de seguridad `PasswordVerifier`. Sin embargo, su integración en la creación y autenticación del vault sigue pendiente.

### VaultMetadataStorage

`VaultMetadataStorage` es un puerto de la capa de aplicación que define las operaciones necesarias para persistir los metadatos de seguridad del vault.

Expone los siguientes métodos:

- `exists()`
- `save(VaultMetadata metadata)`
- `load()`
- `delete()`

La operación `delete()` permite que la capa de aplicación solicite la eliminación de los metadatos persistidos.

Esta abstracción mantiene la capa de aplicación independiente del mecanismo de almacenamiento elegido.

### VaultMetadataFileStorage

`VaultMetadataFileStorage` es el adaptador del sistema de archivos que implementa `VaultMetadataStorage`.

Sus responsabilidades incluyen:

- Comprobar si existe el archivo de metadatos.
- Serializar los metadatos en JSON.
- Guardar los metadatos en un archivo local.
- Cargar los metadatos desde un archivo local.
- Deserializar el JSON en un objeto `VaultMetadata`.
- Eliminar el archivo de metadatos cuando se solicita.
- Crear los directorios padre que no existan al guardar los metadatos.

El adaptador recibe sus dependencias mediante el constructor:

- Un `Path` que identifica el archivo de metadatos.
- Un `ObjectMapper` responsable de la serialización y deserialización JSON.

Ambas dependencias se validan durante la construcción.

La operación `save()` sigue una estrategia de sustitución mediante un archivo temporal:

1. Valida que el objeto de metadatos no sea nulo.
2. Serializa los metadatos en JSON.
3. Crea los directorios padre que no existan.
4. Crea un archivo temporal en el directorio de destino.
5. Escribe el contenido JSON en el archivo temporal.
6. Intenta una sustitución atómica utilizando `ATOMIC_MOVE` y `REPLACE_EXISTING`.
7. Utiliza una sustitución normal como alternativa si no se admiten los movimientos atómicos.
8. Intenta eliminar el archivo temporal dentro de un bloque `finally`.

La operación `load()` lee el contenido del archivo y lo deserializa en una instancia de `VaultMetadata`.

La operación `delete()` utiliza `Files.deleteIfExists()`. Por tanto, es seguro solicitar la eliminación aunque el archivo de metadatos no exista.

Jackson serializa los arrays binarios como cadenas Base64 de forma predeterminada.

**Nota de seguridad:** El archivo de metadatos contiene el salt y el valor de verificación de contraseña. No contiene la contraseña maestra original ni la clave de cifrado derivada. El flujo completo de autenticación mediante contraseña todavía está pendiente de integración.

### VaultMetadataFileStorageTest

`VaultMetadataFileStorage` está cubierto por la clase de pruebas `VaultMetadataFileStorageTest`.

Los tests cubren:

- Comprobaciones de existencia del archivo.
- Guardado y carga de metadatos.
- Sustitución de metadatos existentes.
- Archivos de metadatos inexistentes.
- Validación de metadatos nulos.
- JSON no válido.
- JSON con campos obligatorios ausentes.
- Creación de directorios padre.
- Limpieza del archivo temporal después de un guardado correcto.
- Longitud no válida del salt.
- Longitud no válida del verificador.
- Intentos de cargar un directorio en lugar de un archivo.
- Rutas padre que corresponden a archivos existentes.
- Directorios padre inexistentes.
- Eliminación de metadatos existentes.
- Solicitud de eliminación cuando los metadatos no existen.

Se utilizan directorios temporales para aislar las pruebas del sistema de archivos y evitar modificar datos reales del usuario.

</details>

<details>
<summary>🔄 Serialización JSON y transferencia de datos</summary>

### VaultJsonMapper

`VaultJsonMapper` centraliza la serialización y deserialización JSON de los datos de persistencia del vault y las credenciales.

Proporciona operaciones para:

- Convertir un `VaultFile` en JSON.
- Restaurar un `VaultFile` desde JSON.
- Convertir `CredentialData` en JSON.
- Restaurar `CredentialData` desde JSON.

El mapper recibe un `ObjectMapper` mediante inyección por constructor.

Valida las entradas nulas y vacías y transforma los errores de procesamiento de Jackson en las excepciones no comprobadas correspondientes.

### CredentialData

`CredentialData` es una clase Java orientada a la persistencia que permite transferir información de credenciales entre el dominio y las representaciones JSON.

Contiene:

- `UUID id`
- `String service`
- `String username`
- `String password`
- `String notes`
- `LocalDateTime createdAt`

Proporciona un constructor sin argumentos y métodos getters y setters para permitir la deserialización mediante Jackson.

Los métodos de conversión son:

- `fromCredential(Credential credential)`: crea una representación de persistencia a partir de una credencial del dominio.
- `toCredential()`: restaura una credencial del dominio a partir de la representación de persistencia.

La conversión conserva el UUID original y la fecha de creación.

Al restaurar el objeto `Credential` se aplican las validaciones del dominio.

**Nota de seguridad:** `CredentialData` contiene información de credenciales en texto plano mientras existe en memoria. No debe escribirse directamente en el archivo del vault. Se serializa en una representación JSON temporal que posteriormente se cifra antes de persistirse.

### EncryptedCredentialData

`EncryptedCredentialData` es un record inmutable que contiene:

- El UUID de la credencial.
- Los datos cifrados de la credencial en forma de array de bytes.

Valida que ninguno de los campos sea nulo y utiliza copias defensivas para el array de datos cifrados.

El accesor devuelve una copia para impedir modificaciones externas de los datos internos.

</details>

<details>
<summary>🧠 Persistencia de credenciales en memoria</summary>

### InMemoryCredentialRepository

`InMemoryCredentialRepository` es una implementación sencilla de `CredentialRepository` que almacena credenciales en una colección en memoria.

Su comportamiento incluye:

- Rechazar credenciales nulas.
- Conservar el orden de inserción.
- Devolver una copia inmodificable mediante `findAll()`.
- Mantener la implementación del repositorio independiente de la colección interna de la entidad de dominio.

La lista devuelta es una copia superficial: su estructura no puede modificarse, pero los objetos `Credential` contenidos en ella no se copian profundamente.

Esta implementación resulta útil durante el desarrollo y las pruebas, pero no proporciona almacenamiento permanente. Su contenido se pierde cuando termina la ejecución de la aplicación.

No está diseñada para el acceso concurrente.

</details>

<details>
<summary>🔐 Repositorio de credenciales cifradas</summary>

### EncryptedCredentialRepository

`EncryptedCredentialRepository` es la implementación de infraestructura responsable de almacenar credenciales dentro del vault cifrado.

Implementa `CredentialRepository` y coordina los siguientes componentes:

- `VaultFileStorage`
- `VaultJsonMapper`
- `CredentialEncryptor`
- `VaultSession`

#### Guardado de credenciales

La operación `save()`:

1. Valida la credencial.
2. Obtiene la clave maestra de la sesión desbloqueada del vault.
3. Carga el archivo actual del vault.
4. Convierte la credencial del dominio en `CredentialData`.
5. Serializa la representación de persistencia en JSON.
6. Convierte el JSON en bytes UTF-8.
7. Cifra los bytes mediante `CredentialEncryptor`.
8. Limpia el array temporal de bytes en texto plano dentro de un bloque `finally`.
9. Crea una entrada `EncryptedCredentialData`.
10. Actualiza una entrada existente con el mismo UUID o añade una nueva.
11. Persiste el vault actualizado.

Al actualizar una credencial existente, se conserva su posición original de inserción.

Las entradas duplicadas anteriores con el mismo UUID se eliminan durante la actualización.

#### Recuperación de credenciales

La operación `findAll()`:

1. Requiere una sesión desbloqueada del vault.
2. Carga el archivo actual del vault.
3. Recorre las entradas de credenciales cifradas.
4. Descifra cada entrada utilizando la clave maestra actual.
5. Restaura el objeto `CredentialData` correspondiente.
6. Convierte el objeto de persistencia de nuevo en una `Credential` del dominio.
7. Valida que el identificador de la credencial restaurada coincida con el identificador de la entrada cifrada.
8. Devuelve las credenciales en el orden en que están almacenadas.

La lista devuelta no puede modificarse.

#### Gestión de errores

Los errores del sistema de archivos se transforman en `UncheckedIOException`.

Los errores criptográficos y de serialización se representan mediante excepciones no comprobadas apropiadas para cada tipo de fallo.

El repositorio no expone la persistencia de credenciales en texto plano como una operación admitida.

</details>

---

## 🔒 Seguridad

La seguridad es una preocupación central en el diseño de este proyecto. La implementación actual incluye derivación de claves basada en contraseña, generación y verificación de valores de comprobación de contraseña, cifrado autenticado y gestión defensiva de datos sensibles.

Sin embargo, el flujo de seguridad todavía está en desarrollo. Algunos componentes implementados aún no se han integrado en el ciclo de vida completo del vault.

<details>
<summary>🔑 Derivación de la clave maestra</summary>

### MasterKeyDeriver

`MasterKeyDeriver` es responsable de generar un salt criptográficamente seguro y derivar la clave maestra de cifrado del vault a partir de la contraseña maestra del usuario.

Utiliza:

- PBKDF2-HMAC-SHA-256.
- 600.000 iteraciones.
- Un salt generado aleatoriamente de 16 bytes.
- Una clave derivada de 256 bits.

El salt se genera cuando se crea un vault nuevo y debe almacenarse para poder derivar la misma clave cuando se desbloquee posteriormente.

No debe generarse un salt nuevo cada vez que se desbloquea un vault existente.

La implementación utiliza `PBEKeySpec` y limpia su copia interna de la contraseña después de derivar la clave.

El material temporal de la clave se limpia cuando es posible.

El código que llama a este componente sigue siendo responsable de limpiar el array original de contraseña `char[]` cuando deje de necesitarlo.

</details>

<details>
<summary>🔐 Verificación de contraseña</summary>

### PasswordVerifier

`PasswordVerifier` implementa el puerto de aplicación `PasswordVerifierGenerator`.

Genera y verifica valores de comprobación de contraseña utilizando:

- PBKDF2-HMAC-SHA-256.
- 600.000 iteraciones.
- Una salida de 256 bits (32 bytes).
- Una etiqueta específica de separación de dominio para autenticación.

La etiqueta específica separa la derivación del verificador de contraseña de la derivación de la clave maestra, incluso cuando ambas operaciones utilizan la misma contraseña y el mismo salt original.

La verificación de contraseña utiliza `MessageDigest.isEqual()` para comparar el valor de verificación esperado con el generado.

Los arrays de bytes temporales derivados de la contraseña se limpian cuando es posible.

El array original de contraseña no se modifica. El código que llama al componente sigue siendo responsable de limpiarlo cuando corresponda.

### Estado actual de integración

El componente de verificación de contraseña está implementado y probado de forma independiente.

Sin embargo, todavía no está integrado en:

- La creación del vault.
- La autenticación mediante contraseña.
- El desbloqueo del vault.
- La inicialización de `VaultSession`.

El flujo completo de autenticación sigue siendo trabajo pendiente.

</details>

<details>
<summary>🛡️ Cifrado autenticado</summary>

### CredentialEncryptor

`CredentialEncryptor` es responsable de cifrar y descifrar los datos de las credenciales mediante cifrado autenticado.

Utiliza AES-256-GCM.

Esto proporciona:

- Confidencialidad de los datos de las credenciales.
- Protección de la integridad.
- Autenticación de los datos cifrados mediante una etiqueta de autenticación GCM.

La implementación utiliza un vector de inicialización (IV) único para cada operación de cifrado.

Reutilizar un IV de GCM con la misma clave de cifrado es inseguro y debe evitarse.

El componente de cifrado recibe la clave mediante los argumentos de sus métodos, en lugar de gestionar directamente el almacenamiento de contraseñas o la autenticación del vault.

</details>

<details>
<summary>🧹 Gestión defensiva de datos sensibles</summary>

El proyecto aplica varias prácticas de programación defensiva:

- Las contraseñas se representan como `char[]` cuando corresponde.
- Se utiliza `PBEKeySpec.clearPassword()` para limpiar su copia interna de la contraseña.
- Los arrays de bytes temporales que contienen datos intermedios sensibles se limpian cuando es posible.
- Los modelos de dominio utilizan copias defensivas para los arrays de bytes mutables.
- Los datos de credenciales cifrados se mantienen separados de las representaciones del dominio en texto plano.
- Las comparaciones de verificadores de contraseña utilizan `MessageDigest.isEqual()`.

Estas prácticas reducen la exposición innecesaria de datos sensibles, pero no garantizan su eliminación completa de la memoria.

Java no proporciona un control absoluto sobre todas las copias de memoria que pueden crear el entorno de ejecución, las bibliotecas o el recolector de basura.

</details>

<details>
<summary>⚠️ Limitaciones actuales de seguridad</summary>

El proyecto sigue en desarrollo activo y no debe utilizarse para almacenar contraseñas reales ni información sensible.

Entre las limitaciones actuales se encuentran:

- La generación y verificación del password verifier están implementadas, pero todavía no están integradas en el ciclo de vida del vault.
- `VaultSession` todavía no autentica la contraseña maestra proporcionada frente al verificador almacenado.
- La creación y el desbloqueo del vault todavía no implementan el flujo completo de metadatos y autenticación.
- No se puede garantizar la eliminación segura de información sensible de la memoria.
- Los flujos completos de recuperación, copia de seguridad y migración todavía no están implementados.
- La arquitectura de seguridad requiere revisiones y pruebas adicionales.

La implementación debe considerarse un proyecto educativo en desarrollo, no un gestor de contraseñas preparado para producción.

</details>

## 🧪 Pruebas

El proyecto utiliza **JUnit 5** para realizar pruebas unitarias y pruebas de integración entre componentes.

Las pruebas están organizadas alrededor de componentes individuales y se centran en validar el comportamiento esperado, la validación de entradas, la gestión de errores y las interacciones con las dependencias.

La suite de pruebas sigue el patrón **Arrange – Act – Assert (AAA)**:

1. **Arrange:** Preparar los objetos, las dependencias y los datos necesarios.
2. **Act:** Ejecutar la operación que se desea probar.
3. **Assert:** Comprobar el resultado o la excepción esperados.

### Organización de las pruebas

Las pruebas se encuentran en:

`src/test/java/com/passwordmanager/`

Los paquetes de pruebas reproducen la estructura del código principal, lo que facilita localizar las pruebas asociadas a cada componente.

### Cobertura principal de pruebas

| Componente | Clase de pruebas | Escenarios principales |
|---|---|---|
| `Credential` | `CredentialTest` | Construcción, validación y comportamiento del dominio. |
| `VaultMetadata` | `VaultMetadataTest` | Validación de metadatos y copias defensivas. |
| `VaultSession` | `VaultSessionTest` | Estado de sesión y acceso a la clave maestra. |
| `VaultService` | `VaultServiceTest` | Creación del vault y validaciones de aplicación. |
| `MasterKeyDeriver` | `MasterKeyDeriverTest` | Generación del salt, derivación de claves y entradas no válidas. |
| `PasswordVerifier` | `PasswordVerifierTest` | Generación del verificador, comprobación de contraseñas, separación de dominio y validación de entradas. |
| `CredentialEncryptor` | `CredentialEncryptorTest` | Cifrado, descifrado y comportamiento del cifrado autenticado. |
| `VaultFileStorage` | `VaultFileStorageTest` | Creación, carga, guardado, sustitución y eliminación del archivo del vault. |
| `VaultMetadataFileStorage` | `VaultMetadataFileStorageTest` | Persistencia de metadatos, gestión JSON, validación y eliminación. |
| `VaultJsonMapper` | `VaultJsonMapperTest` | Serialización JSON, deserialización y gestión de entradas no válidas. |
| `InMemoryCredentialRepository` | `InMemoryCredentialRepositoryTest` | Almacenamiento en memoria, orden y comportamiento del repositorio. |
| `EncryptedCredentialRepository` | `EncryptedCredentialRepositoryTest` | Persistencia cifrada de credenciales, recuperación, actualizaciones y gestión de errores. |

### Aislamiento de las pruebas del sistema de archivos

Las pruebas de persistencia utilizan el soporte de directorios temporales de JUnit mediante `@TempDir`.

Esto garantiza que:

- Las pruebas trabajan con rutas temporales aisladas.
- No se modifican archivos reales del usuario.
- Los datos temporales de prueba son gestionados por el entorno de pruebas.
- La creación, sustitución, carga y eliminación de archivos pueden probarse de forma independiente.

### Pruebas relacionadas con la seguridad

Los componentes de seguridad se prueban de forma independiente para validar su comportamiento esperado.

`PasswordVerifierTest` comprueba que:

- Los valores de verificación generados tienen la longitud esperada.
- La misma contraseña y el mismo salt producen el mismo verificador.
- Contraseñas diferentes producen valores de verificación diferentes.
- Las entradas no válidas son rechazadas.
- Las contraseñas correctas son aceptadas.
- Las contraseñas incorrectas son rechazadas.
- El verificador es diferente del resultado de derivación de la clave maestra cuando se utiliza la misma contraseña y el mismo salt original.
- El salt original no se modifica.

Estas pruebas validan el comportamiento del componente, pero no demuestran que el flujo completo de autenticación del vault esté integrado.

### Ejecución de las pruebas

Ejecutar toda la suite de pruebas:

```bash
mvn test
```

Ejecutar una clase de pruebas individual:

```bash
mvn -Dtest=PasswordVerifierTest test
```

Ejecutar un método de prueba específico:

```bash
mvn -Dtest=PasswordVerifierTest#shouldReturnTrueWhenPasswordMatchesVerifier test
```

Las pruebas deben ejecutarse después de realizar cambios en el código de producción correspondiente.

---

## 🛠️ Tecnologías

El proyecto está desarrollado utilizando las siguientes tecnologías y herramientas:

| Tecnología | Versión | Propósito |
|---|---|---|
| Java | 17 | Lenguaje principal de programación. |
| Maven | 3.8.6 | Gestión de dependencias y automatización de la compilación. |
| JUnit | 5.10.2 | Pruebas unitarias y validación de componentes. |
| Jackson Databind | 2.20.1 | Serialización y deserialización JSON. |
| Jackson JSR-310 | 2.20.1 | Compatibilidad de Jackson con las fechas y horas de Java. |
| IntelliJ IDEA | — | Entorno de desarrollo. |
| Git | — | Control de versiones. |
| GitHub | — | Repositorio remoto y alojamiento del proyecto. |

### Tecnologías criptográficas

El proyecto utiliza las API criptográficas estándar de Java:

- **PBKDF2-HMAC-SHA-256** para la derivación de la clave maestra y la generación del verificador de contraseña.
- **AES-256-GCM** para el cifrado autenticado de los datos de las credenciales.
- **SecureRandom** para la generación criptográficamente segura del salt.
- **MessageDigest.isEqual()** para comparar los valores de verificación de contraseña.

La implementación criptográfica se basa en las bibliotecas de seguridad estándar de Java, sin depender de bibliotecas criptográficas externas.

---

## 📂 Estructura del proyecto

El proyecto sigue una estructura de paquetes basada en los principios de Clean Architecture.

```text
src/
├── main/
│   └── java/
│       └── com/
│           └── passwordmanager/
│               ├── domain/
│               │   ├── model/
│               │   │   ├── Credential.java
│               │   │   ├── VaultMetadata.java
│               │   │   └── VaultSession.java
│               │   └── repository/
│               │       └── CredentialRepository.java
│               │
│               ├── application/
│               │   ├── port/
│               │   │   ├── PasswordVerifierGenerator.java
│               │   │   ├── SaltGenerator.java
│               │   │   ├── VaultMetadataStorage.java
│               │   │   └── VaultStorage.java
│               │   └── service/
│               │       └── VaultService.java
│               │
│               ├── infrastructure/
│               │   ├── persistence/
│               │   │   ├── CredentialData.java
│               │   │   ├── EncryptedCredentialData.java
│               │   │   ├── EncryptedCredentialRepository.java
│               │   │   ├── InMemoryCredentialRepository.java
│               │   │   ├── VaultFile.java
│               │   │   ├── VaultFileStorage.java
│               │   │   ├── VaultJsonMapper.java
│               │   │   └── VaultMetadataFileStorage.java
│               │   │
│               │   └── security/
│               │       ├── CredentialEncryptor.java
│               │       ├── MasterKeyDeriver.java
│               │       └── PasswordVerifier.java
│               │
│               └── presentation/
│                   └── console/
│
└── test/
    └── java/
        └── com/
            └── passwordmanager/
                ├── domain/
                ├── application/
                └── infrastructure/
```

**Nota:** La estructura anterior destaca los principales paquetes arquitectónicos y componentes. Pueden existir clases y archivos de pruebas adicionales dentro de estos directorios.

### Organización arquitectónica

- `domain`: Contiene los modelos principales del negocio y los contratos de los repositorios.
- `application`: Contiene los servicios de aplicación y los puertos que definen las operaciones necesarias para la aplicación.
- `infrastructure`: Contiene las implementaciones técnicas, incluyendo la persistencia en archivos, la gestión JSON y los componentes criptográficos.
- `presentation`: Está reservado para la interacción con el usuario y las futuras implementaciones de interfaces.

La separación entre estos paquetes permite mantener las reglas de negocio independientes de los detalles de las implementaciones técnicas.

---

## 🚀 Primeros pasos

### Requisitos previos

Antes de compilar el proyecto, asegúrate de tener instalados:

- Java Development Kit (JDK) 17.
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

### Ejecutar las pruebas

```bash
mvn test
```

---

## 🗺️ Hoja de ruta

El proyecto se desarrolla de forma incremental, siguiendo un enfoque centrado en la seguridad.

### Fase 1 — Fundamentos del proyecto

- [x] Configurar Java y Maven.
- [x] Establecer la estructura de paquetes.
- [x] Introducir los principios de Clean Architecture.
- [x] Configurar JUnit 5.
- [x] Configurar Git y GitHub.

### Fase 2 — Modelo de dominio

- [x] Implementar el modelo de dominio `Credential`.
- [x] Implementar `VaultMetadata`.
- [x] Implementar `VaultSession`.
- [x] Definir el contrato `CredentialRepository`.
- [x] Añadir validaciones del dominio y copias defensivas.

### Fase 3 — Infraestructura de persistencia

- [x] Implementar `VaultFile`.
- [x] Implementar `VaultFileStorage`.
- [x] Implementar `VaultMetadataFileStorage`.
- [x] Definir los puertos de aplicación `VaultStorage` y `VaultMetadataStorage`.
- [x] Implementar la serialización JSON mediante Jackson.
- [x] Implementar `CredentialData` y `EncryptedCredentialData`.
- [x] Implementar `InMemoryCredentialRepository`.
- [x] Implementar `EncryptedCredentialRepository`.
- [x] Añadir operaciones de eliminación de archivos al almacenamiento del vault y sus metadatos.

### Fase 4 — Fundamentos criptográficos

- [x] Implementar la derivación de la clave maestra mediante PBKDF2-HMAC-SHA-256.
- [x] Implementar la generación segura del salt.
- [x] Implementar cifrado autenticado mediante AES-256-GCM.
- [x] Implementar la generación y verificación del password verifier.
- [x] Introducir separación de dominio entre la derivación de la clave maestra y la generación del verificador de contraseña.
- [ ] Integrar la verificación de contraseña en la creación y autenticación del vault.
- [ ] Completar el flujo de desbloqueo del vault.

### Fase 5 — Flujos de aplicación

- [x] Implementar la versión inicial de `VaultService`.
- [ ] Integrar el almacenamiento de metadatos del vault en `VaultService`.
- [ ] Coordinar la creación del vault y sus metadatos.
- [ ] Implementar la gestión de fallos y las operaciones de eliminación compensatoria.
- [ ] Completar los casos de uso de creación y desbloqueo del vault.
- [ ] Integrar la autenticación con `VaultSession`.

### Fase 6 — Interfaz de usuario

- [ ] Implementar la interfaz inicial de consola.
- [ ] Añadir comandos para crear y desbloquear el vault.
- [ ] Añadir comandos para gestionar credenciales.
- [ ] Mejorar la validación de entradas y la información proporcionada al usuario.

### Fase 7 — Desarrollo multiplataforma

- [ ] Evaluar la integración entre Java y Flutter.
- [ ] Diseñar una interfaz compartida para escritorio y dispositivos móviles.
- [ ] Evaluar el almacenamiento seguro específico de cada plataforma.
- [ ] Implementar compatibilidad con Windows, Linux y macOS.
- [ ] Evaluar la integración con Android e iOS.

### Fase 8 — Refuerzo de seguridad y preparación del lanzamiento

- [ ] Realizar una revisión de seguridad.
- [ ] Revisar el ciclo de vida de los datos sensibles.
- [ ] Implementar flujos de copia de seguridad y recuperación.
- [ ] Mejorar la gestión de errores y el registro de eventos.
- [ ] Realizar pruebas de integración más amplias.
- [ ] Preparar la documentación para producción.

---

## 🤝 Contribuciones

Las contribuciones, sugerencias y comentarios constructivos son bienvenidos.

Si deseas contribuir:

1. Haz un fork del repositorio.
2. Crea una rama para tu funcionalidad.
3. Implementa los cambios.
4. Añade o actualiza las pruebas.
5. Ejecuta las pruebas correspondientes.
6. Envía un pull request describiendo los cambios.

Ten en cuenta los siguientes principios:

- Sigue la estructura existente de Clean Architecture.
- Mantén la lógica del dominio independiente de la infraestructura.
- Utiliza puertos de aplicación para comunicarte con las implementaciones técnicas.
- Añade pruebas para los nuevos comportamientos.
- Evita introducir dependencias innecesarias.
- Documenta claramente las decisiones relacionadas con la seguridad.

---

## ⚠️ Aviso legal y de seguridad

Este proyecto es un proyecto educativo de desarrollo de software y todavía se encuentra en desarrollo activo.

No es un gestor de contraseñas preparado para producción.

No lo utilices para almacenar contraseñas reales, información financiera ni otros datos sensibles.

Sus mecanismos de seguridad, el flujo de autenticación y las integraciones multiplataforma requieren más desarrollo, pruebas y una revisión de seguridad independiente.

---

## 📄 Licencia

La licencia del proyecto todavía no ha sido definida.

Hasta que se añada una licencia al repositorio, todos los derechos permanecen en manos del titular de los derechos de autor. No debe suponerse que existen permisos para redistribuir, modificar o utilizar comercialmente el proyecto.