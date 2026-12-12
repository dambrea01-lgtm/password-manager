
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
- [x] Generación automática de fecha de creación.
- [x] Campo opcional para notas.
- [x] Eliminación automática de espacios al principio y al final de los campos de servicio y usuario.
- [x] Configuración de JUnit 5.
- [x] Tests parametrizados para validar los campos obligatorios.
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
- [x] Implementación de derivación de claves maestras mediante PBKDF2-HMAC-SHA-256.
- [x] Tests unitarios para `CredentialEncryptor`.
- [x] Tests unitarios para la derivación de claves PBKDF2 y generación de salt.
- [x] Tests de validación de contraseña maestra y salt.
- [x] Tests de integración entre `MasterKeyDeriver` y `CredentialEncryptor`.
- [x] Implementación de `InMemoryCredentialRepository`.
- [x] Tests unitarios para `InMemoryCredentialRepository`.
- [x] Añadida la dependencia Jackson Databind para el procesamiento JSON.
- [x] Modelo de almacenamiento `EncryptedCredentialData` con copia defensiva de los datos cifrados.
- [x] Modelo de datos `VaultFile` con versión del formato, salt y credenciales cifradas.
- [x] Validación de `VaultFile` y copias defensivas de su salt y colección de credenciales.
- [x] Tests unitarios para `EncryptedCredentialData`, incluyendo validaciones y copias defensivas.
- [x] Tests unitarios para `VaultFile`, incluyendo validaciones, copias defensivas y colección de credenciales no modificable.

</details>

<details>
<summary>📋 Funcionalidades planificadas (6)</summary>

- [ ] Implementar persistencia local de credenciales cifradas mediante JSON.
- [ ] Implementar autenticación mediante contraseña maestra.
- [ ] Desarrollar un generador seguro de contraseñas.
- [ ] Implementar búsqueda y filtrado de credenciales.
- [ ] Desarrollar una interfaz gráfica multiplataforma con Flutter y Dart.
- [ ] Añadir más funcionalidades de seguridad y gestión de credenciales.

</details>

## 🏗️ Arquitectura del proyecto

El proyecto sigue los principios de **Clean Architecture**, separando las responsabilidades en diferentes capas para mejorar el mantenimiento, la capacidad de testing y el desarrollo futuro.

| Capa | Responsabilidad |
|---|---|
| Domain | Entidades, reglas de negocio e interfaces de repositorio. |
| Application | Casos de uso y lógica de aplicación. |
| Infrastructure | Implementaciones técnicas, cifrado y persistencia. |
| Presentation | Interacción con el usuario e interfaz de consola. |

### Dirección de las dependencias

Las dependencias deben dirigirse hacia el interior de la arquitectura, hacia su núcleo. Las capas externas pueden depender de las abstracciones internas, pero la capa de dominio no debe depender de detalles de infraestructura o presentación.

## 💾 Estrategia de persistencia

La implementación de persistencia se está desarrollando progresivamente para mantener una arquitectura fácil de probar y comprender.

### Repositorio en memoria

La primera implementación concreta del repositorio es `InMemoryCredentialRepository`, ubicada en el paquete de persistencia de infraestructura.

Su finalidad es proporcionar una implementación sencilla que almacena las credenciales en memoria mientras la aplicación está en ejecución.

**Características de la implementación actual:**

<details>
<summary>📦 Características del repositorio en memoria</summary>

- Implementa la interfaz `CredentialRepository`.
- Utiliza un `ArrayList` para almacenar credenciales en memoria.
- Implementa `save()` para añadir credenciales a la colección interna.
- Rechaza credenciales nulas mediante `Objects.requireNonNull()`.
- Implementa `findAll()` para recuperar todas las credenciales almacenadas.
- Devuelve una copia no modificable de la colección mediante `List.copyOf()`.
- Devuelve una lista vacía cuando no hay credenciales almacenadas.
- Conserva el orden de inserción.
- No proporciona almacenamiento permanente.
- Los datos almacenados se pierden cuando termina la aplicación.
- No es thread-safe y está pensado para el flujo actual de ejecución en un único hilo.

</details>

**Detalle importante de implementación:**

`List.copyOf()` impide que los llamadores añadan o eliminen elementos a través de la lista devuelta. Sin embargo, crea una copia superficial: los objetos `Credential` individuales no se clonan.

