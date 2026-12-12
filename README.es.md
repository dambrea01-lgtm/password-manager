# 🔐 Password Manager

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

Una aplicación multiplataforma para gestionar credenciales de forma segura. El proyecto comienza como una aplicación de consola desarrollada en Java y evolucionará hacia una interfaz gráfica multiplataforma utilizando Flutter y Dart.

## 🚀 Características

<details>
<summary>✅ Características completadas (32)</summary>

- [x] Configuración inicial del proyecto Java con Maven.
- [x] Configuración del repositorio Git y GitHub.
- [x] Menú básico de línea de comandos.
- [x] Documentación JavaDoc.
- [x] Estructura del proyecto basada en Clean Architecture.
- [x] Entidad `Credential` con validaciones.
- [x] Generación automática de UUID.
- [x] Fecha de creación automática.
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
- [x] Implementación de un Fake Repository para los tests.
- [x] Validación de dependencias y datos de entrada antes de guardar credenciales.
- [x] Implementación del cifrado AES-GCM.
- [x] Generación de IV aleatorios mediante `SecureRandom`.
- [x] Descifrado AES-GCM con verificación de autenticidad.
- [x] Validación de claves AES-256, rechazando claves de otros tamaños.
- [x] Implementación de derivación de claves maestras mediante PBKDF2-HMAC-SHA-256.
- [x] Tests unitarios para `CredentialEncryptor`.
- [x] Tests unitarios para la derivación de claves PBKDF2 y la generación de salt.
- [x] Tests de validación de contraseña maestra y salt.
- [x] Tests de integración entre `MasterKeyDeriver` y `CredentialEncryptor`.
- [x] Implementación de `InMemoryCredentialRepository`.
- [x] Tests unitarios para `InMemoryCredentialRepository`.
- [x] Incorporación de la dependencia Jackson Databind para el procesamiento JSON.

</details>

<details>
<summary>📋 Características planificadas (6)</summary>

- [ ] Implementar persistencia local de credenciales cifradas utilizando JSON.
- [ ] Implementar autenticación mediante contraseña maestra.
- [ ] Desarrollar un generador seguro de contraseñas.
- [ ] Implementar búsqueda y filtrado de credenciales.
- [ ] Desarrollar una interfaz gráfica multiplataforma utilizando Flutter y Dart.
- [ ] Añadir nuevas funcionalidades de seguridad y gestión de credenciales.

</details>

## 🏗️ Arquitectura del Proyecto

El proyecto sigue los principios de **Clean Architecture**, separando las responsabilidades en diferentes capas para mejorar el mantenimiento, la capacidad de realizar tests y el desarrollo futuro.

| Capa | Responsabilidad |
|---|---|
| Domain | Entidades, reglas de negocio e interfaces de repositorios. |
| Application | Casos de uso y lógica de aplicación. |
| Infrastructure | Implementaciones técnicas, cifrado y persistencia. |
| Presentation | Interacción con el usuario e interfaz de línea de comandos. |

### Dirección de las Dependencias

Las dependencias deben dirigirse hacia el interior de la arquitectura, es decir, hacia su núcleo. Las capas externas pueden depender de las abstracciones internas, pero la capa de dominio no debe depender de detalles de infraestructura o presentación.

## 💾 Estrategia de Persistencia

La implementación de la persistencia se está desarrollando de forma incremental para mantener una arquitectura fácil de probar y comprender.

### Repositorio en Memoria

La primera implementación concreta del repositorio es `InMemoryCredentialRepository`, ubicada en el paquete de persistencia de infraestructura.

Su propósito es proporcionar una implementación sencilla del repositorio que almacena las credenciales en memoria mientras la aplicación está en ejecución.

Esta implementación permite que los servicios de aplicación trabajen con un repositorio concreto sin introducir todavía gestión de archivos ni almacenamiento permanente.

**Características de la implementación actual:**

<details>
<summary>📦 Características del repositorio en memoria</summary>

