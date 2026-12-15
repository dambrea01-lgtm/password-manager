# 🔐 Gestor de Contraseñas

[🇬🇧 English](./README.md) · [🇪🇸 Español](./README.es.md)

Un gestor de contraseñas multiplataforma actualmente en desarrollo como una **aplicación Java 17**.

La implementación inicial se centra en un núcleo de aplicación seguro, con una interfaz de línea de comandos prevista para una futura etapa. El objetivo a largo plazo es evolucionar hacia una aplicación de escritorio y móvil con una interfaz gráfica compartida mediante Flutter y Dart.

El proyecto prioriza la gestión segura de credenciales, Clean Architecture, la separación de responsabilidades y un diseño de software mantenible.

> 🚧 **Estado del proyecto: En desarrollo**
>
> Este es un proyecto educativo y no está preparado para producción.
> No lo utilices para almacenar contraseñas reales ni información sensible.

---

## ✨ Resumen del proyecto

| Área | Estado actual |
|---|---|
| Lenguaje | Java 17 |
| Arquitectura | Clean Architecture |
| Cifrado | AES-256-GCM |
| Derivación de claves | PBKDF2-HMAC-SHA-256 |
| Verificación de contraseña | Implementada |
| Creación del vault | Implementada con persistencia de metadatos y gestión de rollback |
| Autenticación y desbloqueo | Implementados en `VaultService` |
| Gestión de sesiones | Estados bloqueado y desbloqueado implementados |
| Metadatos del vault | Persistencia en archivos JSON implementada |
| Persistencia del vault | Almacenamiento en archivos JSON implementado |
| Persistencia de credenciales | Repositorio de credenciales cifradas implementado |
| Tests | JUnit 5 — 280 tests superados |
| Interfaz de usuario | Interfaz de línea de comandos planificada |
| Interfaz gráfica multiplataforma | Flutter y Dart planificados |

<details>
<summary>✅ Funcionalidades implementadas</summary>

### Arquitectura y dominio

- Proyecto Java 17 configurado con Maven.
- Estructura de paquetes basada en Clean Architecture.
- Modelos de dominio con validación de datos.
- Entidad `Credential` con UUID y fecha de creación.
- Record `VaultMetadata` con copias defensivas.
- `VaultSession` para gestionar los estados bloqueado y desbloqueado.
- Contratos de repositorios y puertos de aplicación.
- Inyección de dependencias mediante constructores.

### Capa de aplicación

- `VaultService` para la creación y el desbloqueo del vault.
- Validación de la contraseña maestra.
- Generación segura de salts y verificadores de contraseña.
- Persistencia de los metadatos de seguridad del vault.
- Creación coordinada del vault y sus metadatos.
- Eliminación compensatoria de los metadatos si falla la creación del vault.
- Autenticación de la contraseña contra los metadatos almacenados.
- Derivación de la clave maestra únicamente después de verificar correctamente la contraseña.
- Creación de `VaultSession` después de una autenticación satisfactoria.
- Conversión de errores de almacenamiento en excepciones de aplicación no verificadas.

### Seguridad

- Cifrado autenticado AES-256-GCM.
- Vectores de inicialización aleatorios de 12 bytes.
- Derivación de claves maestras mediante PBKDF2-HMAC-SHA-256.
- Claves de cifrado derivadas de 256 bits.
- Generación criptográficamente segura de salts de 16 bytes.
- Generación y verificación independiente de contraseñas mediante un verifier.
- 600.000 iteraciones PBKDF2 y salida del verifier de 256 bits.
- Etiqueta específica de separación de dominio para la verificación de contraseñas.
- Comparación en tiempo constante mediante `MessageDigest.isEqual()`.
- Copias defensivas y limpieza de arrays temporales sensibles cuando es posible.

### Persistencia

- Serialización y deserialización JSON mediante Jackson.
- `CredentialData` para transferir información de credenciales entre el dominio y las representaciones de persistencia.
- `EncryptedCredentialData` para almacenar entradas de credenciales cifradas.
- `VaultFile` para representar la estructura persistida del vault.
- `VaultFileStorage` para las operaciones sobre el archivo del vault.
- `VaultMetadataFileStorage` para las operaciones sobre los metadatos de seguridad.
- `InMemoryCredentialRepository`.
- `EncryptedCredentialRepository`.
- Comprobación de existencia, creación, carga y eliminación de archivos.
- Creación de directorios padre cuando no existen.
- Escritura y limpieza de archivos temporales.
- Intentos de reemplazo atómico cuando el sistema de archivos lo permite.

</details>

<details>
<summary>🔒 Diseño de seguridad</summary>

### Derivación de la clave maestra

`MasterKeyDeriver` deriva una clave de cifrado de 256 bits a partir de la contraseña maestra mediante PBKDF2-HMAC-SHA-256.

