# 🔐 Password Manager

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

Una aplicación multiplataforma para gestionar credenciales de forma segura. El proyecto comienza como una aplicación de consola desarrollada en Java y evolucionará hacia una interfaz gráfica multiplataforma utilizando Flutter y Dart.

## 🚀 Funcionalidades

<details>
<summary>✅ Funcionalidades completadas (30)</summary>

- [x] Configuración inicial del proyecto Java con Maven.
- [x] Configuración del repositorio Git y GitHub.
- [x] Menú básico de consola.
- [x] Documentación JavaDoc.
- [x] Estructura del proyecto basada en Clean Architecture.
- [x] Entidad `Credential` con validaciones.
- [x] Generación automática de UUID.
- [x] Registro automático de la fecha y hora de creación.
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
- [x] Validación de dependencias y datos antes de guardar credenciales.
- [x] Implementación de cifrado AES-GCM.
- [x] Generación de IV aleatorios mediante `SecureRandom`.
- [x] Descifrado AES-GCM con verificación de autenticidad.
- [x] Validación de claves AES-256, rechazando claves de otros tamaños.
- [x] Implementación de derivación de claves maestras mediante PBKDF2-HMAC-SHA-256.
- [x] Tests unitarios para `CredentialEncryptor`.
- [x] Tests unitarios para la derivación de claves PBKDF2 y la generación de salts.
- [x] Tests de validación de contraseña maestra y salt.
- [x] Tests de integración entre `MasterKeyDeriver` y `CredentialEncryptor`.
- [x] Implementación de `InMemoryCredentialRepository`.

</details>

<details>
<summary>📋 Funcionalidades pendientes (6)</summary>

- [ ] Implementar persistencia local de credenciales cifradas.
- [ ] Implementar autenticación mediante contraseña maestra.
- [ ] Desarrollar un generador seguro de contraseñas.
- [ ] Implementar búsqueda y filtrado de credenciales.
- [ ] Desarrollar una interfaz gráfica multiplataforma utilizando Flutter y Dart.
- [ ] Añadir nuevas funcionalidades de seguridad y gestión de credenciales.

</details>

## 🏗️ Arquitectura del Proyecto

El proyecto sigue los principios de **Clean Architecture**, separando las responsabilidades en diferentes capas para mejorar el mantenimiento, la capacidad de realizar pruebas y el desarrollo futuro.

| Capa | Responsabilidad |
|---|---|
| Domain (Dominio) | Entidades, reglas de negocio e interfaces de repositorio. |
| Application (Aplicación) | Casos de uso y lógica de aplicación. |
| Infrastructure (Infraestructura) | Implementaciones técnicas, cifrado y persistencia. |
| Presentation (Presentación) | Interacción con el usuario e interfaz de consola. |

### Dirección de las Dependencias

Las dependencias deben dirigirse hacia el interior de la arquitectura, hacia su núcleo. Las capas externas pueden depender de las abstracciones internas, pero la capa de dominio no debe depender de detalles de infraestructura o presentación.

## 💾 Estrategia de Persistencia

La implementación de la persistencia se está desarrollando progresivamente para mantener una arquitectura fácil de probar y comprender.

### Repositorio en Memoria

La primera implementación concreta del repositorio es `InMemoryCredentialRepository`, ubicada en el paquete de persistencia de infraestructura.

Su propósito es proporcionar una implementación sencilla que almacena las credenciales en memoria mientras la aplicación está en ejecución.

Esta implementación permite que los servicios de aplicación trabajen con un repositorio concreto sin introducir todavía gestión de archivos ni almacenamiento permanente.

**Características actuales de la implementación:**

