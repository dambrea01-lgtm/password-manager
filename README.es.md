# 🔐 Gestor de Contraseñas

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

Aplicación multiplataforma para gestionar credenciales de forma segura. Actualmente, el proyecto se está desarrollando como una aplicación de consola basada en Java, con el objetivo a largo plazo de evolucionar hacia una aplicación gráfica para ordenadores y dispositivos móviles utilizando Flutter y Dart.

El objetivo principal es ofrecer una gestión segura de credenciales, manteniendo la lógica de negocio, la seguridad y la persistencia independientes de la interfaz de usuario y del sistema operativo.

## 🚀 Funcionalidades y estado del proyecto

El proyecto se encuentra en desarrollo activo. La implementación se realiza de forma incremental, siguiendo los principios de Clean Architecture y dando prioridad a la seguridad, la mantenibilidad y la capacidad de prueba.

<details>
<summary>✅ Funcionalidades implementadas</summary>

### Fundamentos del proyecto y dominio

- Configuración inicial del proyecto Java 17 con Maven.
- Configuración del repositorio Git y GitHub.
- Estructura inicial de la aplicación de consola.
- Estructura del proyecto basada en Clean Architecture.
- Documentación JavaDoc detallada.
- Entidad de dominio `Credential` con validación de entradas.
- Generación automática de UUID y fecha de creación.
- Campo opcional para notas.
- Eliminación automática de espacios al principio y al final de los campos de servicio y nombre de usuario.
- Interfaz `CredentialRepository`, que define `save()` y `findAll()`.
- Servicio de aplicación `CreateCredentialService`.
- Inyección de dependencias mediante constructores.
- Configuración de JUnit 5 y pruebas unitarias.

### Seguridad

- Cifrado y descifrado autenticado AES-256-GCM.
- Generación aleatoria de IV de 12 bytes mediante `SecureRandom`.
- Validación de claves AES-256.
- Verificación de la etiqueta de autenticación durante el descifrado.
- Derivación de la clave maestra mediante PBKDF2-HMAC-SHA-256.
- Claves de cifrado derivadas de 256 bits.
- Generación y validación de salts aleatorias de 16 bytes.
- Validación de las entradas de contraseña y salt.
- `VaultSession` para gestionar los estados bloqueado y desbloqueado del vault.
- Almacenamiento en memoria y acceso controlado a la clave maestra derivada.

### Persistencia y gestión de datos

- Implementación de `InMemoryCredentialRepository`.
- Integración de Jackson Databind para el procesamiento JSON.
- Integración de Jackson Datatype JSR-310 para fechas y horas de Java.
- Record `EncryptedCredentialData` con validación y copias defensivas.
- Record `VaultFile`, que contiene la versión del formato, la salt y las credenciales cifradas.
- Modelo de persistencia `CredentialData`.
- Conversión entre `Credential` y `CredentialData`.
- Restauración de credenciales conservando su UUID y fecha de creación originales.
- `VaultJsonMapper` para serializar y deserializar el vault y las credenciales en JSON.
- Representación Base64 de los datos binarios en JSON.
- `VaultFileStorage` para la persistencia local en archivos JSON.
- Creación automática de directorios padre inexistentes.
- Creación y limpieza de archivos temporales.
- Intento de reemplazo atómico del archivo, con alternativa de reemplazo normal.
- Lectura y validación del archivo del vault.
- Implementación de `EncryptedCredentialRepository` para guardar y recuperar credenciales cifradas mediante `save()` y `findAll()`.
- Sustitución de una credencial existente cuando se vuelve a guardar su UUID, conservando su posición en la colección.
- Eliminación de entradas duplicadas históricas con el mismo UUID durante una actualización.
- Incorporación de credenciales nuevas al final de la colección, conservando el orden de inserción.
- Limpieza del array temporal de bytes en texto plano utilizado durante el cifrado.

</details>

<details>
<summary>📋 Funcionalidades planificadas</summary>

