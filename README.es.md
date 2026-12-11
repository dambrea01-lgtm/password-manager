# 🔐 Gestor de Contraseñas

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

Aplicación multiplataforma para gestionar credenciales de forma segura. El proyecto comienza como una aplicación de consola desarrollada en Java y evolucionará hacia una interfaz gráfica multiplataforma utilizando Flutter y Dart.

## 🚀 Funcionalidades

<details>
<summary>✅ Funcionalidades completadas (24)</summary>

- [x] Configuración inicial del proyecto Java con Maven.
- [x] Configuración del repositorio Git y GitHub.
- [x] Menú básico de consola.
- [x] Documentación JavaDoc.
- [x] Estructura del proyecto basada en Clean Architecture.
- [x] Entidad `Credential` con validaciones.
- [x] Generación automática de UUID.
- [x] Registro automático de la fecha de creación.
- [x] Campo opcional para notas.
- [x] Eliminación automática de espacios al inicio y al final de los campos de servicio y usuario.
- [x] Configuración de JUnit 5.
- [x] Pruebas parametrizadas para la validación de campos obligatorios.
- [x] Interfaz `CredentialRepository`.
- [x] Servicio de aplicación `CreateCredentialService`.
- [x] Inyección de dependencias mediante constructor.
- [x] Pruebas unitarias para la entidad `Credential`.
- [x] Pruebas unitarias para `CreateCredentialService`.
- [x] Implementación de un repositorio falso (`Fake Repository`) para pruebas.
- [x] Validación de dependencias y datos antes de guardar credenciales.
- [x] Implementación del cifrado AES-GCM.
- [x] Generación de IV aleatorio mediante `SecureRandom`.
- [x] Descifrado AES-GCM con verificación de autenticidad.
- [x] Validación de claves AES-256, rechazando claves de otros tamaños.
- [x] Implementación de derivación de claves maestras mediante PBKDF2-HMAC-SHA-256.

</details>

<details>
<summary>📋 Funcionalidades planificadas (6)</summary>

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
| Domain | Entidades, reglas de negocio e interfaces de repositorios. |
| Application | Casos de uso y lógica de aplicación. |
| Infrastructure | Implementaciones técnicas, cifrado y persistencia. |
| Presentation | Interacción con el usuario e interfaz de consola. |

### Dirección de dependencias

Las dependencias deben dirigirse hacia el interior de la arquitectura, es decir, hacia su núcleo. Las capas externas pueden depender de las abstracciones internas, pero la capa de dominio no debe depender de detalles de infraestructura o presentación.

## 🔒 Seguridad y cifrado

El proyecto utiliza **AES-256-GCM** como algoritmo de cifrado autenticado.

Características de la implementación actual:

- AES-256 como algoritmo de cifrado simétrico, que requiere una clave secreta de 256 bits (32 bytes).
- Se rechazan las claves AES que no contienen exactamente 32 bytes.
- Modo GCM para proporcionar confidencialidad, integridad y autenticidad.
- Transformación `AES/GCM/NoPadding`.
- Vector de inicialización (IV) de 96 bits (12 bytes).
- Etiqueta de autenticación de 128 bits.
- Generación de un nuevo IV aleatorio mediante `SecureRandom` para cada operación de cifrado.
- El IV se almacena junto al texto cifrado porque no necesita mantenerse en secreto.
- Verificación de autenticidad AES-GCM durante el descifrado.
- Detección de modificaciones no autorizadas en los datos cifrados.
- Rechazo del descifrado cuando se utiliza una clave AES incorrecta.
- Rechazo de claves AES-128 y AES-192 tanto durante el cifrado como durante el descifrado.

### Derivación de la clave maestra

El componente `MasterKeyDeriver` deriva claves secretas AES-256 a partir de una contraseña maestra utilizando **PBKDF2 con HMAC-SHA-256**.

Características de la implementación actual:

- Generación de sales aleatorias criptográficamente seguras de 16 bytes (128 bits) mediante `SecureRandom`.
- Validación de contraseñas maestras, rechazando valores nulos, vacíos o que contengan únicamente espacios en blanco.
- Validación de sales, exigiendo exactamente 16 bytes.
- Utilización de `PBKDF2WithHmacSHA256` como algoritmo de derivación de claves.
- Derivación de una clave de 256 bits (32 bytes), compatible con `CredentialEncryptor`.
- Utilización de `PBEKeySpec` para proporcionar la contraseña, la salt, el número de iteraciones y la longitud deseada de la clave al algoritmo de derivación.
- Utilización de `SecretKeyFactory` para ejecutar la derivación PBKDF2.
- Utilización de `SecretKeySpec` para representar los bytes derivados como una clave secreta AES.
- Limpieza de la copia interna de la contraseña almacenada por `PBEKeySpec` después del intento de derivación.
- Sobrescritura del array temporal de bytes de la clave derivada después de crear la clave secreta AES.
- Conversión de los errores criptográficos en `IllegalStateException`, conservando la excepción original como causa.

El número actual de iteraciones está configurado en 600.000 como valor inicial. Todavía no se ha evaluado su rendimiento ni se ha establecido como configuración definitiva del proyecto. Su idoneidad deberá revisarse de acuerdo con las recomendaciones de seguridad vigentes y medirse en el entorno de destino.

El código que invoca el método sigue siendo responsable de limpiar el array original `char[]` de la contraseña maestra cuando ya no sea necesario. La limpieza de los arrays temporales reduce la exposición de datos sensibles en memoria, pero no garantiza que todas las copias internas hayan sido eliminadas.

La autenticación mediante contraseña maestra y la persistencia local de credenciales cifradas todavía no están implementadas.

La seguridad global también dependerá de la gestión de claves y de la protección de los datos almacenados localmente.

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
- Verificar la fecha de creación.
- Validar los campos obligatorios (`service`, `username` y `password`).
- Comprobar que el campo `notes` acepta valores nulos, vacíos y en blanco.
- Comprobar los mensajes de excepción esperados.

</details>

<details>
<summary>🧪 CreateCredentialServiceTest</summary>

Pruebas unitarias para el servicio de aplicación `CreateCredentialService`.

- Verificar que una credencial se crea y se guarda.
- Comprobar que el repositorio recibe la credencial creada.
- Validar los campos obligatorios.
- Verificar que las credenciales inválidas no se guardan.
- Comprobar el comportamiento cuando el repositorio es nulo.
- Verificar los mensajes de excepción esperados.

Se utiliza un `FakeCredentialRepository` para comprobar las interacciones con el repositorio sin necesitar una implementación real de persistencia.

</details>

<details>
<summary>🧪 CredentialEncryptorTest</summary>

Pruebas unitarias para el componente `CredentialEncryptor`.

**Pruebas de cifrado:**

- Verificar que el cifrado de datos se realiza correctamente.
- Comprobar la longitud esperada del resultado cifrado.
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

**Pruebas de generación de sales:**

- Verificar que las sales generadas no son nulas.
- Comprobar que las sales generadas contienen exactamente 16 bytes (128 bits).
- Verificar que dos operaciones consecutivas de generación de sales producen valores diferentes.

Estas pruebas verifican el comportamiento esperado del mecanismo de generación de sales aleatorias. La generación aleatoria no puede garantizar matemáticamente que nunca se produzcan colisiones.

Las pruebas unitarias de la derivación de claves PBKDF2 y de la validación de la contraseña maestra todavía están pendientes.

</details>

### Ejecutar las pruebas

Para ejecutar todas las pruebas unitarias desde el directorio raíz del proyecto:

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

La configuración de JavaDoc incluye los miembros privados para que la documentación de la implementación también esté disponible.

Para generar la documentación JavaDoc:

```bash
mvn javadoc:javadoc
```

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
- Derivación criptográfica de claves basada en contraseñas.
- Persistencia local de datos.
- Desarrollo multiplataforma con Flutter y Dart.
- Flujos de trabajo profesionales con Git y GitHub.

## ⚠️ Aviso de seguridad

Este proyecto tiene fines educativos. No debe utilizarse para almacenar contraseñas reales ni información sensible hasta que se hayan implementado, probado y revisado todas las medidas de seguridad necesarias.

---

**Estado del proyecto:** En desarrollo 🚧