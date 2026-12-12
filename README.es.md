# 🔐 Password Manager

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

Una aplicación multiplataforma para gestionar credenciales de forma segura. El proyecto comienza como una aplicación de consola desarrollada en Java y evolucionará hacia una interfaz gráfica multiplataforma utilizando Flutter y Dart.

## 🚀 Funcionalidades

<details>
<summary>✅ Funcionalidades completadas (37)</summary>

- [x] Configuración inicial del proyecto Java con Maven.
- [x] Configuración del repositorio Git y GitHub.
- [x] Menú básico de consola.
- [x] Documentación JavaDoc.
- [x] Estructura del proyecto basada en Clean Architecture.
- [x] Entidad `Credential` con validaciones.
- [x] Generación automática de UUID.
- [x] Fecha de creación automática.
- [x] Campo de notas opcional.
- [x] Eliminación automática de espacios exteriores en los campos de servicio y usuario.
- [x] Configuración de JUnit 5.
- [x] Tests parametrizados para validar campos obligatorios.
- [x] Interfaz `CredentialRepository`.
- [x] Operación `CredentialRepository.findAll()`.
- [x] Servicio de aplicación `CreateCredentialService`.
- [x] Inyección de dependencias mediante constructor.
- [x] Tests unitarios para la entidad `Credential`.
- [x] Tests unitarios para `CreateCredentialService`.
- [x] Implementación de un repositorio falso para testing.
- [x] Validación de dependencias y datos antes de guardar credenciales.
- [x] Implementación del cifrado AES-GCM.
- [x] Generación de IV aleatorio mediante `SecureRandom`.
- [x] Descifrado AES-GCM con verificación de autenticidad.
- [x] Validación de claves AES-256, rechazando claves de otros tamaños.
- [x] Implementación de derivación de clave maestra mediante PBKDF2-HMAC-SHA-256.
- [x] Tests unitarios para `CredentialEncryptor`.
- [x] Tests unitarios para la derivación de claves PBKDF2 y generación de salt.
- [x] Tests de validación de contraseña maestra y salt.
- [x] Tests de integración entre `MasterKeyDeriver` y `CredentialEncryptor`.
- [x] Implementación de `InMemoryCredentialRepository`.
- [x] Tests unitarios para `InMemoryCredentialRepository`.
- [x] Incorporación de Jackson Databind para el procesamiento JSON.
- [x] Modelo de almacenamiento `EncryptedCredentialData` con copia defensiva de los datos cifrados.
- [x] Modelo de datos `VaultFile` con versión de formato, salt y credenciales cifradas.
- [x] Validaciones y copias defensivas del salt y de la colección de credenciales de `VaultFile`.
- [x] Tests unitarios para `EncryptedCredentialData`, incluyendo validaciones y copias defensivas.
- [x] Tests unitarios para `VaultFile`, incluyendo validaciones, copias defensivas e inmutabilidad de la colección de credenciales.

</details>

<details>
<summary>📋 Funcionalidades planificadas (6)</summary>

- [ ] Implementar persistencia local de credenciales cifradas mediante JSON.
- [ ] Implementar autenticación mediante contraseña maestra.
- [ ] Desarrollar un generador seguro de contraseñas.
- [ ] Implementar búsqueda y filtrado de credenciales.
- [ ] Desarrollar una interfaz gráfica multiplataforma utilizando Flutter y Dart.
- [ ] Añadir nuevas funcionalidades de seguridad y gestión de credenciales.

</details>

## 🏗️ Arquitectura del proyecto

El proyecto sigue los principios de **Clean Architecture**, separando las responsabilidades en diferentes capas para mejorar el mantenimiento, la capacidad de realizar pruebas y el desarrollo futuro.

| Capa | Responsabilidad |
|---|---|
| Domain | Entidades, reglas de negocio e interfaces de repositorio. |
| Application | Casos de uso y lógica de aplicación. |
| Infrastructure | Implementaciones técnicas, cifrado y persistencia. |
| Presentation | Interacción con el usuario e interfaz de consola. |

### Dirección de las dependencias