Parámetros actuales:

- 600.000 iteraciones.
- Salt aleatorio de 16 bytes.
- Clave derivada de 256 bits.

El salt se genera al crear el vault y se almacena en sus metadatos. Debe reutilizarse al derivar la clave durante futuros desbloqueos.

### Verificación de contraseña

`PasswordVerifier` genera y verifica un valor independiente para comprobar la contraseña.

Utiliza:

- PBKDF2-HMAC-SHA-256.
- 600.000 iteraciones.
- Salida de 256 bits.
- Una etiqueta específica de separación de dominio para autenticación.

Esta derivación independiente diferencia la verificación de la contraseña de la derivación de la clave maestra.

Durante el desbloqueo del vault, el verifier almacenado se comprueba antes de derivar la clave maestra de cifrado.

### Cifrado de credenciales

`CredentialEncryptor` utiliza AES-256-GCM para proporcionar confidencialidad y protección de integridad.

Cada operación de cifrado utiliza un vector de inicialización (IV) único de 12 bytes.

### Tratamiento de datos sensibles

El proyecto aplica prácticas defensivas como:

- Utilizar `char[]` para introducir la contraseña maestra cuando corresponde.
- Limpiar arrays temporales siempre que sea posible.
- Utilizar copias defensivas para arrays de bytes mutables.
- Evitar la persistencia directa de credenciales en texto plano.
- Mantener separadas las responsabilidades de cifrado y autenticación.

Estas prácticas reducen la exposición innecesaria, pero no garantizan la eliminación completa de los datos sensibles de la memoria de Java.

</details>

<details>
<summary>🏗️ Arquitectura</summary>

El proyecto sigue **Clean Architecture**, separando las reglas de negocio de la coordinación de la aplicación, las implementaciones técnicas y la interacción con el usuario.

| Capa | Responsabilidad |
|---|---|
| Domain | Modelos de negocio, validaciones y contratos de repositorios. |
| Application | Servicios de aplicación, casos de uso y puertos. |
| Infrastructure | Criptografía, serialización JSON y persistencia en archivos. |
| Presentation | Interacción con el usuario e integración de interfaces. |

### Puertos y adaptadores

Los puertos de aplicación definen las operaciones que necesita la aplicación sin exponer detalles de implementación.

Los adaptadores de infraestructura implementan esos contratos.

| Puerto | Adaptador | Responsabilidad |
|---|---|---|
| `VaultStorage` | `VaultFileStorage` | Operaciones sobre el archivo del vault. |
| `SaltGenerator` | `MasterKeyDeriver` | Generación segura de salts. |
| `MasterKeyDerivation` | `MasterKeyDeriver` | Derivación de la clave maestra. |
| `PasswordVerifierGenerator` | `PasswordVerifier` | Generación del verifier de contraseña. |
| `PasswordVerification` | `PasswordVerifier` | Verificación de la contraseña. |
| `VaultMetadataStorage` | `VaultMetadataFileStorage` | Persistencia de metadatos de seguridad. |

Esta separación permite probar los servicios de aplicación mediante implementaciones simuladas y mantiene las reglas de negocio independientes del sistema de archivos y de las implementaciones criptográficas.

</details>

<details>
<summary>💾 Almacenamiento de datos</summary>

### Archivo del vault

`VaultFile` representa el vault persistido y contiene:

- Versión del formato.
- Salt para la derivación de la clave maestra.
- Entradas de credenciales cifradas.

Los datos binarios se representan en JSON mediante codificación Base64.

### Metadatos del vault

`VaultMetadata` almacena:

- Un salt de 16 bytes.
- Un valor verifier de contraseña de 32 bytes.

El archivo de metadatos no almacena la contraseña maestra original ni la clave de cifrado derivada.

### Persistencia de credenciales

`EncryptedCredentialRepository` coordina la conversión de credenciales, la serialización, el cifrado y la persistencia del vault.

La información de las credenciales se convierte a una representación de persistencia, se serializa a JSON, se cifra y se almacena como una entrada cifrada.

Los datos de credenciales en texto plano no están destinados a escribirse directamente en el archivo del vault.

### Operaciones con archivos

Los adaptadores del sistema de archivos permiten crear, cargar, guardar y eliminar archivos.

El guardado utiliza archivos temporales e intenta realizar un reemplazo atómico cuando está soportado. Si no se permiten movimientos atómicos, se utiliza un reemplazo convencional.

Esto reduce el riesgo de archivos escritos parcialmente, pero la alternativa convencional no ofrece la misma garantía de atomicidad.

</details>

<details>
<summary>🧪 Testing</summary>

El proyecto utiliza **JUnit 5** para realizar pruebas unitarias y validar los componentes.

**Suite actual: 280 tests superados.**