### Modelo de almacenamiento de credenciales cifradas

El primer modelo de almacenamiento introducido para la futura persistencia JSON es `EncryptedCredentialData`, ubicado en el paquete de persistencia de infraestructura.

Su responsabilidad es representar una credencial individual en formato cifrado, separando la estructura de persistencia del modelo de dominio.

**Características de la implementación actual:**

<details>
<summary>🔐 Modelo de almacenamiento de credenciales cifradas</summary>

- Utiliza un record de Java para representar una credencial cifrada.
- Almacena el UUID original de la credencial como identificador.
- Almacena los datos cifrados como un array de bytes.
- Incluye el Vector de Inicialización (IV) como parte de los datos cifrados.
- Rechaza identificadores nulos.
- Rechaza datos cifrados nulos.
- Crea una copia defensiva de los datos cifrados durante la construcción.
- Devuelve una copia defensiva mediante el accesor `encryptedData()`.
- No realiza operaciones de cifrado ni descifrado por sí mismo.
- Delega las operaciones criptográficas en `CredentialEncryptor`.

</details>

Este modelo mantiene separada la representación de persistencia de la entidad de dominio `Credential`.

La copia defensiva es especialmente importante porque los arrays de Java son mutables. Aunque los campos de un record son finales, el contenido de un array puede modificarse. Copiar el array durante la construcción y al devolverlo evita que código externo pueda modificar directamente los datos cifrados internos.

### Modelo de datos del archivo de la bóveda

`VaultFile` representa la estructura completa de una bóveda de contraseñas. Está ubicado en el paquete de persistencia de infraestructura y está diseñado para servir como modelo raíz de la futura implementación de almacenamiento JSON.

Agrupa la versión del formato de la bóveda, el salt criptográfico y la colección de credenciales cifradas.

**Características de la implementación actual:**

<details>
<summary>🗄️ Modelo de datos del archivo de la bóveda</summary>

- Utiliza un record de Java para representar la estructura de la bóveda.
- Almacena la versión del formato como un entero.
- Almacena el salt criptográfico como un array de bytes.
- Almacena las credenciales cifradas como una lista de objetos `EncryptedCredentialData`.
- Rechaza versiones del formato que no sean positivas.
- Rechaza salts nulos.
- Exige que el salt contenga exactamente 16 bytes, coincidiendo con `MasterKeyDeriver`.
- Crea una copia defensiva del salt durante la construcción.
- Devuelve una copia defensiva mediante el accesor `salt()`.
- Utiliza `List.copyOf()` para crear una copia no modificable de la colección de credenciales.
- Rechaza listas de credenciales nulas y elementos nulos.
- Permite una lista de credenciales vacía, lo que facilita la creación de nuevas bóvedas.
- No realiza serialización JSON ni operaciones sobre archivos por sí mismo.

</details>

La copia defensiva del salt es importante porque los arrays de Java son mutables. El constructor protege el array interno frente a modificaciones del array original, mientras que el accesor sobrescrito `salt()` impide que los llamadores modifiquen el array interno a través de la referencia devuelta.

La colección de credenciales también está protegida mediante `List.copyOf()`, que impide añadir o eliminar elementos externamente a través de la lista original o de la lista devuelta.

Los elementos `EncryptedCredentialData` proporcionan su propia copia defensiva para los arrays de datos cifrados.

### Persistencia en archivos locales

La siguiente etapa introducirá persistencia local mediante archivos JSON.

El objetivo es almacenar los datos de las credenciales cifradas para que sigan disponibles después de cerrar la aplicación.

**Jackson Databind** se ha añadido como dependencia de Maven para permitir la serialización y deserialización JSON. El proyecto se ha compilado correctamente después de añadir esta dependencia.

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

**Campos de la estructura prevista:**

- `formatVersion`: identifica la versión del formato de almacenamiento y permite realizar cambios futuros.
- `salt`: contiene el salt codificado en Base64 necesario para derivar la clave maestra al desbloquear la bóveda.
- `credentials`: contiene los registros de credenciales cifradas.
- `id`: identifica cada credencial mediante su UUID.
- `encryptedData`: contiene la información cifrada de la credencial, codificada en Base64 para su almacenamiento JSON.

Toda la información de la credencial, incluyendo servicio, usuario, contraseña y notas, está prevista para ser cifrada antes de almacenarse. El UUID se conserva como identificador fuera de los datos cifrados.