Las dependencias deben apuntar hacia el interior de la arquitectura, es decir, hacia el núcleo de la aplicación. Las capas externas pueden depender de las abstracciones internas, pero la capa de dominio no debe depender de detalles de infraestructura o presentación.

## 💾 Estrategia de persistencia

La implementación de la persistencia se está desarrollando progresivamente para mantener una arquitectura fácil de probar y comprender.

### Repositorio en memoria

La primera implementación concreta del repositorio es `InMemoryCredentialRepository`, ubicada en el paquete de persistencia de infraestructura.

Su objetivo es proporcionar una implementación sencilla que almacene credenciales en memoria mientras la aplicación está en ejecución.

Esta implementación permite que los servicios de aplicación trabajen con un repositorio concreto sin introducir todavía operaciones con archivos ni almacenamiento permanente.

**Características de la implementación actual:**

<details>
<summary>📦 Características del repositorio en memoria</summary>

- Implementa la interfaz `CredentialRepository`.
- Utiliza un `ArrayList` para almacenar credenciales en memoria.
- Implementa `save()` para añadir credenciales a la colección interna.
- Rechaza credenciales nulas mediante `Objects.requireNonNull()`.
- Implementa `findAll()` para recuperar todas las credenciales almacenadas.
- Devuelve una copia inmodificable de la colección mediante `List.copyOf()`.
- Devuelve una lista vacía cuando no hay credenciales almacenadas.
- Conserva el orden de inserción.
- No proporciona almacenamiento permanente.
- Los datos almacenados se pierden cuando termina la ejecución de la aplicación.
- No es thread-safe y está pensado para el flujo actual de ejecución en un único hilo.

</details>

### Funcionamiento de `save()`

La operación `save()` es responsable de añadir una credencial al repositorio.

En la implementación actual, el repositorio trabaja en memoria. Esto significa que la credencial se añade a una colección interna de Java, pero no se escribe en un archivo ni en una base de datos.

<details>
<summary>➕ Mostrar el flujo de save()</summary>

1. **La aplicación solicita guardar una credencial.**

   Un servicio de aplicación, como `CreateCredentialService`, recibe los datos de la credencial y crea un objeto del dominio `Credential`.

2. **El servicio llama al repositorio.**

   El servicio utiliza la abstracción `CredentialRepository` e invoca `save()` pasando la nueva credencial.

3. **El repositorio valida la entrada.**

   `InMemoryCredentialRepository` utiliza `Objects.requireNonNull()` para rechazar una credencial nula.

4. **La credencial se añade a la colección interna.**

   El repositorio ejecuta `credentials.add(credential)`, almacenando el objeto en su `ArrayList` interno.

5. **La operación termina.**

   La credencial permanece disponible a través de esa instancia del repositorio mientras la aplicación siga ejecutándose.

**Importante:** esta implementación no cifra la credencial ni la guarda de forma permanente. Es una implementación en memoria que permite establecer y probar el contrato del repositorio.

</details>

### Funcionamiento de `findAll()`

La operación `findAll()` permite recuperar todas las credenciales que están almacenadas actualmente en el repositorio.

La implementación devuelve una instantánea (*snapshot*) de la colección en lugar de exponer directamente la colección interna.

<details>
<summary>📥 Mostrar el flujo de findAll()</summary>

1. **La aplicación solicita todas las credenciales almacenadas.**

   Un componente que necesita recuperar credenciales invoca `findAll()` a través de la interfaz `CredentialRepository`.

2. **El repositorio accede a su colección interna.**

   `InMemoryCredentialRepository` consulta las credenciales almacenadas en su `ArrayList` interno.

3. **El repositorio crea una instantánea.**

   Utiliza `List.copyOf(credentials)` para crear una lista inmodificable que contiene los elementos almacenados en ese momento.

4. **Se devuelve la instantánea.**

   El código que realizó la llamada recibe la lista y puede recorrer sus credenciales, pero no puede añadir ni eliminar elementos a través de esa lista.

5. **El repositorio conserva el control de su colección.**

   Los cambios realizados posteriormente en el repositorio no modifican el contenido de una lista que ya se había devuelto.