Los tests siguen el patrón **Arrange – Act – Assert (AAA)**:

1. **Arrange:** Preparar las dependencias y los datos de prueba.
2. **Act:** Ejecutar la operación.
3. **Assert:** Comprobar el resultado o la excepción esperada.

### Cobertura de los tests

La suite cubre los principales componentes del dominio, la aplicación, la seguridad y la persistencia, incluyendo:

- Validación de modelos de dominio y copias defensivas.
- Creación, desbloqueo y autenticación del vault.
- Gestión de errores y escenarios de rollback en la aplicación.
- Derivación de claves maestras y generación de salts.
- Generación y verificación de contraseñas.
- Limpieza de arrays temporales sensibles.
- Cifrado y descifrado AES-GCM.
- Serialización y deserialización JSON.
- Operaciones sobre archivos del vault y sus metadatos.
- Persistencia y recuperación de credenciales cifradas.
- Bloqueo y desbloqueo de sesiones.

Los tests del sistema de archivos utilizan directorios temporales para evitar modificar datos reales del usuario.

### Ejecutar los tests

Ejecutar la suite completa:

```bash
mvn clean test
```

Ejecutar una clase de test individual:

```bash
mvn -Dtest=PasswordVerifierTest test
```

Ejecutar un método de test específico:

```bash
mvn -Dtest=PasswordVerifierTest#shouldReturnTrueWhenPasswordMatchesVerifier test
```

</details>

<details>
<summary>🌍 Orientación multiplataforma</summary>

Las plataformas objetivo a largo plazo son:

- Windows
- Linux
- macOS
- Android
- iOS

Flutter y Dart están previstos para desarrollar una interfaz gráfica compartida entre escritorio y dispositivos móviles.

La integración entre el núcleo Java de la aplicación y Flutter sigue siendo una decisión arquitectónica pendiente.

Los principios principales son:

- Mantener las reglas de negocio independientes de las APIs del sistema operativo.
- Mantener el dominio independiente de Flutter y Dart.
- Aislar el almacenamiento y los servicios específicos de cada plataforma.
- Mantener la lógica de negocio y criptográfica fuera de la interfaz gráfica.

</details>

---

## 🛠️ Tecnologías

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 17 | Lenguaje principal |
| Maven | 3.8.6 | Construcción y gestión de dependencias |
| JUnit | 5.10.2 | Testing |
| Jackson Databind | 2.20.1 | Procesamiento JSON |
| Jackson JSR-310 | 2.20.1 | Compatibilidad con fechas y horas de Java |
| IntelliJ IDEA | — | Entorno de desarrollo |
| Git | — | Control de versiones |
| GitHub | — | Alojamiento del repositorio |

Las operaciones criptográficas utilizan las APIs de seguridad estándar de Java.

---

## 📂 Estructura del proyecto

<details>
<summary>Ver estructura del proyecto</summary>

```text
password-manager/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── passwordmanager/
│   │               ├── domain/
│   │               │   ├── model/
│   │               │   │   ├── Credential.java
│   │               │   │   └── VaultMetadata.java
│   │               │   └── repository/
│   │               │       └── CredentialRepository.java
│   │               │
│   │               ├── application/
│   │               │   ├── port/
│   │               │   │   ├── MasterKeyDerivation.java
│   │               │   │   ├── PasswordVerification.java
│   │               │   │   ├── PasswordVerifierGenerator.java
│   │               │   │   ├── SaltGenerator.java
│   │               │   │   ├── VaultMetadataStorage.java
│   │               │   │   └── VaultStorage.java
│   │               │   └── service/
│   │               │       ├── CreateCredentialService.java
│   │               │       ├── VaultService.java
│   │               │       └── VaultSession.java
│   │               │
│   │               ├── infrastructure/
│   │               │   ├── persistence/
│   │               │   │   ├── CredentialData.java
│   │               │   │   ├── EncryptedCredentialData.java
│   │               │   │   ├── EncryptedCredentialRepository.java
│   │               │   │   ├── InMemoryCredentialRepository.java
│   │               │   │   ├── VaultFile.java
│   │               │   │   ├── VaultFileStorage.java
│   │               │   │   ├── VaultJsonMapper.java
│   │               │   │   └── VaultMetadataFileStorage.java
│   │               │   └── security/
│   │               │       ├── CredentialEncryptor.java
│   │               │       ├── MasterKeyDeriver.java
│   │               │       └── PasswordVerifier.java
│   │               │
│   │               └── presentation/
│   │                   └── console/
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── passwordmanager/
│                   ├── domain/
│                   │   └── model/
│                   │       ├── CredentialTest.java
│                   │       └── VaultMetadataTest.java
│                   ├── application/
│                   │   └── service/
│                   │       ├── VaultServiceTest.java
│                   │       └── VaultSessionTest.java
│                   └── infrastructure/
│                       ├── persistence/
│                       │   ├── EncryptedCredentialRepositoryTest.java
│                       │   ├── InMemoryCredentialRepositoryTest.java
│                       │   ├── VaultFileStorageTest.java
│                       │   ├── VaultFileTest.java
│                       │   ├── VaultJsonMapperTest.java
│                       │   └── VaultMetadataFileStorageTest.java
│                       └── security/
│                           ├── CredentialEncryptorTest.java
│                           ├── MasterKeyDeriverTest.java
│                           └── PasswordVerifierTest.java
│
├── pom.xml
├── README.md
└── README.es.md
```
</details>