Los datos binarios cifrados conservarán el formato ya implementado por `CredentialEncryptor`:

```text
[12-byte IV][Ciphertext + 128-bit Authentication Tag]
```

El IV se incluye junto con los datos cifrados porque es necesario para el descifrado y no necesita ser secreto.

#### Repositorio JSON previsto

La implementación prevista se denomina `JsonCredentialRepository` y estará ubicada en el paquete de persistencia de infraestructura.

Implementará la interfaz existente `CredentialRepository`, permitiendo que los servicios de aplicación utilicen la implementación JSON sin depender de sus detalles técnicos.

Está previsto que su constructor reciba cinco parámetros:

| Parámetro | Tipo | Responsabilidad |
|---|---|---|
| `filePath` | `Path` | Identifica la ubicación del archivo JSON de la bóveda. |
| `encryptionKey` | `SecretKey` | Proporciona la clave AES-256 derivada previamente. |
| `salt` | `byte[]` | Conserva el salt asociado a la bóveda. |
| `credentialEncryptor` | `CredentialEncryptor` | Realiza el cifrado y descifrado de credenciales. |
| `objectMapper` | `ObjectMapper` | Gestiona la serialización y deserialización JSON. |

El repositorio recibirá una clave de cifrado ya derivada. La gestión de la contraseña maestra y la derivación de claves permanecerán fuera del repositorio.

El salt también será proporcionado por el componente responsable de abrir o crear la bóveda. Esto es importante porque una bóveda existente debe leerse antes de derivar su clave: es necesario reutilizar el salt almacenado para obtener la clave AES correcta.

#### Comportamiento para bóvedas nuevas y existentes

El comportamiento previsto del repositorio será:

- Si el archivo JSON no existe, se inicializará una bóveda nueva con el salt proporcionado y una colección vacía de credenciales.
- Si el archivo ya existe, se cargará su información almacenada.
- Los datos de una bóveda existente nunca se sobrescribirán con un salt generado de nuevo.
- Se conservará el mismo salt al actualizar una bóveda existente.
- Un archivo inexistente se tratará como una bóveda nueva, mientras que los datos existentes malformados o inválidos producirán un error en lugar de devolver silenciosamente una colección vacía.

El nuevo salt será generado por el flujo de creación de la bóveda, no por el repositorio cada vez que se guarde o recupere una credencial.

#### Operación `save()` prevista

El repositorio implementará la operación `save(Credential credential)` definida por `CredentialRepository`.

El flujo previsto será:

1. Validar la credencial recibida.
2. Convertir la información de la credencial a una representación de bytes.
3. Cifrar esa información utilizando `CredentialEncryptor` y la clave AES-256 proporcionada.
4. Crear una instancia de `EncryptedCredentialData` utilizando el UUID original de la credencial y los bytes cifrados.
5. Conservar todas las credenciales cifradas almacenadas anteriormente.
6. Añadir el nuevo registro cifrado a la colección.
7. Crear un `VaultFile` actualizado, conservando la versión original del formato y el salt.
8. Serializar la bóveda completa mediante Jackson.
9. Escribir el archivo JSON actualizado.

Está previsto utilizar un archivo temporal antes de sustituir el archivo de la bóveda existente. Esto reduce el riesgo de dejar el archivo original escrito parcialmente si se produce un error durante una actualización. Las garantías exactas de sustitución dependerán del soporte del sistema de archivos.

#### Operación `findAll()` prevista

El repositorio implementará la operación `findAll()` definida por `CredentialRepository`.

El flujo previsto será:

1. Comprobar si existe el archivo de la bóveda.
2. Devolver una lista vacía si todavía no existe ningún archivo.
3. Leer el archivo JSON mediante Jackson.
4. Reconstruir el objeto `VaultFile`.
5. Recuperar sus registros de credenciales cifradas.
6. Descifrar cada credencial utilizando `CredentialEncryptor` y la clave proporcionada.
7. Reconstruir los objetos `Credential` originales.
8. Devolver la lista resultante.

Un archivo existente que esté vacío, corrupto o contenga datos inválidos no deberá tratarse silenciosamente como una bóveda vacía. En esos casos se notificarán los errores correspondientes.

#### Reconstrucción de las credenciales de dominio

Actualmente, el constructor de `Credential` genera automáticamente un UUID y una fecha de creación.

