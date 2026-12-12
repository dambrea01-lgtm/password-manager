
# 🔐 Password Manager

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

Aplicación multiplataforma para gestionar credenciales de forma segura. El proyecto comienza como una aplicación de consola desarrollada en Java y evolucionará hacia una interfaz gráfica multiplataforma utilizando Flutter y Dart.

## 🚀 Funcionalidades

<details>
<summary>✅ Funcionalidades completadas</summary>

- [x] Configuración inicial del proyecto Java con Maven.
- [x] Configuración del repositorio Git y GitHub.
- [x] Menú básico de consola.
- [x] Documentación JavaDoc.
- [x] Estructura basada en Clean Architecture.
- [x] Entidad de dominio `Credential` con validaciones.
- [x] Generación automática de UUID y fecha de creación.
- [x] Campo opcional de notas.
- [x] Eliminación de espacios al principio y al final de servicio y usuario.
- [x] Configuración de JUnit 5 y tests parametrizados.
- [x] Interfaz `CredentialRepository` con `save()` y `findAll()`.
- [x] Servicio de aplicación `CreateCredentialService`.
- [x] Inyección de dependencias mediante constructor.
- [x] Tests unitarios de `Credential` y `CreateCredentialService`.
- [x] Repositorio falso para pruebas.
- [x] Cifrado AES-256-GCM y descifrado autenticado.
- [x] Generación de IV aleatorios mediante `SecureRandom`.
- [x] Validación de claves AES-256.
- [x] Derivación de claves maestras mediante PBKDF2-HMAC-SHA-256.
- [x] Generación y validación de salts aleatorios.
- [x] Tests unitarios y de integración de los componentes de seguridad.
- [x] Implementación y tests de `InMemoryCredentialRepository`.
- [x] Dependencia Jackson Databind para el procesamiento JSON.
- [x] Record `EncryptedCredentialData` con validación y copias defensivas.
- [x] Record `VaultFile` con versión de formato, salt y credenciales cifradas.
- [x] Validación y copias defensivas de `VaultFile`.
- [x] Tests unitarios de `EncryptedCredentialData` y `VaultFile`.
- [x] Modelo de persistencia `CredentialData`.
- [x] Conversión de `Credential` a `CredentialData` mediante `fromCredential()`.
- [x] Conversión de `CredentialData` a `Credential` mediante `toCredential()`.
- [x] Segundo constructor de `Credential` para restaurar credenciales conservando su UUID y fecha de creación originales.

</details>

<details>
<summary>📋 Funcionalidades planificadas</summary>

- [ ] Tests unitarios de `CredentialData`.
- [ ] Implementar persistencia local de credenciales cifradas mediante JSON.
- [ ] Implementar autenticación con contraseña maestra y desbloqueo de la bóveda.
- [ ] Desarrollar un generador seguro de contraseñas.
- [ ] Implementar búsqueda y filtrado de credenciales.
- [ ] Desarrollar una interfaz gráfica multiplataforma con Flutter y Dart.
- [ ] Incorporar más funcionalidades de seguridad y gestión de credenciales.

</details>

## 🏗️ Arquitectura del proyecto

El proyecto sigue los principios de **Clean Architecture**, separando las responsabilidades en cuatro capas:

| Capa | Responsabilidad |
|---|---|
| Domain | Entidades, reglas de negocio e interfaces de repositorio. |
| Application | Casos de uso y lógica de aplicación. |
| Infrastructure | Implementaciones técnicas, cifrado y persistencia. |
| Presentation | Interacción con el usuario e interfaz de consola. |

Las dependencias apuntan hacia el interior: la capa de dominio no depende de detalles de infraestructura ni de presentación.

## 💾 Estrategia de persistencia

La persistencia se está desarrollando progresivamente. Las implementaciones actuales establecen el contrato del repositorio y las estructuras necesarias para el almacenamiento cifrado.

### Repositorio en memoria

`InMemoryCredentialRepository` implementa `CredentialRepository` utilizando un `ArrayList` interno.

<details>
<summary>📦 Características del repositorio en memoria</summary>

- `save()` añade una credencial no nula a la colección.
- `findAll()` devuelve una copia inmodificable mediante `List.copyOf()`.
- Un repositorio vacío devuelve una lista vacía, nunca `null`.
- Conserva el orden de inserción.
- No proporciona almacenamiento permanente.
- Los datos se pierden cuando termina la aplicación.
- No es thread-safe.

