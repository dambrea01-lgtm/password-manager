# 🔐 Password Manager

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

Aplicación multiplataforma para gestionar credenciales de forma segura. El proyecto comienza como una aplicación de consola desarrollada en Java y evolucionará hacia una interfaz gráfica multiplataforma utilizando Flutter y Dart.

## 🚀 Funcionalidades

<details>
<summary>✅ Funcionalidades completadas (50)</summary>

- [x] Configuración inicial del proyecto Java con Maven.
- [x] Configuración del repositorio Git y GitHub.
- [x] Menú básico de consola.
- [x] Documentación JavaDoc.
- [x] Estructura del proyecto basada en Clean Architecture.
- [x] Entidad de dominio `Credential` con validaciones.
- [x] Generación automática de UUID y fecha de creación.
- [x] Campo de notas opcional.
- [x] Eliminación automática de espacios al principio y al final de los campos de servicio y nombre de usuario.
- [x] Configuración de JUnit 5 y tests parametrizados.
- [x] Interfaz `CredentialRepository` con los métodos `save()` y `findAll()`.
- [x] Servicio de aplicación `CreateCredentialService`.
- [x] Inyección de dependencias mediante constructor.
- [x] Tests unitarios para `Credential` y `CreateCredentialService`.
- [x] Implementación de un repositorio falso para los tests.
- [x] Cifrado AES-256-GCM y descifrado autenticado.
- [x] Generación de IV aleatorios mediante `SecureRandom`.
- [x] Validación de claves AES-256.
- [x] Derivación de claves maestras mediante PBKDF2-HMAC-SHA-256.
- [x] Generación y validación de sales aleatorias.
- [x] Tests unitarios y de integración para los componentes de seguridad.
- [x] Implementación y tests de `InMemoryCredentialRepository`.
- [x] Dependencia Jackson Databind para el procesamiento JSON.
- [x] Dependencia Jackson Datatype JSR-310 para la compatibilidad con fechas y horas de Java.
- [x] Record `EncryptedCredentialData` con validaciones y copias defensivas.
- [x] Record `VaultFile` con versión del formato, salt y credenciales cifradas.
- [x] Validaciones y copias defensivas de `VaultFile`.
- [x] Tests unitarios para `EncryptedCredentialData` y `VaultFile`.
- [x] Modelo de persistencia `CredentialData`.
- [x] Conversión de `Credential` a `CredentialData` mediante `fromCredential()`.
- [x] Conversión de `CredentialData` a `Credential` mediante `toCredential()`.
- [x] Constructor adicional de `Credential` para restaurar credenciales existentes conservando su UUID y fecha de creación originales.
- [x] Tests unitarios para `CredentialData`, incluyendo conversión, validación y serialización y deserialización JSON.
- [x] Test completo de restauración de un objeto de dominio `Credential` a partir de JSON.
- [x] Clase `VaultJsonMapper` con inyección de dependencias mediante constructor.
- [x] Serialización JSON de `VaultFile` mediante `toJson()`.
- [x] Validación de entradas nulas durante la serialización del vault.
- [x] Gestión de errores de serialización mediante `IllegalStateException`.
- [x] Serialización automática en Base64 de datos binarios `byte[]` mediante Jackson.
- [x] Tests unitarios para la serialización de `VaultJsonMapper`.
- [x] Deserialización JSON de `VaultFile` mediante `fromJson()`.
- [x] Validación de entradas JSON nulas o vacías durante la deserialización.
- [x] Gestión de errores de deserialización mediante `IllegalArgumentException`.
- [x] Validación de los datos del vault durante la deserialización JSON.
- [x] Tests unitarios para la deserialización de `VaultJsonMapper`.

</details>

<details>
<summary>📋 Funcionalidades planificadas (6)</summary>

- [ ] Implementar la persistencia local de credenciales cifradas mediante JSON utilizando `JsonCredentialRepository`.
- [ ] Implementar la autenticación mediante contraseña maestra y el desbloqueo del vault.
- [ ] Desarrollar un generador seguro de contraseñas.
- [ ] Implementar la búsqueda y el filtrado de credenciales.
- [ ] Desarrollar una interfaz gráfica multiplataforma utilizando Flutter y Dart.
- [ ] Añadir funcionalidades adicionales de seguridad y gestión de credenciales.

