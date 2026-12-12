# 🔐 Password Manager

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

Una aplicación multiplataforma para gestionar credenciales de forma segura. El proyecto comienza como una aplicación de consola desarrollada en Java y evolucionará hacia una interfaz gráfica multiplataforma utilizando Flutter y Dart.

## 🚀 Características

<details>
<summary>✅ Características completadas (33)</summary>

- [x] Configuración inicial del proyecto Java con Maven.
- [x] Configuración del repositorio Git y GitHub.
- [x] Menú básico de línea de comandos.
- [x] Documentación JavaDoc.
- [x] Estructura del proyecto basada en Clean Architecture.
- [x] Entidad `Credential` con validaciones.
- [x] Generación automática de UUID.
- [x] Generación automática de la fecha de creación.
- [x] Campo opcional para notas.
- [x] Eliminación automática de espacios al inicio y al final de los campos de servicio y nombre de usuario.
- [x] Configuración de JUnit 5.
- [x] Tests parametrizados para la validación de campos obligatorios.
- [x] Interfaz `CredentialRepository`.
- [x] Operación `CredentialRepository.findAll()`.
- [x] Servicio de aplicación `CreateCredentialService`.
- [x] Inyección de dependencias mediante constructor.
- [x] Tests unitarios para la entidad `Credential`.
- [x] Tests unitarios para `CreateCredentialService`.
- [x] Implementación de un repositorio falso (*Fake Repository*) para testing.
- [x] Validación de dependencias y datos de entrada antes de guardar credenciales.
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
- [x] Modelo de almacenamiento `EncryptedCredentialData` con copias defensivas de los datos cifrados.

</details>

<details>
<summary>📋 Características planificadas (6)</summary>

- [ ] Implementar persistencia local de credenciales cifradas utilizando JSON.
- [ ] Implementar autenticación mediante contraseña maestra.
- [ ] Desarrollar un generador seguro de contraseñas.
- [ ] Implementar búsqueda y filtrado de credenciales.
- [ ] Desarrollar una interfaz gráfica multiplataforma utilizando Flutter y Dart.
- [ ] Incorporar nuevas funcionalidades de seguridad y gestión de credenciales.

</details>

## 🏗️ Arquitectura del proyecto

El proyecto sigue los principios de **Clean Architecture**, separando las responsabilidades en diferentes capas para mejorar la mantenibilidad, la capacidad de realizar pruebas y el desarrollo futuro.

| Capa | Responsabilidad |
|---|---|
| Domain | Entidades, reglas de negocio e interfaces de repositorio. |
| Application | Casos de uso y lógica de aplicación. |
| Infrastructure | Implementaciones técnicas, cifrado y persistencia. |
| Presentation | Interacción con el usuario e interfaz de consola. |

### Dirección de las dependencias

Las dependencias deben dirigirse hacia el interior de la arquitectura, es decir, hacia su núcleo. Las capas externas pueden depender de abstracciones internas, pero la capa de dominio no debe depender de detalles de infraestructura o presentación.

## 💾 Estrategia de persistencia

La implementación de la persistencia se está desarrollando progresivamente para mantener una arquitectura fácil de probar y comprender.

### Repositorio en memoria

La primera implementación concreta del repositorio es `InMemoryCredentialRepository`, ubicada en el paquete de persistencia de infraestructura.

Su propósito es proporcionar una implementación sencilla de repositorio que almacena credenciales en memoria mientras la aplicación está en ejecución.

Esta implementación permite que los servicios de aplicación trabajen con un repositorio concreto sin introducir todavía gestión de archivos ni almacenamiento permanente.

**Características de la implementación actual:**

<details>
<summary>📦 Características del repositorio en memoria</summary>

- Implementa la interfaz `CredentialRepository`.
- Utiliza un `ArrayList` para almacenar credenciales en memoria.
- Implementa `save()` para añadir credenciales a la colección interna.
- Rechaza credenciales nulas mediante `Objects.requireNonNull()`.
- Implementa `findAll()` para recuperar todas las credenciales almacenadas.
- Devuelve una instantánea no modificable de la colección mediante `List.copyOf()`.
- Devuelve una lista vacía cuando no hay credenciales almacenadas.
- Conserva el orden de inserción.
- No proporciona almacenamiento permanente.
- Los datos almacenados se pierden cuando termina la ejecución de la aplicación.
- No es thread-safe y está diseñado para el flujo de trabajo actual de la aplicación, que es de un único hilo.