- Implementa la interfaz `CredentialRepository`.
- Utiliza un `ArrayList` para almacenar las credenciales en memoria.
- Implementa `save()` para añadir credenciales a la colección interna.
- Rechaza credenciales nulas mediante `Objects.requireNonNull()`.
- Implementa `findAll()` para recuperar todas las credenciales almacenadas.
- Devuelve una instantánea no modificable de la colección mediante `List.copyOf()`.
- Devuelve una lista vacía cuando no hay credenciales almacenadas.
- Conserva el orden de inserción.
- No proporciona almacenamiento permanente.
- Los datos almacenados se pierden cuando termina la aplicación.
- No es thread-safe y está diseñado para el flujo de trabajo actual, que es de un único hilo.

</details>

**Detalle importante de la implementación:**

`List.copyOf()` impide que los usuarios añadan o eliminen elementos a través de la lista devuelta. Sin embargo, crea una copia superficial (*shallow copy*): los objetos `Credential` individuales no se clonan.

### Persistencia en Archivos Locales

La siguiente etapa introducirá persistencia en archivos locales utilizando JSON como formato de almacenamiento.

El objetivo es almacenar los datos de las credenciales cifrados para que sigan disponibles después de cerrar la aplicación.

Se ha añadido **Jackson Databind** como dependencia de Maven para permitir la serialización y deserialización de JSON. El proyecto ha compilado correctamente después de incorporar esta dependencia.

La estructura JSON prevista es la siguiente:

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

- `formatVersion`: identifica la versión del formato de almacenamiento y permite realizar cambios en el futuro.
- `salt`: contiene el salt codificado en Base64, necesario para derivar la clave maestra al desbloquear la bóveda.
- `credentials`: contiene los registros de credenciales cifrados.
- `id`: identifica cada credencial mediante su UUID.
- `encryptedData`: contiene la información cifrada de la credencial, codificada en Base64 para poder almacenarla en JSON.

Toda la información de la credencial, incluidos el servicio, el usuario, la contraseña y las notas, está prevista para ser cifrada antes de almacenarse. El UUID se conservará como identificador fuera de los datos cifrados.

Los datos binarios cifrados mantendrán el formato que ya implementa `CredentialEncryptor`:

```text
[IV de 12 bytes][Texto cifrado + etiqueta de autenticación de 128 bits]
```

El IV se incluye junto con los datos cifrados porque es necesario para el descifrado y no necesita mantenerse en secreto.

**Responsabilidades previstas de los componentes criptográficos:**

- `MasterKeyDeriver` derivará la clave AES-256 a partir de la contraseña maestra y el salt de la bóveda.
- `CredentialEncryptor` cifrará y descifrará los datos de las credenciales.
- Jackson serializará y deserializará la estructura JSON de almacenamiento.
- La implementación de persistencia almacenará y recuperará el salt y los registros de credenciales cifrados.

La contraseña maestra y la clave AES derivada nunca deben almacenarse en el archivo JSON.

La persistencia en archivos JSON todavía no está implementada. La estructura anterior representa el diseño previsto, no un formato de archivo que ya esté funcionando.

## 🔒 Seguridad y Cifrado

El proyecto implementa dos componentes criptográficos complementarios: cifrado autenticado mediante AES-256-GCM y derivación de claves maestras mediante PBKDF2-HMAC-SHA-256.

<details>
<summary>🔐 Cifrado y Descifrado AES-256-GCM</summary>

El proyecto utiliza **AES-256-GCM** como algoritmo de cifrado autenticado.

Características actuales de la implementación:

- AES-256 como algoritmo de cifrado simétrico, que requiere una clave secreta de 256 bits (32 bytes).
- Se rechazan las claves AES que no contienen exactamente 32 bytes.
- Modo GCM para proporcionar confidencialidad, integridad y autenticidad.
- Transformación `AES/GCM/NoPadding`.
- Vector de inicialización (IV) de 96 bits (12 bytes).
- Etiqueta de autenticación de 128 bits.
- Se genera un nuevo IV aleatorio mediante `SecureRandom` para cada operación de cifrado.
- El IV se almacena junto al texto cifrado porque no necesita mantenerse en secreto.
- Verificación de autenticación AES-GCM durante el descifrado.
- Se detectan las modificaciones no autorizadas de los datos cifrados.
- Se rechaza el descifrado cuando se utiliza una clave AES incorrecta.
- Se rechazan las claves AES-128 y AES-192 tanto durante el cifrado como durante el descifrado.

El formato de los datos cifrados es:

```text
[IV de 12 bytes][Texto cifrado + etiqueta de autenticación de 128 bits]
```

El componente `CredentialEncryptor` es responsable de las operaciones de cifrado y descifrado.

</details>

<details>
<summary>🔑 Derivación de Claves Maestras mediante PBKDF2</summary>

El componente `MasterKeyDeriver` deriva claves secretas AES-256 a partir de una contraseña maestra utilizando **PBKDF2 con HMAC-SHA-256**.

Características actuales de la implementación:

- Genera salts aleatorios criptográficamente seguros de 16 bytes (128 bits) mediante `SecureRandom`.
- Valida las contraseñas maestras, rechazando valores nulos, vacíos y compuestos únicamente por espacios en blanco.
- Valida los salts, exigiendo exactamente 16 bytes.
- Utiliza `PBKDF2WithHmacSHA256` como algoritmo de derivación de claves.
- Utiliza un número de iteraciones de 600.000.
- Deriva una clave de 256 bits (32 bytes) compatible con `CredentialEncryptor`.
- Utiliza `PBEKeySpec` para proporcionar la contraseña, el salt, el número de iteraciones y la longitud de clave solicitada al algoritmo de derivación.
- Utiliza `SecretKeyFactory` para realizar la derivación PBKDF2.
- Utiliza `SecretKeySpec` para representar los bytes derivados como una clave secreta AES.
- Limpia la copia interna de la contraseña mantenida por `PBEKeySpec` después del intento de derivación.
- Sobrescribe el array temporal de bytes de la clave derivada después de crear la clave secreta AES.
- Convierte los fallos criptográficos en `IllegalStateException`, conservando la excepción original como causa.

### Gestión del Salt

El salt no es secreto y puede almacenarse junto a los datos cifrados de la bóveda o sus metadatos.

- Se genera un nuevo salt aleatorio al crear una nueva bóveda.
- Debe reutilizarse el salt almacenado anteriormente al desbloquear esa misma bóveda.
- Debe generarse un nuevo salt al crear una bóveda diferente o establecer intencionadamente un nuevo contexto de derivación de claves.
- Generar un nuevo salt en cada intento de desbloqueo produciría una clave derivada diferente e impediría descifrar los datos existentes.

### Número de Iteraciones

El número actual de iteraciones está establecido en 600.000 como valor de configuración inicial. Todavía no se ha evaluado mediante pruebas de rendimiento ni se ha establecido como configuración definitiva del proyecto. Su idoneidad deberá revisarse de acuerdo con las recomendaciones de seguridad actuales y medirse en el entorno de destino.

### Gestión de Datos Sensibles

El código que llama al componente sigue siendo responsable de limpiar el array original de contraseña `char[]` cuando ya no sea necesario.

La limpieza de arrays temporales reduce la exposición de datos sensibles en memoria, pero no garantiza que todas las copias internas hayan sido eliminadas.

La autenticación mediante contraseña maestra y la persistencia local de credenciales cifradas todavía no están implementadas.

La seguridad global también dependerá de la gestión de claves y de la protección de los datos locales.

</details>

## 🧪 Tests

El proyecto utiliza **JUnit 5** para realizar tests unitarios.

Los tests siguen el patrón **Arrange-Act-Assert (AAA)**:

1. **Arrange:** Preparar los datos y objetos necesarios para el test.
2. **Act:** Ejecutar el comportamiento que se está probando.
3. **Assert:** Verificar que el resultado coincide con el esperado.