</details>

## 🏗️ Arquitectura del proyecto

El proyecto sigue los principios de **Clean Architecture**, separando las responsabilidades en cuatro capas:

| Capa | Responsabilidad |
|---|---|
| Domain | Entidades, reglas de negocio e interfaces de repositorio. |
| Application | Casos de uso y lógica de aplicación. |
| Infrastructure | Implementaciones técnicas, cifrado y persistencia. |
| Presentation | Interacción con el usuario e interfaz de consola. |

Las dependencias apuntan hacia el interior: la capa de dominio no depende de los detalles de infraestructura ni de presentación.

## 💾 Estrategia de persistencia

La persistencia se está desarrollando de forma incremental. Las implementaciones actuales establecen el contrato del repositorio y las estructuras de datos necesarias para el almacenamiento cifrado.

### Repositorio en memoria

`InMemoryCredentialRepository` implementa `CredentialRepository` utilizando un `ArrayList` interno.

<details>
<summary>📦 Características del repositorio en memoria</summary>

- `save()` añade una credencial no nula a la colección.
- `findAll()` devuelve una instantánea no modificable mediante `List.copyOf()`.
- Un repositorio vacío devuelve una lista vacía, nunca `null`.
- Se conserva el orden de inserción.
- El repositorio no proporciona almacenamiento permanente.
- Los datos se pierden cuando termina la ejecución de la aplicación.
- No es seguro para uso concurrente (*thread-safe*).

</details>

### Funcionamiento del flujo `save()`

<details>
<summary>➕ Mostrar el flujo de save()</summary>

1. `CreateCredentialService` crea una `Credential` del dominio.
2. El servicio llama a `save()` a través de la interfaz `CredentialRepository`.
3. `InMemoryCredentialRepository` rechaza una credencial nula.
4. La credencial se añade a su `ArrayList` interno.
5. La credencial permanece disponible a través de esa instancia del repositorio mientras la aplicación está en ejecución.

**Importante:** esta implementación almacena objetos únicamente en memoria. No los cifra ni los escribe en un archivo permanente.

</details>

### Funcionamiento del flujo `findAll()`

<details>
<summary>📥 Mostrar el flujo de findAll()</summary>

1. Un componente solicita todas las credenciales almacenadas mediante `CredentialRepository.findAll()`.
2. El repositorio consulta su colección interna.
3. `List.copyOf()` crea una instantánea no modificable.
4. El llamante recibe la instantánea y puede recorrer sus elementos.
5. Los cambios posteriores en el repositorio no modifican la lista que se devolvió anteriormente.

Si no existen credenciales, se devuelve una lista vacía.

**Importante:** se trata de una copia superficial (*shallow copy*). La estructura de la lista es independiente y no modificable, pero los objetos `Credential` individuales no se clonan.

</details>

### Comprendiendo el concepto de Vault

Un **vault** (bóveda) es un contenedor lógico que organiza la información necesaria para gestionar de forma segura una colección de credenciales.

La estructura del vault contiene:

- `formatVersion`: identifica la versión del formato de almacenamiento.
- `salt`: la sal criptográfica utilizada para derivar la clave maestra.
- `credentials`: una colección de registros de credenciales cifradas.

El vault nunca debe almacenar la contraseña maestra ni la clave de cifrado derivada.

<details>
<summary>🗄️ Flujo previsto del vault</summary>

1. **Creación:** generar una sal aleatoria de 16 bytes para el nuevo vault.
2. **Contraseña maestra:** el usuario proporciona la contraseña que protegerá el vault.
3. **Derivación de clave:** `MasterKeyDeriver` deriva una clave AES-256 utilizando PBKDF2-HMAC-SHA-256 y la sal del vault.
4. **Cifrado:** `CredentialEncryptor` cifra la información de las credenciales.
5. **Almacenamiento:** el vault contiene la sal y los registros de credenciales cifradas.
6. **Desbloqueo:** la aplicación lee la sal existente y vuelve a derivar la clave a partir de la contraseña maestra proporcionada.
7. **Descifrado:** la clave derivada se utiliza para descifrar las credenciales almacenadas.

