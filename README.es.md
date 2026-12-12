# 🔐 Password Manager

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

Aplicación multiplataforma para gestionar credenciales de forma segura. El proyecto comienza como una aplicación de consola desarrollada en Java y evolucionará hacia una interfaz gráfica multiplataforma utilizando Flutter y Dart.

## 🚀 Funcionalidades

<details>
<summary>✅ Funcionalidades completadas (37)</summary>

- [x] Configuración inicial del proyecto Java con Maven.
- [x] Configuración del repositorio Git y GitHub.
- [x] Menú básico de línea de comandos.
- [x] Documentación JavaDoc.
- [x] Estructura del proyecto basada en Clean Architecture.
- [x] Entidad `Credential` con validaciones.
- [x] Generación automática de UUID.
- [x] Creación automática de la fecha de creación.
- [x] Campo opcional para notas.
- [x] Eliminación automática de espacios al principio y al final de los campos de servicio y usuario.
- [x] Configuración de JUnit 5.
- [x] Tests parametrizados para la validación de campos obligatorios.
- [x] Interfaz `CredentialRepository`.
- [x] Operación `CredentialRepository.findAll()`.
- [x] Servicio de aplicación `CreateCredentialService`.
- [x] Inyección de dependencias mediante constructor.
- [x] Tests unitarios para la entidad `Credential`.
- [x] Tests unitarios para `CreateCredentialService`.
- [x] Implementación de un repositorio falso para los tests.
- [x] Validación de dependencias y datos antes de guardar credenciales.
- [x] Implementación del cifrado AES-GCM.
- [x] Generación de IV aleatorio mediante `SecureRandom`.
- [x] Descifrado AES-GCM con verificación de autenticidad.
- [x] Validación de claves AES-256, rechazando claves de otros tamaños.
- [x] Implementación de derivación de clave maestra mediante PBKDF2-HMAC-SHA-256.
- [x] Tests unitarios para `CredentialEncryptor`.
- [x] Tests unitarios para la derivación de claves PBKDF2 y la generación de salt.
- [x] Tests de validación de contraseña maestra y salt.
- [x] Tests de integración entre `MasterKeyDeriver` y `CredentialEncryptor`.
- [x] Implementación de `InMemoryCredentialRepository`.
- [x] Tests unitarios para `InMemoryCredentialRepository`.
- [x] Incorporación de la dependencia Jackson Databind para el procesamiento JSON.
- [x] Modelo de persistencia `EncryptedCredentialData` con copia defensiva de los datos cifrados.
- [x] Modelo de datos `VaultFile` con versión de formato, salt y credenciales cifradas.
- [x] Validaciones y copias defensivas del salt y de la colección de credenciales de `VaultFile`.
- [x] Tests unitarios para `EncryptedCredentialData`, incluyendo validaciones y copias defensivas.
- [x] Tests unitarios para `VaultFile`, incluyendo validaciones, copias defensivas y protección de la colección de credenciales.

</details>

<details>
<summary>📋 Funcionalidades planificadas (6)</summary>

- [ ] Implementar la persistencia local de credenciales cifradas utilizando JSON.
- [ ] Implementar la autenticación mediante contraseña maestra.
- [ ] Desarrollar un generador seguro de contraseñas.
- [ ] Implementar búsqueda y filtrado de credenciales.
- [ ] Desarrollar una interfaz gráfica multiplataforma utilizando Flutter y Dart.
- [ ] Añadir nuevas funcionalidades de seguridad y gestión de credenciales.

</details>

## 🏗️ Arquitectura del proyecto

El proyecto sigue los principios de **Clean Architecture**, separando las responsabilidades en diferentes capas para mejorar el mantenimiento, la capacidad de realizar pruebas y el desarrollo futuro.

| Capa | Responsabilidad |
|---|---|
| Domain | Entidades, reglas de negocio e interfaces de repositorios. |
| Application | Casos de uso y lógica de aplicación. |
| Infrastructure | Implementaciones técnicas, cifrado y persistencia. |
| Presentation | Interacción con el usuario e interfaz de consola. |

### Dirección de las dependencias

Las dependencias deben dirigirse hacia el interior de la arquitectura, es decir, hacia el núcleo. Las capas externas pueden depender de las abstracciones internas, pero la capa de dominio no debe depender de detalles de infraestructura o presentación.

## 💾 Estrategia de persistencia

La implementación de la persistencia se está desarrollando progresivamente para mantener una arquitectura fácil de probar y comprender.

### Repositorio en memoria

