
# 🔐 Gestor de Contraseñas

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

Una aplicación multiplataforma para gestionar credenciales de forma segura. El proyecto comienza como una aplicación de consola desarrollada en Java y evolucionará hacia una interfaz gráfica multiplataforma utilizando Flutter y Dart.

## 🚀 Características

<details>
<summary>✅ Características completadas (22)</summary>

- [x] Configuración inicial del proyecto Java con Maven.
- [x] Configuración del repositorio Git y GitHub.
- [x] Menú básico de consola.
- [x] Documentación JavaDoc.
- [x] Estructura del proyecto basada en Clean Architecture.
- [x] Entidad `Credential` con validaciones.
- [x] Generación automática de UUID.
- [x] Registro automático de fecha y hora de creación.
- [x] Campo opcional para notas.
- [x] Eliminación automática de espacios al inicio y al final de los campos de servicio y usuario.
- [x] Configuración de JUnit 5.
- [x] Pruebas parametrizadas para validar campos obligatorios.
- [x] Interfaz `CredentialRepository`.
- [x] Servicio de aplicación `CreateCredentialService`.
- [x] Inyección de dependencias mediante constructor.
- [x] Pruebas unitarias de la entidad `Credential`.
- [x] Pruebas unitarias de `CreateCredentialService`.
- [x] Implementación de un repositorio falso para las pruebas.
- [x] Validación de dependencias y datos antes de guardar credenciales.
- [x] Implementación del cifrado AES-GCM.
- [x] Generación de IV aleatorio mediante `SecureRandom`.
- [x] Descifrado AES-GCM con verificación de autenticidad.

</details>

<details>
<summary>📋 Características planificadas (8)</summary>

- [ ] Validar que las claves AES tengan exactamente 256 bits.
- [ ] Derivar claves criptográficas a partir de una contraseña maestra utilizando PBKDF2.
- [ ] Implementar persistencia local de credenciales cifradas.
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

Las dependencias deben dirigirse hacia el núcleo de la arquitectura. Las capas externas pueden depender de las abstracciones internas, pero la capa de dominio no debe depender de los detalles de infraestructura o presentación.

## 🔒 Seguridad y cifrado

El proyecto utiliza **AES-GCM** como algoritmo de cifrado autenticado.

Características actuales de la implementación:

- AES como algoritmo de cifrado simétrico.
- Modo GCM para proporcionar confidencialidad, integridad y autenticidad.
- Transformación `AES/GCM/NoPadding`.
- Vector de inicialización (IV) de 96 bits (12 bytes).
- Etiqueta de autenticación de 128 bits.
- Generación de un nuevo IV aleatorio mediante `SecureRandom` en cada operación de cifrado.
- Almacenamiento del IV junto al texto cifrado, ya que no necesita mantenerse en secreto.
- Verificación de autenticidad AES-GCM durante el descifrado.
- Detección de modificaciones no autorizadas en los datos cifrados.
- Rechazo del descifrado cuando se utiliza una clave AES incorrecta.

La gestión de claves, la validación del tamaño AES-256 y la derivación de claves se implementarán en fases posteriores. La seguridad global también dependerá de la protección de la contraseña maestra, la gestión de claves y el almacenamiento local de los datos.

## 🧪 Pruebas

El proyecto utiliza **JUnit 5** para realizar pruebas unitarias.

Las pruebas siguen el patrón **Arrange-Act-Assert (AAA)**:

1. **Arrange:** Preparar los datos y objetos necesarios para la prueba.
2. **Act:** Ejecutar el comportamiento que se desea comprobar.
3. **Assert:** Verificar que el resultado coincide con el comportamiento esperado.

Los detalles de las pruebas están organizados por clase:

<details>
<summary>🧪 CredentialTest</summary>

Pruebas unitarias de la entidad `Credential`.

- Comprobar la creación de credenciales válidas.
- Verificar que se generan identificadores únicos.
- Comprobar la fecha de creación.
- Validar los campos obligatorios (`service`, `username` y `password`).
- Verificar que el campo `notes` acepta valores nulos, vacíos y en blanco.
- Comprobar los mensajes de excepción esperados.

</details>

<details>
<summary>🧪 CreateCredentialServiceTest</summary>

Pruebas unitarias del servicio de aplicación `CreateCredentialService`.

- Comprobar que se crea y guarda una credencial.
- Verificar que el repositorio recibe la credencial creada.
- Validar los campos obligatorios.
- Comprobar que las credenciales inválidas no se guardan.
- Verificar el comportamiento cuando el repositorio es nulo.
- Comprobar los mensajes de excepción esperados.

Se utiliza un `FakeCredentialRepository` para verificar las interacciones con el repositorio sin necesitar una implementación real de persistencia.

</details>

<details>
<summary>🧪 CredentialEncryptorTest</summary>

Pruebas unitarias del componente `CredentialEncryptor`.

**Pruebas de cifrado:**

- Comprobar que los datos se cifran correctamente.
- Verificar la longitud esperada del resultado cifrado.
- Comprobar que cada operación de cifrado genera un IV diferente.
- Verificar que dos operaciones de cifrado producen resultados diferentes.
- Comprobar que se rechaza un texto original nulo.
- Comprobar que se rechazan claves secretas nulas.
- Comprobar que se rechazan claves que no utilizan AES.

**Pruebas de descifrado:**

- Comprobar que los datos se descifran correctamente.
- Verificar que los datos descifrados coinciden con el texto original.
- Comprobar que se rechazan datos cifrados nulos.
- Comprobar que se rechazan claves secretas nulas.
- Comprobar que se rechazan claves que no utilizan AES.
- Verificar que se rechazan datos cifrados con una longitud inferior a la mínima requerida.
- Comprobar que se detectan las modificaciones en los datos cifrados.
- Verificar que se rechaza el descifrado cuando se utiliza una clave AES diferente.

</details>

### Ejecución de las pruebas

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
│   │               │   └── security/
│   │               │       └── CredentialEncryptor.java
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
│                           └── CredentialEncryptorTest.java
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
- **JUnit 5:** Framework para pruebas unitarias.
- **Java Cryptography Architecture (JCA):** API criptográfica de Java.
- **AES-GCM:** Cifrado autenticado.
- **Git y GitHub:** Control de versiones y alojamiento del repositorio.
- **IntelliJ IDEA:** Entorno de desarrollo integrado.

## 📚 Documentación

El código fuente incluye documentación JavaDoc en inglés, describiendo clases, métodos, parámetros, valores de retorno y excepciones.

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