La misma sal debe reutilizarse al desbloquear un vault existente. Generar una sal nueva produciría una clave derivada diferente.

</details>

### Modelo de almacenamiento de credenciales cifradas

`EncryptedCredentialData` es un record de Java que representa una credencial cifrada.

<details>
<summary>🔐 Características de EncryptedCredentialData</summary>

- Almacena el UUID original de la credencial.
- Almacena los datos cifrados como un `byte[]`.
- Los datos cifrados incluyen el IV necesario para el descifrado.
- Rechaza identificadores nulos y datos cifrados nulos.
- Copia el array cifrado durante la construcción.
- Devuelve una copia defensiva mediante `encryptedData()`.
- No realiza el cifrado por sí mismo; esa responsabilidad pertenece a `CredentialEncryptor`.

</details>

### Modelo de datos del archivo Vault

`VaultFile` representa la estructura completa del vault y está diseñado para ser el modelo de datos raíz de la persistencia JSON.

<details>
<summary>🗄️ Características de VaultFile</summary>

- Almacena una versión de formato positiva.
- Almacena una sal criptográfica de 16 bytes.
- Almacena una lista de registros `EncryptedCredentialData`.
- Rechaza sales nulas, longitudes de sal no válidas, listas nulas y elementos nulos.
- Copia la sal durante la construcción y mediante el accesor `salt()`.
- Utiliza `List.copyOf()` para proteger la colección de credenciales.
- Permite una lista de credenciales vacía para un vault nuevo.
- No realiza operaciones JSON ni operaciones de archivo por sí mismo.

</details>

### Modelo de persistencia de credenciales

`CredentialData` es una representación intermedia entre el modelo de dominio `Credential` y el proceso de serialización JSON de Jackson.

Contiene los mismos seis campos que `Credential`: UUID, servicio, nombre de usuario, contraseña, notas y fecha de creación.

Sus dos métodos de conversión tienen responsabilidades complementarias:

- `fromCredential()`: copia la información de una credencial del dominio a un objeto `CredentialData`.
- `toCredential()`: reconstruye una credencial del dominio a partir de la representación de persistencia.

La credencial reconstruida utiliza el constructor adicional de `Credential`, conservando su UUID y fecha de creación originales en lugar de generar valores nuevos.

**Nota de seguridad:** `CredentialData` contiene información sensible en texto legible. Está destinado al procesamiento temporal en memoria antes del cifrado o después del descifrado. Nunca debe escribirse directamente en el archivo del vault.

### Mapeo JSON del Vault

`VaultJsonMapper` es responsable de convertir los objetos de datos del vault a JSON y reconstruirlos a partir de JSON.

La clase recibe un `ObjectMapper` de Jackson mediante inyección de dependencias por constructor. Esto mantiene la configuración JSON fuera del mapper y facilita las pruebas del componente.

<details>
<summary>📝 Funcionalidades actuales de VaultJsonMapper</summary>

**Implementado:**

- `toJson(VaultFile)`: convierte un `VaultFile` válido en una cadena JSON.
- Rechaza objetos vault nulos mediante `IllegalArgumentException`.
- Convierte los errores de serialización de Jackson en `IllegalStateException`.
- Utiliza la representación Base64 predeterminada de Jackson para los campos Java `byte[]`.
- `fromJson(String)`: reconstruye un `VaultFile` a partir de una cadena JSON.
- Rechaza entradas JSON nulas o vacías mediante `IllegalArgumentException`.
- Convierte los errores de deserialización de Jackson en `IllegalArgumentException`, conservando la excepción original como causa.
- Delega en las validaciones de `VaultFile` el rechazo de versiones de formato no válidas, longitudes de sal incorrectas y colecciones de credenciales no válidas.

**Tests implementados:**

