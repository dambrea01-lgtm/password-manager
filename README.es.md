# 🔐 Password Manager

Un gestor de contraseñas local desarrollado en Java como proyecto personal de aprendizaje.

El objetivo principal es construir una aplicación segura, mantenible y extensible mientras mejoramos nuestras habilidades de programación y aplicamos buenas prácticas de desarrollo de software.

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

## 🚀 Funcionalidades

- [x] Estructura inicial del proyecto Maven
- [x] Menú básico de línea de comandos
- [x] Configuración de documentación JavaDoc
- [x] Estructura inicial basada en Clean Architecture
- [x] Entidad de dominio Credential con validación de campos
- [x] Generación automática de UUID para las credenciales
- [x] Asignación automática de fecha y hora de creación
- [x] Campo opcional para notas
- [x] Normalización automática de espacios en los nombres de servicios y usuarios
- [x] Pruebas unitarias con JUnit 5
- [x] Pruebas parametrizadas para la validación de credenciales
- [x] Interfaz de dominio CredentialRepository
- [x] Caso de uso CreateCredentialService en la capa Application
- [x] Inyección de dependencias mediante constructor
- [ ] Pruebas unitarias de los servicios de aplicación
- [ ] Gestión de credenciales (CRUD)
- [ ] Persistencia local de datos
- [ ] Autenticación mediante contraseña maestra
- [ ] Cifrado de datos
- [ ] Generador seguro de contraseñas
- [ ] Sistema de búsqueda y filtrado
- [ ] Interfaz gráfica multiplataforma utilizando Flutter

## 🏗️ Arquitectura

El proyecto sigue los principios de **Clean Architecture**, organizando la aplicación en diferentes capas:

- **Domain:** entidades principales, reglas de negocio y abstracciones de repositorios.
- **Application:** casos de uso y lógica de aplicación.
- **Infrastructure:** persistencia de datos e implementaciones externas.
- **Presentation:** interacción con el usuario e interfaz de línea de comandos.

### ¿Por qué Clean Architecture?

Este enfoque separa responsabilidades, reduce dependencias y facilita el mantenimiento, las pruebas y la ampliación de la aplicación.

También permite que la aplicación evolucione sin vincular su lógica de negocio a una interfaz o tecnología de almacenamiento específica.

### Principio de inversión de dependencias (DIP)

La capa Application depende de abstracciones en lugar de depender directamente de implementaciones concretas de infraestructura.

Por ejemplo, `CreateCredentialService` utiliza la interfaz `CredentialRepository` en lugar de depender de una implementación específica basada en archivos o bases de datos.

Esto permite cambiar la tecnología de almacenamiento sin modificar el caso de uso de la aplicación.

### Inyección de dependencias

Las dependencias se proporcionan a las clases mediante sus constructores, en lugar de crearlas directamente en su interior.

Actualmente, el proyecto utiliza inyección de dependencias mediante constructor para proporcionar a los servicios de aplicación las abstracciones de repositorio que necesitan.

## 🧪 Pruebas

El proyecto utiliza **JUnit 5** para realizar pruebas unitarias.

Los métodos de prueba siguen el patrón **Arrange-Act-Assert (AAA)**:

- **Arrange:** preparar los datos y las condiciones iniciales de la prueba.
- **Act:** ejecutar el comportamiento que queremos comprobar.
- **Assert:** verificar que el resultado obtenido coincide con el esperado.

### Cobertura actual de las pruebas

Las pruebas de la entidad `Credential` comprueban actualmente:

- Creación de credenciales con datos válidos.
- Almacenamiento correcto de los campos de la credencial.
- Generación y unicidad del UUID.
- Asignación automática de la fecha y hora de creación.
- Validación de campos obligatorios:
    - `service` no puede ser null, estar vacío ni contener únicamente espacios.
    - `username` no puede ser null, estar vacío ni contener únicamente espacios.
    - `password` no puede ser null, estar vacío ni contener únicamente espacios.
- Validación del campo opcional `notes`:
    - `notes` puede ser null.
    - `notes` puede ser una cadena vacía.
    - `notes` puede contener únicamente espacios en blanco.
- Comprobación del tipo de excepción y de los mensajes de validación esperados.
- Eliminación automática de los espacios al principio y al final de `service` y `username`.

### Pruebas parametrizadas

Se utilizan pruebas parametrizadas de JUnit 5 para comprobar diferentes escenarios de entrada sin duplicar métodos de prueba.

Anotaciones utilizadas actualmente:

- `@ParameterizedTest`: ejecuta el mismo test con diferentes argumentos.
- `@NullSource`: proporciona un valor null.
- `@ValueSource`: proporciona valores predefinidos, como cadenas vacías y espacios en blanco.

### Ejecutar las pruebas

Para ejecutar todas las pruebas unitarias mediante Maven:

```bash
mvn test
```

## 📚 Documentación

El proyecto utiliza **JavaDoc** para documentar clases, constructores y métodos.

Para generar la documentación:

```bash
mvn javadoc:javadoc
```

La documentación generada se encuentra localmente en:

```text
target/reports/apidocs/index.html
```

Los archivos JavaDoc generados están excluidos de Git mediante la entrada `target/` del archivo `.gitignore`. Se generan localmente al ejecutar el comando de Maven.

## 🛠️ Tecnologías

### Tecnologías actuales

- Java 17
- Maven
- JUnit 5
- IntelliJ IDEA
- Git y GitHub

### Tecnologías previstas

- Flutter
- Dart

## 📁 Estructura del proyecto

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
│   │               │   └── persistence/
│   │               └── presentation/
│   │                   └── console/
│   └── test/
│       └── java/
│           └── com/
│               └── passwordmanager/
│                   └── domain/
│                       └── model/
│                           └── CredentialTest.java
├── .gitignore
├── pom.xml
├── README.md
└── README.es.md
```

## 🎯 Objetivos del proyecto

- Mejorar nuestros conocimientos de Java y programación orientada a objetos.
- Aplicar Clean Architecture y los principios SOLID.
- Desarrollar software mantenible y fácil de probar.
- Comprender los fundamentos de protección de datos y ciberseguridad.
- Construir la aplicación progresivamente, entendiendo cada decisión técnica.

## 🚀 Visión a largo plazo

El objetivo final es desarrollar un gestor de contraseñas multiplataforma que incluya:

- Almacenamiento local seguro de credenciales.
- Autenticación mediante contraseña maestra.
- Cifrado robusto de los datos almacenados.
- Generación segura de contraseñas.
- Funcionalidades de búsqueda y filtrado.
- Interfaz gráfica para ordenadores y dispositivos móviles mediante Flutter y Dart.

El desarrollo comenzará con una aplicación Java de línea de comandos. Una vez establecidas sus funcionalidades principales y su arquitectura, exploraremos una versión gráfica y multiplataforma.

## 🔒 Aviso de seguridad

Este proyecto se encuentra en desarrollo y tiene fines educativos.

**No lo utilices para almacenar contraseñas reales ni información sensible.**

Las funcionalidades de seguridad deben implementarse y probarse correctamente antes de que la aplicación pueda considerarse adecuada para un uso real.