</details>

**Detalle importante de la implementación:**

`List.copyOf()` impide que los usuarios añadan o eliminen elementos a través de la lista devuelta. Sin embargo, crea una copia superficial (*shallow copy*): los objetos `Credential` individuales no se clonan.

### Modelo de almacenamiento de credenciales cifradas

El primer modelo de almacenamiento introducido para la futura implementación de persistencia JSON es `EncryptedCredentialData`, ubicado en el paquete de persistencia de infraestructura.

Su responsabilidad es representar una credencial individual en formato cifrado, separando la estructura de persistencia del modelo del dominio.

**Características de la implementación actual:**

<details>
<summary>🔐 Modelo de almacenamiento de credenciales cifradas</summary>

- Utiliza un Java record para representar una credencial cifrada.
- Almacena el UUID original de la credencial como identificador.
- Almacena los datos cifrados de la credencial en un array de bytes.
- Incluye el Vector de Inicialización (IV) como parte de los datos cifrados.
- Rechaza identificadores de credencial nulos.
- Rechaza datos cifrados nulos.
- Crea una copia defensiva de los datos cifrados durante la construcción del objeto.
- Devuelve una copia defensiva mediante el método de acceso `encryptedData()`.
- No realiza operaciones de cifrado ni descifrado por sí mismo.
- Delega las operaciones criptográficas en `CredentialEncryptor`.

</details>

Este modelo mantiene la representación de persistencia separada de la entidad de dominio `Credential`.

El mecanismo de copias defensivas es especialmente importante porque los arrays de Java son mutables. Aunque los campos de un record son `final`, el contenido de un array todavía puede modificarse. Copiar el array durante la construcción y al devolverlo impide que código externo pueda modificar directamente los datos cifrados internos.

### Persistencia en archivos locales

La siguiente etapa introducirá persistencia en archivos locales utilizando JSON como formato de almacenamiento.

El objetivo es guardar los datos de las credenciales cifradas para que permanezcan disponibles después de que termine la ejecución de la aplicación.

**Jackson Databind** se ha añadido como dependencia de Maven para permitir la serialización y deserialización JSON. El proyecto ha compilado correctamente después de incorporar esta dependencia.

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

**Campos de la estructura planificada:**

- `formatVersion`: identifica la versión del formato de almacenamiento y permite introducir cambios futuros en su estructura.
- `salt`: contiene el salt codificado en Base64, necesario para derivar la clave maestra al desbloquear la bóveda.
- `credentials`: contiene los registros de credenciales cifradas.
- `id`: identifica cada credencial mediante su UUID.
- `encryptedData`: contiene la información cifrada de la credencial, codificada en Base64 para su almacenamiento JSON.

Toda la información de la credencial, incluidos el servicio, el nombre de usuario, la contraseña y las notas, está prevista para ser cifrada antes de almacenarse. El UUID se conserva como identificador fuera de los datos cifrados.

Los datos binarios cifrados conservarán el formato que ya implementa `CredentialEncryptor`:

```text
[12-byte IV][Ciphertext + 128-bit Authentication Tag]
```

El IV se incluye junto a los datos cifrados porque es necesario para el descifrado y no necesita mantenerse en secreto.

**Responsabilidades previstas de los componentes criptográficos:**

- `MasterKeyDeriver` derivará la clave AES-256 a partir de la contraseña maestra y el salt de la bóveda.
- `CredentialEncryptor` cifrará y descifrará los datos de las credenciales.
- Jackson serializará y deserializará la estructura de almacenamiento JSON.
- La implementación de persistencia almacenará y recuperará el salt y los registros de credenciales cifradas.

La contraseña maestra y la clave AES derivada nunca deben almacenarse en el archivo JSON.