La primera implementación concreta del repositorio es `InMemoryCredentialRepository`, ubicada en el paquete de persistencia de infraestructura.

Su objetivo es proporcionar una implementación sencilla que almacena credenciales en memoria mientras la aplicación está en ejecución.

Esta implementación permite que los servicios de aplicación trabajen con un repositorio concreto sin introducir todavía operaciones de archivos o almacenamiento permanente.

**Características actuales de la implementación:**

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
- Los datos almacenados se pierden cuando termina la ejecución de la aplicación.
- No es thread-safe y está diseñada para el flujo de trabajo actual de la aplicación, que es de un solo hilo.

</details>

**Detalle importante de implementación:**

`List.copyOf()` impide que los usuarios añadan o eliminen elementos a través de la lista devuelta. Sin embargo, crea una copia superficial: los objetos individuales `Credential` no se clonan.

### Modelo de almacenamiento de credenciales cifradas

El primer modelo de almacenamiento introducido para la futura implementación de persistencia JSON es `EncryptedCredentialData`, ubicado en el paquete de persistencia de infraestructura.

Su responsabilidad es representar una credencial individual en formato cifrado, separando la estructura de persistencia del modelo de dominio.

**Características actuales de la implementación:**

<details>
<summary>🔐 Modelo de almacenamiento de credenciales cifradas</summary>

- Utiliza un record de Java para representar una credencial cifrada.
- Almacena el UUID original de la credencial como identificador.
- Almacena los datos cifrados de la credencial como un array de bytes.
- Incluye el Vector de Inicialización (IV) como parte de los datos cifrados.
- Rechaza identificadores de credencial nulos.
- Rechaza datos cifrados nulos.
- Crea una copia defensiva de los datos cifrados durante la construcción.
- Devuelve una copia defensiva mediante el accessor `encryptedData()`.
- No realiza operaciones de cifrado ni descifrado por sí mismo.
- Delega las operaciones criptográficas en `CredentialEncryptor`.

</details>

Este modelo mantiene la representación de persistencia separada de la entidad de dominio `Credential`.

La copia defensiva es especialmente importante porque los arrays de Java son mutables. Aunque los records tienen campos componentes finales, el contenido de un array todavía puede modificarse. Copiar el array durante la construcción y al devolverlo impide que código externo pueda modificar directamente los datos cifrados internos.

### Modelo de datos del archivo de bóveda

`VaultFile` representa la estructura completa de una bóveda de contraseñas. Está ubicado en el paquete de persistencia de infraestructura y está diseñado para servir como modelo de datos raíz de la futura implementación de almacenamiento JSON.

Agrupa la versión del formato de la bóveda, el salt criptográfico y la colección de credenciales cifradas.

**Características actuales de la implementación:**

<details>
<summary>🗄️ Modelo de datos del archivo de bóveda</summary>

- Utiliza un record de Java para representar la estructura de la bóveda.
- Almacena la versión del formato de la bóveda como un entero.
- Almacena el salt criptográfico como un array de bytes.
- Almacena las credenciales cifradas como una lista de objetos `EncryptedCredentialData`.
- Rechaza versiones de formato que no sean positivas.
- Rechaza salts nulos.
- Exige que el salt contenga exactamente 16 bytes, de acuerdo con `MasterKeyDeriver`.
- Crea una copia defensiva del salt durante la construcción.
- Devuelve una copia defensiva mediante el accessor `salt()`.
- Utiliza `List.copyOf()` para crear una copia no modificable de la colección de credenciales.
- Rechaza listas de credenciales nulas y elementos nulos.
- Permite una lista de credenciales vacía, facilitando la creación de nuevas bóvedas.
- No realiza operaciones de serialización JSON ni operaciones con archivos.

</details>

La copia defensiva del salt es importante porque los arrays de Java son mutables. El constructor protege el array interno frente a modificaciones del array original, mientras que el accessor sobrescrito `salt()` impide que los usuarios modifiquen el array interno mediante la referencia devuelta.

La colección de credenciales también está protegida mediante `List.copyOf()`, que impide que código externo añada o elimine elementos a través de la lista original o de la lista devuelta.

Los elementos `EncryptedCredentialData` proporcionan su propia copia defensiva de los arrays de bytes cifrados.

### Persistencia en archivos locales

La siguiente etapa introducirá persistencia en archivos locales utilizando JSON como formato de almacenamiento.

El objetivo es almacenar los datos de las credenciales cifradas para que sigan disponibles después de que termine la aplicación.