Si no hay credenciales almacenadas, `findAll()` devuelve una lista vacía en lugar de `null`.

**Importante:** `List.copyOf()` crea una copia superficial (*shallow copy*). La estructura de la lista es independiente e inmodificable, pero los objetos `Credential` individuales no se clonan.

</details>

**Detalle importante de la implementación:**

`List.copyOf()` impide que quien recibe la lista añada o elimine elementos a través de ella. Sin embargo, crea una copia superficial: los objetos `Credential` individuales no se clonan.

### ¿Qué es una bóveda (*Vault*)?

Una **bóveda** es el contenedor lógico que agrupa la información necesaria para gestionar de forma segura una colección de credenciales.

En lugar de tratar cada credencial como un archivo independiente, la aplicación utilizará una única estructura de bóveda para organizar los registros de credenciales cifradas y la información criptográfica necesaria para acceder a ellos.

La bóveda está diseñada para contener:

- Una versión del formato, que identifica la estructura de los datos almacenados.
- Un salt criptográfico, utilizado para derivar la clave de cifrado a partir de la contraseña maestra.
- Una colección de registros de credenciales cifradas.

La bóveda **no necesita almacenar la contraseña maestra ni la clave de cifrado derivada**.

#### Funcionamiento previsto de la bóveda

El flujo previsto será el siguiente:

1. **Creación de la bóveda:** cuando se crea una nueva bóveda, la aplicación genera un salt criptográfico aleatorio.
2. **Introducción de la contraseña maestra:** el usuario proporciona la contraseña maestra que protegerá el acceso a la bóveda.
3. **Derivación de la clave:** `MasterKeyDeriver` combina la contraseña maestra con el salt de la bóveda mediante PBKDF2-HMAC-SHA-256 para obtener una clave AES-256.
4. **Cifrado de credenciales:** `CredentialEncryptor` utiliza la clave derivada para cifrar la información de las credenciales.
5. **Almacenamiento de la bóveda:** la estructura de la bóveda almacena el salt y los registros de credenciales cifradas.
6. **Desbloqueo de la bóveda:** cuando el usuario vuelve a abrir esa misma bóveda, la aplicación lee el salt existente y vuelve a derivar la clave utilizando la contraseña maestra introducida.
7. **Descifrado de credenciales:** si la clave derivada es la correcta, la aplicación podrá descifrar las credenciales almacenadas.

El salt debe reutilizarse al desbloquear una misma bóveda. Generar un salt nuevo en cada desbloqueo produciría una clave derivada diferente e impediría descifrar los datos existentes.

Este es el diseño previsto. El flujo completo de creación, desbloqueo y persistencia de archivos de la bóveda todavía no está implementado.

### Modelo de almacenamiento de credenciales cifradas

El primer modelo de almacenamiento introducido para la futura persistencia JSON es `EncryptedCredentialData`, ubicado en el paquete de persistencia de infraestructura.

Su responsabilidad es representar una credencial individual en formato cifrado, manteniendo separada la estructura de persistencia del modelo de dominio.

**Características de la implementación actual:**

<details>
<summary>🔐 Modelo de almacenamiento de credenciales cifradas</summary>

- Utiliza un `record` de Java para representar una credencial cifrada.
- Almacena el UUID original de la credencial como identificador.
- Almacena los datos cifrados como un array de bytes.
- Incluye el Vector de Inicialización (IV) como parte de los datos cifrados.
- Rechaza identificadores de credencial nulos.
- Rechaza datos cifrados nulos.
- Crea una copia defensiva del array de datos cifrados durante la construcción.
- Devuelve una copia defensiva mediante el accessor `encryptedData()`.
- No realiza operaciones de cifrado ni descifrado por sí mismo.
- Delega las operaciones criptográficas en `CredentialEncryptor`.

</details>

Este modelo mantiene la representación de persistencia separada de la entidad de dominio `Credential`.

La copia defensiva es especialmente importante porque los arrays de Java son mutables. Aunque los campos de un `record` son finales, el contenido de un array puede modificarse. Copiar el array durante la construcción y al devolverlo impide que código externo pueda modificar directamente los datos cifrados internos.