</details>

### Funcionamiento de `save()`

<details>
<summary>➕ Mostrar el flujo de save()</summary>

1. `CreateCredentialService` crea un objeto de dominio `Credential`.
2. El servicio llama a `save()` mediante la interfaz `CredentialRepository`.
3. `InMemoryCredentialRepository` rechaza una credencial nula.
4. La credencial se añade a su `ArrayList` interno.
5. La credencial permanece disponible mediante esa instancia del repositorio mientras la aplicación está ejecutándose.

**Importante:** esta implementación solo almacena objetos en memoria. No los cifra ni los escribe en un archivo permanente.

</details>

### Funcionamiento de `findAll()`

<details>
<summary>📥 Mostrar el flujo de findAll()</summary>

1. Un componente solicita todas las credenciales mediante `CredentialRepository.findAll()`.
2. El repositorio consulta su colección interna.
3. `List.copyOf()` crea una copia inmodificable.
4. El llamante recibe esa copia y puede recorrer sus elementos.
5. Los cambios posteriores en el repositorio no modifican la lista que ya se había devuelto.

Si no existen credenciales, se devuelve una lista vacía.

**Importante:** es una copia superficial. La estructura de la lista es independiente e inmodificable, pero los objetos `Credential` individuales no se clonan.

</details>

### Entendiendo el concepto de bóveda (Vault)

Una **bóveda** es el contenedor lógico que organiza la información necesaria para gestionar de forma segura una colección de credenciales.

La estructura prevista de la bóveda contiene:

- `formatVersion`: identifica la versión del formato de almacenamiento.
- `salt`: salt criptográfico utilizado para derivar la clave maestra.
- `credentials`: colección de registros de credenciales cifradas.

La bóveda nunca debe almacenar la contraseña maestra ni la clave de cifrado derivada.

<details>
<summary>🗄️ Funcionamiento previsto de la bóveda</summary>

1. **Creación:** se genera un salt aleatorio de 16 bytes para la nueva bóveda.
2. **Contraseña maestra:** el usuario proporciona la contraseña que protegerá la bóveda.
3. **Derivación de clave:** `MasterKeyDeriver` deriva una clave AES-256 mediante PBKDF2-HMAC-SHA-256 y el salt de la bóveda.
4. **Cifrado:** `CredentialEncryptor` cifra la información de las credenciales.
5. **Almacenamiento:** la bóveda contiene el salt y los registros de credenciales cifradas.
6. **Desbloqueo:** la aplicación lee el salt existente y vuelve a derivar la clave con la contraseña maestra proporcionada.
7. **Descifrado:** la clave derivada se utiliza para descifrar las credenciales almacenadas.

Al desbloquear una bóveda existente debe reutilizarse el mismo salt. Generar uno nuevo produciría una clave derivada diferente.

</details>

### Modelo de almacenamiento de credenciales cifradas

`EncryptedCredentialData` es un record de Java que representa una credencial cifrada.

<details>
<summary>🔐 Características de EncryptedCredentialData</summary>

- Almacena el UUID original de la credencial.
- Almacena los datos cifrados en un `byte[]`.
- Los datos cifrados incluyen el IV necesario para el descifrado.
- Rechaza identificadores nulos y datos cifrados nulos.
- Crea una copia defensiva del array durante la construcción.
- Devuelve una copia defensiva mediante `encryptedData()`.
- No realiza el cifrado; esa responsabilidad pertenece a `CredentialEncryptor`.

</details>

### Modelo de datos del archivo de bóveda

`VaultFile` representa la estructura completa de la bóveda y está diseñado para ser el modelo raíz de la futura persistencia JSON.

<details>
<summary>🗄️ Características de VaultFile</summary>

- Almacena una versión de formato positiva.
- Almacena un salt criptográfico de 16 bytes.
- Almacena una lista de registros `EncryptedCredentialData`.
- Rechaza salts nulos, longitudes incorrectas, listas nulas y elementos nulos.
- Copia el salt durante la construcción y mediante el accessor `salt()`.
- Utiliza `List.copyOf()` para proteger la colección de credenciales.
- Permite una lista vacía para una bóveda nueva.
- No realiza operaciones JSON ni operaciones de archivos.

