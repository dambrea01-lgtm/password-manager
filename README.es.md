# 🔐 Password Manager

Un gestor de contraseñas local desarrollado en Java como proyecto personal de aprendizaje.

El objetivo principal es construir una aplicación segura, mantenible y extensible mientras mejoro mis conocimientos de programación y aplico buenas prácticas de desarrollo de software.

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

## 🚀 Funcionalidades

<details>
<summary>✅ Funcionalidades completadas (21)</summary>

- [x] Estructura inicial del proyecto Maven
- [x] Menú básico de línea de comandos
- [x] Configuración de la documentación JavaDoc
- [x] Estructura inicial de paquetes basada en Clean Architecture
- [x] Entidad de dominio Credential con validación de campos
- [x] Generación automática de UUID para las credenciales
- [x] Asignación automática de fecha y hora de creación
- [x] Campo opcional de notas
- [x] Normalización automática de espacios en los nombres de servicios y usuarios
- [x] Pruebas unitarias con JUnit 5
- [x] Pruebas parametrizadas para la validación de credenciales
- [x] Interfaz CredentialRepository en el dominio
- [x] Caso de uso CreateCredentialService en la capa de aplicación
- [x] Inyección de dependencias mediante constructores
- [x] Pruebas unitarias de la entidad Credential
- [x] Pruebas unitarias de CreateCredentialService
- [x] Pruebas de interacción con el repositorio mediante una implementación falsa
- [x] Validación de las dependencias del servicio de aplicación
- [x] Componente de cifrado AES-GCM
- [x] Generación de IV aleatorios mediante SecureRandom
- [x] Pruebas unitarias de cifrado y validación de entradas

</details>

<details>
<summary>📋 Funcionalidades pendientes (8)</summary>

- [ ] Descifrado mediante AES-GCM
- [ ] Gestión de credenciales (CRUD)
- [ ] Persistencia local de datos cifrados
- [ ] Autenticación mediante contraseña maestra
- [ ] Derivación y gestión segura de claves
- [ ] Generador seguro de contraseñas
- [ ] Sistema de búsqueda y filtrado
- [ ] Interfaz gráfica multiplataforma mediante Flutter

</details>

## 🏗️ Arquitectura

El proyecto sigue los principios de **Clean Architecture**, organizando la aplicación en diferentes capas:

- **Domain (Dominio):** entidades principales, reglas de negocio y abstracciones de repositorios.
- **Application (Aplicación):** casos de uso y lógica de aplicación.
- **Infrastructure (Infraestructura):** persistencia de datos, operaciones criptográficas e implementaciones externas.
- **Presentation (Presentación):** interacción con el usuario e interfaz de línea de comandos.

### ¿Por qué Clean Architecture?

Este enfoque separa responsabilidades, reduce las dependencias y facilita el mantenimiento, las pruebas y la ampliación de la aplicación.

También permite que la aplicación evolucione sin acoplar la lógica de negocio a una interfaz o tecnología de almacenamiento específica.

### Principio de inversión de dependencias (DIP)

La capa de aplicación depende de abstracciones en lugar de depender directamente de implementaciones concretas de infraestructura.

Por ejemplo, `CreateCredentialService` depende de la interfaz `CredentialRepository` en lugar de depender de una implementación específica basada en archivos o bases de datos.

Esto permite cambiar la tecnología de almacenamiento sin modificar el caso de uso de la aplicación.

### Inyección de dependencias

Las dependencias se proporcionan a las clases mediante sus constructores, en lugar de crearse internamente.

Actualmente, el proyecto utiliza inyección de dependencias mediante constructores para proporcionar las abstracciones de repositorio que necesitan los servicios de aplicación.

`CreateCredentialService` recibe una implementación de `CredentialRepository` a través de su constructor.

Esto facilita las pruebas del servicio y evita que dependa de una implementación concreta de persistencia.

## 🔐 Cifrado

El proyecto utiliza el modo de cifrado autenticado **AES-GCM** mediante Java Cryptography Architecture (JCA).

AES-GCM proporciona:

- **Confidencialidad:** los datos cifrados no pueden leerse sin la clave secreta correspondiente.
- **Integridad:** permite detectar modificaciones en los datos cifrados.
- **Autenticidad:** la etiqueta de autenticación ayuda a verificar que los datos cifrados no han sido manipulados.

