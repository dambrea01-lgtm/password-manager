# 🔐 Password Manager

Un gestor de contraseñas local desarrollado en Java como proyecto personal de aprendizaje.

El objetivo principal es construir una aplicación segura, mantenible y ampliable, mientras mejoro mis habilidades de programación y aplico buenas prácticas de desarrollo de software.

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

## 🚀 Funcionalidades

- [x] Estructura inicial del proyecto Maven
- [x] Menú básico de línea de comandos
- [x] Configuración de documentación JavaDoc
- [x] Estructura inicial basada en Clean Architecture
- [x] Entidad de dominio Credential con validación de campos
- [x] Pruebas unitarias para la creación y los metadatos de Credential
- [ ] Gestión de credenciales (CRUD)
- [ ] Persistencia local de datos
- [ ] Autenticación mediante contraseña maestra
- [ ] Cifrado de datos
- [ ] Generador seguro de contraseñas
- [ ] Sistema de búsqueda y filtrado
- [ ] Interfaz gráfica multiplataforma con Flutter

## 🏗️ Arquitectura

El proyecto sigue los principios de **Clean Architecture**, organizando la aplicación en diferentes capas:

- **Domain (Dominio):** entidades principales y reglas de negocio.
- **Application (Aplicación):** casos de uso y lógica de la aplicación.
- **Infrastructure (Infraestructura):** persistencia de datos e implementaciones externas.
- **Presentation (Presentación):** interacción con el usuario e interfaz de línea de comandos.

### ¿Por qué Clean Architecture?

Este enfoque permite separar responsabilidades, reducir las dependencias entre componentes y facilitar el mantenimiento, las pruebas y la ampliación de la aplicación.

También permite evolucionar el proyecto sin vincular la lógica de negocio a una interfaz o tecnología de almacenamiento específica.

## 🧪 Pruebas

El proyecto utiliza **JUnit 5** para realizar pruebas unitarias.

Los métodos de prueba siguen el patrón **Arrange-Act-Assert (AAA)**:

- **Arrange (Preparar):** preparar los datos y las condiciones iniciales.
- **Act (Ejecutar):** ejecutar el comportamiento que se quiere probar.
- **Assert (Verificar):** comprobar que el resultado coincide con lo esperado.

Actualmente, las pruebas verifican:

- La creación de credenciales con datos válidos.
- La generación y unicidad de identificadores UUID.
- La asignación automática de la fecha y hora de creación.

Para ejecutar las pruebas:

```bash
mvn test
```

## 📚 Documentación

El proyecto utiliza **JavaDoc** para documentar clases, constructores y métodos.

Para generar la documentación:

```bash
mvn javadoc:javadoc
```

La documentación generada se encuentra en:

```text
target/reports/apidocs/index.html
```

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
│   │               ├── application/
│   │               │   └── service/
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

- Reforzar los conocimientos de Java y programación orientada a objetos.
- Aplicar Clean Architecture y los principios SOLID.
- Desarrollar software mantenible y fácil de probar.
- Comprender los fundamentos de la protección de datos y la ciberseguridad.
- Construir la aplicación de forma incremental, entendiendo cada decisión técnica.

## 🚀 Visión a largo plazo

El objetivo final es desarrollar un gestor de contraseñas multiplataforma que incluya:

- Almacenamiento local seguro de credenciales.
- Autenticación mediante contraseña maestra.
- Cifrado robusto de los datos almacenados.
- Generación segura de contraseñas.
- Funcionalidades de búsqueda y filtrado.
- Interfaz gráfica para escritorio y dispositivos móviles mediante Flutter y Dart.

El desarrollo comenzará con una aplicación Java de línea de comandos. Una vez establecidas su funcionalidad principal y arquitectura, se explorará una versión gráfica y multiplataforma.

## 🔒 Aviso de seguridad

Este proyecto se encuentra en desarrollo y tiene fines educativos.

**No utilizar para almacenar contraseñas reales ni información sensible.** Las funcionalidades de seguridad deben implementarse y probarse correctamente antes de considerar la aplicación adecuada para un uso real.

## 📌 Estado del proyecto

**Actualmente en desarrollo.**

El proyecto incluye actualmente la estructura inicial de Clean Architecture, la entidad de dominio Credential, validación de campos, documentación JavaDoc y pruebas unitarias.

## 👨‍💻 Autor

Desarrollado como proyecto personal de aprendizaje por [Miguel Brea](https://github.com/dambrea01-lgtm).