La persistencia mediante archivos JSON locales todavía no está implementada. La estructura anterior representa el diseño previsto, no un formato de archivo ya existente.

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
- Se genera un nuevo IV aleatorio mediante `SecureRandom` para cada operación de cifrado.
- El IV se almacena junto al texto cifrado porque no necesita permanecer en secreto.
- Verificación de autenticidad AES-GCM durante el descifrado.
- Se detectan las modificaciones no autorizadas de los datos cifrados.
- Se rechaza el descifrado con una clave AES incorrecta.
- Se rechazan las claves AES-128 y AES-192 tanto durante el cifrado como durante el descifrado.

El formato de los datos cifrados es:

```text
[12-byte IV][Ciphertext + 128-bit Authentication Tag]
```

El componente `CredentialEncryptor` es responsable de las operaciones de cifrado y descifrado.

</details>

<details>
<summary>🔑 Derivación de clave maestra mediante PBKDF2</summary>

El componente `MasterKeyDeriver` deriva claves secretas AES-256 a partir de una contraseña maestra utilizando **PBKDF2 con HMAC-SHA-256**.

Características de la implementación actual:

- Genera salts aleatorios criptográficamente seguros de 16 bytes (128 bits) mediante `SecureRandom`.
- Valida las contraseñas maestras y rechaza valores nulos, vacíos y compuestos únicamente por espacios en blanco.
- Valida los salts, exigiendo exactamente 16 bytes.
- Utiliza `PBKDF2WithHmacSHA256` como algoritmo de derivación de claves.
- Utiliza un número de iteraciones de 600.000.
- Deriva una clave de 256 bits (32 bytes), compatible con `CredentialEncryptor`.
- Utiliza `PBEKeySpec` para proporcionar la contraseña, el salt, el número de iteraciones y la longitud de clave solicitada al algoritmo de derivación.
- Utiliza `SecretKeyFactory` para realizar la derivación PBKDF2.
- Utiliza `SecretKeySpec` para representar los bytes derivados como una clave secreta AES.
- Limpia la copia interna de la contraseña almacenada por `PBEKeySpec` después del intento de derivación.
- Sobrescribe el array temporal de bytes de la clave derivada después de crear la clave secreta AES.
- Convierte los errores criptográficos en `IllegalStateException`, conservando la excepción original como causa.

### Gestión del salt

El salt no es secreto y puede almacenarse junto a los datos cifrados de la bóveda o sus metadatos.

- Se genera un nuevo salt aleatorio al crear una nueva bóveda.
- El salt almacenado anteriormente debe reutilizarse al desbloquear la misma bóveda.
- Debe generarse un nuevo salt al crear una bóveda diferente o establecer intencionadamente un nuevo contexto de derivación de claves.
- Generar un nuevo salt en cada intento de desbloqueo produciría una clave derivada diferente e impediría descifrar los datos existentes.

### Número de iteraciones

El número actual de iteraciones está establecido en 600.000 como valor de configuración inicial. Todavía no se ha evaluado mediante pruebas de rendimiento ni se ha establecido como configuración definitiva del proyecto. Su idoneidad deberá revisarse de acuerdo con las recomendaciones de seguridad actuales y medirse en el entorno de destino.

### Gestión de datos sensibles

El código que invoca el componente sigue siendo responsable de limpiar el array original de contraseña maestra `char[]` cuando ya no sea necesario.

Limpiar los arrays temporales reduce la exposición de datos sensibles en memoria, pero no garantiza que todas las copias internas hayan sido eliminadas.

La autenticación mediante contraseña maestra y la persistencia local de credenciales cifradas todavía no están implementadas.

La seguridad general también dependerá de la gestión de claves y de la protección de los datos locales.

</details>

## 🧪 Testing

El proyecto utiliza **JUnit 5** para las pruebas unitarias.

Los tests siguen el patrón **Arrange-Act-Assert (AAA)**:

1. **Arrange:** preparar los datos y objetos necesarios para la prueba.
2. **Act:** ejecutar el comportamiento que se desea comprobar.
3. **Assert:** verificar que el resultado coincide con el esperado.

Los detalles de las pruebas están organizados por clase:

<details>
<summary>🧪 CredentialTest</summary>

Tests unitarios para la entidad `Credential`.

