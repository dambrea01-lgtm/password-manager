# 🔐 Password Manager

[🇬🇧 English](./README.md) · [🇪🇸 Español](./README.es.md)

Gestor de contraseñas multiplataforma actualmente en desarrollo como una **aplicación Java 17**.

La implementación inicial se centra en un núcleo seguro de aplicación, con una interfaz de línea de comandos prevista para una fase futura. El objetivo a largo plazo es evolucionar el proyecto hacia una aplicación de escritorio y móvil con una interfaz gráfica compartida mediante Flutter y Dart.

El proyecto prioriza la gestión segura de credenciales, Clean Architecture, la separación de responsabilidades y el diseño de software mantenible.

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
| Creación y autenticación de la bóveda | Implementadas |
| Gestión de sesiones | Implementada |
| Persistencia de bóveda y metadatos | Implementada |
| Persistencia cifrada de credenciales | Implementada |
| Servicios de creación, eliminación y búsqueda de credenciales | Implementados |
| Operaciones del repositorio de credenciales | Guardar, recuperar, buscar por UUID, actualizar y eliminar |
| Testing | JUnit 5 |
| Interfaz de usuario | Interfaz de línea de comandos planificada |
| Interfaz gráfica multiplataforma | Flutter y Dart planificados |

<details>
<summary>✅ Funcionalidades implementadas</summary>

### Arquitectura y dominio

- Proyecto Java 17 configurado con Maven.
- Estructura de paquetes basada en Clean Architecture.
- Modelos de dominio con validación de entradas.
- Entidad `Credential` con UUID y fecha de creación.
- Record `VaultMetadata` con copias defensivas.
- `VaultSession` para gestionar los estados bloqueado y desbloqueado.
- Contratos de repositorio y puertos de aplicación.
- Inyección de dependencias mediante constructores.

### Capa de aplicación

- `VaultService` para la creación y desbloqueo de la bóveda.
- Validación de la contraseña maestra.
- Generación segura de salt y verificadores de contraseña.
- Persistencia de los metadatos de seguridad de la bóveda.
- Creación coordinada de la bóveda y sus metadatos.
- Eliminación compensatoria de los metadatos si falla la creación de la bóveda.
- Autenticación de contraseña mediante los metadatos almacenados.
- Derivación de la clave maestra únicamente después de verificar correctamente la contraseña.
- Creación de `VaultSession` tras una autenticación satisfactoria.
- `CreateCredentialService` para crear credenciales.
- `DeleteCredentialService` para eliminar credenciales.
- `FindCredentialByIdService` para recuperar credenciales mediante UUID.
- Propagación de excepciones del repositorio en los servicios de credenciales.
- Conversión de errores de almacenamiento en excepciones no comprobadas de aplicación cuando corresponde.

### Seguridad

- Cifrado autenticado AES-256-GCM.
- Vectores de inicialización aleatorios de 12 bytes.
- Derivación de claves maestras mediante PBKDF2-HMAC-SHA-256.
- Claves de cifrado derivadas de 256 bits.
- Generación criptográficamente segura de salt de 16 bytes.
- Generación y verificación independiente de verificadores de contraseña.
- 600.000 iteraciones PBKDF2 y salida de verificador de 256 bits.
- Etiqueta de separación de dominio específica para la verificación de contraseñas.
- Comparación mediante `MessageDigest.isEqual()`.
- Copias defensivas y limpieza de arrays sensibles temporales cuando es posible.

### Persistencia

- Serialización y deserialización JSON mediante Jackson.
- `CredentialData` para transferir información de credenciales entre las representaciones del dominio y de persistencia.
- `EncryptedCredentialData` para almacenar entradas de credenciales cifradas.
- `VaultFile` para representar la estructura persistida de la bóveda.
- `VaultFileStorage` para las operaciones sobre el archivo de la bóveda.
- `VaultMetadataFileStorage` para las operaciones sobre los metadatos de seguridad.
- `InMemoryCredentialRepository`.
- `EncryptedCredentialRepository`.
- Creación, recuperación, búsqueda por UUID, actualización y eliminación de credenciales.
- Comprobación de existencia, creación, carga y eliminación de archivos.
- Creación de directorios padre inexistentes.
- Escritura y limpieza de archivos temporales.
- Intentos de reemplazo atómico cuando el sistema de archivos lo permite.

</details>

<details>
<summary>🔒 Diseño de seguridad</summary>

### Derivación de la clave maestra

`MasterKeyDeriver` deriva una clave de cifrado de 256 bits a partir de la contraseña maestra utilizando PBKDF2-HMAC-SHA-256.

Parámetros actuales:

- 600.000 iteraciones.
- Salt aleatorio de 16 bytes.
- Clave derivada de 256 bits.

El salt se genera al crear una bóveda y se almacena en sus metadatos. El mismo salt debe reutilizarse al derivar la clave durante futuros desbloqueos.

### Verificación de contraseña

