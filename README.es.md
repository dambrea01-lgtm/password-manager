# 🔐 Gestor de Contraseñas

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

Una aplicación multiplataforma para gestionar credenciales de forma segura. El proyecto comienza como una aplicación de línea de comandos desarrollada en Java y evolucionará hacia una interfaz gráfica multiplataforma utilizando Flutter y Dart.

## 🚀 Características

<details>
<summary>✅ Características completadas (31)</summary>

- [x] Configuración inicial del proyecto Java con Maven.
- [x] Configuración del repositorio Git y GitHub.
- [x] Menú básico de línea de comandos.
- [x] Documentación JavaDoc.
- [x] Estructura del proyecto basada en Clean Architecture.
- [x] Entidad `Credential` con validaciones.
- [x] Generación automática de UUID.
- [x] Marca de tiempo de creación automática.
- [x] Campo opcional para notas.
- [x] Eliminación automática de espacios al principio y al final de los campos de servicio y nombre de usuario.
- [x] Configuración de JUnit 5.
- [x] Tests parametrizados para la validación de campos obligatorios.
- [x] Interfaz `CredentialRepository`.
- [x] Operación `CredentialRepository.findAll()`.
- [x] Servicio de aplicación `CreateCredentialService`.
- [x] Inyección de dependencias mediante constructor.
- [x] Tests unitarios para la entidad `Credential`.
- [x] Tests unitarios para `CreateCredentialService`.
- [x] Implementación de un repositorio falso para los tests.
- [x] Validación de dependencias y datos de entrada antes de guardar credenciales.
- [x] Implementación del cifrado AES-GCM.
- [x] Generación de IV aleatorios mediante `SecureRandom`.
- [x] Descifrado AES-GCM con verificación de autenticación.
- [x] Validación de claves AES-256, rechazando claves de otros tamaños.
- [x] Implementación de derivación de claves maestras mediante PBKDF2-HMAC-SHA-256.
- [x] Tests unitarios para `CredentialEncryptor`.
- [x] Tests unitarios para la derivación de claves PBKDF2 y la generación de salts.
- [x] Tests de validación de contraseña maestra y salt.
- [x] Tests de integración entre `MasterKeyDeriver` y `CredentialEncryptor`.
- [x] Implementación de `InMemoryCredentialRepository`.
- [x] Tests unitarios para `InMemoryCredentialRepository`.

</details>

<details>
<summary>📋 Características planificadas (6)</summary>

- [ ] Implementar persistencia local de credenciales cifradas.
- [ ] Implementar autenticación mediante contraseña maestra.
- [ ] Desarrollar un generador seguro de contraseñas.
- [ ] Implementar búsqueda y filtrado de credenciales.
- [ ] Desarrollar una interfaz gráfica multiplataforma utilizando Flutter y Dart.
- [ ] Añadir más funcionalidades de seguridad y gestión de credenciales.

</details>

## 🏗️ Arquitectura del Proyecto

El proyecto sigue los principios de **Clean Architecture**, separando las responsabilidades en diferentes capas para mejorar la mantenibilidad, la capacidad de realizar tests y el desarrollo futuro.

| Capa | Responsabilidad |
|---|---|
| Domain | Entidades, reglas de negocio e interfaces de repositorio. |
| Application | Casos de uso y lógica de aplicación. |
| Infrastructure | Implementaciones técnicas, cifrado y persistencia. |
| Presentation | Interacción con el usuario e interfaz de línea de comandos. |

### Dirección de las Dependencias

Las dependencias deben dirigirse hacia el interior de la arquitectura, es decir, hacia su núcleo. Las capas externas pueden depender de las abstracciones internas, pero la capa de dominio no debe depender de detalles de infraestructura o presentación.

## 💾 Estrategia de Persistencia

La implementación de la persistencia se está desarrollando de forma incremental para mantener una arquitectura fácil de probar y comprender.

### Repositorio en Memoria