- Verificar la creación de credenciales válidas.
- Comprobar que se generan identificadores únicos.
- Verificar la fecha de creación.
- Validar los campos obligatorios (`service`, `username` y `password`).
- Verificar que el campo `notes` acepta valores nulos, vacíos y compuestos por espacios en blanco.
- Comprobar los mensajes de excepción esperados.

</details>

<details>
<summary>🧪 CreateCredentialServiceTest</summary>

Tests unitarios para el servicio de aplicación `CreateCredentialService`.

- Verificar que una credencial se crea y se guarda.
- Comprobar que el repositorio recibe la credencial creada.
- Validar los campos obligatorios.
- Verificar que las credenciales no válidas no se guardan.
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
- Verificar que se detectan las modificaciones de los datos cifrados.
- Verificar que se rechaza el descifrado con una clave secreta AES diferente.
- Verificar que se rechazan claves AES-128.
- Verificar que se rechazan claves AES-192.

</details>

<details>
<summary>🧪 MasterKeyDeriverTest</summary>

Tests unitarios para el componente `MasterKeyDeriver`.

**Tests de generación de salt:**

- Verificar que los salts generados contienen exactamente 16 bytes (128 bits).
- Verificar que las operaciones consecutivas de generación de salt producen valores diferentes.
- Verificar que cada operación de generación devuelve un array independiente.

Estos tests verifican el comportamiento esperado del mecanismo de generación aleatoria de salts. La generación aleatoria no puede garantizar matemáticamente que nunca se produzcan colisiones.

**Tests de derivación de claves:**

- Verificar que se devuelve una clave secreta AES-256 válida.
- Verificar que la misma contraseña maestra y el mismo salt producen la misma clave derivada.
- Verificar que diferentes salts producen claves derivadas diferentes.
- Verificar que la clave derivada siempre contiene 256 bits (32 bytes).
- Verificar que el array original de la contraseña maestra no se modifica.
- Verificar que las operaciones repetidas de derivación no modifican la contraseña maestra original.

**Tests de validación de contraseña maestra y salt:**

- Verificar que se rechazan las contraseñas maestras nulas.
- Verificar que se rechazan las contraseñas maestras vacías.
- Verificar que se rechazan las contraseñas maestras compuestas únicamente por espacios en blanco.
- Verificar que se rechazan los salts nulos.
- Verificar que se rechazan los salts con una longitud no válida.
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
- Verificar que se rechaza guardar una credencial nula.
- Verificar que la lista devuelta por `findAll()` no es modificable.
- Verificar que cada lista devuelta es una instantánea independiente de la colección del repositorio.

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

### Compilar el proyecto

Para limpiar los archivos de compilaciones anteriores y compilar el proyecto:

```bash
mvn clean compile
```

El proyecto compila correctamente con Java 17. La suite completa de tests ha pasado en el ciclo de verificación anterior. La incorporación de Jackson y la implementación de `EncryptedCredentialData` también se han verificado mediante compilaciones Maven satisfactorias.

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

- **Java 17:** lenguaje principal de desarrollo.
- **Maven:** gestión de dependencias y construcción del proyecto.
- **Jackson Databind:** serialización y deserialización JSON (incorporado para la futura implementación de persistencia local).
- **JUnit 5:** framework de pruebas unitarias.
- **Java Cryptography Architecture (JCA):** API criptográfica de Java.
- **PBKDF2-HMAC-SHA-256:** derivación de claves basada en contraseñas.
- **AES-256-GCM:** cifrado autenticado.
- **Git y GitHub:** control de versiones y alojamiento del repositorio.
- **IntelliJ IDEA:** entorno de desarrollo integrado.

## 📚 Documentación

El código fuente incluye documentación JavaDoc en inglés, que describe las clases, métodos, parámetros, valores de retorno, excepciones y detalles relevantes de implementación.

La configuración de JavaDoc incluye los miembros privados para que la documentación de implementación también esté disponible.

Para generar la documentación JavaDoc desde el directorio raíz del proyecto:

```bash
mvn clean javadoc:javadoc
```

El objetivo `clean` elimina los archivos generados anteriormente antes de crear la nueva documentación. Esto ayuda a evitar que permanezcan archivos JavaDoc obsoletos en el directorio de salida.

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