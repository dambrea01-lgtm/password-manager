
# 🔐 Gestor de Contraseñas

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

Aplicación multiplataforma para gestionar credenciales de forma segura. El proyecto comienza como una aplicación de consola desarrollada en Java y evolucionará hacia una interfaz gráfica multiplataforma con Flutter y Dart.

## 🚀 Funcionalidades

<details>
<summary>✅ Funcionalidades completadas (21)</summary>

- [x] Configuración inicial del proyecto Java con Maven.
- [x] Configuración del repositorio Git y GitHub.
- [x] Menú básico de consola.
- [x] Documentación JavaDoc.
- [x] Estructura basada en Clean Architecture.
- [x] Entidad `Credential` con validaciones.
- [x] Generación automática de identificadores UUID.
- [x] Registro automático de fecha de creación.
- [x] Campo opcional para notas.
- [x] Normalización de los campos de servicio y usuario.
- [x] Configuración de JUnit 5.
- [x] Pruebas parametrizadas para validar los campos obligatorios.
- [x] Interfaz `CredentialRepository`.
- [x] Servicio de aplicación `CreateCredentialService`.
- [x] Inyección de dependencias mediante constructor.
- [x] Pruebas unitarias de la entidad `Credential`.
- [x] Pruebas unitarias de `CreateCredentialService`.
- [x] Implementación de un repositorio falso (*Fake Repository*) para pruebas.
- [x] Validación de dependencias y datos antes de guardar credenciales.
- [x] Implementación del cifrado AES-GCM.
- [x] Generación de IV aleatorio mediante `SecureRandom`.

</details>

<details>
<summary>📋 Funcionalidades planificadas (8)</summary>

- [ ] Implementar el descifrado AES-GCM.
- [ ] Derivar claves criptográficas a partir de una contraseña maestra mediante PBKDF2.
- [ ] Implementar la persistencia local de credenciales cifradas.
- [ ] Implementar autenticación mediante contraseña maestra.
- [ ] Desarrollar un generador seguro de contraseñas.
- [ ] Implementar búsqueda y filtrado de credenciales.
- [ ] Desarrollar una interfaz gráfica multiplataforma con Flutter y Dart.
- [ ] Añadir funcionalidades adicionales de seguridad y gestión.

</details>

## 🏗️ Arquitectura del proyecto

El proyecto sigue los principios de **Clean Architecture**, separando las responsabilidades en distintas capas para facilitar el mantenimiento, las pruebas y la evolución de la aplicación.

| Capa | Responsabilidad |
|---|---|
| Domain | Entidades, reglas de negocio e interfaces de repositorio. |
| Application | Casos de uso y lógica de aplicación. |
| Infrastructure | Implementaciones técnicas, cifrado y persistencia. |
| Presentation | Interacción con el usuario e interfaz de consola. |

### Dirección de dependencias

Las dependencias deben apuntar hacia el interior de la arquitectura. Las capas externas pueden depender de las abstracciones internas, pero el dominio no debe depender de detalles de infraestructura o presentación.

## 🔒 Seguridad y cifrado

El proyecto utiliza **AES-GCM** como algoritmo de cifrado autenticado.

Características de la implementación actual:

- AES como algoritmo de cifrado simétrico.
- Modo GCM para proporcionar confidencialidad, integridad y autenticidad.
- Transformación `AES/GCM/NoPadding`.
- IV de 96 bits (12 bytes).
- Etiqueta de autenticación de 128 bits.
- Generación de un nuevo IV mediante `SecureRandom` para cada operación de cifrado.
- Almacenamiento del IV junto al texto cifrado, ya que no necesita mantenerse en secreto.
- Detección de modificaciones no autorizadas mediante la autenticación GCM.

La gestión y derivación de claves se implementará en una fase posterior. La seguridad global dependerá también de la protección de la contraseña maestra, la gestión de claves y el almacenamiento local.