- Flujo completo de creación e inicialización del vault.
- Flujo completo de apertura y desbloqueo del vault.
- Verificación efectiva de la contraseña maestra frente a los datos de un vault existente.
- `VaultService` para coordinar las operaciones del vault y la gestión de credenciales.
- Integración de los servicios de aplicación con la interfaz de consola.
- Generador seguro de contraseñas.
- Búsqueda y filtrado de credenciales.
- Funcionalidades adicionales de seguridad y gestión de credenciales.
- Interfaz gráfica multiplataforma mediante Flutter y Dart.
- Protección del almacenamiento específica para cada plataforma de escritorio y móvil.
- Estrategia de integración entre el núcleo Java de la aplicación y Flutter.

</details>

## 🏗️ Arquitectura del proyecto

El proyecto sigue **Clean Architecture**, separando las responsabilidades en cuatro capas:

| Capa | Responsabilidad |
|---|---|
| Domain | Entidades, reglas de negocio e interfaces de repositorio. |
| Application | Casos de uso y servicios de aplicación. |
| Infrastructure | Implementaciones técnicas, cifrado y persistencia. |
| Presentation | Interacción con el usuario mediante consola o interfaces gráficas. |

Las dependencias apuntan hacia el interior. La capa de dominio no depende de detalles de infraestructura ni de presentación.

Esta estructura permite evolucionar las implementaciones técnicas sin modificar las reglas de negocio principales. También facilita probar y sustituir componentes de forma individual.

### Estrategia de arquitectura multiplataforma

El objetivo a largo plazo es ofrecer compatibilidad con:

- Windows.
- Linux.
- macOS.
- Android.
- iOS.

**Flutter y Dart están previstos para desarrollar la interfaz gráfica en ordenadores y dispositivos móviles.**

La intención es ofrecer una interfaz compartida y una experiencia de uso coherente, en lugar de desarrollar aplicaciones gráficas independientes para escritorio y móvil.

La implementación actual utiliza Java para el núcleo de la aplicación. La integración entre Java y Flutter, especialmente en plataformas móviles, sigue siendo una decisión arquitectónica pendiente.

Los siguientes principios guiarán ese desarrollo:

- Las reglas de negocio deben ser independientes de las API específicas del sistema operativo.
- La capa de dominio no debe depender de Flutter, Dart ni de mecanismos de almacenamiento específicos de una plataforma.
- Los componentes de infraestructura deben aislar detalles técnicos como el acceso a archivos y los permisos de almacenamiento.
- La funcionalidad específica de cada plataforma debe introducirse mediante abstracciones adecuadas.
- Deben aplicarse los mismos principios de seguridad en todas las plataformas compatibles.
- La interfaz gráfica no debe contener lógica de negocio ni lógica criptográfica que corresponda al núcleo de la aplicación.

## 💾 Estrategia de persistencia

La persistencia se está desarrollando de forma incremental. La implementación actual separa los objetos de dominio, las representaciones de persistencia, los datos cifrados, la conversión JSON y las operaciones del sistema de archivos.

### Repositorio en memoria

`InMemoryCredentialRepository` implementa `CredentialRepository` utilizando un `ArrayList` interno.

Sus características principales son:

- `save()` añade una credencial no nula a la colección.
- `findAll()` devuelve una instantánea no modificable mediante `List.copyOf()`.
- Un repositorio vacío devuelve una lista vacía, nunca `null`.
- Se conserva el orden de inserción.
- La lista devuelta es una copia superficial: la estructura de la lista es independiente, pero los objetos `Credential` individuales no se clonan.
- Los datos son temporales y se pierden al finalizar la aplicación.
- La implementación no es segura para el acceso concurrente.

Este repositorio ofrece una implementación sencilla del contrato del repositorio sin necesitar almacenamiento permanente.

### Concepto de vault y modelo de datos

Un **vault** es el contenedor lógico que organiza la información necesaria para gestionar credenciales de forma segura.

El modelo de datos `VaultFile` contiene:

- `formatVersion`: identifica la versión del formato de almacenamiento.
- `salt`: la salt criptográfica utilizada para derivar la clave maestra.
- `credentials`: una colección de registros de credenciales cifradas.

