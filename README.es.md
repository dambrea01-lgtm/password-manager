# 🔐 Password Manager

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

Una aplicación multiplataforma para gestionar credenciales de forma segura. El proyecto comienza como una aplicación de consola desarrollada en Java y evolucionará hacia una interfaz gráfica multiplataforma utilizando Flutter y Dart.

## 🚀 Funcionalidades

<details>
<summary>✅ Funcionalidades completadas (28)</summary>

- [x] Configuración inicial del proyecto Java con Maven.
- [x] Configuración del repositorio Git y GitHub.
- [x] Menú básico de línea de comandos.
- [x] Documentación JavaDoc.
- [x] Estructura del proyecto basada en Clean Architecture.
- [x] Entidad `Credential` con validaciones.
- [x] Generación automática de UUID.
- [x] Fecha y hora de creación automáticas.
- [x] Campo opcional para notas.
- [x] Eliminación automática de espacios al principio y al final de los campos de servicio y nombre de usuario.
- [x] Configuración de JUnit 5.
- [x] Pruebas parametrizadas para la validación de campos obligatorios.
- [x] Interfaz `CredentialRepository`.
- [x] Servicio de aplicación `CreateCredentialService`.
- [x] Inyección de dependencias mediante constructor.
- [x] Pruebas unitarias para la entidad `Credential`.
- [x] Pruebas unitarias para `CreateCredentialService`.
- [x] Implementación de un Fake Repository para pruebas.
- [x] Validación de dependencias y datos antes de guardar credenciales.
- [x] Implementación del cifrado AES-GCM.
- [x] Generación de IV aleatorio mediante `SecureRandom`.
- [x] Descifrado AES-GCM con verificación de autenticidad.
- [x] Validación de claves AES-256, rechazando claves de otros tamaños.
- [x] Implementación de derivación de claves maestras mediante PBKDF2-HMAC-SHA-256.
- [x] Pruebas unitarias para `CredentialEncryptor`.
- [x] Pruebas unitarias para la derivación de claves PBKDF2 y la generación de salt.
- [x] Pruebas de validación de contraseña maestra y salt.
- [x] Pruebas de integración entre `MasterKeyDeriver` y `CredentialEncryptor`.

</details>

<details>
<summary>📋 Funcionalidades planificadas (7)</summary>

- [ ] Implementar un `CredentialRepository` en memoria para desarrollo y pruebas.
- [ ] Implementar persistencia local de credenciales cifradas.
- [ ] Implementar autenticación mediante contraseña maestra.
- [ ] Desarrollar un generador seguro de contraseñas.
- [ ] Implementar búsqueda y filtrado de credenciales.
- [ ] Desarrollar una interfaz gráfica multiplataforma utilizando Flutter y Dart.
- [ ] Añadir nuevas funcionalidades de seguridad y gestión de credenciales.

</details>

## 🏗️ Arquitectura del proyecto

El proyecto sigue los principios de **Clean Architecture**, separando las responsabilidades en diferentes capas para mejorar el mantenimiento, la capacidad de prueba y el desarrollo futuro.

| Capa | Responsabilidad |
|---|---|
| Domain | Entidades, reglas de negocio e interfaces de repositorio. |
| Application | Casos de uso y lógica de aplicación. |
| Infrastructure | Implementaciones técnicas, cifrado y persistencia. |
| Presentation | Interacción con el usuario e interfaz de consola. |

### Dirección de las dependencias

Las dependencias deben dirigirse hacia el interior de la arquitectura, es decir, hacia su núcleo. Las capas externas pueden depender de las abstracciones internas, pero la capa de dominio no debe depender de detalles de infraestructura o presentación.

## 💾 Estrategia de persistencia

La implementación de la persistencia se desarrollará progresivamente para mantener una arquitectura fácil de probar y comprender.

### Repositorio en memoria

