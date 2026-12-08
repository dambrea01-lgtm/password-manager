
# 🔐 Gestor de Contraseñas

Un gestor de contraseñas local desarrollado en Java como proyecto personal de aprendizaje.

El objetivo principal es construir una aplicación segura, mantenible y extensible, mejorando los conocimientos de programación y aplicando buenas prácticas de desarrollo de software.

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

## 🚀 Funcionalidades

- [x] Estructura inicial del proyecto Maven
- [x] Menú básico de línea de comandos
- [x] Configuración de documentación JavaDoc
- [x] Estructura inicial de paquetes basada en Clean Architecture
- [x] Entidad de dominio Credential con validación de campos
- [x] Generación automática de UUID para las credenciales
- [x] Asignación automática de fecha y hora de creación
- [x] Campo opcional de notas
- [x] Normalización automática de espacios en nombres de servicios y usuarios
- [x] Pruebas unitarias con JUnit 5
- [x] Pruebas parametrizadas para la validación de credenciales
- [x] Interfaz de dominio CredentialRepository
- [x] Servicio de aplicación CreateCredentialService
- [x] Inyección de dependencias mediante constructor
- [x] Pruebas unitarias de la entidad Credential
- [x] Pruebas unitarias de CreateCredentialService
- [x] Pruebas de interacción con el repositorio mediante una implementación simulada
- [x] Validación de las dependencias del servicio de aplicación
- [ ] Gestión de credenciales (CRUD)
- [ ] Persistencia local de datos
- [ ] Autenticación mediante contraseña maestra
- [ ] Cifrado de datos
- [ ] Generador seguro de contraseñas
- [ ] Sistema de búsqueda y filtrado
- [ ] Interfaz gráfica multiplataforma utilizando Flutter

## 🏗️ Arquitectura

El proyecto sigue los principios de **Clean Architecture**, organizando la aplicación en diferentes capas:

- **Domain (Dominio):** entidades principales, reglas de negocio y abstracciones de repositorios.
- **Application (Aplicación):** casos de uso y lógica de aplicación.
- **Infrastructure (Infraestructura):** persistencia de datos e implementaciones externas.
- **Presentation (Presentación):** interacción con el usuario e interfaz de línea de comandos.

### ¿Por qué Clean Architecture?

Este enfoque separa responsabilidades, reduce las dependencias y facilita el mantenimiento, las pruebas y la ampliación de la aplicación.

También permite que la aplicación evolucione sin acoplar la lógica de negocio a una interfaz o tecnología de almacenamiento específica.

### Principio de inversión de dependencias (DIP)

La capa de aplicación depende de abstracciones en lugar de depender de implementaciones concretas de infraestructura.

Por ejemplo, `CreateCredentialService` depende de la interfaz `CredentialRepository` en lugar de depender de una implementación específica basada en archivos o bases de datos.

Esto permite cambiar la tecnología de almacenamiento sin modificar el caso de uso de la aplicación.

### Inyección de dependencias

Las dependencias se proporcionan a las clases mediante sus constructores, en lugar de instanciarlas internamente.

Actualmente, el proyecto utiliza inyección de dependencias mediante constructor para proporcionar la abstracción del repositorio requerida por los servicios de aplicación.

`CreateCredentialService` recibe una implementación de `CredentialRepository` a través de su constructor.

Este enfoque facilita las pruebas y evita que el servicio dependa de una implementación concreta de persistencia.

## 🧪 Pruebas

El proyecto utiliza **JUnit 5** para las pruebas unitarias y **Maven Surefire Plugin** para ejecutarlas.

Los métodos de prueba siguen el patrón **Arrange-Act-Assert (AAA)**:

- **Arrange (Preparar):** preparar los datos, objetos y condiciones iniciales.
- **Act (Ejecutar):** ejecutar el comportamiento que se quiere probar.
- **Assert (Verificar):** comprobar que el resultado obtenido coincide con el esperado.

### Cobertura actual de las pruebas

#### Entidad Credential (`CredentialTest`)

Las pruebas de la entidad `Credential` verifican actualmente:

- Creación de credenciales con datos válidos.
- Almacenamiento correcto de los campos de la credencial.
- Generación y unicidad de UUID.
- Asignación automática de fecha y hora de creación.
- Validación de los campos obligatorios:
    - `service` no puede ser nulo, estar vacío ni contener únicamente espacios en blanco.
    - `username` no puede ser nulo, estar vacío ni contener únicamente espacios en blanco.
    - `password` no puede ser nulo, estar vacío ni contener únicamente espacios en blanco.
- Campo opcional `notes`:
    - `notes` puede ser nulo.
    - `notes` puede ser una cadena vacía.
    - `notes` puede contener únicamente espacios en blanco.