### Implementación actual

El componente `CredentialEncryptor` permite actualmente cifrar datos utilizando:

- AES como algoritmo de cifrado.
- GCM como modo de cifrado autenticado.
- NoPadding como configuración de padding.
- Un vector de inicialización (IV) de 96 bits (12 bytes).
- Una etiqueta de autenticación de 128 bits (16 bytes).
- `SecureRandom` para generar un nuevo IV aleatorio en cada operación de cifrado.

El resultado del cifrado sigue este formato:

```text
[IV de 12 bytes][Texto cifrado + etiqueta de autenticación de 16 bytes]
```

El IV se almacena junto a los datos cifrados porque es necesario para poder descifrarlos. No es una clave secreta.

Debe generarse un IV nuevo en cada operación de cifrado y nunca debe reutilizarse con la misma clave AES-GCM.

### Consideraciones de seguridad

El componente de cifrado implementa actualmente la operación de cifrado y la validación de sus entradas.

Todavía están pendientes las siguientes funcionalidades relacionadas con la seguridad:

- Descifrado y verificación de autenticidad.
- Derivación segura de claves a partir de una contraseña maestra.
- Generación de salt y gestión de claves.
- Integración con la persistencia local de datos cifrados.

AES-GCM por sí solo no garantiza que toda la aplicación sea segura. La gestión de claves, el tratamiento de las contraseñas y el diseño del almacenamiento también son fundamentales.

## 🧪 Pruebas

El proyecto utiliza **JUnit 5** para realizar pruebas unitarias y **Maven Surefire Plugin** para ejecutarlas.

Los métodos de prueba siguen el patrón **Arrange-Act-Assert (AAA)**:

- **Arrange (Preparar):** preparar los datos, objetos y condiciones iniciales necesarios.
- **Act (Ejecutar):** ejecutar el comportamiento que se desea probar.
- **Assert (Verificar):** comprobar que el resultado obtenido coincide con el esperado.

### Cobertura actual de pruebas

#### Entidad Credential (`CredentialTest`)

<details>
<summary>Ver pruebas de la entidad Credential</summary>

Las pruebas de la entidad `Credential` verifican actualmente:

- Creación de credenciales con datos válidos.
- Almacenamiento correcto de los campos de la credencial.
- Generación y unicidad de UUID.
- Asignación automática de la fecha y hora de creación.
- Validación de campos obligatorios:
    - `service` no puede ser null, estar vacío ni contener únicamente espacios en blanco.
    - `username` no puede ser null, estar vacío ni contener únicamente espacios en blanco.
    - `password` no puede ser null, estar vacío ni contener únicamente espacios en blanco.
- Campo opcional `notes`:
    - `notes` puede ser null.
    - `notes` puede ser una cadena vacía.
    - `notes` puede contener únicamente espacios en blanco.
- Tipos de excepciones y mensajes de validación esperados.
- Eliminación automática de los espacios iniciales y finales de `service` y `username`.

</details>

#### Servicio de aplicación (`CreateCredentialServiceTest`)

<details>
<summary>Ver pruebas del servicio de aplicación</summary>

Las pruebas del servicio de aplicación verifican actualmente:

- Creación correcta de credenciales mediante `CreateCredentialService`.
- Envío correcto de la credencial creada al repositorio.
- Devolución de la credencial creada tras una ejecución satisfactoria.
- Número de llamadas al método `save()` del repositorio.
- Rechazo de valores no válidos para `service`, `username` y `password`:
    - Null.
    - Cadena vacía.
    - Solo espacios en blanco.
- Prevención de llamadas al repositorio cuando falla la validación de una credencial.
- Rechazo de una dependencia de repositorio null durante la construcción del servicio.
- Mensaje de excepción esperado cuando se proporciona un repositorio null.

</details>

#### Componente de cifrado (`CredentialEncryptorTest`)

<details>
<summary>Ver pruebas del componente de cifrado</summary>

Las pruebas del componente de cifrado verifican actualmente:

- Cifrado correcto de texto válido utilizando una clave secreta AES.
- Longitud esperada del resultado cifrado, incluyendo el IV y la etiqueta de autenticación.
- Generación de IV diferentes en operaciones de cifrado sucesivas.
- Resultados cifrados diferentes al cifrar el mismo texto con la misma clave.
- Rechazo de texto original null.
- Rechazo de una clave secreta null.

