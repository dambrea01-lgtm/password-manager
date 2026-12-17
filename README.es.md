# 🔐 Password Manager

[🇬🇧 English](./README.md) · [🇪🇸 Español](./README.es.md)

Un gestor de contraseñas multiplataforma actualmente en desarrollo como una **aplicación Java 17**.

La implementación inicial se centra en un núcleo de aplicación seguro y una interfaz de línea de comandos (CLI) completamente interactiva. La CLI permite utilizar la aplicación en inglés y español, seleccionar el idioma inicial, cambiarlo durante la ejecución, crear espacios de contraseñas, autenticarse, gestionar credenciales, generar contraseñas y administrar la contraseña maestra.

El objetivo a largo plazo es evolucionar el proyecto hacia una aplicación de escritorio y móvil con una interfaz gráfica compartida mediante Flutter y Dart.

El proyecto prioriza la gestión segura de credenciales, Clean Architecture, la separación de responsabilidades y un diseño de software mantenible.

> 🚧 **Estado del proyecto: En desarrollo**
>
> Este es un proyecto educativo y no está preparado para su uso en producción.
> No lo utilices para almacenar contraseñas reales ni información sensible.

---

## ✨ Resumen del proyecto

| Área | Estado actual |
|---|---|
| Lenguaje | Java 17 |
| Arquitectura | Clean Architecture |
| Cifrado | AES-256-GCM |
| Derivación de claves | PBKDF2-HMAC-SHA-256 |
| Verificación de contraseñas | Implementada |
| Validación de contraseña maestra | Implementada |
| Servicio de generación de contraseñas maestras | Implementado |
| Generación segura de contraseñas | Implementada |
| Creación del espacio de contraseñas | Implementada |
| Autenticación y desbloqueo del espacio | Implementados |
| Eliminación del espacio de contraseñas | Implementada |
| Gestión de sesiones | Implementada |
| Persistencia del espacio y sus metadatos | Implementada |
| Persistencia cifrada de credenciales | Implementada |
| Servicios de creación, eliminación, búsqueda, recuperación y actualización de credenciales | Implementados |
| Operaciones del repositorio de credenciales | Guardar, recuperar todas, buscar por UUID, actualizar y eliminar |
| Selección del idioma de la consola | Implementada |
| Cambio de idioma durante la ejecución | Implementado |
| Traducciones de la consola | Inglés y español |
| Menú principal de la consola | Implementado |
| Opciones dinámicas del menú | Implementadas |
| Generación de contraseñas desde la consola | Implementada |
| Menú de contraseña maestra | Implementado |
| Creación manual y confirmación de contraseña maestra | Implementadas |
| Generación automática de contraseña maestra | Implementada |
| Mensajes de validación de contraseña maestra | Implementados |
| Flujos de creación y desbloqueo desde la consola | Implementados |
| Eliminación del espacio desde la consola | Implementada |
| Menú privado del espacio de contraseñas | Implementado |
| Listado de credenciales desde la consola | Implementado |
| Visualización individual de contraseñas | Implementada |
| Creación de credenciales desde la consola | Implementada |
| Edición de credenciales desde la consola | Implementada |
| Eliminación de credenciales desde la consola | Implementada |
| Confirmación y cancelación de operaciones | Implementadas |
| Testing | JUnit 5 |
| Interfaz gráfica multiplataforma | Flutter y Dart previstos |

<details>
<summary>✅ Funcionalidades implementadas</summary>

### Arquitectura y dominio

- Proyecto Java 17 configurado con Maven.
- Estructura de paquetes basada en Clean Architecture.
- Modelos de dominio con validación de datos.
- Entidad `Credential` con UUID y fecha de creación.
- Record `VaultMetadata` con copias defensivas.
- `VaultSession` para gestionar los estados bloqueado y desbloqueado.
- Contratos de repositorio y puertos de aplicación.
- Inyección de dependencias mediante constructores.
- Separación entre reglas de dominio, casos de uso, infraestructura y presentación.

### Capa de aplicación

- `VaultService` para la creación, autenticación, desbloqueo y eliminación del espacio de contraseñas.
- `MasterPasswordService` para coordinar la generación y validación de contraseñas maestras.
- Validación de contraseñas maestras mediante un puerto de aplicación.
- Generación de contraseñas maestras mediante un puerto de aplicación.
- Generación segura de salts y verificadores de contraseña.
- Persistencia de los metadatos de seguridad del espacio.
- Creación coordinada del espacio y sus metadatos.
- Eliminación compensatoria de los metadatos si falla la creación del espacio.
- Autenticación mediante los metadatos almacenados.
- Derivación de la clave maestra únicamente después de verificar correctamente la contraseña.
- Creación de `VaultSession` tras una autenticación satisfactoria.
- Bloqueo de sesiones después de su utilización.
- Operaciones de eliminación del espacio y sus metadatos.
- Autenticación antes de eliminar el espacio.
- `CreateCredentialService` para crear credenciales.
- `DeleteCredentialService` para eliminar credenciales.
- `FindCredentialByIdService` para recuperar credenciales por UUID.
- `FindAllCredentialsService` para recuperar todas las credenciales almacenadas.
- `UpdateCredentialService` para actualizar credenciales existentes conservando su UUID y fecha de creación original.
- Propagación de excepciones del repositorio por parte de los servicios de aplicación de credenciales.
- Conversión de errores de almacenamiento en excepciones de aplicación no comprobadas cuando corresponde.