</details>

### Modelo de persistencia de credenciales

`CredentialData` es una representación intermedia entre el modelo de dominio `Credential` y el proceso de serialización JSON de Jackson.

Contiene los mismos seis campos que `Credential`: UUID, servicio, usuario, contraseña, notas y fecha de creación.

Sus dos métodos de conversión tienen responsabilidades complementarias:

- `fromCredential()`: copia la información de una credencial de dominio a un objeto `CredentialData`.
- `toCredential()`: reconstruye una credencial de dominio a partir de la representación de persistencia.

La credencial reconstruida utiliza el segundo constructor de `Credential`, conservando su UUID y fecha de creación originales en lugar de generar valores nuevos.

**Nota de seguridad:** `CredentialData` contiene información sensible en texto legible. Está diseñada para un procesamiento temporal en memoria, antes del cifrado o después del descifrado. Nunca debe escribirse directamente en el archivo de la bóveda.

### Persistencia local mediante JSON

Jackson Databind se ha añadido al proyecto para permitir la serialización y deserialización JSON. La implementación completa de persistencia en archivos sigue pendiente.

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

La información de las credenciales —servicio, usuario, contraseña, notas y fecha de creación— se serializará en una representación temporal, se convertirá a bytes y se cifrará antes de almacenarse.

El formato binario cifrado es:

```text
[12-byte IV][Ciphertext + 128-bit Authentication Tag]
```

Base64 permite representar datos binarios en JSON. No proporciona cifrado: la confidencialidad la proporciona AES-256-GCM.

**Estado actual:** los modelos de datos y las operaciones de conversión están implementados, pero todavía no se ha implementado la lectura y escritura de archivos JSON mediante un repositorio persistente.

## 🔒 Seguridad y cifrado

El proyecto implementa dos componentes criptográficos complementarios.

<details>
<summary>🔐 Cifrado AES-256-GCM</summary>

`CredentialEncryptor` utiliza cifrado autenticado para proporcionar confidencialidad y detectar modificaciones no autorizadas.

- AES-256 con una clave de 32 bytes.
- Transformación `AES/GCM/NoPadding`.
- IV aleatorio de 96 bits (12 bytes), generado mediante `SecureRandom`.
- Etiqueta de autenticación de 128 bits.
- Un IV nuevo para cada operación de cifrado.
- Rechaza claves que no sean AES-256.
- Detecta modificaciones en los datos cifrados y claves incorrectas.

Formato de los datos cifrados:

```text
[12-byte IV][Ciphertext + 128-bit Authentication Tag]
```

</details>

<details>
<summary>🔑 Derivación de claves mediante PBKDF2-HMAC-SHA-256</summary>

`MasterKeyDeriver` deriva una clave AES de 256 bits a partir de una contraseña maestra.

- Utiliza `PBKDF2WithHmacSHA256`.
- Utiliza 600.000 iteraciones.
- Genera salts aleatorios de 16 bytes.
- Rechaza contraseñas nulas, vacías o compuestas únicamente por espacios.
- Valida que los salts tengan exactamente 16 bytes.
- Utiliza `PBEKeySpec`, `SecretKeyFactory` y `SecretKeySpec`.
- Limpia la copia interna de la contraseña mantenida por `PBEKeySpec`.
- Sobrescribe el array temporal de bytes de la clave derivada después de crear la clave AES.

**Gestión del salt:** se genera un salt nuevo al crear una bóveda y se reutiliza el salt almacenado al desbloquear esa misma bóveda.

**Nota de configuración:** las 600.000 iteraciones son la configuración actual del proyecto. Todavía no se han evaluado mediante pruebas de rendimiento para establecerlas como configuración definitiva.

**Gestión de datos sensibles:** el llamante sigue siendo responsable de limpiar el `char[]` original de la contraseña maestra cuando ya no sea necesario. Limpiar arrays temporales no garantiza que todas las copias internas hayan sido eliminadas.

</details>

## 🧪 Tests

El proyecto utiliza **JUnit 5** y sigue el patrón **Arrange-Act-Assert (AAA)**:

1. **Arrange:** preparar los datos y objetos necesarios.
2. **Act:** ejecutar el comportamiento que se desea probar.
3. **Assert:** comprobar que el resultado coincide con lo esperado.