### Modelo de datos de la bóveda

`VaultFile` representa la estructura completa de una bóveda de contraseñas. Está ubicado en el paquete de persistencia de infraestructura y está diseñado para servir como modelo raíz de la futura implementación de almacenamiento JSON.

Agrupa la versión del formato de la bóveda, el salt criptográfico y la colección de credenciales cifradas.

**Características de la implementación actual:**

<details>
<summary>🗄️ Modelo de datos de la bóveda</summary>

- Utiliza un `record` de Java para representar la estructura de la bóveda.
- Almacena la versión del formato de la bóveda como un entero.
- Almacena el salt criptográfico como un array de bytes.
- Almacena las credenciales cifradas como una lista de objetos `EncryptedCredentialData`.
- Rechaza versiones de formato que no sean positivas.
- Rechaza salts nulos.
- Exige que el salt contenga exactamente 16 bytes, de acuerdo con `MasterKeyDeriver`.
- Crea una copia defensiva del salt durante la construcción.
- Devuelve una copia defensiva mediante el accessor `salt()`.
- Utiliza `List.copyOf()` para crear una copia inmodificable de la colección de credenciales.
- Rechaza listas de credenciales nulas y elementos nulos.
- Permite una lista de credenciales vacía, lo que facilita representar bóvedas recién creadas.
- No realiza por sí mismo operaciones de serialización JSON ni de acceso a archivos.

</details>

La copia defensiva del salt es importante porque los arrays de Java son mutables. El constructor protege el array interno frente a modificaciones del array original, mientras que el accessor sobrescrito `salt()` impide que código externo modifique el array interno a través de la referencia devuelta.

La colección de credenciales también está protegida mediante `List.copyOf()`, que impide añadir o eliminar elementos a través de la lista original o de la lista devuelta.

Los elementos `EncryptedCredentialData` proporcionan su propia copia defensiva para los arrays de datos cifrados.

### Persistencia en archivos locales

La siguiente etapa introducirá persistencia local utilizando JSON como formato de almacenamiento.

El objetivo es guardar los datos de las credenciales cifradas para que sigan disponibles después de cerrar la aplicación.

Se ha añadido **Jackson Databind** como dependencia Maven para permitir la serialización y deserialización JSON. El proyecto ha compilado correctamente después de incorporar esta dependencia.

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

**Campos de la estructura prevista:**

- `formatVersion`: identifica la versión del formato de almacenamiento y permite realizar cambios futuros.
- `salt`: contiene el salt codificado en Base64, necesario para derivar la clave maestra al desbloquear la bóveda.
- `credentials`: contiene los registros de credenciales cifradas.
- `id`: identifica cada credencial mediante su UUID.
- `encryptedData`: contiene la información cifrada de la credencial, codificada en Base64 para poder almacenarla en JSON.

Toda la información de la credencial, incluyendo servicio, usuario, contraseña y notas, está destinada a cifrarse antes de almacenarse. El UUID se conserva como identificador fuera de los datos cifrados.

Los datos binarios cifrados mantendrán el formato que ya implementa `CredentialEncryptor`:

```text
[IV de 12 bytes][Texto cifrado + etiqueta de autenticación de 128 bits]
```

El IV se incluye junto con los datos cifrados porque es necesario para el descifrado y no necesita mantenerse en secreto.

**Responsabilidades previstas de los componentes criptográficos y de persistencia:**

- `MasterKeyDeriver` derivará la clave AES-256 a partir de la contraseña maestra y el salt de la bóveda.
- `CredentialEncryptor` cifrará y descifrará los datos de las credenciales.
- `EncryptedCredentialData` representará las credenciales cifradas individuales.
- `VaultFile` representará la estructura completa de los datos de la bóveda.
- Jackson serializará y deserializará la estructura JSON.
- La implementación de persistencia almacenará y recuperará el salt y los registros de credenciales cifradas.

La contraseña maestra y la clave AES derivada nunca deben almacenarse en el archivo JSON.

La persistencia local mediante JSON todavía no está implementada. La estructura anterior representa el diseño previsto, no un formato de archivo que ya esté funcionando.