- Tipos de excepciones y mensajes de validación esperados.
- Eliminación automática de los espacios iniciales y finales de `service` y `username`.

#### Servicio de aplicación (`CreateCredentialServiceTest`)

Las pruebas del servicio de aplicación verifican actualmente:

- Creación correcta de credenciales mediante `CreateCredentialService`.
- Entrega correcta de la credencial creada al repositorio.
- Devolución de la credencial creada tras una ejecución correcta.
- Número de llamadas al método `save()` del repositorio.
- Rechazo de valores inválidos en `service`:
    - Nulo.
    - Vacío.
    - Compuesto únicamente por espacios en blanco.
- Rechazo de valores inválidos en `username`:
    - Nulo.
    - Vacío.
    - Compuesto únicamente por espacios en blanco.
- Rechazo de valores inválidos en `password`:
    - Nulo.
    - Vacío.
    - Compuesto únicamente por espacios en blanco.
- Prevención de llamadas al repositorio cuando falla la validación de una credencial.
- Rechazo de una dependencia de repositorio nula durante la construcción del servicio.
- Mensaje de excepción esperado cuando se proporciona un repositorio nulo.

### Objetos simulados para las pruebas

Las pruebas del servicio de aplicación utilizan `FakeCredentialRepository`, una implementación de prueba de la interfaz `CredentialRepository`.

Esta implementación simula el comportamiento de un repositorio sin necesitar un sistema de archivos ni una base de datos real.

El repositorio simulado mantiene un registro de:

- La última credencial recibida mediante `save()`.
- El número de veces que se ha llamado a `save()`.

Esto permite verificar las interacciones entre el servicio de aplicación y su dependencia de repositorio.

### Pruebas parametrizadas

JUnit 5 permite utilizar pruebas parametrizadas para comprobar diferentes escenarios de entrada sin duplicar métodos de prueba.

Actualmente se utilizan las siguientes anotaciones:

- `@ParameterizedTest`: ejecuta el mismo test con diferentes argumentos.
- `@NullSource`: proporciona un valor nulo.
- `@ValueSource`: proporciona valores predefinidos, como cadenas vacías y espacios en blanco.

### Ejecutar las pruebas

Para ejecutar todas las pruebas unitarias mediante Maven:

```bash
mvn test
```

## 📚 Documentación

El proyecto utiliza **JavaDoc** para documentar clases, interfaces, constructores y métodos.

La documentación incluye explicaciones de responsabilidades, parámetros, valores devueltos, excepciones y decisiones de diseño relevantes.

Para generar la documentación:

```bash
mvn javadoc:javadoc
```

La documentación generada está disponible localmente en:

```text
target/reports/apidocs/index.html
```

Los archivos JavaDoc generados están excluidos de Git mediante la entrada `target/` de `.gitignore`. Se generan localmente cada vez que se ejecuta el comando Maven correspondiente.

## 🛠️ Tecnologías

### Tecnologías actuales

- Java 17
- Maven
- JUnit 5
- Maven Surefire Plugin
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
│                   ├── domain/
│                   │   └── model/
│                   │       └── CredentialTest.java
│                   └── application/
│                       └── service/
│                           └── CreateCredentialServiceTest.java
├── .gitignore
├── pom.xml
├── README.md
└── README.es.md
```

## 🎯 Objetivos del proyecto

- Mejorar los conocimientos de Java y programación orientada a objetos.
- Aplicar Clean Architecture y los principios SOLID.
- Desarrollar software mantenible y fácil de probar.
- Comprender los fundamentos de protección de datos y ciberseguridad.
- Construir la aplicación de forma incremental, comprendiendo cada decisión técnica.

## 🚀 Visión a largo plazo

El objetivo final es desarrollar un gestor de contraseñas multiplataforma que incluya:

- Almacenamiento local seguro de credenciales.
- Autenticación mediante contraseña maestra.
- Cifrado robusto de los datos almacenados.
- Generación segura de contraseñas.
- Funcionalidades de búsqueda y filtrado.
- Interfaz gráfica para escritorio y dispositivos móviles utilizando Flutter y Dart.

El desarrollo comenzará con una aplicación Java de línea de comandos. Una vez establecidas sus funcionalidades principales y su arquitectura, se explorará una versión gráfica multiplataforma.

## 🔒 Aviso de seguridad

Este proyecto se encuentra en desarrollo y tiene fines educativos.

**No lo utilices para almacenar contraseñas reales ni información sensible.**

Los mecanismos de seguridad deben implementarse y probarse correctamente antes de considerar que la aplicación es adecuada para un uso real.