- Implementa la interfaz `CredentialRepository`.
- Utiliza un `ArrayList` para almacenar credenciales en memoria.
- Implementa `save()` para añadir credenciales a la colección interna.
- Rechaza credenciales nulas mediante `Objects.requireNonNull()`.
- Implementa `findAll()` para recuperar todas las credenciales almacenadas.
- Devuelve una copia no modificable de la colección mediante `List.copyOf()`.
- Devuelve una lista vacía cuando no hay credenciales almacenadas.
- Mantiene el orden de inserción.
- No proporciona almacenamiento permanente.
- Los datos almacenados se pierden cuando finaliza la aplicación.
- No es thread-safe y está diseñado para el flujo actual de ejecución en un único hilo.

**Detalle importante de la implementación:**

`List.copyOf()` impide que los usuarios añadan o eliminen elementos a través de la lista devuelta. Sin embargo, crea una copia superficial (*shallow copy*): los objetos `Credential` individuales no se clonan.

### Persistencia en Archivos Locales

La siguiente etapa introducirá la persistencia local.

El objetivo es almacenar los datos de las credenciales cifrados para que sigan disponibles después de cerrar la aplicación.

La implementación de persistencia local tendrá que trabajar conjuntamente con los componentes criptográficos:

- `MasterKeyDeriver` derivará la clave AES-256 a partir de la contraseña maestra y el salt de la bóveda.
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
<summary>🔑 Derivación de Claves Maestras mediante PBKDF2</summary>

El componente `MasterKeyDeriver` deriva claves secretas AES-256 a partir de una contraseña maestra utilizando **PBKDF2 con HMAC-SHA-256**.

Características actuales de la implementación:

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

### Gestión del Salt

El salt no es secreto y puede almacenarse junto a los datos cifrados de la bóveda o sus metadatos.

- Se genera un nuevo salt aleatorio al crear una nueva bóveda.
- Se debe reutilizar el salt almacenado anteriormente al desbloquear la misma bóveda.
- Se debe generar un nuevo salt al crear una bóveda diferente o establecer intencionadamente un nuevo contexto de derivación de claves.
- Generar un nuevo salt en cada intento de desbloqueo produciría una clave derivada diferente e impediría descifrar los datos existentes.

### Número de Iteraciones

El número actual de iteraciones está establecido en 600.000 como valor de configuración inicial. Todavía no se ha evaluado mediante pruebas de rendimiento ni se ha establecido como configuración definitiva del proyecto. Su idoneidad deberá revisarse teniendo en cuenta las recomendaciones de seguridad actuales y las mediciones en el entorno de destino.

### Gestión de Datos Sensibles

El código que llama al componente sigue siendo responsable de limpiar el array original de contraseña maestra `char[]` cuando ya no sea necesario.

La limpieza de arrays temporales reduce la exposición de datos sensibles en memoria, pero no garantiza que todas las copias internas hayan sido eliminadas.

La autenticación mediante contraseña maestra y la persistencia local de credenciales cifradas todavía no están implementadas.

La seguridad global también dependerá de la gestión de claves y de la protección de los datos almacenados localmente.

</details>

## 🧪 Testing

El proyecto utiliza **JUnit 5** para realizar pruebas unitarias.

Los tests siguen el patrón **Arrange-Act-Assert (AAA)**:

1. **Arrange:** Preparar los datos y objetos necesarios para la prueba.
2. **Act:** Ejecutar el comportamiento que se desea comprobar.
3. **Assert:** Verificar que el resultado coincide con el esperado.

Los detalles de los tests se organizan por clase:

<details>
<summary>🧪 CredentialTest</summary>

Tests unitarios para la entidad `Credential`.

- Verificar la creación de credenciales válidas.
- Comprobar que se generan identificadores únicos.
- Verificar la fecha y hora de creación.
- Validar los campos obligatorios (`service`, `username` y `password`).
- Comprobar que el campo `notes` acepta valores nulos, vacíos y compuestos por espacios en blanco.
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

Se utiliza un `FakeCredentialRepository` para comprobar las interacciones con el repositorio sin necesitar una implementación real de persistencia.

</details>

<details>
<summary>🧪 CredentialEncryptorTest</summary>

Tests unitarios para el componente `CredentialEncryptor`.

**Tests de cifrado:**