## 🔒 Seguridad y cifrado

El proyecto implementa dos componentes criptográficos complementarios: cifrado autenticado mediante AES-256-GCM y derivación de claves a partir de una contraseña mediante PBKDF2-HMAC-SHA-256.

<details>
<summary>🔐 Cifrado y descifrado AES-256-GCM</summary>

El proyecto utiliza **AES-256-GCM** como algoritmo de cifrado autenticado.

Características de la implementación actual:

- AES-256 como algoritmo de cifrado simétrico, que requiere una clave secreta de 256 bits (32 bytes).
- Se rechazan claves AES que no contengan exactamente 32 bytes.
- Modo GCM para proporcionar confidencialidad, integridad y autenticidad.
- Transformación `AES/GCM/NoPadding`.
- Vector de Inicialización (IV) de 96 bits (12 bytes).
- Etiqueta de autenticación de 128 bits.
- Generación de un nuevo IV aleatorio mediante `SecureRandom` para cada operación de cifrado.
- El IV se almacena junto al texto cifrado porque no necesita mantenerse en secreto.
- Verificación de autenticidad AES-GCM durante el descifrado.
- Detección de modificaciones no autorizadas en los datos cifrados.
- Rechazo del descifrado cuando se utiliza una clave AES incorrecta.
- Rechazo de claves AES-128 y AES-192 tanto durante el cifrado como durante el descifrado.

El formato de los datos cifrados es:

```text
[IV de 12 bytes][Texto cifrado + etiqueta de autenticación de 128 bits]
```

El componente `CredentialEncryptor` es responsable de las operaciones de cifrado y descifrado.

</details>

<details>
<summary>🔑 Derivación de la clave maestra mediante PBKDF2</summary>

El componente `MasterKeyDeriver` deriva claves secretas AES-256 a partir de una contraseña maestra utilizando **PBKDF2 con HMAC-SHA-256**.

Características de la implementación actual:

- Genera salts criptográficamente seguros de 16 bytes (128 bits) mediante `SecureRandom`.
- Valida las contraseñas maestras y rechaza valores nulos, vacíos o que contengan únicamente espacios en blanco.
- Valida los salts y exige exactamente 16 bytes.
- Utiliza `PBKDF2WithHmacSHA256` como algoritmo de derivación de claves.
- Utiliza un número de iteraciones de 600.000.
- Deriva una clave de 256 bits (32 bytes), compatible con `CredentialEncryptor`.
- Utiliza `PBEKeySpec` para proporcionar la contraseña, el salt, el número de iteraciones y la longitud de clave solicitada al algoritmo de derivación.
- Utiliza `SecretKeyFactory` para realizar la derivación PBKDF2.
- Utiliza `SecretKeySpec` para representar los bytes derivados como una clave secreta AES.
- Limpia la copia interna de la contraseña mantenida por `PBEKeySpec` después del intento de derivación.
- Sobrescribe el array temporal de bytes de la clave derivada después de crear la clave secreta AES.
- Convierte los fallos criptográficos en `IllegalStateException`, conservando la excepción original como causa.

### Gestión del salt

El salt no es secreto y puede almacenarse junto a los datos cifrados de la bóveda o sus metadatos.

- Se genera un nuevo salt aleatorio al crear una nueva bóveda.
- El salt almacenado anteriormente debe reutilizarse al desbloquear esa misma bóveda.
- Se debe generar un salt nuevo al crear otra bóveda o establecer intencionadamente un nuevo contexto de derivación de clave.
- Generar un salt nuevo en cada intento de desbloqueo produciría una clave derivada diferente e impediría descifrar los datos existentes.

### Número de iteraciones

El número actual de iteraciones está establecido en 600.000 como valor de configuración inicial. Todavía no se ha evaluado mediante pruebas de rendimiento ni se ha establecido como configuración definitiva del proyecto. Su idoneidad deberá revisarse de acuerdo con las recomendaciones de seguridad vigentes y medirse en el entorno de destino.

### Gestión de datos sensibles

El código que realiza la llamada sigue siendo responsable de limpiar el array original de contraseña `char[]` cuando ya no sea necesario.