### Seguridad

- Cifrado autenticado AES-256-GCM.
- Vectores de inicialización aleatorios de 12 bytes.
- Derivación de claves maestras mediante PBKDF2-HMAC-SHA-256.
- Claves de cifrado derivadas de 256 bits.
- Generación criptográficamente segura de salts de 16 bytes.
- Generación y verificación independientes del verificador de contraseña.
- 600.000 iteraciones de PBKDF2 y salida del verificador de 256 bits.
- Etiqueta específica de separación de dominios para la verificación de contraseñas.
- Comparación mediante `MessageDigest.isEqual()`.
- Generación segura de contraseñas utilizando `SecureRandom`.
- Categorías configurables de letras mayúsculas, minúsculas, dígitos y símbolos.
- Garantía de al menos un carácter de cada categoría seleccionada.
- Validación de contraseña maestra con requisitos de longitud mínima y categorías de caracteres.
- Autenticación antes del desbloqueo del espacio.
- Autenticación antes de eliminar el espacio.
- Copias defensivas y limpieza de arrays temporales sensibles siempre que es posible.

### Persistencia

- Serialización y deserialización JSON mediante Jackson.
- `CredentialData` para transferir información de credenciales entre las representaciones de dominio y persistencia.
- `EncryptedCredentialData` para almacenar entradas de credenciales cifradas.
- `VaultFile` para representar la estructura persistida del espacio.
- `VaultFileStorage` para las operaciones sobre el archivo del espacio.
- `VaultMetadataFileStorage` para las operaciones sobre los metadatos de seguridad.
- `InMemoryCredentialRepository`.
- `EncryptedCredentialRepository`.
- Creación, recuperación, búsqueda por UUID, actualización y eliminación de credenciales.
- Comprobación de existencia, creación, carga y eliminación de archivos.
- Creación de directorios padre inexistentes.
- Escritura y limpieza de archivos temporales.
- Intentos de reemplazo atómico cuando el sistema de archivos lo permite.
- Alternativa de reemplazo normal cuando no están disponibles los movimientos atómicos.
- Operaciones de eliminación de los archivos del espacio y sus metadatos.

### Presentación mediante consola

- Enumeración `Language` para definir los idiomas disponibles.
- Selección inicial del idioma mediante `LanguageSelector`.
- `MessageProvider` para centralizar las traducciones al inglés y español.
- `ConsoleMenu` para mostrar el menú principal traducido.
- Cambio de idioma durante la ejecución.
- Opciones dinámicas del menú principal según la existencia del espacio.
- Opción de creación cuando no existe un espacio.
- Opciones de apertura y eliminación cuando existe un espacio.
- `PasswordGeneratorConsole` para la generación interactiva de contraseñas.
- `MasterPasswordMenu` para elegir entre generación automática y creación manual.
- `MasterPasswordConsole` para los flujos de creación y generación de contraseñas maestras.
- Confirmación de contraseñas maestras introducidas manualmente.
- Visualización de requisitos y mensajes de validación de contraseña maestra.
- Validación de la longitud y las categorías de caracteres de las contraseñas.
- Integración de los flujos de generación de contraseñas y contraseña maestra en `Main`.
- Flujos de creación y desbloqueo del espacio desde la consola.
- Autenticación antes de acceder al espacio privado de contraseñas.
- Menú privado del espacio de contraseñas.
- Listado de credenciales guardadas sin mostrar sus contraseñas.
- Visualización individual de contraseñas.
- Creación de credenciales desde la consola.
- Edición de credenciales desde la consola.
- Eliminación de credenciales con confirmación explícita.
- Cancelación de operaciones cuando está disponible.
- Eliminación del espacio con confirmación explícita y autenticación mediante contraseña maestra.
- Mensajes de confirmación en inglés y español.
- Validación de entradas y gestión de opciones de menú no válidas.
- Uso compartido de una instancia de `Scanner` entre los componentes de consola.
- Limpieza del array de caracteres de la contraseña maestra después de utilizarlo en el flujo actual del menú principal.
- Paquete de presentación separado de las capas de aplicación y dominio.

</details>

<details>
<summary>🔒 Diseño de seguridad</summary>

### Derivación de la clave maestra

`MasterKeyDeriver` deriva una clave de cifrado de 256 bits a partir de la contraseña maestra mediante PBKDF2-HMAC-SHA-256.

Parámetros actuales:

- 600.000 iteraciones.
- Salt aleatorio de 16 bytes.
- Clave derivada de 256 bits.

El salt se genera al crear el espacio de contraseñas y se almacena en sus metadatos. El mismo salt debe reutilizarse al derivar la clave durante futuros desbloqueos.

El proceso de derivación utiliza las API criptográficas estándar de Java.

### Verificación de contraseña

`PasswordVerifier` genera y verifica un valor independiente para comprobar la contraseña.

Utiliza:

- PBKDF2-HMAC-SHA-256.
- 600.000 iteraciones.
- Salida de 256 bits.
- Una etiqueta específica de separación de dominios para la autenticación.

La derivación independiente distingue la verificación de la contraseña de la derivación de la clave maestra.

Durante el desbloqueo del espacio, el verificador almacenado se comprueba antes de derivar la clave maestra de cifrado.