Se ha añadido **Jackson Databind** como dependencia de Maven para facilitar la serialización y deserialización JSON. El proyecto se ha compilado correctamente después de incorporar esta dependencia.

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
- `encryptedData`: contiene la información cifrada de la credencial, codificada en Base64 para almacenarla en JSON.

Toda la información de la credencial, incluidos el servicio, el nombre de usuario, la contraseña y las notas, está prevista para ser cifrada antes de almacenarse. El UUID se conserva como identificador fuera de los datos cifrados.

Los datos binarios cifrados mantendrán el formato que ya implementa `CredentialEncryptor`:

```text
[IV de 12 bytes][Texto cifrado + etiqueta de autenticación de 128 bits]
```

El IV se incluye junto a los datos cifrados porque es necesario para el descifrado y no necesita ser secreto.

**Responsabilidades previstas de los componentes criptográficos y de persistencia:**

- `MasterKeyDeriver` derivará la clave AES-256 a partir de la contraseña maestra y el salt de la bóveda.
- `CredentialEncryptor` cifrará y descifrará los datos de las credenciales.
- `EncryptedCredentialData` representará las credenciales cifradas individuales.
- `VaultFile` representará la estructura completa de datos de la bóveda.
- Jackson serializará y deserializará la estructura de almacenamiento JSON.
- La implementación de persistencia almacenará y recuperará el salt y los registros de credenciales cifradas.

La contraseña maestra y la clave AES derivada nunca deben almacenarse en el archivo JSON.

La persistencia local mediante JSON todavía no se ha implementado. La estructura anterior representa el diseño previsto, no un formato de archivo ya existente.

## 🔒 Seguridad y cifrado

El proyecto implementa dos componentes criptográficos complementarios: cifrado autenticado mediante AES-256-GCM y derivación de claves maestras mediante PBKDF2-HMAC-SHA-256.

<details>
<summary>🔐 Cifrado y descifrado AES-256-GCM</summary>

El proyecto utiliza **AES-256-GCM** como algoritmo de cifrado autenticado.

Características actuales de la implementación:

- AES-256 como algoritmo de cifrado simétrico, que requiere una clave secreta de 256 bits (32 bytes).
- Se rechazan claves AES que no contengan exactamente 32 bytes.
- Modo GCM para proporcionar confidencialidad, integridad y autenticidad.
- Transformación `AES/GCM/NoPadding`.
- Vector de Inicialización (IV) de 96 bits (12 bytes).
- Etiqueta de autenticación de 128 bits.
- Se genera un nuevo IV aleatorio mediante `SecureRandom` para cada operación de cifrado.
- El IV se almacena junto al texto cifrado porque no necesita mantenerse en secreto.
- Verificación de autenticación AES-GCM durante el descifrado.
- Se detectan las modificaciones no autorizadas de los datos cifrados.
- Se rechaza el descifrado con una clave AES incorrecta.
- Se rechazan claves AES-128 y AES-192 tanto durante el cifrado como durante el descifrado.

El formato de los datos cifrados es:

```text
[IV de 12 bytes][Texto cifrado + etiqueta de autenticación de 128 bits]
```

El componente `CredentialEncryptor` es responsable de las operaciones de cifrado y descifrado.

</details>

<details>
<summary>🔑 Derivación de clave maestra mediante PBKDF2</summary>

El componente `MasterKeyDeriver` deriva claves secretas AES-256 a partir de una contraseña maestra utilizando **PBKDF2 con HMAC-SHA-256**.

Características actuales de la implementación:

- Genera salts aleatorios criptográficamente seguros de 16 bytes (128 bits) mediante `SecureRandom`.
- Valida las contraseñas maestras y rechaza valores nulos, vacíos o que contengan únicamente espacios en blanco.
- Valida los salts y exige exactamente 16 bytes.
- Utiliza `PBKDF2WithHmacSHA256` como algoritmo de derivación de claves.
- Utiliza un número de iteraciones de 600.000.
- Deriva una clave de 256 bits (32 bytes), compatible con `CredentialEncryptor`.
- Utiliza `PBEKeySpec` para proporcionar la contraseña, el salt, el número de iteraciones y la longitud solicitada de la clave al algoritmo de derivación.
- Utiliza `SecretKeyFactory` para realizar la derivación PBKDF2.
- Utiliza `SecretKeySpec` para representar los bytes derivados como una clave secreta AES.
- Limpia la copia interna de la contraseña mantenida por `PBEKeySpec` después del intento de derivación.
- Sobrescribe el array temporal de bytes de la clave derivada después de crear la clave secreta AES.
- Convierte los fallos criptográficos en `IllegalStateException`, conservando la excepción original como causa.