La primera implementación concreta del repositorio es `InMemoryCredentialRepository`, ubicada en el paquete de persistencia de infraestructura.

Su propósito es proporcionar una implementación sencilla del repositorio que almacena credenciales en memoria mientras la aplicación está en ejecución.

Esta implementación permite que los servicios de aplicación trabajen con un repositorio concreto sin introducir todavía gestión de archivos ni almacenamiento permanente.

**Características actuales de la implementación:**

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
- Los datos almacenados se pierden cuando finaliza la aplicación.
- No es thread-safe y está pensado para el flujo de trabajo actual de la aplicación, que es de un único hilo.

</details>

**Detalle importante de la implementación:**

`List.copyOf()` impide que los usuarios añadan o eliminen elementos a través de la lista devuelta. Sin embargo, crea una copia superficial (*shallow copy*): los objetos `Credential` individuales no se clonan.

### Persistencia en Archivos Locales

La siguiente etapa consistirá en introducir persistencia local.

El objetivo es almacenar los datos de las credenciales cifrados para que sigan estando disponibles después de cerrar la aplicación.

La implementación de persistencia local tendrá que trabajar conjuntamente con los componentes criptográficos:

- `MasterKeyDeriver` derivará la clave AES-256 a partir de la contraseña maestra y el salt del almacén.
- `CredentialEncryptor` cifrará y descifrará los datos de las credenciales.
- El salt y los datos cifrados deberán almacenarse y recuperarse de forma coherente.

La persistencia permanente en archivos locales todavía no está implementada.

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
- Se rechaza el descifrado con una clave AES incorrecta.
- Se rechazan las claves AES-128 y AES-192 tanto durante el cifrado como durante el descifrado.

El formato de los datos cifrados es:

```text
[IV de 12 bytes][Texto cifrado + Etiqueta de autenticación de 128 bits]
```

El componente `CredentialEncryptor` es responsable de las operaciones de cifrado y descifrado.

</details>

<details>
<summary>🔑 Derivación de Claves Maestras con PBKDF2</summary>

El componente `MasterKeyDeriver` deriva claves secretas AES-256 a partir de una contraseña maestra utilizando **PBKDF2 con HMAC-SHA-256**.

Características actuales de la implementación:

- Genera salts aleatorios criptográficamente seguros de 16 bytes (128 bits) mediante `SecureRandom`.
- Valida las contraseñas maestras y rechaza valores nulos, vacíos o que contengan únicamente espacios en blanco.
- Valida los salts y exige que tengan exactamente 16 bytes.
- Utiliza `PBKDF2WithHmacSHA256` como algoritmo de derivación de claves.
- Utiliza un número de iteraciones de 600.000.
- Deriva una clave de 256 bits (32 bytes) compatible con `CredentialEncryptor`.
- Utiliza `PBEKeySpec` para proporcionar la contraseña, el salt, el número de iteraciones y la longitud de clave solicitada al algoritmo de derivación.
- Utiliza `SecretKeyFactory` para realizar la derivación PBKDF2.
- Utiliza `SecretKeySpec` para representar los bytes derivados como una clave secreta AES.
- Limpia la copia interna de la contraseña almacenada por `PBEKeySpec` después del intento de derivación.
- Sobrescribe el array temporal de bytes de la clave derivada después de crear la clave secreta AES.
- Convierte los errores criptográficos en `IllegalStateException`, conservando la excepción original como causa.

### Gestión del Salt

El salt no es secreto y puede almacenarse junto a los datos cifrados del almacén o sus metadatos.

- Se genera un nuevo salt aleatorio al crear un nuevo almacén.
- Se debe reutilizar el salt almacenado anteriormente al desbloquear el mismo almacén.
- Se debe generar un nuevo salt al crear un almacén diferente o establecer intencionadamente un nuevo contexto de derivación de claves.
- Generar un nuevo salt en cada intento de desbloqueo produciría una clave derivada diferente e impediría descifrar los datos existentes.