El verificador se almacena en los metadatos del espacio. La contraseña maestra original no se persiste.

### Validación de contraseña maestra

`MasterPasswordValidator` valida las contraseñas maestras introducidas manualmente.

Sus requisitos actuales son:

- Al menos 16 caracteres.
- Al menos una letra ASCII mayúscula.
- Al menos una letra ASCII minúscula.
- Al menos un dígito.
- Al menos un símbolo.
- Sin espacios en blanco al principio ni al final.

Se permiten espacios en blanco internos.

La consola muestra los requisitos y proporciona información cuando una contraseña introducida manualmente no los cumple. La creación manual también requiere una confirmación.

### Generación de contraseña maestra

`MasterPasswordService` proporciona una interfaz a nivel de aplicación para la generación y validación de contraseñas maestras.

Delega la generación en `MasterPasswordGenerator` y la validación en `MasterPasswordValidation`, manteniendo los flujos de aplicación independientes de las implementaciones de infraestructura.

La consola permite generar automáticamente una contraseña maestra o crearla manualmente.

### Generación segura de contraseñas

`PasswordGenerator` genera contraseñas aleatorias utilizando `SecureRandom` de Java.

Implementa el puerto de aplicación `MasterPasswordGenerator`.

Características actuales:

- Longitud mínima de contraseña de 16 caracteres.
- Letras mayúsculas, minúsculas, dígitos y símbolos configurables.
- Al menos un carácter de cada categoría seleccionada.
- Orden aleatorio de los caracteres.

La consola permite acceder al generador de contraseñas desde el menú principal.

### Cifrado de credenciales

`CredentialEncryptor` utiliza AES-256-GCM para proporcionar confidencialidad y protección de integridad.

Cada operación de cifrado utiliza un vector de inicialización (IV) único de 12 bytes.

La representación cifrada de las credenciales se almacena en el archivo del espacio en lugar de guardar directamente la información de las credenciales en texto plano.

### Autenticación y desbloqueo del espacio

El flujo de desbloqueo comprueba la contraseña antes de derivar la clave maestra de cifrado.

El proceso general es:

1. Validar la contraseña maestra proporcionada.
2. Comprobar que existen el espacio y sus metadatos.
3. Cargar los metadatos de seguridad almacenados.
4. Verificar la contraseña proporcionada frente al verificador almacenado.
5. Derivar la clave maestra de cifrado.
6. Crear una `VaultSession` desbloqueada.

Si la autenticación falla, el espacio no se desbloquea.

### Eliminación del espacio

El proceso de eliminación del espacio requiere autenticación mediante la contraseña maestra.

La aplicación autentica al usuario antes de eliminar los datos del espacio y sus metadatos de seguridad.

La consola también requiere una confirmación explícita antes de continuar con la eliminación.

Los datos del espacio y sus metadatos son archivos independientes. Su eliminación no constituye una transacción atómica del sistema de archivos. Un fallo durante la secuencia de eliminación puede dejar un estado incompleto que requiera mecanismos adicionales de recuperación.

### Gestión de datos sensibles

El proyecto aplica prácticas defensivas como:

- Utilización de `char[]` para introducir contraseñas maestras cuando corresponde.
- Limpieza de arrays temporales siempre que es posible.
- Uso de copias defensivas para arrays de bytes mutables.
- Evitar la persistencia directa de credenciales en texto plano.
- Mantener separadas las responsabilidades de cifrado y autenticación.
- Bloquear las sesiones del espacio después de su utilización.

Estas prácticas reducen la exposición innecesaria, pero no pueden garantizar la eliminación completa de los datos sensibles de la memoria de Java.

</details>

<details>
<summary>🏗️ Arquitectura</summary>

El proyecto sigue **Clean Architecture**, separando las reglas de negocio de la coordinación de la aplicación, las implementaciones técnicas y la interacción con el usuario.

| Capa | Responsabilidad |
|---|---|
| Domain | Modelos de negocio, validación y contratos de repositorio. |
| Application | Servicios de aplicación, casos de uso y puertos. |
| Infrastructure | Criptografía, serialización JSON y persistencia en archivos. |
| Presentation | Interacción con el usuario e integración de interfaces. |

### Capa de dominio

La capa de dominio contiene los modelos de negocio principales y los contratos de repositorio.

Sus responsabilidades incluyen:

- Representar credenciales.
- Representar los metadatos de seguridad del espacio.
- Validar los datos del dominio.
- Definir el contrato del repositorio de credenciales.

La capa de dominio no depende de implementaciones de infraestructura ni de componentes de consola.

### Capa de aplicación

La capa de aplicación coordina los casos de uso mediante servicios y puertos.

Contiene:

- Creación y autenticación del espacio.
- Desbloqueo y eliminación del espacio.
- Gestión de sesiones.
- Creación y eliminación de credenciales.
- Recuperación de credenciales.
- Búsqueda de credenciales por UUID.
- Actualización de credenciales.
- Flujos de generación y validación de contraseñas maestras.

Los servicios de aplicación dependen de abstracciones y no de clases concretas de infraestructura.

### Capa de infraestructura

La capa de infraestructura proporciona las implementaciones técnicas.

Sus responsabilidades incluyen:

- Operaciones criptográficas.
- Derivación de claves maestras.
- Verificación de contraseñas.
- Generación de contraseñas.
- Cifrado y descifrado de credenciales.
- Serialización JSON.
- Persistencia de archivos del espacio.
- Persistencia de archivos de metadatos.
- Operaciones del repositorio de credenciales cifradas.

### Capa de presentación

La capa de presentación contiene la interfaz de línea de comandos.

Sus responsabilidades incluyen:

- Selección inicial del idioma.
- Cambio de idioma durante la ejecución.
- Visualización de menús traducidos.
- Recogida y validación de entradas del usuario.
- Coordinación de los flujos de consola.
- Visualización de información de credenciales.
- Gestión de confirmaciones y cancelaciones de operaciones.

### Puertos y adaptadores

Los puertos de aplicación definen las operaciones que necesita la aplicación sin exponer detalles de implementación.

Los adaptadores de infraestructura implementan esos contratos.

| Puerto | Adaptador | Responsabilidad |
|---|---|---|
| `VaultStorage` | `VaultFileStorage` | Operaciones sobre el archivo del espacio. |
| `SaltGenerator` | `MasterKeyDeriver` | Generación segura de salts. |
| `MasterKeyDerivation` | `MasterKeyDeriver` | Derivación de la clave maestra. |
| `PasswordVerifierGenerator` | `PasswordVerifier` | Generación del verificador de contraseña. |
| `PasswordVerification` | `PasswordVerifier` | Verificación de contraseña. |
| `VaultMetadataStorage` | `VaultMetadataFileStorage` | Persistencia de metadatos de seguridad. |
| `MasterPasswordGenerator` | `PasswordGenerator` | Generación segura de contraseñas maestras. |
| `MasterPasswordValidation` | `MasterPasswordValidator` | Validación de contraseñas maestras. |

`MasterPasswordService` coordina las operaciones relacionadas con las contraseñas maestras mediante puertos de aplicación, sin depender directamente de clases de infraestructura.

La capa de presentación contiene los componentes de consola responsables de la selección de idioma, los mensajes traducidos, la navegación por menús, la generación de contraseñas y los flujos de contraseña maestra.

`MessageProvider` centraliza las traducciones que se muestran al usuario, mientras que `LanguageSelector` gestiona la selección del idioma.

La aplicación principal coordina los flujos de consola y los conecta con los servicios de aplicación.

Esta separación permite probar los servicios de aplicación mediante implementaciones simuladas y mantiene las reglas de negocio independientes del sistema de archivos y de las implementaciones criptográficas.

</details>

<details>
<summary>💾 Almacenamiento de datos</summary>

### Archivo del espacio

`VaultFile` representa el espacio de contraseñas persistido y contiene:

- Versión del formato.
- Salt para la derivación de la clave maestra.
- Entradas de credenciales cifradas.

Los datos binarios se representan en JSON mediante codificación Base64.

El archivo del espacio almacena información de credenciales cifrada.

### Metadatos del espacio

`VaultMetadata` almacena:

- Un salt de 16 bytes.
- Un valor de verificación de contraseña de 32 bytes.

El archivo de metadatos no almacena la contraseña maestra original ni la clave de cifrado derivada.

El salt se utiliza durante la derivación de la clave maestra y la generación del verificador de contraseña.

### Persistencia de credenciales

`EncryptedCredentialRepository` coordina la conversión de credenciales, la serialización, el cifrado y la persistencia del espacio.

La información de las credenciales se convierte en una representación de persistencia, se serializa a JSON, se cifra y se almacena como una entrada cifrada.

El repositorio permite:

- Guardar nuevas credenciales.
- Actualizar credenciales existentes mediante su UUID.
- Recuperar todas las credenciales.
- Buscar una credencial por UUID.
- Eliminar credenciales mediante su UUID.

Los datos de credenciales en texto plano no deben escribirse directamente en el archivo del espacio.

### Implementaciones del repositorio de credenciales

`InMemoryCredentialRepository` proporciona una implementación en memoria del contrato del repositorio de credenciales.

`EncryptedCredentialRepository` proporciona la implementación persistente cifrada.

Ambas implementaciones exponen las operaciones de repositorio que necesita la capa de aplicación.

### Operaciones con archivos

Los adaptadores del sistema de archivos permiten crear, cargar, guardar y eliminar archivos.

El guardado utiliza archivos temporales e intenta realizar un reemplazo atómico cuando el sistema de archivos lo permite.

Cuando los movimientos atómicos no están disponibles, se utiliza un reemplazo normal como alternativa.

Esto reduce el riesgo de archivos escritos parcialmente, pero la alternativa no ofrece la misma garantía de atomicidad.

La eliminación del espacio y de sus metadatos son operaciones independientes y no se garantiza que sean atómicas en conjunto.

</details>

<details>
<summary>🖥️ Aplicación de consola</summary>

La interfaz de línea de comandos proporciona una forma interactiva de utilizar el gestor de contraseñas sin necesitar una interfaz gráfica.

### Selección de idioma

La aplicación admite:

- Inglés.
- Español.

El usuario selecciona el idioma inicial al iniciar la aplicación.

El idioma también puede cambiarse durante la ejecución desde el menú principal.

`MessageProvider` centraliza los mensajes traducidos utilizados por los componentes de consola.

### Menú principal

El menú principal muestra diferentes opciones según existan o no archivos del espacio de contraseñas.