La primera implementación planificada será `InMemoryCredentialRepository`, ubicada en el paquete de persistencia de infraestructura.

Su objetivo será proporcionar una implementación sencilla del repositorio que almacene credenciales en memoria mientras la aplicación esté ejecutándose.

Esta implementación intermedia permitirá probar la abstracción del repositorio y los servicios de aplicación sin introducir todavía el manejo de archivos ni el almacenamiento permanente.

**Características principales:**

- Implementará la interfaz existente `CredentialRepository`.
- Almacenará las credenciales en la memoria de la aplicación.
- No proporcionará almacenamiento permanente.
- Los datos almacenados se perderán cuando finalice la aplicación.
- Estará destinada al desarrollo y las pruebas como implementación intermedia.

### Persistencia en archivos locales

Después de validar la implementación en memoria, la siguiente etapa consistirá en incorporar persistencia local.

El objetivo será almacenar los datos de las credenciales cifrados para que sigan disponibles después de cerrar la aplicación.

La implementación de persistencia local deberá trabajar conjuntamente con los componentes criptográficos:

- `MasterKeyDeriver` derivará la clave AES-256 a partir de la contraseña maestra y la salt de la bóveda.
- `CredentialEncryptor` cifrará y descifrará los datos de las credenciales.
- La salt y los datos cifrados deberán almacenarse y recuperarse de forma coherente.

Todavía no se ha implementado ni el almacenamiento del repositorio en memoria ni la persistencia permanente en archivos locales.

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
- Vector de inicialización (IV) de 96 bits (12 bytes).
- Etiqueta de autenticación de 128 bits.
- Generación de un nuevo IV aleatorio mediante `SecureRandom` en cada operación de cifrado.
- El IV se almacena junto al texto cifrado porque no necesita mantenerse en secreto.
- Verificación de autenticidad AES-GCM durante el descifrado.
- Detección de modificaciones no autorizadas en los datos cifrados.
- Rechazo del descifrado cuando se utiliza una clave AES incorrecta.
- Rechazo de claves AES-128 y AES-192 tanto durante el cifrado como durante el descifrado.

El formato de los datos cifrados es:

```text
[IV de 12 bytes][Texto cifrado + Etiqueta de autenticación de 128 bits]
```

El componente `CredentialEncryptor` es responsable de las operaciones de cifrado y descifrado.

</details>

<details>
<summary>🔑 Derivación de claves maestras mediante PBKDF2</summary>

El componente `MasterKeyDeriver` deriva claves secretas AES-256 a partir de una contraseña maestra utilizando **PBKDF2 con HMAC-SHA-256**.

Características de la implementación actual:

- Genera salts aleatorias criptográficamente seguras de 16 bytes (128 bits) mediante `SecureRandom`.
- Valida las contraseñas maestras y rechaza valores nulos, vacíos y compuestos únicamente por espacios en blanco.
- Valida las salts y exige exactamente 16 bytes.
- Utiliza `PBKDF2WithHmacSHA256` como algoritmo de derivación de claves.
- Utiliza un número de iteraciones de 600.000.
- Deriva una clave de 256 bits (32 bytes) compatible con `CredentialEncryptor`.
- Utiliza `PBEKeySpec` para proporcionar la contraseña, la salt, el número de iteraciones y la longitud solicitada de la clave al algoritmo de derivación.
- Utiliza `SecretKeyFactory` para realizar la derivación PBKDF2.
- Utiliza `SecretKeySpec` para representar los bytes derivados como una clave secreta AES.
- Limpia la copia interna de la contraseña almacenada por `PBEKeySpec` después del intento de derivación.
- Sobrescribe el array temporal de bytes de la clave derivada después de crear la clave secreta AES.
- Convierte los errores criptográficos en `IllegalStateException`, conservando la excepción original como causa.

### Gestión de la salt

La salt no es secreta y puede almacenarse junto a los datos cifrados de la bóveda o sus metadatos.