**Nota:** Este árbol refleja la estructura del proyecto identificada durante el desarrollo. Conviene contrastarlo con el repositorio actual si se han producido cambios en archivos o paquetes.

---

## 🚀 Primeros pasos

### Requisitos previos

- JDK 17.
- Apache Maven 3.8.6 o compatible.
- Git.

### Clonar el repositorio

```bash
git clone https://github.com/dambrea01-lgtm/password-manager.git
```

### Acceder al directorio del proyecto

```bash
cd password-manager
```

### Compilar el proyecto

```bash
mvn clean compile
```

### Ejecutar los tests

```bash
mvn clean test
```

---

## 🗺️ Hoja de ruta

El proyecto se desarrolla de forma incremental, siguiendo un enfoque que prioriza la seguridad.

<details>
<summary>✅ Trabajo completado</summary>

- [x] Configurar Java y Maven.
- [x] Establecer la estructura de paquetes siguiendo Clean Architecture.
- [x] Implementar los modelos de dominio y los contratos de repositorio.
- [x] Definir los puertos y servicios de aplicación.
- [x] Implementar el almacenamiento de la bóveda y sus metadatos en archivos.
- [x] Implementar la serialización JSON mediante Jackson.
- [x] Implementar la persistencia cifrada de credenciales.
- [x] Implementar cifrado autenticado AES-256-GCM.
- [x] Implementar la derivación de la clave maestra mediante PBKDF2-HMAC-SHA-256.
- [x] Implementar la generación y verificación del verificador de contraseña.
- [x] Introducir separación de dominio en la verificación de contraseñas.
- [x] Implementar la creación de la bóveda y la persistencia de metadatos criptográficos.
- [x] Implementar la reversión compensatoria cuando falla la creación de la bóveda.
- [x] Implementar la autenticación de la contraseña maestra mediante los metadatos almacenados.
- [x] Implementar el desbloqueo de la bóveda y la creación de sesiones tras la autenticación.
- [x] Implementar el bloqueo de la bóveda y la gestión de sesiones.
- [x] Implementar operaciones de eliminación de la bóveda y sus metadatos.
- [x] Añadir pruebas unitarias para los componentes implementados.

</details>

<details>
<summary>🚧 Trabajo actual y planificado</summary>

### Aplicación e interfaz de usuario

- [ ] Completar los flujos de aplicación restantes.
- [ ] Implementar la interfaz de línea de comandos.
- [ ] Añadir comandos para crear y desbloquear el vault.
- [ ] Añadir comandos para gestionar credenciales.
- [ ] Implementar la generación segura de contraseñas y la búsqueda de credenciales.

### Desarrollo multiplataforma

- [ ] Evaluar la integración entre Java y Flutter.
- [ ] Diseñar la interfaz compartida para escritorio y dispositivos móviles.
- [ ] Evaluar el almacenamiento seguro específico de cada plataforma.
- [ ] Implementar la compatibilidad con plataformas de escritorio y móviles.

### Refuerzo de seguridad y preparación para el lanzamiento

- [ ] Realizar una auditoría de seguridad independiente.
- [ ] Revisar el ciclo de vida de los datos sensibles.
- [ ] Implementar flujos de copia de seguridad y recuperación.
- [ ] Mejorar la gestión de errores y el registro de eventos.
- [ ] Ampliar las pruebas de integración.
- [ ] Preparar la documentación para producción.

</details>

---

## ⚠️ Aviso legal y de seguridad

Este es un proyecto educativo en desarrollo activo.

**No es un gestor de contraseñas preparado para producción.**

No lo utilices para almacenar contraseñas reales, información financiera ni otros datos sensibles.

Su flujo de autenticación, mecanismos de seguridad e integraciones con plataformas requieren más desarrollo, pruebas y una auditoría de seguridad independiente.

---

## 📄 Licencia

La licencia del proyecto todavía no ha sido definida.

Hasta que se añada una licencia al repositorio, todos los derechos permanecen en manos del titular de los derechos de autor. No debe suponerse ningún permiso de redistribución, modificación o uso comercial.