Cuando no existe ningún espacio, el menú proporciona la opción de crear uno.

Cuando ya existe un espacio, el menú ofrece opciones para abrirlo o eliminarlo.

La generación de contraseñas, el cambio de idioma y la salida de la aplicación permanecen disponibles.

### Creación del espacio

El flujo de creación del espacio:

1. Solicita una contraseña maestra.
2. Permite generarla automáticamente o crearla manualmente.
3. Valida las contraseñas introducidas manualmente.
4. Requiere confirmación para la creación manual.
5. Crea el espacio y sus metadatos de seguridad mediante el servicio de aplicación.

La aplicación impide crear un nuevo espacio cuando ya existen datos del espacio o metadatos.

### Desbloqueo del espacio

El flujo de apertura del espacio solicita la contraseña maestra.

La aplicación verifica la contraseña frente a los metadatos almacenados antes de derivar la clave de cifrado.

Después de una autenticación satisfactoria, el usuario puede acceder al menú privado del espacio de contraseñas.

### Menú privado del espacio de contraseñas

El menú privado proporciona acceso a las credenciales guardadas.

Sus operaciones actuales incluyen:

- Listar las credenciales guardadas.
- Visualizar la contraseña de una credencial individual.
- Crear una credencial.
- Editar una credencial existente.
- Eliminar una credencial.
- Volver al menú principal.

La operación de listado oculta las contraseñas de las credenciales de forma predeterminada.

La visualización individual de contraseñas es una operación independiente, por lo que las contraseñas no se muestran automáticamente al listar las credenciales.

### Creación de credenciales

La consola permite introducir la información de una credencial y guardarla mediante la capa de aplicación.

El repositorio cifrado se encarga de la persistencia y el cifrado.

### Edición de credenciales

La consola permite seleccionar una credencial existente y actualizar su información.

El servicio de aplicación conserva el UUID y la fecha de creación original de la credencial al actualizarla.

El flujo permite cancelar la operación sin aplicar cambios no deseados.

### Eliminación de credenciales

La consola permite seleccionar una credencial guardada para eliminarla.

La operación requiere una confirmación explícita.

La interfaz admite confirmación y cancelación tanto en inglés como en español.

### Eliminación del espacio

El menú principal proporciona un flujo de eliminación cuando existe un espacio de contraseñas.

La operación requiere:

- Confirmación explícita.
- Autenticación mediante la contraseña maestra.

A continuación, la aplicación coordina la eliminación del espacio y de sus metadatos de seguridad.

### Validación de entradas

La consola valida las entradas del usuario para las opciones de menú y las operaciones disponibles.

Las entradas numéricas no válidas y las opciones de menú inexistentes se gestionan sin considerarlas selecciones válidas.

Los mensajes de confirmación admiten las respuestas correspondientes al idioma seleccionado.

</details>

<details>
<summary>🧪 Testing</summary>

El proyecto utiliza **JUnit 5** para realizar pruebas unitarias y validaciones de componentes.

Los tests siguen el patrón **Arrange – Act – Assert (AAA)**:

1. **Arrange:** Preparar las dependencias y los datos de prueba.
2. **Act:** Ejecutar la operación.
3. **Assert:** Verificar el resultado o la excepción esperados.

### Cobertura de los tests

La suite de tests cubre los principales componentes de dominio, aplicación, seguridad, persistencia y presentación, incluyendo:

#### Dominio

- Validación de modelos de dominio.
- Creación de credenciales y validación de datos.
- Validación de metadatos del espacio.
- Copias defensivas de arrays mutables.

#### Servicios de aplicación

- Creación del espacio.
- Desbloqueo y autenticación.
- Eliminación del espacio.
- Gestión de errores a nivel de aplicación.
- Escenarios de rollback.
- Servicios de generación y validación de contraseñas maestras.
- Creación de credenciales.
- Eliminación de credenciales.
- Búsqueda de credenciales por UUID.
- Recuperación de todas las credenciales.
- Actualización de credenciales.
- Conservación de la identidad y la fecha de creación de las credenciales.
- Bloqueo y desbloqueo de sesiones.

#### Seguridad

- Derivación de claves maestras.
- Generación de salts.
- Generación de verificadores de contraseña.
- Verificación de contraseñas.
- Separación de dominios para la verificación de contraseñas.
- Validación de contraseñas maestras.
- Generación segura de contraseñas.
- Limpieza de arrays sensibles temporales.
- Cifrado y descifrado AES-GCM.

#### Persistencia

- Serialización y deserialización JSON.
- Operaciones sobre archivos del espacio.
- Operaciones sobre archivos de metadatos.
- Creación y carga de archivos.
- Eliminación de archivos.
- Gestión de archivos temporales.
- Persistencia cifrada de credenciales.
- Recuperación de credenciales y operaciones del repositorio.
- Actualización y eliminación de credenciales.

#### Presentación mediante consola

- Selección del idioma de la consola.
- Recuperación de mensajes en inglés y español.
- Cambio de idioma durante la ejecución.
- Presentación del menú principal.
- Opciones dinámicas del menú.
- Flujos de generación de contraseñas desde la consola.
- Validación de entradas del generador de contraseñas.
- Navegación por el menú de contraseña maestra.
- Flujos de contraseña maestra desde la consola.
- Confirmación manual de contraseñas maestras.
- Mensajes de validación de contraseña maestra.
- Gestión de entradas no válidas en los menús.

