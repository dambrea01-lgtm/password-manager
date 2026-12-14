# 🔐 Gestor de Contraseñas

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

Aplicación multiplataforma para gestionar credenciales de forma segura. Actualmente se está desarrollando como una aplicación de consola basada en Java, con el objetivo a largo plazo de evolucionar hacia una aplicación gráfica para escritorio y dispositivos móviles utilizando Flutter y Dart.

El objetivo principal es ofrecer una gestión segura de credenciales, manteniendo la lógica de negocio, la seguridad y la persistencia independientes de la interfaz de usuario y del sistema operativo.

## 🚀 Funcionalidades y Estado del Proyecto

El proyecto se encuentra en desarrollo activo. Su implementación se realiza de forma incremental, siguiendo los principios de Clean Architecture y priorizando la seguridad, el mantenimiento y la facilidad de prueba.

<details>
<summary>✅ Funcionalidades implementadas</summary>

### Fundamentos del proyecto y dominio

- Configuración inicial del proyecto Java 17 con Maven.
- Configuración del repositorio Git y GitHub.
- Estructura inicial de la aplicación de consola.
- Estructura de proyecto basada en Clean Architecture.
- Documentación detallada mediante JavaDoc.
- Entidad de dominio `Credential` con validación de datos.
- Generación automática de UUID y fecha de creación.
- Campo opcional de notas.
- Eliminación automática de espacios innecesarios en los campos de servicio y nombre de usuario.
- Interfaz `CredentialRepository` con los métodos `save()` y `findAll()`.
- Servicio de aplicación `CreateCredentialService`.
- Inyección de dependencias mediante constructores.
- Configuración de JUnit 5 y tests unitarios.

### Seguridad

- Cifrado y descifrado autenticado mediante AES-256-GCM.
- Generación de IV aleatorios de 12 bytes mediante `SecureRandom`.
- Validación de claves AES-256.
- Verificación de la etiqueta de autenticación durante el descifrado.
- Derivación de claves maestras mediante PBKDF2-HMAC-SHA-256.
- Claves de cifrado derivadas de 256 bits.
- Generación y validación de salts aleatorios de 16 bytes.
- Validación de contraseñas y salts.
- `VaultSession` para gestionar los estados bloqueado y desbloqueado del vault.
- Almacenamiento en memoria y acceso controlado a la clave maestra derivada.

### Persistencia y gestión de datos

- Implementación de `InMemoryCredentialRepository`.
- Integración de Jackson Databind para el procesamiento JSON.
- Integración de Jackson Datatype JSR-310 para fechas y horas de Java.
- Record `EncryptedCredentialData` con validación y copias defensivas.
- Record `VaultFile` con versión del formato, salt y credenciales cifradas.
- Modelo de persistencia `CredentialData`.
- Conversión entre `Credential` y `CredentialData`.
- Restauración de credenciales conservando su UUID y fecha de creación originales.
- `VaultJsonMapper` para la serialización y deserialización JSON del vault y de las credenciales.
- Representación Base64 de datos binarios en JSON.
- `VaultFileStorage` para la persistencia local en archivos JSON.
- Creación automática de directorios padre inexistentes.
- Creación y limpieza de archivos temporales.
- Intento de reemplazo atómico de archivos.
- Carga y validación de archivos del vault.
- Implementación de `EncryptedCredentialRepository` con los métodos `save()` y `findAll()` para guardar y recuperar credenciales cifradas.

</details>

<details>
<summary>📋 Funcionalidades pendientes</summary>

- Tests unitarios y de integración para `EncryptedCredentialRepository`.
- Flujo completo de creación e inicialización del vault.
- Flujo completo de apertura y desbloqueo del vault.
- Verificación efectiva de la contraseña maestra frente a los datos de un vault existente.
- `VaultService` para coordinar las operaciones del vault y la gestión de credenciales.
- Integración de los servicios de aplicación con la interfaz de consola.
- Generador seguro de contraseñas.
- Búsqueda y filtrado de credenciales.
- Nuevas funcionalidades de seguridad y gestión de credenciales.
- Interfaz gráfica multiplataforma mediante Flutter y Dart.
- Protección del almacenamiento específica para cada plataforma de escritorio y móvil.
- Estrategia de integración entre el núcleo Java de la aplicación y Flutter.

</details>