</details>

### Objetos de prueba (Test Doubles)

Las pruebas del servicio de aplicación utilizan `FakeCredentialRepository`, una implementación de prueba de la interfaz `CredentialRepository`.

Simula el comportamiento de un repositorio sin necesitar un sistema de archivos real ni una base de datos.

El repositorio falso registra:

- La última credencial recibida mediante `save()`.
- El número de veces que se ha llamado a `save()`.

Esto permite verificar las interacciones entre el servicio de aplicación y su dependencia de repositorio.

### Pruebas parametrizadas

JUnit 5 permite utilizar pruebas parametrizadas para comprobar diferentes escenarios de entrada sin duplicar métodos de prueba.

Actualmente se utilizan las siguientes anotaciones:

- `@ParameterizedTest`: ejecuta el mismo test con diferentes argumentos.
- `@NullSource`: proporciona un valor null.
- `@ValueSource`: proporciona valores predefinidos, como cadenas vacías y espacios en blanco.

### Ejecutar las pruebas

Para ejecutar todas las pruebas unitarias mediante Maven:

```bash
mvn test
```

## 📚 Documentación

El proyecto utiliza **JavaDoc** para documentar clases, interfaces, constructores y métodos.

La documentación incluye explicaciones sobre responsabilidades, parámetros, valores devueltos, excepciones y decisiones de diseño relevantes.

Para generar la documentación:

```bash
mvn javadoc:javadoc
```

La documentación generada está disponible localmente en:

```text
target/reports/apidocs/index.html
```

Los archivos generados por JavaDoc están excluidos de Git mediante la entrada `target/` del archivo `.gitignore`. Se generan localmente cada vez que se ejecuta el comando Maven.

## 🛠️ Tecnologías

### Tecnologías actuales

- Java 17
- Maven
- JUnit 5
- Maven Surefire Plugin
- Java Cryptography Architecture (JCA)
- AES-GCM
- IntelliJ IDEA
- Git y GitHub

### Tecnologías previstas

- Flutter
- Dart

## 📁 Estructura del proyecto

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
│   │               ├── domain/
│   │               │   ├── model/
│   │               │   │   └── Credential.java
│   │               │   └── repository/
│   │               │       └── CredentialRepository.java
│   │               ├── application/
│   │               │   └── service/
│   │               │       └── CreateCredentialService.java
│   │               ├── infrastructure/
│   │               │   ├── persistence/
│   │               │   └── security/
│   │               │       └── CredentialEncryptor.java
│   │               └── presentation/
│   │                   └── console/
│   └── test/
│       └── java/
│           └── com/
│               └── passwordmanager/
│                   ├── domain/
│                   │   └── model/
│                   │       └── CredentialTest.java
│                   ├── application/
│                   │   └── service/
│                   │       └── CreateCredentialServiceTest.java
│                   └── infrastructure/
│                       └── security/
│                           └── CredentialEncryptorTest.java
├── .gitignore
├── pom.xml
├── README.md
└── README.es.md
```

</details>

## 🎯 Objetivos del proyecto

- Mejorar los conocimientos de Java y programación orientada a objetos.
- Aplicar Clean Architecture y los principios SOLID.
- Desarrollar software mantenible y fácil de probar.
- Comprender los fundamentos de protección de datos y ciberseguridad.
- Construir la aplicación progresivamente, comprendiendo cada decisión técnica.

## 🚀 Visión a largo plazo

El objetivo final es desarrollar un gestor de contraseñas multiplataforma que incluya:

- Almacenamiento local seguro de credenciales.
- Autenticación mediante contraseña maestra.
- Cifrado robusto de los datos almacenados.
- Generación segura de contraseñas.
- Funcionalidades de búsqueda y filtrado.
- Interfaz gráfica para escritorio y dispositivos móviles mediante Flutter y Dart.

El desarrollo comenzará con una aplicación Java de línea de comandos. Una vez establecidas sus funcionalidades principales y su arquitectura, se explorará una versión gráfica multiplataforma.

## 🔒 Aviso de seguridad

Este proyecto está en desarrollo y tiene fines educativos.

**No lo utilices para almacenar contraseñas reales ni información sensible.**

Las funcionalidades de seguridad deben estar correctamente implementadas y probadas antes de considerar que la aplicación es adecuada para un uso real.