Limpiar los arrays temporales reduce la exposición de datos sensibles en memoria, pero no garantiza que todas las copias internas hayan sido eliminadas.

La autenticación mediante contraseña maestra y la persistencia local de credenciales cifradas todavía no están implementadas.

La seguridad global también dependerá de la gestión de claves y de la protección de los datos locales.

</details>

## 🧪 Testing

El proyecto utiliza **JUnit 5** para realizar pruebas unitarias.

Los tests siguen el patrón **Arrange-Act-Assert (AAA)**:

1. **Arrange:** preparar los datos y objetos necesarios para la prueba.
2. **Act:** ejecutar el comportamiento que se quiere comprobar.
3. **Assert:** verificar que el resultado coincide con el esperado.

Los detalles de los tests están organizados por clase:

<details>
<summary>🧪 CredentialTest</summary>

Tests unitarios para la entidad `Credential`.

- Verificar la creación de credenciales válidas.
- Comprobar que se generan identificadores únicos.
- Verificar la fecha de creación.
- Validar los campos obligatorios (`service`, `username` y `password`).
- Comprobar que el campo `notes` acepta valores nulos, vacíos y en blanco.
- Comprobar los mensajes de excepción esperados.

</details>

<details>
<summary>🧪 CreateCredentialServiceTest</summary>

Tests unitarios para el servicio de aplicación `CreateCredentialService`.

- Verificar que se crea y guarda una credencial.
- Comprobar que el repositorio recibe la credencial creada.
- Validar los campos obligatorios.
- Verificar que las credenciales no válidas no se guardan.
- Comprobar el comportamiento cuando el repositorio es nulo.
- Verificar los mensajes de excepción esperados.

Se utiliza un `FakeCredentialRepository` para comprobar las interacciones con el repositorio sin necesitar una implementación real de persistencia. Implementa `findAll()` devolviendo una lista vacía porque la recuperación de credenciales no es necesaria en estos tests del servicio.

</details>

<details>
<summary>🧪 CredentialEncryptorTest</summary>

Tests unitarios para el componente `CredentialEncryptor`.

**Tests de cifrado:**

- Verificar que el cifrado de datos se realiza correctamente.
- Comprobar la longitud esperada de los datos cifrados.
- Verificar que cada operación de cifrado genera un IV diferente.
- Comprobar que dos operaciones de cifrado producen resultados diferentes.
- Verificar que se rechaza un texto original nulo.
- Verificar que se rechazan claves secretas nulas.
- Verificar que se rechazan claves secretas que no son AES.
- Verificar que se rechazan claves AES-128.
- Verificar que se rechazan claves AES-192.

**Tests de descifrado:**

- Verificar que el descifrado de datos se realiza correctamente.
- Comprobar que los datos descifrados coinciden con el texto original.
- Verificar que se rechazan datos cifrados nulos.
- Verificar que se rechazan claves secretas nulas.
- Verificar que se rechazan claves secretas que no son AES.
- Verificar que se rechazan datos cifrados con una longitud inferior a la mínima necesaria.
- Verificar que se detectan las modificaciones en los datos cifrados.
- Verificar que se rechaza el descifrado con una clave AES diferente.
- Verificar que se rechazan claves AES-128.
- Verificar que se rechazan claves AES-192.

</details>

<details>
<summary>🧪 MasterKeyDeriverTest</summary>

Tests unitarios para el componente `MasterKeyDeriver`.

**Tests de generación de salt:**

- Verificar que los salts generados contienen exactamente 16 bytes (128 bits).
- Verificar que operaciones consecutivas de generación de salt producen valores diferentes.
- Verificar que cada operación de generación devuelve un array independiente.

Estos tests verifican el comportamiento esperado del mecanismo de generación aleatoria de salts. La generación aleatoria no puede garantizar matemáticamente que nunca se produzcan colisiones.

**Tests de derivación de claves:**

- Verificar que se devuelve una clave secreta AES-256 válida.
- Verificar que la misma contraseña maestra y el mismo salt producen la misma clave derivada.
- Verificar que salts diferentes producen claves derivadas diferentes.
- Verificar que la clave derivada siempre contiene 256 bits (32 bytes).
- Verificar que el array original de la contraseña maestra no se modifica.
- Verificar que las operaciones repetidas de derivación no modifican la contraseña maestra original.