El vault nunca debe almacenar la contraseña maestra ni la clave de cifrado derivada.

Los siguientes componentes representan las distintas partes del modelo de persistencia:

**`CredentialData`**

Representación intermedia entre el objeto de dominio `Credential` y el procesamiento JSON de Jackson. Contiene los mismos seis campos que `Credential`: UUID, servicio, nombre de usuario, contraseña, notas y fecha de creación.

- `fromCredential()` convierte una credencial de dominio en una representación de persistencia.
- `toCredential()` reconstruye una credencial de dominio conservando su UUID y fecha de creación originales.

`CredentialData` contiene información sensible legible. Solo debe utilizarse temporalmente en memoria antes del cifrado o después del descifrado. Nunca debe escribirse directamente en el archivo del vault.

**`EncryptedCredentialData`**

Record de Java que representa una credencial cifrada. Almacena el UUID original de la credencial y los datos cifrados en un `byte[]`.

El record valida sus entradas y realiza copias defensivas del array cifrado. No realiza el cifrado por sí mismo; esa responsabilidad corresponde a `CredentialEncryptor`.

**`VaultFile`**

Representa la estructura completa del vault y actúa como modelo raíz para la persistencia JSON.

Valida la versión del formato, la salt y la colección de credenciales. También utiliza copias defensivas para su array de bytes mutable y una copia no modificable de la lista de credenciales.

Se admite una lista de credenciales vacía, lo que permite representar un vault recién creado.

### Flujo de creación y desbloqueo del vault

El flujo previsto para el vault es:

1. Generar una salt aleatoria de 16 bytes al crear un vault nuevo.
2. Obtener la contraseña maestra del usuario.
3. Derivar una clave de cifrado de 256 bits mediante `MasterKeyDeriver`.
4. Guardar la salt y la estructura del vault en el archivo.
5. Cifrar la información de las credenciales mediante `CredentialEncryptor`.
6. Al abrir un vault existente, leer la salt almacenada.
7. Volver a derivar la clave maestra con la contraseña proporcionada y la salt existente.
8. Utilizar la clave derivada para descifrar las credenciales almacenadas.

**Importante:** al desbloquear un vault existente debe reutilizarse la misma salt. Generar una salt nueva produciría una clave derivada diferente.

El flujo completo de autenticación todavía no está implementado. En particular, `VaultSession` gestiona actualmente el estado de la sesión y la clave derivada, pero no verifica por sí mismo si la contraseña maestra proporcionada es correcta.

### Mapeo JSON del vault

`VaultJsonMapper` convierte los objetos de persistencia del vault y de las credenciales a JSON y los reconstruye a partir de JSON.

Recibe un `ObjectMapper` de Jackson mediante inyección de dependencias por constructor. Esto mantiene la configuración JSON fuera del mapper y facilita las pruebas del componente.

Sus responsabilidades actuales incluyen:

- Serializar objetos `VaultFile` mediante `toJson()`.
- Reconstruir objetos del vault mediante `fromJson()`.
- Serializar `CredentialData` mediante `credentialDataToJson()`.
- Reconstruir `CredentialData` mediante `credentialDataFromJson()`.
- Validar entradas nulas o vacías.
- Convertir errores de serialización y deserialización en excepciones no comprobadas adecuadas.
- Conservar la excepción original como causa al envolver errores.
- Utilizar la representación Base64 de Jackson para los datos binarios `byte[]`.

Jackson está configurado con `JavaTimeModule` para admitir `LocalDateTime`.

### Persistencia local en archivos JSON

`VaultFileStorage` separa las operaciones del sistema de archivos de la conversión JSON. Recibe un `Path`, que representa la ubicación de destino, y un `VaultJsonMapper`.

**`save(VaultFile)`**