#### Flujos de la aplicación principal

`MainTest` cubre los flujos integrados de la consola, incluyendo:

- Navegación por el menú principal.
- Opciones de menú en inglés y español.
- Selecciones de menú no válidas.
- Cambios de idioma durante la ejecución.
- Navegación y cancelación del menú de contraseña maestra.
- Flujos de creación y apertura del espacio.
- Listado de credenciales guardadas sin revelar sus contraseñas.
- Visualización de la contraseña de una credencial individual.
- Edición de credenciales guardadas.
- Conservación de los datos existentes cuando se cancela una edición.
- Eliminación de credenciales con confirmación.
- Cancelación de la eliminación de credenciales.
- Entradas numéricas no válidas.
- Confirmación de eliminación del espacio.
- Autenticación mediante contraseña maestra durante la eliminación.
- Eliminación satisfactoria del espacio.

Los tests del sistema de archivos utilizan directorios temporales para evitar modificar datos reales del usuario.

Los tests de consola utilizan flujos de entrada y salida controlados y datos ficticios de credenciales.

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

Ejecutar los tests de consola:

```bash
mvn -Dtest=MessageProviderTest,LanguageSelectorTest,ConsoleMenuTest,PasswordGeneratorConsoleTest,MasterPasswordMenuTest,MasterPasswordConsoleTest,MainTest test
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

Flutter y Dart están previstos para desarrollar una interfaz gráfica compartida entre plataformas de escritorio y móviles.

La integración entre el núcleo de la aplicación Java y Flutter sigue siendo una decisión arquitectónica futura.

Los principios principales son:

- Mantener las reglas de negocio independientes de las API del sistema operativo.
- Mantener el dominio independiente de Flutter y Dart.
- Aislar el almacenamiento y los servicios específicos de cada plataforma.
- Mantener la lógica de negocio y criptográfica fuera de la interfaz gráfica.
- Reutilizar los servicios de aplicación siempre que sea posible.
- Evitar duplicar lógica de negocio sensible a la seguridad en interfaces específicas de cada plataforma.

</details>

---

## 🛠️ Tecnologías

| Tecnología | Versión | Propósito |
|---|---|---|
| Java | 17 | Lenguaje de programación principal |
| Maven | 3.8.6 | Construcción y gestión de dependencias |
| JUnit | 5.10.2 | Testing |
| Jackson Databind | 2.20.1 | Procesamiento JSON |
| Jackson JSR-310 | 2.20.1 | Compatibilidad con fechas y horas de Java |
| IntelliJ IDEA | — | Entorno de desarrollo |
| Git | — | Control de versiones |
| GitHub | — | Alojamiento del repositorio |

Las operaciones criptográficas utilizan las API de seguridad estándar de Java.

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
│   │               ├── Main.java
│   │               │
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
│   │               │   │   ├── MasterPasswordGenerator.java
│   │               │   │   ├── MasterPasswordValidation.java
│   │               │   │   ├── PasswordVerification.java
│   │               │   │   ├── PasswordVerifierGenerator.java
│   │               │   │   ├── SaltGenerator.java
│   │               │   │   ├── VaultMetadataStorage.java
│   │               │   │   └── VaultStorage.java
│   │               │   └── service/
│   │               │       ├── CreateCredentialService.java
│   │               │       ├── DeleteCredentialService.java
│   │               │       ├── FindAllCredentialsService.java
│   │               │       ├── FindCredentialByIdService.java
│   │               │       ├── MasterPasswordService.java
│   │               │       ├── UpdateCredentialService.java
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
│   │               │       ├── MasterPasswordValidator.java
│   │               │       ├── PasswordGenerator.java
│   │               │       └── PasswordVerifier.java
│   │               │
│   │               └── presentation/
│   │                   └── console/
│   │                       ├── ConsoleMenu.java
│   │                       ├── CredentialMenu.java
│   │                       ├── Language.java
│   │                       ├── LanguageSelector.java
│   │                       ├── ManualMasterPasswordConsole.java
│   │                       ├── MasterPasswordConsole.java
│   │                       ├── MasterPasswordMenu.java
│   │                       ├── MessageProvider.java
│   │                       ├── PasswordSpaceMenu.java
│   │                       └── PasswordGeneratorConsole.java
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── passwordmanager/
│                   ├── MainTest.java
│                   ├── presentation/
│                   │   └── console/
│                   │       ├── ConsoleMenuTest.java
│                   │       ├── CredentialConsoleTest.java
│                   │       ├── LanguageSelectorTest.java
│                   │       ├── MasterPasswordConsoleTest.java
│                   │       ├── MasterPasswordMenuTest.java
│                   │       ├── MessageProviderTest.java
│                   │       ├── PasswordSpaceMenuTest.java
│                   │       └── PasswordGeneratorConsoleTest.java
│                   ├── domain/
│                   │   └── model/
│                   │       ├── CredentialTest.java
│                   │       └── VaultMetadataTest.java
│                   ├── application/
│                   │   └── service/
│                   │       ├── CreateCredentialServiceTest.java
│                   │       ├── DeleteCredentialServiceTest.java
│                   │       ├── FindAllCredentialsServiceTest.java
│                   │       ├── FindCredentialByIdServiceTest.java
│                   │       ├── MasterPasswordServiceTest.java
│                   │       ├── UpdateCredentialServiceTest.java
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
│                           ├── MasterPasswordValidatorTest.java
│                           ├── PasswordGeneratorTest.java
│                           └── PasswordVerifierTest.java
│
├── pom.xml
├── README.md
└── README.es.md
```