### Número de Iteraciones

El número actual de iteraciones está establecido en 600.000 como valor de configuración inicial. Todavía no se ha evaluado su rendimiento ni se ha establecido como configuración definitiva del proyecto. Su idoneidad deberá revisarse de acuerdo con las recomendaciones de seguridad actuales y medirse en el entorno de destino.

### Gestión de Datos Sensibles

El código que llama al componente sigue siendo responsable de limpiar el array original de la contraseña maestra `char[]` cuando ya no sea necesario.

Limpiar los arrays temporales reduce la exposición de datos sensibles en memoria, pero no garantiza que todas las copias internas hayan sido borradas.

La autenticación mediante contraseña maestra y la persistencia local de credenciales cifradas todavía no están implementadas.

La seguridad general también dependerá de la gestión de claves y de la protección de los datos locales.

</details>

## 🧪 Tests

El proyecto utiliza **JUnit 5** para realizar tests unitarios.

Los tests siguen el patrón **Arrange-Act-Assert (AAA)**:

1. **Arrange:** Preparar los datos y objetos necesarios para el test.
2. **Act:** Ejecutar el comportamiento que se quiere comprobar.
3. **Assert:** Verificar que el resultado coincide con el esperado.

Los detalles de los tests están organizados por clase:

<details>
<summary>🧪 CredentialTest</summary>

Tests unitarios para la entidad `Credential`.

- Verificar la creación de credenciales válidas.
- Comprobar que se generan identificadores únicos.
- Verificar la fecha y hora de creación.
- Validar los campos obligatorios (`service`, `username` y `password`).
- Verificar que el campo `notes` acepta valores nulos, vacíos y en blanco.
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

Se utiliza un `FakeCredentialRepository` para comprobar las interacciones con el repositorio sin necesitar una implementación real de persistencia. Implementa `findAll()` devolviendo una lista vacía, ya que estos tests del servicio no necesitan recuperar credenciales.

</details>

<details>
<summary>🧪 CredentialEncryptorTest</summary>

Tests unitarios para el componente `CredentialEncryptor`.

**Tests de cifrado:**

- Verificar que el cifrado de datos se realiza correctamente.
- Comprobar la longitud esperada de los datos cifrados.
- Verificar que cada operación de cifrado genera un IV diferente.
- Comprobar que dos operaciones de cifrado producen resultados diferentes.
- Verificar que se rechaza un texto plano nulo.
- Verificar que se rechazan las claves secretas nulas.
- Verificar que se rechazan las claves secretas que no son AES.
- Verificar que se rechazan las claves AES-128.
- Verificar que se rechazan las claves AES-192.

**Tests de descifrado:**

- Verificar que el descifrado de datos se realiza correctamente.
- Comprobar que los datos descifrados coinciden con el texto plano original.
- Verificar que se rechazan los datos cifrados nulos.
- Verificar que se rechazan las claves secretas nulas.
- Verificar que se rechazan las claves secretas que no son AES.
- Verificar que se rechazan los datos cifrados cuya longitud es inferior al mínimo requerido.
- Verificar que se detectan las modificaciones en los datos cifrados.
- Verificar que se rechaza el descifrado con una clave secreta AES diferente.
- Verificar que se rechazan las claves AES-128.
- Verificar que se rechazan las claves AES-192.

</details>

<details>
<summary>🧪 MasterKeyDeriverTest</summary>

Tests unitarios para el componente `MasterKeyDeriver`.

**Tests de generación de salts:**

- Verificar que los salts generados contienen exactamente 16 bytes (128 bits).
- Verificar que dos operaciones consecutivas de generación de salts producen valores diferentes.
- Verificar que cada operación de generación de salts devuelve un array independiente.

Estos tests verifican el comportamiento esperado del mecanismo de generación aleatoria de salts. La generación aleatoria no puede garantizar matemáticamente que nunca se produzcan colisiones.

**Tests de derivación de claves:**