## 🏗️ Arquitectura del Proyecto

El proyecto sigue los principios de **Clean Architecture**, separando las responsabilidades en cuatro capas:

| Capa | Responsabilidad |
|---|---|
| Domain | Entidades, reglas de negocio e interfaces de repositorio. |
| Application | Casos de uso y servicios de aplicación. |
| Infrastructure | Implementaciones técnicas, cifrado y persistencia. |
| Presentation | Interacción con el usuario mediante consola o interfaz gráfica. |

Las dependencias apuntan hacia el interior. La capa de dominio no depende de los detalles de infraestructura ni de presentación.

Esta estructura permite evolucionar las implementaciones técnicas sin modificar las reglas de negocio principales. También facilita probar y sustituir componentes de forma independiente.

### Estrategia de Arquitectura Multiplataforma

El objetivo a largo plazo es ofrecer soporte para:

- Windows.
- Linux.
- macOS.
- Android.
- iOS.

**Flutter y Dart están previstos para desarrollar la interfaz gráfica tanto en escritorio como en dispositivos móviles.**

La intención es disponer de una interfaz compartida y una experiencia de usuario consistente, en lugar de desarrollar aplicaciones gráficas independientes para escritorio y móvil.

La implementación actual utiliza Java para el núcleo de la aplicación. La integración entre Java y Flutter, especialmente en plataformas móviles, queda pendiente de una decisión arquitectónica futura.

Los siguientes principios guiarán ese desarrollo:

- Las reglas de negocio deben permanecer independientes de las APIs específicas de cada sistema operativo.
- La capa de dominio no debe depender de Flutter, Dart ni de mecanismos de almacenamiento específicos de una plataforma.
- Los componentes de infraestructura deben aislar detalles técnicos como el acceso a archivos y los permisos de almacenamiento.
- Las funcionalidades específicas de cada plataforma deben introducirse mediante abstracciones adecuadas.
- Los mismos principios de seguridad deben aplicarse en todas las plataformas compatibles.
- La interfaz gráfica no debe contener lógica de negocio ni lógica criptográfica que corresponda al núcleo de la aplicación.

## 💾 Estrategia de Persistencia

La persistencia se está desarrollando de forma incremental. La implementación actual separa los objetos de dominio, las representaciones de persistencia, los datos cifrados, la conversión JSON y las operaciones sobre el sistema de archivos.

### Repositorio en Memoria

`InMemoryCredentialRepository` implementa `CredentialRepository` utilizando un `ArrayList` interno.

Sus principales características son:

- `save()` añade una credencial no nula a la colección.
- `findAll()` devuelve una instantánea no modificable mediante `List.copyOf()`.
- Si no existen credenciales, devuelve una lista vacía en lugar de `null`.
- Conserva el orden de inserción.
- La lista devuelta es una copia superficial: la estructura de la lista es independiente, pero los objetos `Credential` individuales no se clonan.
- Los datos son temporales y se pierden cuando termina la aplicación.
- La implementación no es segura para el acceso concurrente.

Este repositorio proporciona una implementación sencilla del contrato del repositorio sin necesidad de almacenamiento permanente.

### Concepto de Vault y Modelo de Datos

Un **vault** es el contenedor lógico que organiza la información necesaria para gestionar una colección de credenciales de forma segura.

El modelo `VaultFile` contiene:

- `formatVersion`: identifica el formato de almacenamiento del vault.
- `salt`: salt criptográfico utilizado para derivar la clave maestra.
- `credentials`: colección de registros de credenciales cifradas.

El vault nunca debe almacenar la contraseña maestra ni la clave de cifrado derivada.

Los siguientes componentes representan las distintas partes del modelo de persistencia:

**`CredentialData`**

Es una representación intermedia entre el objeto de dominio `Credential` y el procesamiento JSON de Jackson.

Contiene los mismos seis campos que `Credential`:

- UUID.
- Servicio.
- Nombre de usuario.
- Contraseña.
- Notas.
- Fecha de creación.

Sus métodos de conversión tienen responsabilidades complementarias:

- `fromCredential()` convierte una credencial de dominio en una representación de persistencia.
- `toCredential()` reconstruye una credencial de dominio conservando su UUID y fecha de creación originales.