Sin embargo, al recuperar una credencial existente es necesario conservar su UUID original y su valor original de `createdAt`.

Por tanto, el modelo de dominio necesitará un mecanismo de reconstrucción adecuado que acepte el identificador y la fecha originales, manteniendo las reglas de validación existentes.

Este mecanismo no deberá generar una identidad ni una fecha de creación nuevas al restaurar una credencial previamente almacenada.

#### Separación de responsabilidades

Las responsabilidades previstas son:

| Componente | Responsabilidad |
|---|---|
| `MasterKeyDeriver` | Deriva la clave AES-256 a partir de la contraseña maestra y el salt de la bóveda. |
| `CredentialEncryptor` | Cifra y descifra los datos de las credenciales. |
| `EncryptedCredentialData` | Representa una credencial cifrada individual. |
| `VaultFile` | Representa la estructura completa de los datos de la bóveda. |
| `ObjectMapper` | Serializa y deserializa JSON. |
| `JsonCredentialRepository` | Implementa el almacenamiento y recuperación de credenciales. |
| Flujo de inicialización de la bóveda | Genera un nuevo salt o lee el salt existente antes de derivar la clave. |

La contraseña maestra y la clave AES derivada nunca deberán almacenarse en el archivo JSON.

**Estado de implementación:** Jackson ya está incluido como dependencia y los modelos de datos de persistencia han sido implementados y probados. Sin embargo, `JsonCredentialRepository`, las operaciones sobre archivos JSON, la reconstrucción de credenciales y la persistencia local completa todavía están planificados y no se han implementado.

## 🔒 Seguridad y cifrado

El proyecto implementa dos componentes criptográficos complementarios: cifrado autenticado mediante AES-256-GCM y derivación de claves maestras mediante PBKDF2-HMAC-SHA-256.

<details>
<summary>🔐 Cifrado y descifrado AES-256-GCM</summary>

El proyecto utiliza **AES-256-GCM** como algoritmo de cifrado autenticado.

Características de la implementación actual:

- AES-256 como algoritmo de cifrado simétrico, que requiere una clave secreta de 256 bits (32 bytes).
- Se rechazan las claves AES que no contienen exactamente 32 bytes.
- Modo GCM para proporcionar confidencialidad, integridad y autenticidad.
- Transformación `AES/GCM/NoPadding`.
- Vector de Inicialización (IV) de 96 bits (12 bytes).
- Etiqueta de autenticación de 128 bits.
- Generación de un nuevo IV aleatorio mediante `SecureRandom` para cada operación de cifrado.
- El IV se almacena junto al texto cifrado porque no necesita permanecer secreto.
- Verificación de autenticidad AES-GCM durante el descifrado.
- Detección de modificaciones no autorizadas en los datos cifrados.
- Rechazo del descifrado con una clave AES incorrecta.
- Rechazo de claves AES-128 y AES-192 durante el cifrado y el descifrado.

El formato de los datos cifrados es:

```text
[12-byte IV][Ciphertext + 128-bit Authentication Tag]
```

El componente `CredentialEncryptor` es responsable de las operaciones de cifrado y descifrado.

</details>

<details>
<summary>🔑 Derivación de la clave maestra mediante PBKDF2</summary>

El componente `MasterKeyDeriver` deriva claves secretas AES-256 a partir de una contraseña maestra utilizando **PBKDF2 con HMAC-SHA-256**.

Características de la implementación actual:

- Genera salts aleatorios criptográficamente seguros de 16 bytes (128 bits) mediante `SecureRandom`.
- Valida las contraseñas maestras y rechaza valores nulos, vacíos y compuestos únicamente por espacios en blanco.
- Valida los salts y exige exactamente 16 bytes.
- Utiliza `PBKDF2WithHmacSHA256` como algoritmo de derivación de claves.
- Utiliza un número de iteraciones de 600.000.
- Deriva una clave de 256 bits (32 bytes) compatible con `CredentialEncryptor`.
- Utiliza `PBEKeySpec` para proporcionar la contraseña, el salt, el número de iteraciones y la longitud de clave solicitada al algoritmo de derivación.
- Utiliza `SecretKeyFactory` para realizar la derivación PBKDF2.
- Utiliza `SecretKeySpec` para representar los bytes derivados como una clave secreta AES.
- Limpia la copia interna de la contraseña mantenida por `PBEKeySpec` después del intento de derivación.
- Sobrescribe el array temporal de bytes de la clave derivada después de crear la clave secreta AES.
- Convierte los errores criptográficos en `IllegalStateException`, conservando la excepción original como causa.