- Serialización correcta de un vault válido.
- Rechazo de un vault nulo.
- Verificación de la codificación Base64 de los datos binarios.
- Deserialización correcta de un vault válido.
- Rechazo de una entrada JSON nula.
- Rechazo de una entrada JSON vacía.
- Rechazo de JSON malformado.
- Rechazo de versiones de formato del vault no válidas.
- Rechazo de longitudes de sal no válidas.
- Rechazo de elementos de credenciales nulos.

**Todavía planificado:**

- Integración con el repositorio persistente responsable de leer y escribir el archivo del vault.
- Persistencia local en JSON mediante `JsonCredentialRepository`.

</details>

### Persistencia local en archivos JSON

Se han añadido al proyecto Jackson Databind y Jackson Datatype JSR-310 para el procesamiento JSON y la compatibilidad con las fechas y horas de Java.

La implementación completa de la persistencia en archivos sigue estando planificada.

La estructura JSON prevista es:

```json
{
  "formatVersion": 1,
  "salt": "BASE64_ENCODED_SALT",
  "credentials": [
    {
      "id": "CREDENTIAL_UUID",
      "encryptedData": "BASE64_ENCODED_ENCRYPTED_DATA"
    }
  ]
}
```

Los campos de servicio, nombre de usuario, contraseña, notas y fecha de creación de cada credencial se serializarán en una representación temporal, se convertirán a bytes y se cifrarán antes de su almacenamiento.

El formato binario cifrado es:

```text
[IV de 12 bytes][Texto cifrado + etiqueta de autenticación de 128 bits]
```

Base64 permite representar datos binarios de forma segura dentro de JSON. No proporciona cifrado; la confidencialidad la proporciona AES-256-GCM.

**Estado actual:** los modelos de datos, las operaciones de conversión de credenciales, `VaultJsonMapper.toJson()`, `VaultJsonMapper.fromJson()` y sus correspondientes tests están implementados. El repositorio persistente responsable de leer y escribir archivos todavía no está implementado.

## 🔒 Seguridad y cifrado

El proyecto implementa dos componentes criptográficos complementarios.

<details>
<summary>🔐 Cifrado AES-256-GCM</summary>

`CredentialEncryptor` utiliza cifrado autenticado para proporcionar confidencialidad y detectar modificaciones no autorizadas.

- AES-256 con una clave de 32 bytes.
- Transformación `AES/GCM/NoPadding`.
- IV aleatorio de 96 bits (12 bytes) generado mediante `SecureRandom`.
- Etiqueta de autenticación de 128 bits.
- Un IV nuevo para cada operación de cifrado.
- Rechaza claves que no sean AES-256.
- Detecta datos cifrados modificados y claves incorrectas.

Formato de los datos cifrados:

```text
[IV de 12 bytes][Texto cifrado + etiqueta de autenticación de 128 bits]
```

</details>

<details>
<summary>🔑 Derivación de claves PBKDF2-HMAC-SHA-256</summary>

`MasterKeyDeriver` deriva una clave AES de 256 bits a partir de una contraseña maestra.

- Utiliza `PBKDF2WithHmacSHA256`.
- Utiliza 600.000 iteraciones.
- Genera sales aleatorias de 16 bytes.
- Rechaza contraseñas nulas, vacías y compuestas únicamente por espacios en blanco.
- Valida que las sales contengan exactamente 16 bytes.
- Utiliza `PBEKeySpec`, `SecretKeyFactory` y `SecretKeySpec`.
- Limpia la copia interna de la contraseña almacenada por `PBEKeySpec`.
- Sobrescribe el array temporal de bytes de la clave derivada después de crear la clave AES.

**Gestión de sales:** generar una sal nueva al crear un vault y reutilizar la sal almacenada al desbloquear ese mismo vault.

**Nota de configuración:** 600.000 iteraciones es la configuración actual del proyecto. Todavía no se ha evaluado su rendimiento para determinar si será la configuración definitiva.

**Datos sensibles:** el llamante sigue siendo responsable de limpiar el array original de contraseña maestra `char[]` cuando ya no sea necesario. Limpiar los arrays temporales no garantiza que se hayan eliminado todas las copias internas.