<details>
<summary>🧪 CredentialTest y CreateCredentialServiceTest</summary>

- Creación de credenciales válidas y generación automática de metadatos.
- Validación de campos obligatorios y notas opcionales.
- Creación de credenciales e interacción con el repositorio.
- Rechazo de entradas inválidas y repositorios nulos.

</details>

<details>
<summary>🧪 CredentialEncryptorTest</summary>

- Cifrado y descifrado correctos.
- Generación de IV aleatorios.
- Rechazo de entradas nulas y claves inválidas.
- Rechazo de claves AES-128 y AES-192.
- Detección de datos cifrados modificados y claves incorrectas.

</details>

<details>
<summary>🧪 MasterKeyDeriverTest</summary>

- Generación y validación de salts.
- Validación de contraseñas.
- Longitud de clave y derivación determinista.
- Derivación de claves diferentes con salts diferentes.
- Integración con `CredentialEncryptor`.
- Conservación del array original de contraseña del llamante.

</details>

<details>
<summary>🧪 InMemoryCredentialRepositoryTest</summary>

- Comportamiento de un repositorio vacío.
- Almacenamiento de una o varias credenciales.
- Conservación del orden de inserción.
- Rechazo de credenciales nulas.
- Copias inmodificables y estructura independiente de las listas devueltas.

</details>

<details>
<summary>🧪 EncryptedCredentialDataTest y VaultFileTest</summary>

- Validación de identificadores, datos cifrados, versiones de formato y salts.
- Copias defensivas de arrays de bytes mutables.
- Colección de credenciales inmodificable.
- Compatibilidad con una bóveda vacía.

</details>

<details>
<summary>🧪 CredentialDataTest</summary>

Los tests unitarios de los métodos de conversión están pendientes. Comprobarán que los seis campos, incluido el UUID y la fecha de creación originales, se conservan al realizar las conversiones en ambos sentidos.

</details>

### Ejecutar los tests

Ejecutar todos los tests:

```bash
mvn clean test
```

Ejecutar una clase de test concreta:

```bash
mvn -Dtest=CredentialTest test
mvn -Dtest=CredentialEncryptorTest test
mvn -Dtest=MasterKeyDeriverTest test
mvn -Dtest=InMemoryCredentialRepositoryTest test
mvn -Dtest=EncryptedCredentialDataTest test
mvn -Dtest=VaultFileTest test
```

### Compilar el proyecto

```bash
mvn clean compile
```

El proyecto utiliza Java 17.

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
│   │           │   │   └── VaultFile.java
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
│                   │   ├── EncryptedCredentialDataTest.java
│                   │   ├── InMemoryCredentialRepositoryTest.java
│                   │   └── VaultFileTest.java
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
- **JUnit 5:** framework de pruebas unitarias.
- **Java Cryptography Architecture (JCA):** API criptográfica de Java.
- **PBKDF2-HMAC-SHA-256:** derivación de claves a partir de contraseñas.
- **AES-256-GCM:** cifrado autenticado.
- **Git y GitHub:** control de versiones y alojamiento del repositorio.
- **IntelliJ IDEA:** entorno de desarrollo integrado.
- **Flutter y Dart:** interfaz gráfica multiplataforma planificada.

</details>

## 📚 Documentación

El código fuente incluye JavaDoc detallado en inglés, que documenta clases, métodos, parámetros, valores devueltos, excepciones y decisiones relevantes de implementación.

La configuración permite incluir los miembros privados en la documentación generada.

Para generar JavaDoc:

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
- Inyección de dependencias mediante constructores.
- Tests unitarios y parametrizados.
- Programación segura y criptografía aplicada.
- Derivación criptográfica de claves a partir de contraseñas.
- Serialización y deserialización JSON.
- Persistencia de datos y copias defensivas.
- Flujos de trabajo profesionales con Git y GitHub.
- Desarrollo multiplataforma con Flutter y Dart.

</details>

## ⚠️ Aviso de seguridad

Este proyecto tiene fines educativos. No debe utilizarse para almacenar contraseñas reales ni información sensible hasta que se hayan implementado, probado y revisado todas las medidas de seguridad necesarias.

---

**Estado del proyecto:** En desarrollo 🚧