`CredentialData` contiene información sensible legible. Solo debe utilizarse temporalmente en memoria antes del cifrado o después del descifrado. Nunca debe escribirse directamente en el archivo del vault.

**`EncryptedCredentialData`**

Es un record de Java que representa una credencial cifrada.

Almacena:

- El UUID original de la credencial.
- Los datos cifrados como un `byte[]`.

El record valida sus datos y realiza copias defensivas del array cifrado. No realiza el cifrado por sí mismo; esa responsabilidad pertenece a `CredentialEncryptor`.

**`VaultFile`**

Representa la estructura completa del vault y actúa como modelo raíz para la persistencia JSON.

Valida la versión del formato, el salt y la colección de credenciales. También utiliza copias defensivas para su array de bytes modificable y una copia no modificable de la lista de credenciales.

Permite una lista de credenciales vacía, lo que facilita representar un vault recién creado.

### Flujo de Creación y Desbloqueo del Vault

El flujo previsto para el vault es:

1. Generar un salt aleatorio de 16 bytes al crear un nuevo vault.
2. Obtener la contraseña maestra del usuario.
3. Derivar una clave de cifrado de 256 bits mediante `MasterKeyDeriver`.
4. Almacenar el salt y la estructura del vault en el archivo.
5. Cifrar la información de las credenciales mediante `CredentialEncryptor`.
6. Al abrir un vault existente, leer el salt almacenado.
7. Derivar nuevamente la clave maestra utilizando la contraseña proporcionada y el salt existente.
8. Utilizar la clave derivada para descifrar las credenciales almacenadas.

**Importante:** al desbloquear un vault existente debe reutilizarse el mismo salt. Generar uno nuevo produciría una clave derivada diferente.

El flujo completo de autenticación todavía no está implementado. En particular, `VaultSession` gestiona actualmente el estado de la sesión y la clave derivada, pero no verifica por sí misma si la contraseña maestra proporcionada es correcta.

### Conversión JSON del Vault

`VaultJsonMapper` se encarga de convertir los objetos de persistencia del vault y las credenciales a JSON y reconstruirlos desde JSON.

Recibe un `ObjectMapper` de Jackson mediante inyección de dependencias por constructor. Esto mantiene la configuración JSON fuera del mapper y facilita su testeo.

Sus responsabilidades actuales incluyen:

- Serializar objetos `VaultFile` mediante `toJson()`.
- Reconstruir vaults mediante `fromJson()`.
- Serializar `CredentialData` mediante `credentialDataToJson()`.
- Reconstruir `CredentialData` mediante `credentialDataFromJson()`.
- Validar entradas nulas y cadenas JSON vacías.
- Convertir errores de serialización y deserialización en excepciones no comprobadas apropiadas.
- Conservar la excepción original como causa al envolver errores.
- Utilizar la representación Base64 de Jackson para los campos binarios `byte[]`.

Jackson está configurado con `JavaTimeModule` para permitir el procesamiento de `LocalDateTime`.

### Persistencia Local en Archivos JSON

`VaultFileStorage` separa las operaciones sobre el sistema de archivos de la conversión JSON.

Recibe dos dependencias mediante su constructor:

- `Path`: representa la ubicación de destino en el sistema de archivos.
- `VaultJsonMapper`: convierte entre el objeto `VaultFile` y JSON.

Sus operaciones principales son:

**`save(VaultFile)`**

- Valida el vault recibido.
- Convierte el vault a JSON.
- Crea automáticamente los directorios padre que no existan.
- Crea un archivo temporal en el directorio de destino.
- Escribe el JSON serializado en el archivo temporal.
- Intenta reemplazar el destino mediante `ATOMIC_MOVE` y `REPLACE_EXISTING`.
- Utiliza un reemplazo normal si el movimiento atómico no está soportado.
- Intenta eliminar el archivo temporal tanto si la operación termina correctamente como si falla.

**`load()`**

- Lee el archivo JSON configurado mediante `Files.readString()`.
- Reconstruye el vault utilizando `VaultJsonMapper.fromJson()`.
- Comunica los errores del sistema de archivos mediante `IOException`.
- Delega la validación y deserialización JSON al mapper.

El uso de archivos temporales ayuda a reducir el riesgo de dejar un archivo del vault parcialmente escrito. El reemplazo atómico se intenta cuando el sistema de archivos lo permite, pero no está garantizado en todas las plataformas.