**Tests de validación de contraseña maestra y salt:**

- Verificar que se rechazan contraseñas maestras nulas.
- Verificar que se rechazan contraseñas maestras vacías.
- Verificar que se rechazan contraseñas maestras que contienen únicamente espacios en blanco.
- Verificar que se rechazan salts nulos.
- Verificar que se rechazan salts con una longitud no válida.
- Verificar que un salt no válido no provoca modificaciones en el array original de la contraseña maestra.

**Tests de integración:**

- Verificar que una clave AES-256 derivada funciona correctamente con `CredentialEncryptor` para cifrar y descifrar datos.
- Verificar que una clave derivada de una contraseña maestra diferente no puede descifrar datos cifrados con la clave derivada original.

</details>

<details>
<summary>🧪 InMemoryCredentialRepositoryTest</summary>

Tests unitarios para la implementación `InMemoryCredentialRepository`.

- Verificar que un repositorio recién creado devuelve una lista vacía.
- Verificar que una credencial válida se almacena correctamente.
- Verificar que se pueden almacenar varias credenciales.
- Verificar que se conserva el orden de inserción.
- Verificar que se rechaza una credencial nula al guardarla.
- Verificar que la lista devuelta por `findAll()` no se puede modificar.
- Verificar que cada lista devuelta es una instantánea independiente de la colección del repositorio.

</details>

<details>
<summary>🧪 EncryptedCredentialDataTest</summary>

Tests unitarios para el `record` `EncryptedCredentialData`.

- Verificar que se puede crear un registro con un UUID y datos cifrados válidos.
- Verificar que los identificadores de credencial nulos se rechazan con `IllegalArgumentException`.
- Verificar que los datos cifrados nulos se rechazan con `IllegalArgumentException`.
- Verificar que el constructor crea una copia defensiva del array de datos cifrados.
- Verificar que el accessor `encryptedData()` devuelve una copia defensiva y no expone el array interno.

Estos tests garantizan que los datos cifrados de las credenciales no puedan modificarse mediante referencias externas a los arrays.

**Total: 5 tests.**

</details>

<details>
<summary>🧪 VaultFileTest</summary>

Tests unitarios para el `record` `VaultFile`.

- Verificar que se puede crear una bóveda con una versión de formato, un salt y una lista de credenciales válidos.
- Verificar que se rechazan las versiones de formato cero y negativas.
- Verificar que se rechaza un salt criptográfico nulo.
- Verificar que se rechazan salts con una longitud inferior o superior a 16 bytes.
- Verificar que se rechaza una lista de credenciales nula.
- Verificar que se rechaza una lista de credenciales que contiene un elemento nulo.
- Verificar que el constructor crea una copia defensiva del salt criptográfico.
- Verificar que el accessor `salt()` devuelve una copia defensiva.
- Verificar que la colección de credenciales devuelta por el registro no se puede modificar.
- Verificar que se puede crear una bóveda con una lista de credenciales vacía.

Estos tests garantizan que la estructura de datos de la bóveda valida sus componentes obligatorios y protege sus datos mutables frente a modificaciones externas no deseadas.

**Total: 10 tests.**

</details>

### Ejecución de los tests

Para ejecutar todos los tests unitarios desde el directorio raíz del proyecto:

```bash
mvn clean test
```

Para ejecutar únicamente los tests del repositorio en memoria:

```bash
mvn -Dtest=InMemoryCredentialRepositoryTest test
```

Para ejecutar únicamente los tests de los datos de credenciales cifradas:

```bash
mvn -Dtest=EncryptedCredentialDataTest test
```

Para ejecutar únicamente los tests de la estructura de la bóveda:

```bash
mvn -Dtest=VaultFileTest test
```

### Compilación del proyecto

Para limpiar los archivos de compilaciones anteriores y compilar el proyecto:

```bash
mvn clean compile
```