</details>

**Nota:** Este árbol refleja la estructura del proyecto identificada durante el desarrollo. Debe comprobarse con el repositorio actual si se han producido cambios en los archivos o paquetes.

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

### Ejecutar la aplicación de consola

La aplicación puede iniciarse mediante Maven:

```bash
mvn exec:java -Dexec.mainClass="com.passwordmanager.Main"
```

La consola admite inglés y español, incluyendo la selección inicial del idioma y el cambio durante la ejecución.

El menú principal proporciona acceso a:

- Crear un espacio de contraseñas cuando todavía no existe.
- Abrir un espacio existente.
- Eliminar un espacio existente.
- Generar contraseñas.
- Cambiar el idioma de la consola.
- Salir de la aplicación.

Al crear un espacio, el usuario puede generar automáticamente una contraseña maestra o introducirla manualmente.

La creación manual requiere confirmación y validación de la contraseña maestra.

Al abrir un espacio, la aplicación autentica la contraseña maestra antes de derivar la clave de cifrado y crear una sesión desbloqueada.

Después de desbloquear el espacio, el menú privado permite acceder a las credenciales guardadas.

El menú privado permite listar credenciales, visualizar contraseñas individuales, crear credenciales, editar entradas existentes y eliminar credenciales.

Las contraseñas de las credenciales permanecen ocultas en el listado estándar y deben solicitarse individualmente.

La eliminación de credenciales y del espacio requiere una confirmación explícita.

La eliminación del espacio también requiere autenticación mediante la contraseña maestra.

---

## 🗺️ Hoja de ruta

El proyecto se desarrolla de forma incremental, siguiendo un enfoque que prioriza la seguridad.

<details>
<summary>✅ Trabajo completado</summary>

### Fundamentos del proyecto

- [x] Configurar Java y Maven.
- [x] Establecer la estructura de paquetes de Clean Architecture.
- [x] Implementar los modelos de dominio y los contratos de repositorio.
- [x] Definir los puertos y servicios de aplicación.
- [x] Configurar la gestión de dependencias.

### Seguridad y criptografía

- [x] Implementar cifrado autenticado AES-256-GCM.
- [x] Implementar derivación de claves maestras mediante PBKDF2-HMAC-SHA-256.
- [x] Implementar generación segura de salts.
- [x] Implementar generación y verificación de verificadores de contraseña.
- [x] Introducir separación de dominios para la verificación de contraseñas.
- [x] Implementar validación de contraseñas maestras.
- [x] Implementar el servicio de generación de contraseñas maestras.
- [x] Implementar generación segura de contraseñas mediante `SecureRandom`.
- [x] Definir puertos de aplicación para generación y validación de contraseñas maestras.
- [x] Implementar cifrado y descifrado de credenciales.
- [x] Implementar limpieza de arrays sensibles cuando es posible.

### Gestión del espacio y las sesiones

- [x] Implementar almacenamiento de archivos del espacio y sus metadatos.
- [x] Implementar serialización JSON mediante Jackson.
- [x] Implementar creación del espacio y persistencia de metadatos criptográficos.
- [x] Implementar rollback compensatorio cuando falla la creación del espacio.
- [x] Implementar autenticación de la contraseña maestra frente a los metadatos almacenados.
- [x] Implementar desbloqueo del espacio y creación de sesiones tras la autenticación.
- [x] Implementar bloqueo del espacio y gestión de sesiones.
- [x] Impedir la creación del espacio cuando ya existen datos o metadatos.
- [x] Implementar operaciones de eliminación del espacio y sus metadatos.
- [x] Requerir autenticación antes de eliminar el espacio.

### Gestión de credenciales

- [x] Implementar persistencia cifrada de credenciales.
- [x] Implementar operaciones de guardado del repositorio de credenciales.
- [x] Implementar recuperación de credenciales.
- [x] Implementar búsqueda de credenciales por UUID.
- [x] Implementar operaciones de eliminación de credenciales.
- [x] Implementar el servicio de creación de credenciales.
- [x] Implementar el servicio de eliminación de credenciales.
- [x] Implementar el servicio de búsqueda de credenciales por UUID.
- [x] Implementar el servicio de recuperación de todas las credenciales.
- [x] Implementar el servicio de actualización de credenciales.
- [x] Conservar el UUID y la fecha de creación original al actualizar credenciales.

### Fundamentos de la consola

- [x] Crear el paquete de presentación de consola.
- [x] Implementar la enumeración `Language`.
- [x] Implementar traducciones centralizadas al inglés y español.
- [x] Implementar el selector inicial de idioma de la consola.
- [x] Implementar el menú principal traducido.
- [x] Implementar cambio de idioma durante la ejecución.
- [x] Implementar opciones dinámicas del menú principal según la existencia del espacio.

### Generación de contraseñas y flujos de contraseña maestra