`PasswordVerifier` genera y verifica un valor independiente para la comprobación de la contraseña.

Utiliza:

- PBKDF2-HMAC-SHA-256.
- 600.000 iteraciones.
- Salida de 256 bits.
- Una etiqueta específica de separación de dominio para autenticación.

La derivación independiente distingue la verificación de contraseña de la derivación de la clave maestra.

Durante el desbloqueo de la bóveda, el verificador almacenado se comprueba antes de derivar la clave maestra de cifrado.

### Cifrado de credenciales

`CredentialEncryptor` utiliza AES-256-GCM para proporcionar confidencialidad y protección de integridad.

Cada operación de cifrado utiliza un vector de inicialización (IV) único de 12 bytes.

### Gestión de datos sensibles

El proyecto aplica prácticas defensivas como:

- Uso de `char[]` para introducir la contraseña maestra cuando corresponde.
- Limpieza de arrays temporales cuando es posible.
- Uso de copias defensivas para arrays de bytes mutables.
- Evitar la persistencia directa de credenciales en texto plano.
- Mantener separadas las responsabilidades de cifrado y autenticación.

Estas prácticas reducen la exposición innecesaria, pero no pueden garantizar la eliminación completa de datos sensibles de la memoria de Java.

</details>

<details>
<summary>🏗️ Arquitectura</summary>

El proyecto sigue **Clean Architecture**, separando las reglas de negocio de la coordinación de la aplicación, las implementaciones técnicas y la interacción con el usuario.

| Capa | Responsabilidad |
|---|---|
| Domain | Modelos de negocio, validaciones y contratos de repositorio. |
| Application | Servicios de aplicación, casos de uso y puertos. |
| Infrastructure | Criptografía, serialización JSON y persistencia en archivos. |
| Presentation | Interacción con el usuario e integración de interfaces. |

### Puertos y adaptadores

Los puertos de aplicación definen las operaciones que necesita la aplicación sin exponer detalles de implementación.

Los adaptadores de infraestructura implementan esos contratos.

| Puerto | Adaptador | Responsabilidad |
|---|---|---|
| `VaultStorage` | `VaultFileStorage` | Operaciones sobre el archivo de la bóveda. |
| `SaltGenerator` | `MasterKeyDeriver` | Generación segura de salt. |
| `MasterKeyDerivation` | `MasterKeyDeriver` | Derivación de la clave maestra. |
| `PasswordVerifierGenerator` | `PasswordVerifier` | Generación del verificador de contraseña. |
| `PasswordVerification` | `PasswordVerifier` | Verificación de contraseña. |
| `VaultMetadataStorage` | `VaultMetadataFileStorage` | Persistencia de metadatos de seguridad. |

Esta separación permite probar los servicios de aplicación mediante implementaciones falsas y mantiene las reglas de negocio independientes del sistema de archivos y de las implementaciones criptográficas.

</details>

<details>
<summary>💾 Almacenamiento de datos</summary>

### Archivo de la bóveda

`VaultFile` representa la bóveda persistida y contiene:

- Versión del formato.
- Salt para la derivación de la clave maestra.
- Entradas de credenciales cifradas.

Los datos binarios se representan en JSON mediante codificación Base64.

### Metadatos de la bóveda

`VaultMetadata` almacena:

- Un salt de 16 bytes.
- Un valor verificador de contraseña de 32 bytes.

El archivo de metadatos no almacena la contraseña maestra original ni la clave de cifrado derivada.

### Persistencia de credenciales

`EncryptedCredentialRepository` coordina la conversión de credenciales, serialización, cifrado y persistencia de la bóveda.

La información de las credenciales se convierte a una representación de persistencia, se serializa a JSON, se cifra y se almacena como una entrada cifrada.

El repositorio permite:

- Guardar nuevas credenciales.
- Actualizar credenciales existentes mediante su UUID.
- Recuperar todas las credenciales.
- Buscar una credencial mediante su UUID.
- Eliminar credenciales mediante su UUID.

Los datos de credenciales en texto plano no están destinados a escribirse directamente en el archivo de la bóveda.

### Operaciones con archivos

Los adaptadores del sistema de archivos permiten crear, cargar, guardar y eliminar archivos.

El guardado utiliza archivos temporales e intenta realizar un reemplazo atómico cuando está soportado. Si los movimientos atómicos no están disponibles, se utiliza un reemplazo convencional.

Esto reduce el riesgo de archivos escritos parcialmente, aunque el mecanismo alternativo no ofrece la misma garantía de atomicidad.

</details>

<details>
<summary>🧪 Testing</summary>

El proyecto utiliza **JUnit 5** para las pruebas unitarias y la validación de componentes.

Los tests siguen el patrón **Arrange – Act – Assert (AAA)**:

1. **Arrange:** Preparar las dependencias y los datos de prueba.
2. **Act:** Ejecutar la operación.
3. **Assert:** Verificar el resultado o la excepción esperada.