### Gestión del salt

El salt no es secreto y puede almacenarse junto a los datos cifrados de la bóveda o sus metadatos.

- Se genera un nuevo salt aleatorio al crear una nueva bóveda.
- El salt almacenado anteriormente debe reutilizarse al desbloquear la misma bóveda.
- Debe generarse un nuevo salt al crear una bóveda diferente o establecer intencionadamente un nuevo contexto de derivación de claves.
- Generar un nuevo salt en cada intento de desbloqueo produciría una clave derivada diferente e impediría descifrar los datos existentes.

### Número de iteraciones

El número actual de iteraciones está establecido en 600.000 como configuración inicial. Todavía no se ha evaluado mediante pruebas de rendimiento ni se ha establecido como configuración definitiva del proyecto. Su idoneidad debe revisarse conforme a las recomendaciones de seguridad actuales y medirse en el entorno de destino.

### Gestión de datos sensibles

El código que llama al componente sigue siendo responsable de limpiar el array original de contraseña `char[]` cuando ya no sea necesario.

Limpiar los arrays temporales reduce la exposición de datos sensibles en memoria, pero no garantiza que todas las copias internas hayan sido eliminadas.

La autenticación mediante contraseña maestra y la persistencia local de credenciales cifradas todavía no se han implementado.

La seguridad global también dependerá de la gestión de claves y de la protección de los datos locales.

</details>

## 🧪 Tests

El proyecto utiliza **JUnit 5** para realizar pruebas unitarias.

Los tests siguen el patrón **Arrange-Act-Assert (AAA)**:

1. **Arrange:** Preparar los datos y objetos necesarios para la prueba.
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
- Verificar que el campo `notes` acepta valores nulos, vacíos y en blanco.
- Comprobar los mensajes de excepción esperados.

</details>

<details>
<summary>🧪 CreateCredentialServiceTest</summary>

Tests unitarios para el servicio de aplicación `CreateCredentialService`.

- Verificar que una credencial se crea y se guarda correctamente.
- Comprobar que el repositorio recibe la credencial creada.
- Validar los campos obligatorios.
- Verificar que las credenciales inválidas no se guardan.
- Comprobar el comportamiento cuando el repositorio es nulo.
- Verificar los mensajes de excepción esperados.

Se utiliza un `FakeCredentialRepository` para comprobar las interacciones con el repositorio sin necesitar una implementación real de persistencia. Implementa `findAll()` devolviendo una lista vacía porque la recuperación de credenciales no es necesaria para estos tests del servicio.

</details>

<details>
<summary>🧪 CredentialEncryptorTest</summary>

Tests unitarios para el componente `CredentialEncryptor`.

**Tests de cifrado:**

- Verificar que el cifrado de datos se realiza correctamente.
- Comprobar la longitud esperada de los datos cifrados.
- Verificar que cada operación de cifrado genera un IV diferente.
- Comprobar que dos operaciones de cifrado producen resultados diferentes.
- Verificar que se rechazan textos originales nulos.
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
- Verificar que se detectan las modificaciones de los datos cifrados.
- Verificar que se rechaza el descifrado con una clave AES diferente.
- Verificar que se rechazan claves AES-128.
- Verificar que se rechazan claves AES-192.

</details>

<details>
<summary>🧪 MasterKeyDeriverTest</summary>

Tests unitarios para el componente `MasterKeyDeriver`.

**Tests de generación de salt:**

- Verificar que los salts generados contienen exactamente 16 bytes (128 bits).
- Verificar que operaciones consecutivas de generación producen valores diferentes.
- Verificar que cada operación de generación devuelve un array independiente.

Estos tests comprueban el comportamiento esperado del mecanismo de generación aleatoria de salts. La generación aleatoria no puede garantizar matemáticamente que nunca se produzcan colisiones.

**Tests de derivación de claves:**

- Verificar que se devuelve una clave secreta AES-256 válida.
- Verificar que la misma contraseña maestra y el mismo salt producen la misma clave derivada.
- Verificar que salts diferentes producen claves derivadas diferentes.
- Verificar que la clave derivada siempre contiene 256 bits (32 bytes).
- Verificar que el array original de contraseña maestra no se modifica.
- Verificar que la derivación repetida de claves no modifica la contraseña maestra original.

**Tests de validación de contraseña maestra y salt:**