### Repositorio de Credenciales Cifradas

`EncryptedCredentialRepository` implementa el contrato `CredentialRepository` del dominio utilizando los componentes de persistencia y seguridad del vault.

Recibe las siguientes dependencias mediante inyección por constructor:

- `VaultFileStorage`.
- `VaultJsonMapper`.
- `CredentialEncryptor`.
- `VaultSession`.

**`save(Credential)`**

El flujo implementado es:

1. Validar la credencial.
2. Obtener la clave maestra de la sesión desbloqueada.
3. Cargar el archivo del vault existente.
4. Convertir la credencial de dominio en `CredentialData`.
5. Serializar la representación de persistencia a JSON.
6. Convertir la cadena JSON en bytes UTF-8.
7. Cifrar los bytes mediante `CredentialEncryptor`.
8. Crear un registro `EncryptedCredentialData`.
9. Añadir el registro cifrado a la colección de credenciales existente.
10. Crear un `VaultFile` actualizado y guardarlo.

**`findAll()`**

El flujo implementado es:

1. Comprobar que la sesión del vault está desbloqueada.
2. Obtener la clave maestra de cifrado.
3. Cargar el archivo del vault existente.
4. Recorrer los registros de credenciales cifradas.
5. Descifrar cada registro mediante `CredentialEncryptor`.
6. Convertir los bytes descifrados en una cadena JSON UTF-8.
7. Reconstruir `CredentialData` mediante `VaultJsonMapper`.
8. Convertir cada objeto de persistencia en una `Credential` de dominio.
9. Devolver una lista no modificable de credenciales reconstruidas.

El repositorio no realiza por sí mismo la autenticación de la contraseña maestra. Depende de la clave disponible en ese momento a través de `VaultSession`.

Los tests unitarios y de integración de este repositorio constituyen la siguiente tarea de desarrollo.

### Consideraciones de Almacenamiento Multiplataforma

La implementación actual de `VaultFileStorage` utiliza Java NIO `Path`, lo que permite configurar la ubicación del archivo sin establecer una ruta específica para un sistema operativo.

Las futuras consideraciones para cada plataforma incluyen:

| Plataforma | Protección de almacenamiento prevista |
|---|---|
| Windows | Permisos de archivos y listas de control de acceso (ACL). |
| Linux | Permisos POSIX de archivos y directorios cuando estén disponibles. |
| macOS | Permisos POSIX y mecanismos de seguridad propios de la plataforma. |
| Android | Almacenamiento privado de la aplicación y Android Keystore para proteger material criptográfico. |
| iOS | Almacenamiento privado de la aplicación y Keychain para proteger material criptográfico. |

Estas protecciones son objetivos arquitectónicos, no funcionalidades implementadas.

La implementación Java actual todavía no configura permisos POSIX, ACL de Windows, Android Keystore ni iOS Keychain.

Los permisos del sistema operativo serán una capa adicional de protección, no un sustituto del cifrado.

## 🔒 Seguridad y Cifrado

El proyecto implementa tres componentes principales de seguridad.

### Cifrado AES-256-GCM

`CredentialEncryptor` utiliza cifrado autenticado para proporcionar confidencialidad y detectar modificaciones no autorizadas.

Configuración actual:

- AES-256 con una clave de 32 bytes.
- Transformación `AES/GCM/NoPadding`.
- IV aleatorio de 96 bits (12 bytes) generado mediante `SecureRandom`.
- Etiqueta de autenticación de 128 bits.
- Un IV nuevo en cada operación de cifrado.
- Validación del algoritmo y longitud de la clave AES.
- Detección de datos cifrados modificados y claves incorrectas.

El formato binario cifrado es:

```text
[IV de 12 bytes][Texto cifrado + etiqueta de autenticación de 128 bits]
```

El IV se almacena junto al texto cifrado porque es necesario para descifrarlo. No necesita mantenerse en secreto.

### Derivación de Claves PBKDF2-HMAC-SHA-256

`MasterKeyDeriver` deriva una clave AES de 256 bits a partir de la contraseña maestra.

Configuración actual:

- `PBKDF2WithHmacSHA256`.
- 600.000 iteraciones.
- Salts aleatorios de 16 bytes.
- Clave derivada de 256 bits.
- Uso de `PBEKeySpec`, `SecretKeyFactory` y `SecretKeySpec`.