</details>

## 🧪 Tests

El proyecto utiliza **JUnit 5** y sigue el patrón **Arrange-Act-Assert (AAA)**:

1. **Arrange:** preparar los datos y objetos necesarios para el test.
2. **Act:** ejecutar el comportamiento que se quiere comprobar.
3. **Assert:** verificar el resultado esperado.

<details>
<summary>🧪 CredentialTest y CreateCredentialServiceTest</summary>

- Creación de credenciales válidas y generación automática de metadatos.
- Validación de campos obligatorios y notas opcionales.
- Creación de credenciales e interacción con el repositorio.
- Rechazo de entradas no válidas y repositorios nulos.

</details>

<details>
<summary>🧪 CredentialEncryptorTest</summary>

- Cifrado y descifrado correctos.
- Generación de IV aleatorios.
- Rechazo de entradas nulas y claves no válidas.
- Rechazo de claves AES-128 y AES-192.
- Detección de datos cifrados modificados y claves incorrectas.

</details>

<details>
<summary>🧪 MasterKeyDeriverTest</summary>

- Generación y validación de sales.
- Validación de contraseñas.
- Longitud de clave y derivación determinista.
- Sales diferentes que producen claves derivadas diferentes.
- Integración con `CredentialEncryptor`.
- Conservación del array de contraseña original del llamante.

</details>

<details>
<summary>🧪 InMemoryCredentialRepositoryTest</summary>

- Comportamiento de un repositorio vacío.
- Almacenamiento de una o varias credenciales.
- Conservación del orden de inserción.
- Rechazo de credenciales nulas.
- Instantáneas no modificables y estructura de lista independiente.

</details>

<details>
<summary>🧪 EncryptedCredentialDataTest y VaultFileTest</summary>

- Validación de identificadores, datos cifrados, versiones de formato y sales.
- Copias defensivas de arrays de bytes mutables.
- Colección de credenciales no modificable.
- Compatibilidad con un vault vacío.

</details>

<details>
<summary>🧪 CredentialDataTest</summary>

La clase `CredentialDataTest` verifica las conversiones, las validaciones y el procesamiento JSON.

**Tests de conversión:**

- Copia los seis campos al convertir de `Credential` a `CredentialData`.
- Restaura los seis campos al convertir de `CredentialData` a `Credential`.
- Rechaza una `Credential` nula durante `fromCredential()`.

**Tests de validación:**

- Rechaza un UUID nulo al convertir a una credencial del dominio.
- Rechaza una fecha de creación nula.
- Rechaza valores de servicio nulos o vacíos.
- Rechaza nombres de usuario nulos o vacíos.
- Rechaza contraseñas nulas o vacías.

**Tests de procesamiento JSON:**

- Serializa `CredentialData` en JSON.
- Deserializa JSON en `CredentialData`.
- Restaura una `Credential` del dominio a partir de JSON conservando los seis campos.

Jackson está configurado con `JavaTimeModule` para admitir `LocalDateTime`. La característica de serialización `WRITE_DATES_AS_TIMESTAMPS` está desactivada para utilizar la representación de fecha y hora como cadena ISO-8601.

</details>

<details>
<summary>🧪 VaultJsonMapperTest</summary>

La clase `VaultJsonMapperTest` contiene **10 tests** que cubren la serialización y deserialización JSON.

**Tests de serialización:**

- Serializa correctamente un `VaultFile` válido en JSON.
- Rechaza una entrada vault nula.
- Verifica que Jackson representa los datos binarios `byte[]` mediante codificación Base64.

**Tests de deserialización:**

- Deserializa correctamente una cadena JSON válida en un `VaultFile`.
- Rechaza una entrada JSON nula.
- Rechaza una entrada JSON vacía.
- Rechaza JSON malformado.
- Rechaza versiones de formato del vault no válidas.
- Rechaza longitudes de sal no válidas.
- Rechaza elementos de credenciales nulos.

</details>

### Ejecutar los tests

Ejecutar todos los tests:

```bash
mvn clean test
```

Ejecutar una clase de test específica:

