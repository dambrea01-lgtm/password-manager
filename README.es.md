# 🔐 Password Manager

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

Aplicación multiplataforma para gestionar credenciales de forma segura. El proyecto comienza como una aplicación de consola desarrollada en Java y evolucionará hacia una interfaz gráfica multiplataforma utilizando Flutter y Dart.

## 🚀 Funcionalidades

<details>
<summary>✅ Funcionalidades completadas (23)</summary>

- [x] Configuración inicial del proyecto Java con Maven.
- [x] Configuración del repositorio Git y GitHub.
- [x] Menú básico de consola.
- [x] Documentación JavaDoc.
- [x] Estructura de proyecto basada en Clean Architecture.
- [x] Entidad `Credential` con validaciones.
- [x] Generación automática de UUID.
- [x] Registro automático de fecha y hora de creación.
- [x] Campo opcional para notas.
- [x] Eliminación automática de espacios exteriores en los campos de servicio y nombre de usuario.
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
- [x] Generación de IV aleatorios mediante `SecureRandom`.
- [x] Descifrado AES-GCM con verificación de autenticidad.
- [x] Validación de claves AES-256, rechazando claves de otros tamaños.

</details>

<details>
<summary>📋 Funcionalidades planificadas (7)</summary>

- [ ] Derivar claves criptográficas a partir de una contraseña maestra utilizando PBKDF2.
- [ ] Implementar persistencia local de credenciales cifradas.
- [ ] Implementar autenticación mediante contraseña maestra.
- [ ] Desarrollar un generador seguro de contraseñas.
- [ ] Implementar búsqueda y filtrado de credenciales.
- [ ] Desarrollar una interfaz gráfica multiplataforma utilizando Flutter y Dart.
- [ ] Añadir funcionalidades adicionales de seguridad y gestión de credenciales.

</details>

## 🏗️ Arquitectura del proyecto

El proyecto sigue los principios de **Clean Architecture**, separando las responsabilidades en diferentes capas para mejorar el mantenimiento, la capacidad de prueba y el desarrollo futuro.

| Capa | Responsabilidad |
|---|---|
| Domain | Entidades, reglas de negocio e interfaces de repositorio. |
| Application | Casos de uso y lógica de aplicación. |
| Infrastructure | Implementaciones técnicas, cifrado y persistencia. |
| Presentation | Interacción con el usuario e interfaz de consola. |

### Dirección de dependencias

Las dependencias deben dirigirse hacia el núcleo de la arquitectura. Las capas externas pueden depender de las abstracciones internas, pero la capa de dominio no debe depender de detalles de infraestructura o presentación.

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

Se ha incorporado el componente `MasterKeyDeriver` como base para la futura derivación de claves criptográficas a partir de contraseñas.

Implementación actual:

- Generación de salts aleatorias de 16 bytes (128 bits) mediante `SecureRandom`.
- Métodos de validación de los parámetros de entrada: contraseña maestra y salt.
- Pruebas unitarias para comprobar la longitud de las salts y que las generaciones consecutivas produzcan valores diferentes.

La derivación de claves PBKDF2 mediante HMAC-SHA-256 y la autenticación mediante contraseña maestra todavía no están implementadas.

La seguridad global también dependerá de la gestión de claves y de la protección de los datos almacenados localmente.

## 🧪 Pruebas

El proyecto utiliza **JUnit 5** para las pruebas unitarias.

Las pruebas siguen el patrón **Arrange-Act-Assert (AAA)**:

1. **Arrange:** Preparar los datos y objetos necesarios para la prueba.
2. **Act:** Ejecutar el comportamiento que se desea comprobar.
3. **Assert:** Verificar que el resultado coincide con el esperado.

Los detalles de las pruebas están organizados por clase:

<details>
<summary>🧪 CredentialTest</summary>

Pruebas unitarias para la entidad `Credential`.