- Verificar el cifrado correcto de los datos.
- Comprobar la longitud esperada de los datos cifrados.
- Verificar que cada operación de cifrado genera un IV diferente.
- Comprobar que dos operaciones de cifrado producen resultados diferentes.
- Verificar que se rechaza un texto original nulo.
- Verificar que se rechazan claves secretas nulas.
- Verificar que se rechazan claves secretas que no son AES.
- Verificar que se rechazan claves AES-128.
- Verificar que se rechazan claves AES-192.

**Tests de descifrado:**

- Verificar el descifrado correcto de los datos.
- Comprobar que los datos descifrados coinciden con el texto original.
- Verificar que se rechazan datos cifrados nulos.
- Verificar que se rechazan claves secretas nulas.
- Verificar que se rechazan claves secretas que no son AES.
- Verificar que se rechazan datos cifrados cuya longitud es inferior al mínimo requerido.
- Verificar que se detectan las modificaciones en los datos cifrados.
- Verificar que se rechaza el descifrado con una clave secreta AES diferente.
- Verificar que se rechazan claves AES-128.
- Verificar que se rechazan claves AES-192.

</details>

<details>
<summary>🧪 MasterKeyDeriverTest</summary>

Tests unitarios para el componente `MasterKeyDeriver`.

**Tests de generación de salt:**

- Verificar que los salts generados contienen exactamente 16 bytes (128 bits).
- Verificar que dos operaciones consecutivas de generación producen valores diferentes.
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
- Verificar que se rechazan contraseñas compuestas únicamente por espacios en blanco.
- Verificar que se rechazan salts nulos.
- Verificar que se rechazan salts con una longitud no válida.
- Verificar que un salt no válido no provoca modificaciones en el array original de contraseña maestra.

**Tests de integración:**

- Verificar que una clave AES-256 derivada funciona correctamente con `CredentialEncryptor` para cifrar y descifrar datos.
- Verificar que una clave derivada de una contraseña maestra diferente no puede descifrar datos cifrados con la clave derivada original.

</details>

### Ejecución de los Tests

Para ejecutar todos los tests unitarios desde el directorio raíz del proyecto:

```bash
mvn clean test
```

### Compilación del Proyecto

Para limpiar los archivos de compilaciones anteriores y compilar el proyecto:

```bash
mvn clean compile
```

La implementación del repositorio en memoria se ha compilado correctamente con Java 17. Los tests unitarios específicos de este repositorio todavía están pendientes.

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

El código fuente incluye documentación JavaDoc en inglés, que describe clases, métodos, parámetros, valores de retorno, excepciones y detalles relevantes de implementación.

La configuración de JavaDoc incluye los miembros privados para que la documentación de implementación también esté disponible.

Para generar la documentación JavaDoc desde el directorio raíz del proyecto:

```bash
mvn clean javadoc:javadoc
```

El objetivo `clean` elimina los archivos de compilaciones anteriores antes de generar la documentación actualizada. Esto ayuda a evitar que permanezcan archivos JavaDoc obsoletos en el directorio de salida.

La documentación generada está disponible en:

```text
target/reports/apidocs/index.html
```

## 🎯 Objetivos de Aprendizaje

Este proyecto tiene como objetivo desarrollar conocimientos prácticos sobre:

- Arquitectura de software y separación de responsabilidades.
- Principios SOLID y diseño orientado a objetos.
- Inyección de dependencias.
- Pruebas unitarias y pruebas parametrizadas.
- Programación segura y criptografía aplicada.
- Derivación criptográfica de claves basada en contraseñas.
- Persistencia local de datos.
- Desarrollo multiplataforma con Flutter y Dart.
- Flujos de trabajo profesionales con Git y GitHub.

## ⚠️ Aviso de Seguridad

Este proyecto tiene fines educativos. No debe utilizarse para almacenar contraseñas reales ni información sensible hasta que se hayan implementado, probado y revisado todas las medidas de seguridad necesarias.

---

**Estado del proyecto:** En desarrollo 🚧