- Verificar que se devuelve una clave secreta AES-256 válida.
- Verificar que la misma contraseña maestra y el mismo salt producen la misma clave derivada.
- Verificar que diferentes salts producen claves derivadas diferentes.
- Verificar que la clave derivada siempre contiene 256 bits (32 bytes).
- Verificar que el array original de la contraseña maestra no se modifica.
- Verificar que las operaciones repetidas de derivación de claves no modifican la contraseña maestra original.

**Tests de validación de contraseña maestra y salt:**

- Verificar que se rechazan las contraseñas maestras nulas.
- Verificar que se rechazan las contraseñas maestras vacías.
- Verificar que se rechazan las contraseñas maestras que contienen únicamente espacios en blanco.
- Verificar que se rechazan los salts nulos.
- Verificar que se rechazan los salts con una longitud no válida.
- Verificar que un salt no válido no provoca que se modifique el array original de la contraseña maestra.

**Tests de integración:**

- Verificar que una clave AES-256 derivada funciona correctamente con `CredentialEncryptor` para cifrar y descifrar.
- Verificar que una clave derivada de una contraseña maestra diferente no puede descifrar los datos cifrados con la clave derivada original.

</details>

<details>
<summary>🧪 InMemoryCredentialRepositoryTest</summary>

Tests unitarios para la implementación `InMemoryCredentialRepository`.

- Verificar que un repositorio recién creado devuelve una lista vacía.
- Verificar que una credencial válida se almacena correctamente.
- Verificar que se pueden almacenar varias credenciales.
- Verificar que se conserva el orden de inserción.
- Verificar que se rechaza el almacenamiento de una credencial nula.
- Verificar que la lista devuelta por `findAll()` no se puede modificar.
- Verificar que cada lista devuelta es una instantánea independiente de la colección del repositorio.

</details>

### Ejecutar los Tests

Para ejecutar todos los tests desde el directorio raíz del proyecto:

```bash
mvn clean test
```

Para ejecutar únicamente los tests del repositorio en memoria:

```bash
mvn -Dtest=InMemoryCredentialRepositoryTest test
```

### Compilar el Proyecto

Para limpiar los archivos de compilación anteriores y compilar el proyecto:

```bash
mvn clean compile
```

El proyecto compila correctamente con Java 17 y toda la suite de tests se ejecuta satisfactoriamente.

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
- **JUnit 5:** Framework de tests unitarios.
- **Java Cryptography Architecture (JCA):** API criptográfica de Java.
- **PBKDF2-HMAC-SHA-256:** Derivación de claves basada en contraseñas.
- **AES-256-GCM:** Cifrado autenticado.
- **Git y GitHub:** Control de versiones y alojamiento del repositorio.
- **IntelliJ IDEA:** Entorno de desarrollo integrado.

## 📚 Documentación

El código fuente incluye documentación JavaDoc en inglés, que describe las clases, métodos, parámetros, valores de retorno, excepciones y detalles relevantes de implementación.

La configuración de JavaDoc incluye los miembros privados para que la documentación de la implementación también esté disponible.

Para generar la documentación JavaDoc desde el directorio raíz del proyecto:

```bash
mvn clean javadoc:javadoc
```

El objetivo `clean` elimina los archivos de compilación generados anteriormente antes de crear la documentación nueva. Esto ayuda a evitar que permanezcan archivos JavaDoc obsoletos en el directorio de salida.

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
- Derivación criptográfica de claves basada en contraseñas.
- Persistencia local de datos.
- Desarrollo multiplataforma con Flutter y Dart.
- Flujos de trabajo profesionales con Git y GitHub.

## ⚠️ Aviso de Seguridad

Este proyecto tiene fines educativos. No debe utilizarse para almacenar contraseñas reales ni información sensible hasta que se hayan implementado, probado y revisado todas las medidas de seguridad necesarias.

---

**Estado del proyecto:** En desarrollo 🚧