- Comprobar la creación de credenciales válidas.
- Verificar que se generan identificadores únicos.
- Verificar la fecha y hora de creación.
- Validar los campos obligatorios (`service`, `username` y `password`).
- Comprobar que el campo `notes` admite valores null, vacíos y en blanco.
- Comprobar los mensajes de excepción esperados.

</details>

<details>
<summary>🧪 CreateCredentialServiceTest</summary>

Pruebas unitarias para el servicio de aplicación `CreateCredentialService`.

- Comprobar que una credencial se crea y se guarda.
- Verificar que el repositorio recibe la credencial creada.
- Validar los campos obligatorios.
- Comprobar que las credenciales inválidas no se guardan.
- Comprobar el comportamiento cuando el repositorio es null.
- Verificar los mensajes de excepción esperados.

Se utiliza un `FakeCredentialRepository` para comprobar las interacciones con el repositorio sin necesitar una implementación real de persistencia.

</details>

<details>
<summary>🧪 CredentialEncryptorTest</summary>

Pruebas unitarias para el componente `CredentialEncryptor`.

**Pruebas de cifrado:**

- Comprobar que el cifrado de datos se realiza correctamente.
- Verificar la longitud esperada de los datos cifrados.
- Comprobar que cada operación de cifrado genera un IV diferente.
- Verificar que dos operaciones de cifrado producen resultados diferentes.
- Comprobar que se rechaza un texto original null.
- Comprobar que se rechazan claves secretas null.
- Comprobar que se rechazan claves que no son AES.
- Verificar que se rechazan claves AES-128.
- Verificar que se rechazan claves AES-192.

**Pruebas de descifrado:**

- Comprobar que el descifrado de datos se realiza correctamente.
- Verificar que los datos descifrados coinciden con el texto original.
- Comprobar que se rechazan datos cifrados null.
- Comprobar que se rechazan claves secretas null.
- Comprobar que se rechazan claves que no son AES.
- Verificar que se rechazan datos cifrados cuya longitud es inferior al mínimo requerido.
- Comprobar que se detectan las modificaciones en los datos cifrados.
- Verificar que se rechaza el descifrado con una clave AES diferente.
- Verificar que se rechazan claves AES-128.
- Verificar que se rechazan claves AES-192.

</details>

<details>
<summary>🧪 MasterKeyDeriverTest</summary>

Pruebas unitarias para el componente `MasterKeyDeriver`.

**Pruebas de generación de salts:**

- Comprobar que las salts generadas no son null.
- Verificar que las salts generadas contienen exactamente 16 bytes (128 bits).
- Comprobar que dos generaciones consecutivas producen valores diferentes.

Estas pruebas verifican el comportamiento esperado del mecanismo de generación aleatoria de salts. La generación aleatoria no puede garantizar matemáticamente que nunca se produzcan colisiones.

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
- **AES-256-GCM:** Cifrado autenticado.
- **Git y GitHub:** Control de versiones y alojamiento del repositorio.
- **IntelliJ IDEA:** Entorno de desarrollo integrado.

## 📚 Documentación

El código fuente incluye documentación JavaDoc en inglés, que describe las clases, métodos, parámetros, valores de retorno y excepciones.

La configuración de JavaDoc incluye los miembros privados para que la documentación de implementación también esté disponible.

Para generar la documentación JavaDoc:

```bash
mvn javadoc:javadoc
```

## 🎯 Objetivos de aprendizaje

Este proyecto tiene como objetivo desarrollar conocimientos prácticos sobre:

- Arquitectura de software y separación de responsabilidades.
- Principios SOLID y diseño orientado a objetos.
- Inyección de dependencias.
- Pruebas unitarias y pruebas parametrizadas.
- Programación segura y criptografía aplicada.
- Persistencia local de datos.
- Desarrollo multiplataforma con Flutter y Dart.
- Flujos de trabajo profesionales con Git y GitHub.

## ⚠️ Aviso de seguridad

Este proyecto tiene fines educativos. No debe utilizarse para almacenar contraseñas reales ni información sensible hasta que se hayan implementado y revisado todas las medidas de seguridad necesarias.

---

**Estado del proyecto:** En desarrollo 🚧