### Gestión del salt

El salt no es secreto y puede almacenarse junto a los datos cifrados de la bóveda o sus metadatos.

- Se genera un nuevo salt aleatorio al crear una bóveda.
- El salt almacenado anteriormente debe reutilizarse al desbloquear la misma bóveda.
- Debe generarse un nuevo salt al crear otra bóveda o establecer intencionadamente un nuevo contexto de derivación de clave.
- Generar un nuevo salt en cada intento de desbloqueo produciría una clave derivada diferente e impediría descifrar los datos existentes.

### Número de iteraciones

El número actual de iteraciones está establecido en 600.000 como valor de configuración inicial. Todavía no se ha evaluado mediante pruebas de rendimiento ni se ha establecido como configuración definitiva del proyecto. Su idoneidad deberá revisarse conforme a las recomendaciones de seguridad actuales y medirse en el entorno de destino.

### Gestión de datos sensibles

El código que llama a `MasterKeyDeriver` sigue siendo responsable de limpiar el array original de contraseña `char[]` cuando ya no sea necesario.

Limpiar los arrays temporales reduce la exposición de datos sensibles en memoria, pero no garantiza que todas las copias internas hayan sido eliminadas.

La autenticación mediante contraseña maestra y la persistencia local de credenciales cifradas todavía no están implementadas.

La seguridad global también dependerá de la gestión de claves y de la protección de los datos locales.

</details>

## 🧪 Testing

El proyecto utiliza **JUnit 5** para realizar tests unitarios.

Los tests siguen el patrón **Arrange-Act-Assert (AAA)**:

1. **Arrange:** Preparar los datos y objetos necesarios para el test.
2. **Act:** Ejecutar el comportamiento que se desea comprobar.
3. **Assert:** Verificar que el resultado coincide con el esperado.

Los detalles de los tests están organizados por clase:

<details>
<summary>🧪 CredentialTest</summary>

Tests unitarios para la entidad `Credential`.

- Verificar la creación de credenciales válidas.
- Comprobar que se generan identificadores únicos.
- Verificar la fecha de creación.
- Validar los campos obligatorios (`service`, `username` y `password`).
- Verificar que el campo `notes` acepta valores nulos, vacíos y compuestos por espacios.
- Comprobar los mensajes de excepción esperados.

</details>

<details>
<summary>🧪 CreateCredentialServiceTest</summary>

Tests unitarios para el servicio de aplicación `CreateCredentialService`.

- Verificar que se crea y guarda una credencial.
- Comprobar que el repositorio recibe la credencial creada.
- Validar los campos obligatorios.
- Verificar que las credenciales inválidas no se guardan.
- Comprobar el comportamiento cuando el repositorio es nulo.
- Verificar los mensajes de excepción esperados.

Se utiliza un `FakeCredentialRepository` para comprobar las interacciones con el repositorio sin necesitar una implementación real de persistencia. Su método `findAll()` devuelve una lista vacía porque la recuperación de credenciales no es necesaria en estos tests del servicio.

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
- Verificar que se rechazan datos cifrados con una longitud inferior a la mínima requerida.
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
- Verificar que cada operación de generación de salt devuelve un array independiente.

Estos tests verifican el comportamiento esperado del mecanismo de generación aleatoria de salts. La generación aleatoria no puede garantizar matemáticamente que nunca se produzcan colisiones.

**Tests de derivación de claves:**

- Verificar que se devuelve una clave secreta AES-256 válida.
- Verificar que la misma contraseña maestra y el mismo salt producen la misma clave derivada.
- Verificar que salts diferentes producen claves derivadas diferentes.
- Verificar que la clave derivada siempre contiene 256 bits (32 bytes).
- Verificar que el array original de contraseña maestra no se modifica.
- Verificar que las operaciones repetidas de derivación no modifican la contraseña maestra original.

**Tests de validación de contraseña maestra y salt:**

- Verificar que se rechazan contraseñas maestras nulas.
- Verificar que se rechazan contraseñas maestras vacías.
- Verificar que se rechazan contraseñas maestras compuestas únicamente por espacios en blanco.
- Verificar que se rechazan salts nulos.
- Verificar que se rechazan salts con una longitud incorrecta.
- Verificar que un salt inválido no provoca que se modifique el array original de contraseña maestra.