Los detalles de los tests están organizados por clase:

<details>
<summary>🧪 CredentialTest</summary>

Tests unitarios para la entidad `Credential`.

- Verifican la creación de credenciales válidas.
- Comprueban que se generan identificadores únicos.
- Verifican la fecha de creación.
- Validan los campos obligatorios (`service`, `username` y `password`).
- Verifican que el campo `notes` acepta valores nulos, vacíos y compuestos por espacios en blanco.
- Comprueban los mensajes de excepción esperados.

</details>

<details>
<summary>🧪 CreateCredentialServiceTest</summary>

Tests unitarios para el servicio de aplicación `CreateCredentialService`.

- Verifican que una credencial se crea y se guarda.
- Comprueban que el repositorio recibe la credencial creada.
- Validan los campos obligatorios.
- Verifican que las credenciales no válidas no se guardan.
- Comprueban el comportamiento cuando el repositorio es nulo.
- Verifican los mensajes de excepción esperados.

Se utiliza un `FakeCredentialRepository` para comprobar las interacciones con el repositorio sin necesitar una implementación real de persistencia. Implementa `findAll()` devolviendo una lista vacía, ya que la recuperación de credenciales no es necesaria en estos tests del servicio.

</details>

<details>
<summary>🧪 CredentialEncryptorTest</summary>

Tests unitarios para el componente `CredentialEncryptor`.

**Tests de cifrado:**

- Verifican que el cifrado de datos se realiza correctamente.
- Comprueban la longitud esperada de los datos cifrados.
- Verifican que cada operación de cifrado genera un IV diferente.
- Comprueban que dos operaciones de cifrado producen resultados diferentes.
- Verifican que se rechaza un texto original nulo.
- Verifican que se rechazan claves secretas nulas.
- Verifican que se rechazan claves secretas que no son AES.
- Verifican que se rechazan claves AES-128.
- Verifican que se rechazan claves AES-192.

**Tests de descifrado:**

- Verifican que el descifrado de datos se realiza correctamente.
- Comprueban que los datos descifrados coinciden con el texto original.
- Verifican que se rechazan datos cifrados nulos.
- Verifican que se rechazan claves secretas nulas.
- Verifican que se rechazan claves secretas que no son AES.
- Verifican que se rechazan datos cifrados cuya longitud es inferior al mínimo requerido.
- Verifican que se detectan las modificaciones realizadas sobre los datos cifrados.
- Verifican que se rechaza el descifrado con una clave secreta AES diferente.
- Verifican que se rechazan claves AES-128.
- Verifican que se rechazan claves AES-192.

</details>

<details>
<summary>🧪 MasterKeyDeriverTest</summary>

Tests unitarios para el componente `MasterKeyDeriver`.

**Tests de generación de salt:**

- Verifican que los salts generados contienen exactamente 16 bytes (128 bits).
- Verifican que operaciones consecutivas de generación de salt producen valores diferentes.
- Verifican que cada operación de generación de salt devuelve un array independiente.

Estos tests verifican el comportamiento esperado del mecanismo de generación aleatoria de salts. La generación aleatoria no puede garantizar matemáticamente que nunca se produzcan colisiones.

**Tests de derivación de claves:**

- Verifican que se devuelve una clave secreta AES-256 válida.
- Verifican que la misma contraseña maestra y el mismo salt producen la misma clave derivada.
- Verifican que salts diferentes producen claves derivadas diferentes.
- Verifican que la clave derivada siempre contiene 256 bits (32 bytes).
- Verifican que el array original de contraseña maestra no se modifica.
- Verifican que las operaciones repetidas de derivación de claves no modifican la contraseña maestra original.

**Tests de validación de contraseña maestra y salt:**

- Verifican que se rechazan las contraseñas maestras nulas.
- Verifican que se rechazan las contraseñas maestras vacías.
- Verifican que se rechazan las contraseñas maestras compuestas únicamente por espacios en blanco.
- Verifican que se rechazan los salts nulos.
- Verifican que se rechazan los salts con una longitud no válida.
- Verifican que un salt no válido no provoca modificaciones en el array original de contraseña maestra.