```bash
mvn -Dtest=CredentialTest test
mvn -Dtest=CreateCredentialServiceTest test
mvn -Dtest=CredentialEncryptorTest test
mvn -Dtest=MasterKeyDeriverTest test
mvn -Dtest=InMemoryCredentialRepositoryTest test
mvn -Dtest=EncryptedCredentialDataTest test
mvn -Dtest=VaultFileTest test
mvn -Dtest=CredentialDataTest test
mvn -Dtest=VaultJsonMapperTest test
```

### Compilar el proyecto

```bash
mvn clean compile
```

El proyecto utiliza Java 17 como versión objetivo.

## 📁 Estructura del proyecto

<details>
<summary>📂 Mostrar estructura de directorios</summary>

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
│   │           │   │   ├── InMemoryCredentialRepository.java
│   │           │   │   ├── VaultFile.java
│   │           │   │   └── VaultJsonMapper.java
│   │           │   └── security/
│   │           │       ├── CredentialEncryptor.java
│   │           │       └── MasterKeyDeriver.java
│   │           └── presentation/
│   │               └── console/
│   └── test/
│       └── java/
│           └── com/passwordmanager/
│               ├── domain/model/
│               │   └── CredentialTest.java
│               ├── application/service/
│               │   └── CreateCredentialServiceTest.java
│               └── infrastructure/
│                   ├── persistence/
│                   │   ├── CredentialDataTest.java
│                   │   ├── EncryptedCredentialDataTest.java
│                   │   ├── InMemoryCredentialRepositoryTest.java
│                   │   ├── VaultFileTest.java
│                   │   └── VaultJsonMapperTest.java
│                   └── security/
│                       ├── CredentialEncryptorTest.java
│                       └── MasterKeyDeriverTest.java
│
├── .gitignore
├── pom.xml
├── README.md
└── README.es.md
```

</details>

## 🛠️ Tecnologías

<details>
<summary>🧰 Tecnologías y herramientas utilizadas</summary>

- **Java 17:** lenguaje principal de desarrollo.
- **Maven:** gestión de dependencias y construcción del proyecto.
- **Jackson Databind:** serialización y deserialización JSON.
- **Jackson Datatype JSR-310:** compatibilidad de Jackson con los tipos de la API de fechas y horas de Java, incluido `LocalDateTime`.
- **JUnit 5:** framework de tests unitarios.
- **Java Cryptography Architecture (JCA):** API criptográfica de Java.
- **PBKDF2-HMAC-SHA-256:** derivación de claves basada en contraseñas.
- **AES-256-GCM:** cifrado autenticado.
- **Git y GitHub:** control de versiones y alojamiento del repositorio.
- **IntelliJ IDEA:** entorno de desarrollo integrado.
- **Flutter y Dart:** interfaz gráfica multiplataforma planificada.

</details>

## 📚 Documentación

El código fuente incluye JavaDoc detallado en inglés, que cubre clases, métodos, parámetros, valores de retorno, excepciones y decisiones de implementación relevantes.

Los miembros privados también se incluyen en el JavaDoc generado.

Generar la documentación con:

```bash
mvn clean javadoc:javadoc
```

Ubicación del resultado:

```text
target/reports/apidocs/index.html
```

## 🎯 Objetivos de aprendizaje

<details>
<summary>📖 Conceptos y habilidades desarrollados</summary>

- Arquitectura de software y separación de responsabilidades.
- Principios SOLID y diseño orientado a objetos.
- Inyección de dependencias mediante constructor.
- Tests unitarios y parametrizados.
- Programación segura y criptografía aplicada.
- Derivación de claves basada en contraseñas.
- Serialización y deserialización JSON.
- Persistencia de datos y copias defensivas.
- Flujos de trabajo con Git y GitHub.
- Desarrollo multiplataforma con Flutter y Dart.

</details>

## ⚠️ Aviso de seguridad

Este proyecto tiene fines educativos. No lo utilices para almacenar contraseñas reales ni información sensible hasta que se hayan implementado, probado y revisado todas las medidas de seguridad necesarias.

---

**Estado del proyecto:** En desarrollo 🚧