- [x] Implementar el generador de contraseñas de consola.
- [x] Integrar la generación de contraseñas en `Main`.
- [x] Implementar el menú de contraseña maestra.
- [x] Implementar generación automática de contraseñas maestras desde la consola.
- [x] Implementar creación manual y confirmación de contraseñas maestras.
- [x] Mostrar los requisitos de contraseña maestra en la consola.
- [x] Implementar mensajes detallados de validación de contraseña maestra.
- [x] Integrar los flujos de contraseña maestra en `Main`.

### Flujos del espacio desde la consola

- [x] Implementar creación del espacio desde la consola.
- [x] Implementar apertura y desbloqueo del espacio desde la consola.
- [x] Autenticar la contraseña maestra antes de acceder al espacio privado.
- [x] Implementar eliminación del espacio desde la consola.
- [x] Requerir confirmación explícita antes de eliminar el espacio.
- [x] Requerir autenticación mediante contraseña maestra antes de eliminar el espacio.

### Flujos de credenciales desde la consola

- [x] Implementar el menú privado del espacio de contraseñas.
- [x] Implementar listado de credenciales guardadas.
- [x] Ocultar las contraseñas de las credenciales en el listado estándar.
- [x] Implementar visualización individual de contraseñas.
- [x] Implementar creación de credenciales desde la consola.
- [x] Implementar edición de credenciales desde la consola.
- [x] Conservar los datos existentes cuando se cancela una edición.
- [x] Implementar eliminación de credenciales desde la consola.
- [x] Requerir confirmación explícita antes de eliminar credenciales.
- [x] Permitir volver desde el menú privado al menú principal.

### Testing

- [x] Añadir tests unitarios para los modelos de dominio.
- [x] Añadir tests unitarios para los servicios de aplicación.
- [x] Añadir tests unitarios para los componentes de seguridad.
- [x] Añadir tests unitarios para los componentes de persistencia.
- [x] Añadir tests unitarios para los componentes de consola.
- [x] Añadir tests para los flujos de menús en inglés y español.
- [x] Añadir tests para entradas no válidas en la consola.
- [x] Añadir tests para los flujos de creación, desbloqueo y eliminación del espacio.
- [x] Añadir tests para el listado de credenciales y la visualización individual de contraseñas.
- [x] Añadir tests para los flujos de creación, edición y eliminación de credenciales.
- [x] Añadir tests para escenarios de confirmación y cancelación.
- [x] Añadir tests integrados de consola mediante `MainTest`.

</details>

<details>
<summary>🚧 Trabajo actual y planificado</summary>

### Mejoras de la aplicación

- [ ] Revisar la gestión de errores y los escenarios de recuperación a nivel de aplicación.
- [ ] Mejorar la gestión de eliminaciones incompletas del espacio y sus metadatos.
- [ ] Revisar el comportamiento de cancelación y validación de entradas en todos los flujos de consola.
- [ ] Mejorar los mensajes de error mostrados al usuario.
- [ ] Revisar el ciclo de vida de las sesiones y el comportamiento de bloqueo.

### Refuerzo de seguridad

- [ ] Realizar una auditoría de seguridad independiente.
- [ ] Revisar el ciclo de vida de los datos sensibles.
- [ ] Revisar la configuración e implementación criptográfica.
- [ ] Evaluar las limitaciones de la gestión segura de memoria en Java.
- [ ] Evaluar mecanismos de copia de seguridad y recuperación.
- [ ] Documentar las hipótesis y limitaciones de seguridad.

### Testing y calidad

- [ ] Ampliar las pruebas de integración.
- [ ] Añadir más cobertura de escenarios de fallo.
- [ ] Revisar casos límite en las operaciones del sistema de archivos.
- [ ] Mejorar la documentación de los tests.
- [ ] Mantener la validación automatizada de compilación y tests.

### Desarrollo multiplataforma

- [ ] Evaluar la integración entre Java y Flutter.
- [ ] Diseñar la interfaz compartida para escritorio y dispositivos móviles.
- [ ] Evaluar el almacenamiento seguro específico de cada plataforma.
- [ ] Implementar soporte para plataformas de escritorio y móviles.
- [ ] Validar el comportamiento de la aplicación en los sistemas operativos objetivo.

### Preparación de versiones

- [ ] Revisar la documentación del proyecto.
- [ ] Definir un proceso de publicación orientado a producción.
- [ ] Preparar los procesos de instalación y distribución.
- [ ] Revisar la licencia.
- [ ] Completar una evaluación de seguridad independiente antes de considerar su uso en producción.

</details>

---

## ⚠️ Aviso legal y de seguridad

Este es un proyecto educativo en desarrollo activo.

**No es un gestor de contraseñas preparado para producción.**

No lo utilices para almacenar contraseñas reales, información financiera ni otros datos sensibles.

Aunque el proyecto incluye cifrado, verificación de contraseñas, autenticación mediante contraseña maestra y persistencia cifrada de credenciales, estas funcionalidades no constituyen una certificación de seguridad independiente.

El flujo de autenticación, los mecanismos de seguridad, la recuperación ante errores y las integraciones con plataformas requieren más desarrollo, pruebas y una auditoría de seguridad independiente.

---

## 📄 Licencia

La licencia del proyecto todavía no ha sido definida.

Hasta que se añada una licencia al repositorio, todos los derechos permanecen en manos del titular de los derechos de autor. No debe suponerse que existen permisos de redistribución, modificación o uso comercial.