- Verificar que se rechazan contraseñas maestras nulas.
- Verificar que se rechazan contraseñas maestras vacías.
- Verificar que se rechazan contraseñas maestras que contienen únicamente espacios en blanco.
- Verificar que se rechazan salts nulos.
- Verificar que se rechazan salts con una longitud incorrecta.
- Verificar que un salt inválido no provoca que se modifique el array original de contraseña maestra.

**Tests de integración:**

- Verificar que una clave AES-256 derivada funciona correctamente con `CredentialEncryptor` para cifrar y descifrar.
- Verificar que una clave derivada a partir de una contraseña maestra diferente no puede descifrar datos cifrados con la clave derivada original.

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
- Verificar que cada lista devuelta es una copia independiente de la colección del repositorio.

</details>

<details>
<summary>🧪 EncryptedCredentialDataTest</summary>

Tests unitarios para el record `EncryptedCredentialData`.

- Verificar que se puede crear un record con un UUID y datos cifrados válidos.
- Verificar que los identificadores de credencial nulos se rechazan mediante `IllegalArgumentException`.
- Verificar que los datos cifrados nulos se rechazan mediante `IllegalArgumentException`.
- Verificar que el constructor crea una copia defensiva del array de datos cifrados.
- Verificar que el accessor `encryptedData()` devuelve una copia defensiva y no expone el array interno.

Estos tests garantizan que los datos cifrados de las credenciales no puedan modificarse mediante referencias externas a los arrays.

**Total: 5 tests.**

</details>

<details>
<summary>🧪 VaultFileTest</summary>

Tests unitarios para el record `VaultFile`.

- Verificar que se puede crear una bóveda con una versión de formato, un salt y una lista de credenciales válidos.
- Verificar que se rechazan las versiones de formato iguales a cero y negativas.
- Verificar que se rechaza un salt criptográfico nulo.
- Verificar que se rechazan salts con menos o más de 16 bytes.
- Verificar que se rechaza una lista de credenciales nula.
- Verificar que se rechaza una lista de credenciales que contiene elementos nulos.
- Verificar que el constructor crea una copia defensiva del salt criptográfico.
- Verificar que el accessor `salt()` devuelve una copia defensiva.
- Verificar que la colección de credenciales devuelta por el record no es modificable.
- Verificar que se puede crear una bóveda con una lista de credenciales vacía.

Estos tests garantizan que la estructura de datos de la bóveda valida sus componentes obligatorios y protege sus datos mutables frente a modificaciones externas no deseadas.

**Total: 10 tests.**

</details>

### Ejecutar los tests

Para ejecutar todos los tests unitarios desde el directorio raíz del proyecto:

```bash
mvn clean test
```

Para ejecutar únicamente los tests del repositorio en memoria:

```bash
mvn -Dtest=InMemoryCredentialRepositoryTest test
```

Para ejecutar únicamente los tests del modelo de datos de credenciales cifradas:

```bash
mvn -Dtest=EncryptedCredentialDataTest test
```

Para ejecutar únicamente los tests del archivo de bóveda:

```bash
mvn -Dtest=VaultFileTest test
```

### Compilar el proyecto

Para limpiar los archivos de compilación anteriores y compilar el proyecto:

```bash
mvn clean compile
```

El proyecto compila correctamente con Java 17. Las suites de tests existentes, incluidos los 5 tests de `EncryptedCredentialData` y los 10 tests de `VaultFile`, han superado sus respectivas ejecuciones de verificación.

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
- **JUnit 5:** Framework de pruebas unitarias.
- **Java Cryptography Architecture (JCA):** API criptográfica de Java.
- **PBKDF2-HMAC-SHA-256:** Derivación de claves basada en contraseñas.
- **AES-256-GCM:** Cifrado autenticado.
- **Git y GitHub:** Control de versiones y alojamiento del repositorio.
- **IntelliJ IDEA:** Entorno de desarrollo integrado.

## 📚 Documentación

El código fuente incluye documentación JavaDoc en inglés, que describe clases, métodos, parámetros, valores de retorno, excepciones y detalles relevantes de implementación.

La configuración de JavaDoc incluye los miembros privados para que la documentación de implementación también esté disponible.

Para generar la documentación JavaDoc desde el directorio raíz del proyecto:

```bash
mvn clean javadoc:javadoc
```

El objetivo `clean` elimina los archivos generados anteriormente antes de crear la nueva documentación. Esto ayuda a evitar que permanezcan archivos JavaDoc antiguos en el directorio de salida.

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