### Cobertura de tests

La suite de pruebas cubre los principales componentes del dominio, aplicación, seguridad y persistencia, incluyendo:

- Validación de modelos de dominio y copias defensivas.
- Creación, desbloqueo y autenticación de la bóveda.
- Gestión de errores y escenarios de rollback en la capa de aplicación.
- Servicios de creación, eliminación y búsqueda de credenciales.
- Operaciones del repositorio de credenciales.
- Derivación de claves maestras y generación de salt.
- Generación y verificación de verificadores de contraseña.
- Limpieza de arrays sensibles temporales.
- Cifrado y descifrado AES-GCM.
- Serialización y deserialización JSON.
- Operaciones con archivos de bóveda y metadatos.
- Persistencia y recuperación de credenciales cifradas.
- Bloqueo y desbloqueo de sesiones.

Los tests del sistema de archivos utilizan directorios temporales para evitar modificar datos reales del usuario.

### Ejecución de tests

Ejecutar toda la suite:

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

Los principales principios de diseño son:

- Mantener las reglas de negocio independientes de las APIs del sistema operativo.
- Mantener el dominio independiente de Flutter y Dart.
- Aislar el almacenamiento y los servicios específicos de cada plataforma.
- Mantener la lógica de negocio y criptografía fuera de la interfaz gráfica.

</details>

---

## 🛠️ Tecnologías

| Tecnología | Versión | Propósito |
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
│   │               │       ├── DeleteCredentialService.java
│   │               │       ├── FindCredentialByIdService.java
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
│                   │       ├── CreateCredentialServiceTest.java
│                   │       ├── DeleteCredentialServiceTest.java
│                   │       ├── FindCredentialByIdServiceTest.java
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

**Nota:** Este árbol refleja la estructura del proyecto identificada durante el desarrollo. Debe comprobarse con el repositorio actual si se han producido cambios en archivos o paquetes.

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

### Entrar en el directorio del proyecto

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

El proyecto se desarrolla de forma incremental, siguiendo un enfoque centrado en la seguridad.

<details>
<summary>✅ Trabajo completado</summary>

- [x] Configurar Java y Maven.
- [x] Establecer la estructura de paquetes de Clean Architecture.
- [x] Implementar los modelos de dominio y los contratos de repositorio.
- [x] Definir los puertos y servicios de aplicación.
- [x] Implementar el almacenamiento de archivos de la bóveda y sus metadatos.
- [x] Implementar la serialización JSON con Jackson.
- [x] Implementar la persistencia cifrada de credenciales.
- [x] Implementar cifrado autenticado AES-256-GCM.
- [x] Implementar derivación de clave maestra PBKDF2-HMAC-SHA-256.
- [x] Implementar generación y verificación de verificadores de contraseña.
- [x] Introducir separación de dominio para la verificación de contraseñas.
- [x] Implementar creación de bóveda y persistencia de metadatos criptográficos.
- [x] Implementar rollback compensatorio cuando falla la creación de la bóveda.
- [x] Implementar autenticación de contraseña maestra mediante metadatos almacenados.
- [x] Implementar desbloqueo de bóveda y creación de sesión tras la autenticación.
- [x] Implementar bloqueo de bóveda y gestión de sesiones.
- [x] Implementar operaciones de eliminación de bóveda y metadatos.
- [x] Implementar operaciones de guardado, recuperación, búsqueda y eliminación en el repositorio de credenciales.
- [x] Implementar servicios de creación y eliminación de credenciales.
- [x] Implementar búsqueda de credenciales por UUID.
- [x] Añadir tests unitarios para los componentes implementados.

</details>

<details>
<summary>🚧 Trabajo actual y planificado</summary>

### Aplicación e interfaz de usuario

- [ ] Implementar el servicio de recuperación de todas las credenciales.
- [ ] Completar los flujos de aplicación restantes.
- [ ] Implementar la interfaz de línea de comandos.
- [ ] Añadir comandos de creación y desbloqueo de bóveda.
- [ ] Añadir comandos de gestión de credenciales.
- [ ] Implementar generación segura de contraseñas y búsqueda de credenciales.

### Desarrollo multiplataforma

- [ ] Evaluar la integración entre Java y Flutter.
- [ ] Diseñar la interfaz compartida para escritorio y dispositivos móviles.
- [ ] Evaluar el almacenamiento seguro específico de cada plataforma.
- [ ] Implementar soporte para escritorio y dispositivos móviles.

### Refuerzo de seguridad y preparación para lanzamiento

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

Su flujo de autenticación, mecanismos de seguridad e integraciones de plataforma requieren más desarrollo, pruebas y una auditoría de seguridad independiente.

---

## 📄 Licencia

La licencia del proyecto todavía no ha sido definida.

Hasta que se añada una licencia al repositorio, todos los derechos permanecen en manos del titular de los derechos de autor. No debe suponerse ningún permiso de redistribución, modificación o uso comercial.