- Se genera una nueva salt aleatoria al crear una bóveda nueva.
- La salt almacenada anteriormente debe reutilizarse al desbloquear la misma bóveda.
- Debe generarse una nueva salt al crear una bóveda diferente o establecer intencionadamente un nuevo contexto de derivación de claves.
- Generar una salt nueva en cada intento de desbloqueo produciría una clave derivada diferente e impediría descifrar los datos existentes.

### Número de iteraciones

El número actual de iteraciones está establecido en 600.000 como valor de configuración inicial. Todavía no se ha evaluado su rendimiento ni se ha establecido como configuración definitiva del proyecto. Su idoneidad deberá revisarse teniendo en cuenta las recomendaciones de seguridad actuales y las mediciones realizadas en el entorno de destino.

### Gestión de datos sensibles

El código que llama al componente sigue siendo responsable de limpiar el array original de contraseña maestra `char[]` cuando deje de necesitarlo.

La limpieza de arrays temporales reduce la exposición de datos sensibles en memoria, pero no garantiza que todas las copias internas hayan sido eliminadas.

La autenticación mediante contraseña maestra y la persistencia local de credenciales cifradas todavía no se han implementado.

La seguridad general también dependerá de la gestión de claves y de la protección de los datos almacenados localmente.

</details>

## 🧪 Pruebas

El proyecto utiliza **JUnit 5** para realizar pruebas unitarias.

Las pruebas siguen el patrón **Arrange-Act-Assert (AAA)**:

1. **Arrange:** Preparar los datos y objetos necesarios para la prueba.
2. **Act:** Ejecutar el comportamiento que se quiere comprobar.
3. **Assert:** Verificar que el resultado coincide con el esperado.

Los detalles de las pruebas están organizados por clase:

<details>
<summary>🧪 CredentialTest</summary>

Pruebas unitarias para la entidad `Credential`.

- Verificar la creación de credenciales válidas.
- Comprobar que se generan identificadores únicos.
- Verificar la fecha y hora de creación.
- Validar los campos obligatorios (`service`, `username` y `password`).
- Comprobar que el campo `notes` acepta valores nulos, vacíos y compuestos por espacios.
- Comprobar los mensajes de excepción esperados.

</details>

<details>
<summary>🧪 CreateCredentialServiceTest</summary>

Pruebas unitarias para el servicio de aplicación `CreateCredentialService`.

- Verificar que una credencial se crea y se guarda.
- Comprobar que el repositorio recibe la credencial creada.
- Validar los campos obligatorios.
- Verificar que las credenciales no válidas no se guardan.
- Comprobar el comportamiento cuando el repositorio es nulo.
- Verificar los mensajes de excepción esperados.

Se utiliza un `FakeCredentialRepository` para comprobar las interacciones con el repositorio sin necesitar una implementación de persistencia real.

</details>

<details>
<summary>🧪 CredentialEncryptorTest</summary>

Pruebas unitarias para el componente `CredentialEncryptor`.

**Pruebas de cifrado:**

- Verificar que el cifrado de datos se realiza correctamente.
- Comprobar la longitud esperada de los datos cifrados.
- Verificar que cada operación de cifrado genera un IV diferente.
- Comprobar que dos operaciones de cifrado producen resultados diferentes.
- Verificar que se rechazan los datos originales nulos.
- Verificar que se rechazan las claves secretas nulas.
- Verificar que se rechazan las claves secretas que no son AES.
- Verificar que se rechazan las claves AES-128.
- Verificar que se rechazan las claves AES-192.

**Pruebas de descifrado:**

- Verificar que el descifrado de datos se realiza correctamente.
- Comprobar que los datos descifrados coinciden con los datos originales.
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

Pruebas unitarias para el componente `MasterKeyDeriver`.

**Pruebas de generación de salt:**