**Tests de integración:**

- Verificar que una clave AES-256 derivada funciona correctamente con `CredentialEncryptor` para cifrar y descifrar.
- Verificar que una clave derivada de una contraseña maestra diferente no puede descifrar datos cifrados con la clave derivada original.

</details>

<details>
<summary>🧪 InMemoryCredentialRepositoryTest</summary>

Tests unitarios para la implementación `InMemoryCredentialRepository`.

- Verificar que un repositorio recién creado devuelve una lista vacía.
- Verificar que una credencial válida se almacena correctamente.
- Verificar que se pueden almacenar múltiples credenciales.
- Verificar que se conserva el orden de inserción.
- Verificar que se rechaza guardar una credencial nula.
- Verificar que la lista devuelta por `findAll()` no es modificable.
- Verificar que cada lista devuelta es una instantánea independiente de la colección del repositorio.

</details>

<details>
<summary>🧪 EncryptedCredentialDataTest</summary>

Tests unitarios para el record `EncryptedCredentialData`.

- Verificar que se puede crear un registro con un UUID y datos cifrados válidos.
- Verificar que los identificadores nulos se rechazan mediante `IllegalArgumentException`.
- Verificar que los datos cifrados nulos se rechazan mediante `IllegalArgumentException`.
- Verificar que el constructor crea una copia defensiva del array de datos cifrados.
- Verificar que el accesor `encryptedData()` devuelve una copia defensiva y no expone el array interno.

Estos tests garantizan que los datos cifrados de las credenciales no puedan modificarse mediante referencias externas a los arrays.

**Total: 5 tests.**

</details>

<details>
<summary>🧪 VaultFileTest</summary>

Tests unitarios para el record `VaultFile`.

- Verificar que se puede crear una bóveda con una versión de formato, un salt y una lista de credenciales válidos.
- Verificar que se rechazan las versiones de formato cero y negativas.
- Verificar que se rechaza un salt criptográfico nulo.
- Verificar que se rechazan salts con menos o más de 16 bytes.
- Verificar que se rechaza una lista de credenciales nula.
- Verificar que se rechaza una lista de credenciales que contiene elementos nulos.
- Verificar que el constructor crea una copia defensiva del salt criptográfico.
- Verificar que el accesor `salt()` devuelve una copia defensiva.
- Verificar que la colección de credenciales devuelta por el record no es modificable.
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

- **Java 17:** Lenguaje principal de desarrollo.
- **Maven:** Gestión de dependencias y compilación del proyecto.
- **Jackson Databind:** Serialización y deserialización JSON (añadido para la futura implementación de persistencia local).
- **JUnit 5:** Framework de tests unitarios.
- **Java Cryptography Architecture (JCA):** API criptográfica de Java.
- **PBKDF2-HMAC-SHA-256:** Derivación de claves basada en contraseñas.
- **AES-256-GCM:** Cifrado autenticado.
- **Git y GitHub:** Control de versiones y alojamiento del repositorio.
- **IntelliJ IDEA:** Entorno de desarrollo integrado.

## 📚 Documentación

El código fuente incluye documentación JavaDoc en inglés, que describe las clases, métodos, parámetros, valores devueltos, excepciones y detalles relevantes de implementación.

La configuración de JavaDoc incluye los miembros privados para que la documentación de la implementación también esté disponible.

Para generar la documentación JavaDoc desde el directorio raíz del proyecto:

```bash
mvn clean javadoc:javadoc
```

El objetivo `clean` elimina los archivos de compilación generados anteriormente antes de crear la nueva documentación. Esto ayuda a evitar que permanezcan archivos JavaDoc antiguos en el directorio de salida.

La documentación generada estará disponible en:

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
- Derivación criptográfica de claves basada en contraseñas.
- Serialización y deserialización JSON.
- Persistencia local de datos.
- Desarrollo multiplataforma con Flutter y Dart.
- Flujos de trabajo profesionales con Git y GitHub.

## ⚠️ Aviso de seguridad

Este proyecto tiene fines educativos. No debe utilizarse para almacenar contraseñas reales ni información sensible hasta que se hayan implementado, probado y revisado todas las medidas de seguridad necesarias.

---

**Estado del proyecto:** En desarrollo 🚧
