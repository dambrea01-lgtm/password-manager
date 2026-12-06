
# 🔐 Gestor de Contraseñas (Password Manager)

Un gestor local de contraseñas desarrollado en Java como proyecto personal de aprendizaje.

El objetivo principal es construir una aplicación segura, mantenible y ampliable, mejorando mis habilidades de programación y aplicando buenas prácticas de desarrollo de software.

[🇬🇧 English](README.md) | [🇪🇸 Español](README.es.md)

## 🚀 Funcionalidades

- [x] Estructura inicial del proyecto Maven
- [x] Menú básico por consola
- [x] Configuración de documentación JavaDoc
- [x] Estructura inicial de paquetes basada en Clean Architecture
- [ ] Gestión de credenciales (CRUD)
- [ ] Persistencia local de datos
- [ ] Autenticación mediante contraseña maestra
- [ ] Cifrado de datos
- [ ] Generador seguro de contraseñas
- [ ] Sistema de búsqueda y filtrado
- [ ] Interfaz gráfica multiplataforma con Flutter

## 🏗️ Arquitectura

El proyecto sigue los principios de **Clean Architecture**, organizando la aplicación en diferentes capas:

- **Domain:** entidades y reglas fundamentales del negocio.
- **Application:** casos de uso y lógica de la aplicación.
- **Infrastructure:** persistencia de datos e implementaciones externas.
- **Presentation:** interacción con el usuario e interfaz de consola.

### ¿Por qué Clean Architecture?

Este enfoque permite separar responsabilidades, reducir las dependencias entre componentes y facilitar el mantenimiento, las pruebas y la ampliación de la aplicación.

También permite evolucionar el proyecto sin vincular su lógica de negocio a una interfaz o tecnología de almacenamiento específica.

## 🛠️ Tecnologías

### Tecnologías actuales

- Java 17
- Maven
- IntelliJ IDEA
- Git y GitHub

### Tecnologías previstas

- Flutter
- Dart
- JUnit 5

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
│   │               │   └── repository/
│   │               ├── application/
│   │               │   └── service/
│   │               ├── infrastructure/
│   │               │   └── persistence/
│   │               └── presentation/
│   │                   └── console/
│   └── test/
│       └── java/
├── .gitignore
├── pom.xml
├── README.md
└── README.es.md
```

## 🎯 Objetivos del proyecto

- Reforzar los conocimientos de Java y programación orientada a objetos.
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

El desarrollo comenzará con una aplicación Java por consola. Una vez establecidas sus funcionalidades principales y su arquitectura, exploraremos una versión gráfica y multiplataforma.

## 🔒 Aviso de seguridad

Este proyecto está en desarrollo y tiene fines educativos.

**No debe utilizarse para almacenar contraseñas reales ni información sensible.** Las funcionalidades de seguridad deberán implementarse y probarse correctamente antes de considerar la aplicación apta para un uso real.

## 📌 Estado del proyecto

**Actualmente en desarrollo.**

El proyecto se está construyendo progresivamente, comenzando por su arquitectura y funcionalidades principales en Java.

## 👨‍💻 Autor

Desarrollado como proyecto personal de aprendizaje por [Miguel Brea](https://github.com/dambrea01-lgtm).