- Verificar que las salts generadas contienen exactamente 16 bytes (128 bits).
- Verificar que las operaciones consecutivas de generación de salt producen valores diferentes.
- Verificar que cada operación de generación de salt devuelve un array independiente.

Estas pruebas verifican el comportamiento esperado del mecanismo de generación aleatoria de salts. La generación aleatoria no puede garantizar matemáticamente que nunca se produzcan colisiones.

**Pruebas de derivación de claves:**

- Verificar que se devuelve una clave secreta AES-256 válida.
- Verificar que la misma contraseña maestra y la misma salt producen la misma clave derivada.
- Verificar que diferentes salts producen claves derivadas diferentes.
- Verificar que la clave derivada siempre contiene 256 bits (32 bytes).
- Verificar que el array original de la contraseña maestra no se modifica.
- Verificar que las operaciones repetidas de derivación no modifican la contraseña maestra original.

**Pruebas de validación de contraseña maestra y salt:**

- Verificar que se rechazan las contraseñas maestras nulas.
- Verificar que se rechazan las contraseñas maestras vacías.
- Verificar que se rechazan las contraseñas compuestas únicamente por espacios en blanco.
- Verificar que se rechazan las salts nulas.
- Verificar que se rechazan las salts con una longitud no válida.
- Verificar que una salt no válida no provoca la modificación de la contraseña maestra original.

**Pruebas de integración:**

- Verificar que una clave AES-256 derivada funciona correctamente con `CredentialEncryptor` para cifrar y descifrar datos.
- Verificar que una clave derivada de una contraseña maestra diferente no puede descifrar los datos cifrados con la clave derivada original.

</details>

### Ejecutar las pruebas

Para ejecutar todas las pruebas desde el directorio raíz del proyecto:

```bash
mvn clean test
```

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
│   │               │   │   └── InMemoryCredentialRepository.java (pendiente)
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
- **Maven:** Gestión de dependencias y construcción del proyecto.
- **JUnit 5:** Framework de pruebas unitarias.
- **Java Cryptography Architecture (JCA):** API criptográfica de Java.
- **PBKDF2-HMAC-SHA-256:** Derivación de claves basada en contraseñas.
- **AES-256-GCM:** Cifrado autenticado.
- **Git y GitHub:** Control de versiones y alojamiento del repositorio.
- **IntelliJ IDEA:** Entorno de desarrollo integrado.

## 📚 Documentación

El código fuente incluye documentación JavaDoc en inglés, que describe las clases, métodos, parámetros, valores de retorno, excepciones y detalles relevantes de implementación.

La configuración de JavaDoc incluye los miembros privados para que también esté disponible la documentación de implementación.

Para generar la documentación JavaDoc desde el directorio raíz del proyecto:

```bash
mvn clean javadoc:javadoc
```

El objetivo `clean` elimina los archivos de compilación generados anteriormente antes de crear la documentación nueva. Esto ayuda a evitar que permanezcan archivos JavaDoc obsoletos en el directorio de salida.

La documentación generada estará disponible en:

```text
target/reports/apidocs/index.html
```

## 🎯 Objetivos de aprendizaje

Este proyecto tiene como objetivo desarrollar conocimientos prácticos sobre:

- Arquitectura de software y separación de responsabilidades.
- Principios SOLID y diseño orientado a objetos.
- Inyección de dependencias.
- Pruebas unitarias y pruebas parametrizadas.
- Programación segura y criptografía aplicada.
- Derivación de claves criptográficas basada en contraseñas.
- Persistencia local de datos.
- Desarrollo multiplataforma con Flutter y Dart.
- Flujos de trabajo profesionales con Git y GitHub.

## ⚠️ Aviso de seguridad

Este proyecto tiene fines educativos. No debe utilizarse para almacenar contraseñas reales ni información sensible hasta que se hayan implementado, probado y revisado todas las medidas de seguridad necesarias.

---

**Estado del proyecto:** En desarrollo 🚧