- Valida el vault proporcionado.
- Convierte el vault a JSON.
- Crea los directorios padre que falten.
- Crea un archivo temporal en el directorio de destino.
- Escribe el JSON serializado en el archivo temporal.
- Intenta reemplazar el destino mediante `ATOMIC_MOVE` y `REPLACE_EXISTING`.
- Utiliza un reemplazo normal como alternativa si los movimientos atómicos no están disponibles.
- Intenta limpiar el archivo temporal tanto si la operación termina correctamente como si falla.

**`load()`**

- Lee el archivo JSON configurado mediante `Files.readString()`.
- Reconstruye el vault utilizando `VaultJsonMapper.fromJson()`.
- Comunica los errores del sistema de archivos mediante `IOException`.
- Delega la validación JSON y la deserialización al mapper.

El uso de un archivo temporal ayuda a reducir el riesgo de dejar un archivo del vault escrito parcialmente. Se intenta el reemplazo atómico cuando el sistema de archivos lo admite, pero no está garantizado en todas las plataformas.

### Repositorio de credenciales cifradas

`EncryptedCredentialRepository` implementa el contrato de dominio `CredentialRepository` utilizando los componentes de persistencia y seguridad del vault.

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
9. Sustituir un registro existente con el mismo UUID, conservando su posición; eliminar cualquier otra entrada histórica con ese UUID.
10. Añadir el registro al final si su UUID todavía no existe.
11. Crear un `VaultFile` actualizado y guardarlo.

El array temporal de bytes en texto plano utilizado para el cifrado se sobrescribe en un bloque `finally`. Es una medida de limpieza limitada: no garantiza que todas las copias de información sensible, incluidas las instancias inmutables de `String` de Java, se eliminen de la memoria.

**`findAll()`**

El flujo implementado es:

1. Verificar que la sesión del vault está desbloqueada.
2. Obtener la clave maestra de cifrado.
3. Cargar el archivo del vault existente.
4. Recorrer los registros de credenciales cifradas.
5. Descifrar cada registro mediante `CredentialEncryptor`.
6. Convertir los bytes descifrados en una cadena JSON UTF-8.
7. Reconstruir `CredentialData` mediante `VaultJsonMapper`.
8. Convertir cada objeto de persistencia en una `Credential` de dominio.
9. Devolver una lista no modificable de credenciales reconstruidas.

El repositorio no realiza por sí mismo la autenticación de la contraseña maestra. Depende de la clave disponible en ese momento a través de `VaultSession`.

Las pruebas del repositorio cubren el guardado y la recuperación de credenciales cifradas, la actualización de entradas existentes, la conservación del orden de inserción, la prevención y limpieza de identificadores duplicados, el rechazo de guardados con el vault bloqueado y la gestión de fallos de persistencia.

### Consideraciones de almacenamiento multiplataforma

La implementación actual de `VaultFileStorage` utiliza `Path` de Java NIO, lo que permite configurar el destino sin fijar una ubicación específica de un sistema operativo.

| Plataforma | Protección de almacenamiento prevista |
|---|---|
| Windows | Permisos de archivos y listas de control de acceso (ACL). |
| Linux | Permisos POSIX de archivos y directorios cuando estén disponibles. |
| macOS | Permisos POSIX y mecanismos de seguridad propios de la plataforma. |
| Android | Almacenamiento privado de la aplicación y Android Keystore para proteger material criptográfico. |
| iOS | Almacenamiento privado de la aplicación y Keychain para proteger material criptográfico. |

Estas protecciones son objetivos arquitectónicos, no funcionalidades implementadas. La implementación Java actual todavía no configura permisos POSIX, ACL de Windows, Android Keystore ni iOS Keychain.

Los permisos del sistema operativo proporcionarán una capa de protección adicional, no un sustituto del cifrado.

## 🔒 Seguridad y cifrado

El proyecto implementa tres componentes principales de seguridad.

### Cifrado AES-256-GCM

`CredentialEncryptor` utiliza cifrado autenticado para proporcionar confidencialidad y detectar modificaciones no autorizadas.

Configuración actual:

- AES-256 con una clave de 32 bytes.
- Transformación `AES/GCM/NoPadding`.
- IV aleatorio de 96 bits (12 bytes), generado mediante `SecureRandom`.
- Etiqueta de autenticación de 128 bits.
- Un IV nuevo en cada operación de cifrado.
- Validación del algoritmo y la longitud de la clave AES.
- Detección de datos cifrados modificados y claves incorrectas.

El formato binario cifrado es:

```text
[IV de 12 bytes][Texto cifrado + etiqueta de autenticación de 128 bits]
```

El IV se almacena junto al texto cifrado porque es necesario para el descifrado. No necesita ser secreto.

### Derivación de claves PBKDF2-HMAC-SHA-256

`MasterKeyDeriver` deriva una clave AES de 256 bits a partir de la contraseña maestra.

Configuración actual:

- `PBKDF2WithHmacSHA256`.
- 600.000 iteraciones.
- Salts aleatorias de 16 bytes.
- Clave derivada de 256 bits.
- `PBEKeySpec`, `SecretKeyFactory` y `SecretKeySpec`.

Valida las entradas de contraseña y salt, limpia la copia interna de la contraseña mantenida por `PBEKeySpec` y sobrescribe el array temporal de bytes de la clave derivada después de crear la clave AES.

**Gestión de la salt:**

- Generar una salt nueva al crear un vault.
- Guardar la salt en el archivo del vault.
- Reutilizar la salt almacenada al desbloquear ese vault.

**Nota de configuración:** 600.000 iteraciones es el valor actual del proyecto. Todavía no se ha evaluado mediante pruebas de rendimiento para determinar si será la configuración definitiva.

**Datos sensibles:** el código que llama al derivador sigue siendo responsable de limpiar el `char[]` original de la contraseña maestra cuando ya no lo necesite. Limpiar arrays temporales no garantiza que todas las copias internas hayan sido eliminadas.

### VaultSession

`VaultSession` gestiona el estado de seguridad actual del vault y proporciona acceso controlado a la clave maestra derivada.

Funcionalidades implementadas:

- Recibe un `MasterKeyDeriver` mediante inyección de dependencias por constructor.
- Comienza en estado bloqueado.
- Deriva la clave maestra de cifrado al llamar a `unlock()`.
- Utiliza la salt del vault proporcionada para derivar la clave.
- Rechaza claves derivadas nulas.
- Almacena la clave derivada mientras el vault está desbloqueado.
- Proporciona acceso mediante `getMasterKey()`.
- Impide acceder a la clave maestra mientras el vault está bloqueado.
- Elimina la referencia a la clave maestra y vuelve al estado bloqueado mediante `lock()`.
- Expone el estado actual mediante `isUnlocked()`.

**Consideraciones de seguridad:**

- La contraseña maestra se recibe como un `char[]`.
- La sesión no modifica los arrays originales de contraseña y salt.
- El código que llama a la sesión sigue siendo responsable de limpiar el array original de contraseña.
- Asignar `null` a la referencia de la clave maestra no garantiza que el material criptográfico se haya borrado físicamente de la memoria.
- La sesión no persiste la contraseña maestra ni la clave derivada.
- La sesión todavía no verifica la contraseña proporcionada frente a los datos de un vault existente.

## 🧪 Pruebas

El proyecto utiliza **JUnit 5** y sigue el patrón **Arrange-Act-Assert (AAA)**:

1. **Arrange:** preparar los datos y objetos necesarios para la prueba.
2. **Act:** ejecutar el comportamiento que se quiere comprobar.
3. **Assert:** verificar el resultado esperado.

Las pruebas implementadas cubren los siguientes componentes:

| Clase de prueba | Cobertura principal |
|---|---|
| `CredentialTest` | Creación de credenciales, generación de metadatos, validación y notas opcionales. |
| `CreateCredentialServiceTest` | Creación de credenciales, interacción con el repositorio y dependencias o entradas no válidas. |
| `CredentialEncryptorTest` | Cifrado, descifrado, generación de IV, validación de claves y fallos de autenticación. |
| `MasterKeyDeriverTest` | Generación de salts, validación de contraseñas, derivación de claves e integración con el cifrado. |
| `InMemoryCredentialRepositoryTest` | Guardado, recuperación, orden de inserción, resultados vacíos e instantáneas no modificables. |
| `EncryptedCredentialDataTest` | Validación del identificador y copias defensivas de los datos cifrados. |
| `VaultFileTest` | Versión del formato, validación de salt, copias defensivas y gestión de la colección de credenciales. |
| `CredentialDataTest` | Conversión desde y hacia el dominio, validación, procesamiento JSON y restauración de credenciales. |
| `VaultJsonMapperTest` | Serialización y deserialización JSON del vault y de las credenciales. |
| `VaultFileStorageTest` | Guardado de archivos, reemplazo, limpieza, lectura y gestión de errores. |
| `VaultSessionTest` | Estados bloqueado y desbloqueado, acceso a la clave maestra y fallos de derivación. |
| `EncryptedCredentialRepositoryTest` | Guardado y recuperación cifrados, actualizaciones por UUID, orden de inserción, limpieza de duplicados, rechazo con el vault bloqueado y gestión de fallos de persistencia. |

Cuando es necesario, las pruebas utilizan directorios temporales para aislar las operaciones del sistema de archivos. Las pruebas del repositorio utilizan credenciales ficticias y datos exclusivos para pruebas.

### Ejecución de las pruebas

Ejecutar todas las pruebas:

```bash
mvn clean test
```

Ejecutar una clase de prueba específica:

```bash
mvn -Dtest=CredentialTest test
mvn -Dtest=CredentialEncryptorTest test
mvn -Dtest=MasterKeyDeriverTest test
mvn -Dtest=VaultSessionTest test
mvn -Dtest=InMemoryCredentialRepositoryTest test
mvn -Dtest=CredentialDataTest test
mvn -Dtest=VaultJsonMapperTest test
mvn -Dtest=VaultFileStorageTest test
mvn -Dtest=EncryptedCredentialRepositoryTest test
```

Ejecutar un método de prueba específico:

```bash
mvn -Dtest=EncryptedCredentialRepositoryTest#shouldRejectSavingCredentialWhenVaultIsLocked test
```

### Compilación del proyecto

Compilar el proyecto sin ejecutar las pruebas:

```bash
mvn -DskipTests compile
```

El proyecto utiliza Java 17.

## 📁 Estructura del proyecto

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
- **Maven:** gestión de dependencias y compilación del proyecto.
- **Jackson Databind:** serialización y deserialización JSON.
- **Jackson Datatype JSR-310:** soporte para fechas y horas de Java, incluido `LocalDateTime`.
- **JUnit 5:** pruebas unitarias y de integración.
- **Java Cryptography Architecture (JCA):** API criptográfica de Java.
- **AES-256-GCM:** cifrado autenticado.
- **PBKDF2-HMAC-SHA-256:** derivación de claves basada en contraseña.
- **Git y GitHub:** control de versiones y alojamiento del repositorio.
- **IntelliJ IDEA:** entorno de desarrollo integrado.
- **Flutter y Dart:** interfaz gráfica multiplataforma planificada.

## 📚 Documentación

El código fuente incluye JavaDoc detallado en inglés, que documenta clases, métodos, parámetros, valores devueltos, excepciones y decisiones relevantes de implementación.

Generar la documentación de la API:

```bash
mvn clean javadoc:javadoc
```

## 🎯 Objetivos de aprendizaje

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
- Arquitectura multiplataforma y consideraciones de almacenamiento específicas de cada plataforma.
- Flujos de trabajo con Git y GitHub.
- Desarrollo multiplataforma con Flutter y Dart.

## ⚠️ Aviso de seguridad

Este proyecto tiene fines educativos y todavía está en desarrollo. No debe utilizarse para almacenar contraseñas reales ni información sensible hasta que el flujo completo de seguridad haya sido implementado, probado y revisado de forma independiente.

---

**Estado del proyecto:** En desarrollo 🚧