**Tests de integración:**

- Verifican que una clave AES-256 derivada funciona correctamente con `CredentialEncryptor` para cifrar y descifrar datos.
- Verifican que una clave derivada de una contraseña maestra diferente no puede descifrar datos cifrados con la clave derivada original.

</details>

<details>
<summary>🧪 InMemoryCredentialRepositoryTest</summary>

Tests unitarios para la implementación `InMemoryCredentialRepository`.

- Verifican que un repositorio recién creado devuelve una lista vacía.
- Verifican que una credencial válida se almacena correctamente.
- Verifican que se pueden almacenar múltiples credenciales.
- Verifican que se conserva el orden de inserción.
- Verifican que se rechaza guardar una credencial nula.
- Verifican que la lista devuelta por `findAll()` no puede modificarse.
- Verifican que cada lista devuelta es una instantánea independiente de la colección del repositorio.

</details>

### Ejecutar los Tests

Para ejecutar todos los tests unitarios desde el directorio raíz del proyecto:

```bash
mvn clean test
```

Para ejecutar únicamente los tests del repositorio en memoria:

```bash
mvn -Dtest=InMemoryCredentialRepositoryTest test
```

### Compilar el Proyecto

Para limpiar los archivos de compilaciones anteriores y compilar el proyecto:

```bash
mvn clean compile
```

El proyecto compila correctamente con Java 17. La suite completa de tests ha pasado en el ciclo de verificación anterior. La incorporación de Jackson también se ha comprobado mediante una compilación Maven satisfactoria.

## 📁 Estructura del Proyecto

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
│   │               │   │   └── InMemoryCredentialRepository.java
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
│                       │   └── InMemoryCredentialRepositoryTest.java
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
- **Jackson Databind:** Serialización y deserialización JSON (incorporado para la próxima implementación de persistencia local).
- **JUnit 5:** Framework de tests unitarios.
- **Java Cryptography Architecture (JCA):** API criptográfica de Java.
- **PBKDF2-HMAC-SHA-256:** Derivación de claves basada en contraseñas.
- **AES-256-GCM:** Cifrado autenticado.
- **Git y GitHub:** Control de versiones y alojamiento del repositorio.
- **IntelliJ IDEA:** Entorno de desarrollo integrado.

## 📚 Documentación

El código fuente incluye documentación JavaDoc en inglés, que describe las clases, métodos, parámetros, valores de retorno, excepciones y detalles relevantes de implementación.

La configuración de JavaDoc incluye los miembros privados para que la documentación de implementación también esté disponible.

Para generar la documentación JavaDoc desde el directorio raíz del proyecto:

```bash
mvn clean javadoc:javadoc
```

El objetivo `clean` elimina los archivos generados anteriormente antes de crear la nueva documentación. Esto ayuda a evitar que permanezcan archivos JavaDoc desactualizados en el directorio de salida.

La documentación generada está disponible en:

```text
target/reports/apidocs/index.html
```

## 🎯 Objetivos de Aprendizaje

Este proyecto tiene como objetivo desarrollar conocimientos prácticos sobre:

- Arquitectura de software y separación de responsabilidades.
- Principios SOLID y diseño orientado a objetos.
- Inyección de dependencias.
- Tests unitarios y tests parametrizados.
- Programación segura y criptografía aplicada.
- Derivación de claves criptográficas basada en contraseñas.
- Serialización y deserialización JSON.
- Persistencia de datos local.
- Desarrollo multiplataforma con Flutter y Dart.
- Flujos de trabajo profesionales con Git y GitHub.

## ⚠️ Aviso de Seguridad

Este proyecto tiene fines educativos. No debe utilizarse para almacenar contraseñas reales ni información sensible hasta que se hayan implementado, probado y revisado todas las medidas de seguridad necesarias.

---

**Estado del proyecto:** En desarrollo 🚧