El proyecto compila correctamente con Java 17. Las suites de tests existentes, incluidos los 5 tests de `EncryptedCredentialData` y los 10 tests de `VaultFile`, han superado sus ciclos de verificación.

## 📁 Estructura del proyecto

<details>
<summary>📂 Mostrar estructura de directorios</summary>

```text
password-manager/
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── passwordmanager/
│   │               │
│   │               ├── Main.java
│   │               │
│   │               ├── domain/
│   │               │   ├── model/
│   │               │   │   └── Credential.java
│   │               │   │
│   │               │   └── repository/
│   │               │       └── CredentialRepository.java
│   │               │
│   │               ├── application/
│   │               │   └── service/
│   │               │       └── CreateCredentialService.java
│   │               │
│   │               ├── infrastructure/
│   │               │   ├── persistence/
│   │               │   │   ├── EncryptedCredentialData.java
│   │               │   │   ├── InMemoryCredentialRepository.java
│   │               │   │   └── VaultFile.java
│   │               │   │
│   │               │   └── security/
│   │               │       ├── CredentialEncryptor.java
│   │               │       └── MasterKeyDeriver.java
│   │               │
│   │               └── presentation/
│   │                   └── console/
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── passwordmanager/
│                   │
│                   ├── domain/
│                   │   └── model/
│                   │       └── CredentialTest.java
│                   │
│                   ├── application/
│                   │   └── service/
│                   │       └── CreateCredentialServiceTest.java
│                   │
│                   └── infrastructure/
│                       ├── persistence/
│                       │   ├── EncryptedCredentialDataTest.java
│                       │   ├── InMemoryCredentialRepositoryTest.java
│                       │   └── VaultFileTest.java
│                       │
│                       └── security/
│                           ├── CredentialEncryptorTest.java
│                           └── MasterKeyDeriverTest.java
│
├── .gitignore
├── pom.xml
├── README.md
└── README.es.md
```

</details>

## 🛠️ Tecnologías

- **Java 17:** lenguaje principal de desarrollo.
- **Maven:** gestión de dependencias y compilación del proyecto.
- **Jackson Databind:** serialización y deserialización JSON (añadido para la futura implementación de persistencia local).
- **JUnit 5:** framework de testing.
- **Java Cryptography Architecture (JCA):** API criptográfica de Java.
- **PBKDF2-HMAC-SHA-256:** derivación de claves basada en contraseñas.
- **AES-256-GCM:** cifrado autenticado.
- **Git y GitHub:** control de versiones y alojamiento del repositorio.
- **IntelliJ IDEA:** entorno de desarrollo integrado.

## 📚 Documentación

El código fuente incluye documentación JavaDoc en inglés, que describe clases, métodos, parámetros, valores de retorno, excepciones y detalles relevantes de implementación.

La configuración de JavaDoc incluye los miembros privados para que la documentación de la implementación esté disponible.

Para generar la documentación JavaDoc desde el directorio raíz del proyecto:

```bash
mvn clean javadoc:javadoc
```

El objetivo `clean` elimina los archivos de compilaciones anteriores antes de generar la documentación actualizada. Esto ayuda a evitar que permanezcan archivos JavaDoc antiguos en el directorio de salida.

La documentación generada está disponible en:

```text
target/reports/apidocs/index.html
```

## 🎯 Objetivos de aprendizaje

Este proyecto tiene como objetivo desarrollar conocimientos prácticos sobre:

- Arquitectura de software y separación de responsabilidades.
- Principios SOLID y diseño orientado a objetos.
- Inyección de dependencias.
- Tests unitarios y tests parametrizados.
- Programación segura y criptografía aplicada.
- Derivación de claves criptográficas basada en contraseñas.
- Serialización y deserialización JSON.
- Persistencia local de datos.
- Desarrollo multiplataforma con Flutter y Dart.
- Flujos de trabajo profesionales con Git y GitHub.

## ⚠️ Aviso de seguridad

Este proyecto tiene fines educativos. No debe utilizarse para almacenar contraseñas reales ni información sensible hasta que se hayan implementado, probado y revisado todas las medidas de seguridad necesarias.

---

**Estado del proyecto:** En desarrollo 🚧