## 🧪 Pruebas

El proyecto utiliza **JUnit 5** para realizar pruebas unitarias.

Las pruebas siguen el patrón **Arrange-Act-Assert (AAA)**:

1. **Arrange:** preparar los datos y objetos necesarios.
2. **Act:** ejecutar el comportamiento que se quiere probar.
3. **Assert:** comprobar que el resultado coincide con el esperado.

Los detalles de las pruebas están organizados por clase:

<details>
<summary>🧪 CredentialTest</summary>

<div style="background-color: #f2f2f2; padding: 12px; border-radius: 6px;">

Pruebas unitarias de la entidad `Credential`.

- Verificación de la creación de credenciales válidas.
- Comprobación de la generación de identificadores únicos.
- Verificación de la fecha de creación.
- Validación de los campos obligatorios (`service`, `username` y `password`).
- Comprobación de que el campo `notes` admite valores nulos, vacíos y espacios en blanco.
- Verificación de los mensajes de excepción esperados.

</div>
</details>

<details>
<summary>🧪 CreateCredentialServiceTest</summary>

<div style="background-color: #f2f2f2; padding: 12px; border-radius: 6px;">

Pruebas unitarias del servicio `CreateCredentialService`.

- Comprobación de la creación y almacenamiento de una credencial.
- Verificación de que el repositorio recibe la credencial creada.
- Validación de los campos obligatorios.
- Comprobación de que no se intenta guardar una credencial inválida.
- Verificación del comportamiento cuando el repositorio es nulo.
- Comprobación de los mensajes de excepción.

Se utiliza un `FakeCredentialRepository` para comprobar las interacciones con el repositorio sin necesitar una implementación real de persistencia.

</div>
</details>

<details>
<summary>🧪 CredentialEncryptorTest</summary>

<div style="background-color: #f2f2f2; padding: 12px; border-radius: 6px;">

Pruebas unitarias del componente `CredentialEncryptor`.

- Comprobación del cifrado correcto de datos.
- Verificación del tamaño del resultado cifrado.
- Comprobación de que cada operación genera un IV diferente.
- Verificación de que dos operaciones de cifrado producen resultados diferentes.
- Comprobación del rechazo de texto nulo.
- Comprobación del rechazo de claves nulas.

</div>
</details>

### Ejecutar las pruebas

Para ejecutar todas las pruebas unitarias desde la raíz del proyecto:

```bash
mvn test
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

## 🛠️ Tecnologías utilizadas

- **Java 17:** lenguaje principal de desarrollo.
- **Maven:** gestión de dependencias y construcción del proyecto.
- **JUnit 5:** pruebas unitarias.
- **Java Cryptography Architecture (JCA):** API criptográfica de Java.
- **AES-GCM:** cifrado autenticado.
- **Git y GitHub:** control de versiones y alojamiento del repositorio.
- **IntelliJ IDEA:** entorno de desarrollo.

## 📚 Documentación

El código fuente incluye documentación JavaDoc en inglés para describir clases, métodos, parámetros, valores de retorno y excepciones.

Para generar la documentación JavaDoc:

```bash
mvn javadoc:javadoc
```

## 🎯 Objetivos de aprendizaje

Este proyecto tiene como objetivo profundizar en:

- Arquitectura de software y separación de responsabilidades.
- Principios SOLID y diseño orientado a objetos.
- Inyección de dependencias.
- Desarrollo de pruebas unitarias y pruebas parametrizadas.
- Programación segura y criptografía aplicada.
- Persistencia local de datos.
- Desarrollo multiplataforma con Flutter y Dart.
- Uso profesional de Git y GitHub.

## ⚠️ Aviso de seguridad

Este proyecto tiene fines educativos. No debe utilizarse para almacenar contraseñas reales ni información sensible mientras no se hayan implementado y revisado todas las medidas de seguridad necesarias.

---

**Estado del proyecto:** En desarrollo 🚧