Valida las entradas de contraseña y salt, limpia la copia interna de la contraseña utilizada por `PBEKeySpec` y sobrescribe el array temporal de bytes de la clave derivada después de crear la clave AES.

**Gestión del salt:**

- Generar un salt nuevo al crear un vault.
- Almacenar el salt en el archivo del vault.
- Reutilizar el salt almacenado al desbloquear ese mismo vault.

**Nota de configuración:** las 600.000 iteraciones son el valor actual del proyecto. Todavía no se ha realizado una evaluación de rendimiento para determinar si será la configuración definitiva.

**Datos sensibles:** el código que llama al derivador sigue siendo responsable de limpiar el `char[]` original de la contraseña maestra cuando ya no sea necesario. Limpiar los arrays temporales no garantiza que todas las copias internas hayan sido eliminadas.

### VaultSession

`VaultSession` gestiona el estado de seguridad actual del vault y proporciona acceso controlado a la clave maestra derivada.

Funcionalidades implementadas:

- Recibe un `MasterKeyDeriver` mediante inyección de dependencias por constructor.
- Comienza en estado bloqueado.
- Deriva la clave maestra de cifrado cuando se llama a `unlock()`.
- Utiliza el salt proporcionado del vault para derivar la clave.
- Rechaza claves derivadas nulas.
- Almacena la clave derivada mientras el vault permanece desbloqueado.
- Proporciona acceso a la clave mediante `getMasterKey()`.
- Impide acceder a la clave maestra cuando el vault está bloqueado.
- Elimina su referencia a la clave maestra y vuelve al estado bloqueado mediante `lock()`.
- Expone el estado actual mediante `isUnlocked()`.

**Consideraciones de seguridad:**

- La contraseña maestra se recibe como un `char[]`.
- Los arrays originales de contraseña y salt no son modificados por la sesión.
- El código que llama a la sesión sigue siendo responsable de limpiar el array original de contraseña.
- Establecer la referencia de la clave maestra en `null` no garantiza que el material criptográfico haya sido eliminado físicamente de la memoria.
- La sesión no persiste la contraseña maestra ni la clave derivada.
- La sesión todavía no verifica la contraseña proporcionada frente a los datos de un vault existente.

## 🧪 Tests

El proyecto utiliza **JUnit 5** y sigue el patrón **Arrange-Act-Assert (AAA)**:

1. **Arrange:** preparar los datos y objetos necesarios para la prueba.
2. **Act:** ejecutar el comportamiento que se desea comprobar.
3. **Assert:** verificar que el resultado coincide con lo esperado.

Los tests implementados cubren los siguientes componentes:

| Clase de test | Cobertura principal |
|---|---|
| `CredentialTest` | Creación de credenciales, generación de metadatos, validación y notas opcionales. |
| `CreateCredentialServiceTest` | Creación de credenciales, interacción con el repositorio y validación de entradas y dependencias. |
| `CredentialEncryptorTest` | Cifrado, descifrado, generación de IV, validación de claves y errores de autenticación. |
| `MasterKeyDeriverTest` | Generación de salts, validación de contraseñas, derivación de claves e integración con el cifrado. |
| `InMemoryCredentialRepositoryTest` | Guardado, recuperación, orden de inserción, resultados vacíos e instantáneas no modificables. |
| `EncryptedCredentialDataTest` | Validación del identificador y copias defensivas de los datos cifrados. |
| `VaultFileTest` | Versión del formato, validación del salt, copias defensivas y gestión de la colección de credenciales. |
| `CredentialDataTest` | Conversión entre dominio y persistencia, validación, JSON y restauración de credenciales. |
| `VaultJsonMapperTest` | Serialización y deserialización JSON del vault y las credenciales. |
| `VaultFileStorageTest` | Guardado de archivos, reemplazo, limpieza, carga y gestión de errores. |
| `VaultSessionTest` | Estados bloqueado y desbloqueado, acceso a la clave maestra y errores de derivación. |

Cuando es necesario, los tests utilizan directorios temporales para aislar las operaciones del sistema de archivos.

### Ejecutar los Tests

Ejecutar todos los tests:

```bash
mvn clean test
```

Ejecutar una clase de test específica:

```bash
mvn -Dtest=CredentialTest test
mvn -Dtest=CredentialEncryptorTest test
mvn -Dtest=MasterKeyDeriverTest test
mvn -Dtest=VaultSessionTest test
mvn -Dtest=InMemoryCredentialRepositoryTest test
mvn -Dtest=CredentialDataTest test
mvn -Dtest=VaultJsonMapperTest test
mvn -Dtest=VaultFileStorageTest test
```

Ejecutar un método de test específico:

```bash
mvn -Dtest=VaultSessionTest#shouldRemainLockedWhenKeyDerivationReturnsNull test
```

### Compilar el Proyecto

Compilar el proyecto sin ejecutar los tests:

```bash
mvn -DskipTests compile
```

El proyecto utiliza Java 17.

## 📁 Estructura del Proyecto

```text
password-manager/
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/passwordmanager/
│   │           ├── Main.java
│   │           ├── domain/
│   │           │   ├── model/
│   │           │   │   └── Credential.java
│   │           │   └── repository/
│   │           │       └── CredentialRepository.java
│   │           ├── application/
│   │           │   └── service/
│   │           │       └── CreateCredentialService.java
│   │           ├── infrastructure/
│   │           │   ├── persistence/
│   │           │   │   ├── CredentialData.java
│   │           │   │   ├── EncryptedCredentialData.java
│   │           │   │   ├── EncryptedCredentialRepository.java
│   │           │   │   ├── InMemoryCredentialRepository.java
│   │           │   │   ├── VaultFile.java
│   │           │   │   ├── VaultJsonMapper.java
│   │           │   │   └── VaultFileStorage.java
│   │           │   └── security/
│   │           │       ├── CredentialEncryptor.java
│   │           │       ├── MasterKeyDeriver.java
│   │           │       └── VaultSession.java
│   │           └── presentation/
│   │               └── console/
│   └── test/
│       └── java/
│           └── com/passwordmanager/
│               ├── domain/
│               ├── application/
│               └── infrastructure/
│
├── .gitignore
├── pom.xml
├── README.md
└── README.es.md
```

## 🛠️ Tecnologías

- **Java 17:** lenguaje principal de desarrollo.
- **Maven:** gestión de dependencias y construcción del proyecto.
- **Jackson Databind:** serialización y deserialización JSON.
- **Jackson Datatype JSR-310:** soporte para fechas y horas de Java, incluyendo `LocalDateTime`.
- **JUnit 5:** pruebas unitarias y de integración.
- **Java Cryptography Architecture (JCA):** API criptográfica de Java.
- **AES-256-GCM:** cifrado autenticado.
- **PBKDF2-HMAC-SHA-256:** derivación de claves basada en contraseñas.
- **Git y GitHub:** control de versiones y alojamiento del repositorio.
- **IntelliJ IDEA:** entorno de desarrollo integrado.
- **Flutter y Dart:** interfaz gráfica multiplataforma prevista.

## 📚 Documentación

El código fuente incluye JavaDoc detallado en inglés, que documenta clases, métodos, parámetros, valores de retorno, excepciones y decisiones relevantes de implementación.

Generar la documentación de la API:

```bash
mvn clean javadoc:javadoc
```

## 🎯 Objetivos de Aprendizaje

Este proyecto permite adquirir experiencia práctica en:

- Arquitectura de software y separación de responsabilidades.
- Clean Architecture y principios SOLID.
- Diseño orientado a objetos e inyección de dependencias.
- Pruebas unitarias y de integración.
- Programación segura y criptografía aplicada.
- Derivación de claves basada en contraseñas.
- Cifrado autenticado.
- Serialización y deserialización JSON.
- Persistencia de datos y copias defensivas.
- Operaciones del sistema de archivos mediante Java NIO.
- Gestión de archivos temporales y reemplazo atómico.
- Arquitectura multiplataforma y consideraciones de almacenamiento específicas de cada sistema.
- Flujos de trabajo con Git y GitHub.
- Desarrollo multiplataforma mediante Flutter y Dart.

## ⚠️ Aviso de Seguridad

Este proyecto tiene fines educativos y continúa en desarrollo. No debe utilizarse para almacenar contraseñas reales ni información sensible hasta que el flujo completo de seguridad haya sido implementado, probado y revisado de forma independiente.

---

**Estado del proyecto:** En desarrollo 🚧