# 🔐 Gestor de contraseñas — v0.1.0

> **DOCUMENTACIÓN DEL PROYECTO**
>
> [🏠 Página principal del proyecto](../../README.es.md)
>
> **Idioma de documentación:** 🇪🇸 Español · [🇬🇧 English](./README.md)

---

**Password Manager v0.1.0** es la primera versión de desarrollo publicada de una aplicación de gestión de contraseñas desarrollada con Java 17.

Esta versión proporciona una interfaz de consola (CLI) bilingüe y funcional para crear y gestionar un espacio de contraseñas cifrado.

La aplicación se centra en la gestión segura de credenciales, la autenticación mediante contraseña maestra, la generación de contraseñas, la persistencia cifrada y los principios de Clean Architecture.

| Información | Detalles |
|---|---|
| Versión | 0.1.0 |
| Estado | Primera versión de desarrollo publicada |
| Interfaz | Aplicación interactiva de consola Java |
| Ejecución | Terminal de IntelliJ IDEA o Maven |
| Idiomas disponibles | Inglés y español |

> **Importante:** Este es un proyecto educativo y no está preparado para producción. No lo utilices para almacenar contraseñas reales ni información sensible.

---

## ✨ Funcionalidades

### Gestión del espacio de contraseñas

- Crear un espacio de contraseñas protegido mediante una contraseña maestra.
- Generar automáticamente una contraseña maestra o crearla manualmente.
- Validar las contraseñas maestras introducidas manualmente.
- Autenticar y desbloquear un espacio de contraseñas existente.
- Eliminar el espacio de contraseñas completo después de una confirmación explícita y una autenticación correcta.
- Evitar la creación accidental de un espacio adicional cuando ya existen datos o metadatos de otro.
- Gestionar las sesiones bloqueadas y desbloqueadas del espacio de contraseñas.

### Gestión de credenciales

- Crear y guardar credenciales.
- Listar las credenciales guardadas sin mostrar sus contraseñas.
- Consultar la contraseña de una credencial individual.
- Editar credenciales existentes.
- Eliminar credenciales mediante confirmación explícita.
- Conservar la identidad de la credencial y su fecha original de creación al actualizarla.
- Almacenar las credenciales de forma cifrada.

### Generación de contraseñas

- Generar contraseñas aleatorias seguras mediante `SecureRandom` de Java.
- Configurar la longitud de las contraseñas y las categorías de caracteres.
- Admitir letras mayúsculas, letras minúsculas, números y símbolos.
- Garantizar al menos un carácter de cada categoría seleccionada.

### Consola bilingüe

- Compatibilidad con los idiomas inglés y español.
- Selección inicial del idioma.
- Cambio de idioma durante la ejecución.
- Opciones dinámicas en el menú principal según la existencia del espacio de contraseñas.
- Flujos interactivos para la gestión de contraseñas maestras.
- Mensajes de confirmación y cancelación.
- Validación de entradas y comunicación de errores.

---

## 🖥️ Capturas de pantalla de la aplicación

Las siguientes capturas muestran la aplicación ejecutándose en el terminal de IntelliJ IDEA.

### Menú principal

![Menú principal de Password Manager](./images/main-menu.png)

### Menú privado del espacio de contraseñas

![Menú del espacio de contraseñas](./images/password-space-menu.png)

### Gestión de credenciales

![Gestión de credenciales](./images/credential-management.png)

### Generación de contraseñas

![Generación de contraseñas](./images/password-generation.png)

---

## 🔒 Diseño de seguridad

La seguridad es una consideración central en la arquitectura de la aplicación.

### Cifrado de credenciales

- Cifrado autenticado AES-256-GCM.
- Vectores de inicialización aleatorios únicos de 12 bytes para las operaciones de cifrado.
- Datos de credenciales cifrados y almacenados en el espacio de contraseñas.
- Protección de autenticidad e integridad proporcionada por GCM.

### Derivación de la clave maestra

La aplicación deriva una clave de cifrado de 256 bits a partir de la contraseña maestra mediante PBKDF2-HMAC-SHA-256.

Configuración actual:

- 600.000 iteraciones.
- Salt aleatorio de 16 bytes.
- Clave derivada de 256 bits.

El salt se genera durante la creación del espacio de contraseñas y se reutiliza al desbloquear ese mismo espacio.

### Verificación de la contraseña

Se utiliza un mecanismo independiente de verificación para autenticar la contraseña maestra.

Este mecanismo utiliza:

- PBKDF2-HMAC-SHA-256.
- 600.000 iteraciones.
- Resultado de verificación de 256 bits.
- Una etiqueta específica para la separación de dominios criptográficos (*domain separation*).

El verificador almacenado se comprueba antes de derivar la clave maestra de cifrado.

La contraseña maestra original no se almacena. La verificación utiliza el mecanismo de comparación de tiempo constante proporcionado por `MessageDigest.isEqual()` de Java.

### Validación de la contraseña maestra

Las contraseñas maestras creadas manualmente deben cumplir los siguientes requisitos:

- Al menos 16 caracteres.
- Al menos una letra mayúscula ASCII.
- Al menos una letra minúscula ASCII.
- Al menos un número.
- Al menos un símbolo.
- No contener espacios en blanco al principio ni al final.

Se permiten espacios en blanco en el interior de la contraseña.

La creación manual también requiere confirmar la contraseña.

### Gestión de datos sensibles

La aplicación aplica prácticas defensivas siempre que es posible:

- Utiliza `char[]` para gestionar las contraseñas maestras.
- Limpia los arrays temporales sensibles después de su uso cuando es posible.
- Utiliza copias defensivas para arrays de bytes mutables.
- Evita almacenar directamente credenciales en texto plano.
- Bloquea las sesiones del espacio de contraseñas cuando dejan de utilizarse.

Estas prácticas reducen la exposición innecesaria, pero no pueden garantizar la eliminación completa de la información sensible de la memoria de Java.

### Eliminación del espacio de contraseñas

La eliminación requiere una confirmación explícita del usuario y una autenticación correcta mediante la contraseña maestra.

Los datos del espacio de contraseñas y sus metadatos de seguridad se almacenan por separado. Su eliminación no constituye una operación atómica del sistema de archivos. Un fallo del sistema de archivos durante el proceso puede dejar un estado incompleto que requiera recuperación manual.

---

## 🏗️ Arquitectura

El proyecto sigue los principios de **Clean Architecture**, separando las reglas de negocio, los flujos de aplicación, las implementaciones técnicas y la interacción con el usuario.

| Directorio | Responsabilidad |
|---|---|
| `domain/model` | Modelos principales del negocio y validaciones. |
| `domain/repository` | Contratos de los repositorios. |
| `application/service` | Servicios de aplicación y casos de uso. |
| `application/port` | Abstracciones requeridas por los servicios de aplicación. |
| `infrastructure/persistence` | Serialización JSON, almacenamiento del espacio de contraseñas y repositorios. |
| `infrastructure/security` | Operaciones criptográficas, generación y verificación de contraseñas. |
| `presentation/console` | Menús de consola, selección de idioma e interacción con el usuario. |

La capa de aplicación depende de abstracciones y no de implementaciones concretas de infraestructura.

Esta separación mejora el mantenimiento y permite probar los servicios de aplicación de forma independiente.

### Estructura simplificada del proyecto

```text
password-manager/
├── src/
│   ├── main/java/com/passwordmanager/
│   │   ├── domain/
│   │   ├── application/
│   │   ├── infrastructure/
│   │   └── presentation/console/
│   └── test/java/com/passwordmanager/
├── pom.xml
├── README.md
└── README.es.md
```

Esta es una representación simplificada de la estructura del proyecto. Los paquetes y directorios individuales podrán evolucionar en futuras versiones.

---

## 💾 Persistencia de datos

La aplicación utiliza Jackson para la serialización JSON y la persistencia basada en archivos.

Se utilizan dos archivos independientes:

**Archivo del espacio de contraseñas**

- Almacena la estructura del espacio de contraseñas.
- Contiene las entradas de credenciales cifradas.
- Almacena la información necesaria para el formato del espacio de contraseñas.

**Archivo de metadatos**

- Almacena el salt utilizado para derivar la clave maestra.
- Almacena el valor del verificador de contraseña.
- No almacena la contraseña maestra original ni la clave de cifrado derivada.

La persistencia de credenciales se gestiona mediante `EncryptedCredentialRepository`.

El repositorio permite guardar, recuperar, buscar por UUID, actualizar y eliminar credenciales.

El almacenamiento utiliza archivos temporales e intenta realizar reemplazos atómicos cuando el sistema de archivos lo permite. Si los movimientos atómicos no están disponibles, se utiliza un reemplazo convencional como alternativa.

El uso de archivos temporales no convierte todas las operaciones del sistema de archivos en operaciones atómicas.

---

## 🧪 Pruebas

El proyecto utiliza **JUnit 5** para realizar pruebas unitarias y pruebas a nivel de componentes.

Las pruebas siguen el patrón Arrange – Act – Assert (AAA).

La suite de pruebas cubre:

- Modelos de dominio y validaciones.
- Servicios de aplicación y casos de uso.
- Derivación de la clave maestra y verificación de contraseñas.
- Cifrado y descifrado AES-GCM.
- Generación segura de contraseñas.
- Creación, autenticación, desbloqueo y eliminación del espacio de contraseñas.
- Creación, recuperación, actualización y eliminación de credenciales.
- Serialización JSON y persistencia en archivos.
- Mensajes de consola en inglés y español.
- Navegación por la consola y validación de entradas.
- Flujos integrados de la aplicación mediante `MainTest`.

Las pruebas de consola utilizan flujos de entrada y salida controlados. Las pruebas del sistema de archivos utilizan directorios temporales para aislar los datos de prueba.

### Ejecutar toda la suite de pruebas

```bash
mvn clean test
```

### Ejecutar una clase de prueba individual

```bash
mvn -Dtest=MainTest test
```

---

## 🛠️ Tecnologías

| Tecnología | Versión | Finalidad |
|---|---|---|
| Java | 17 | Lenguaje principal |
| Maven | 3.8.6 | Construcción y gestión de dependencias |
| JUnit | 5.10.2 | Pruebas |
| Jackson Databind | 2.20.1 | Procesamiento JSON |
| Jackson JSR-310 | 2.20.1 | Compatibilidad con fechas y horas de Java |
| IntelliJ IDEA | — | Entorno de desarrollo |
| Git | — | Control de versiones |
| GitHub | — | Alojamiento del repositorio |

Las operaciones criptográficas utilizan las API de seguridad estándar de Java.

---

## 🚀 Primeros pasos

### Requisitos previos

- JDK 17.
- Apache Maven 3.8.6 o compatible.
- Git.
- IntelliJ IDEA (opcional, para desarrollo).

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

### Ejecutar las pruebas

```bash
mvn clean test
```

### Ejecutar la aplicación de consola

La aplicación puede iniciarse mediante Maven:

```bash
mvn exec:java -Dexec.mainClass="com.passwordmanager.Main"
```

Como alternativa, se puede abrir el proyecto en IntelliJ IDEA y ejecutar la clase `Main`.

La aplicación comienza mostrando un menú de selección de idioma.

El menú principal permite acceder a las siguientes opciones:

- Crear un espacio de contraseñas.
- Abrir un espacio de contraseñas existente.
- Eliminar un espacio de contraseñas existente.
- Generar contraseñas.
- Cambiar el idioma de la consola.
- Salir de la aplicación.

Después de desbloquear correctamente el espacio de contraseñas, el usuario puede acceder al menú privado para gestionar sus credenciales guardadas.

---

## 📌 Alcance de la versión y desarrollo futuro

La versión `v0.1.0` establece el núcleo funcional de la aplicación Java y su consola interactiva bilingüe.

Las siguientes etapas de desarrollo están planificadas de la siguiente manera:

| Versión | Orientación prevista |
|---|---|
| `v0.1.0` | Aplicación inicial de consola Java y funcionalidades principales de gestión de contraseñas. |
| `v0.2.0` | Mejora de la presentación de la CLI, ejecución independiente y empaquetado como ejecutable. |
| `v0.3.0` | Interfaz gráfica basada en Flutter y desarrollo multiplataforma. |

Estos son objetivos de desarrollo, no funcionalidades incluidas en esta versión.

---

## ⚠️ Aviso

Este proyecto tiene fines educativos y no es un gestor de contraseñas preparado para producción.

No lo utilices para almacenar contraseñas reales, información financiera ni otros datos sensibles.

Aunque la aplicación implementa cifrado, verificación de contraseñas, autenticación y persistencia cifrada de credenciales, estos mecanismos no han sido sometidos a una auditoría o certificación de seguridad independiente.

Antes de considerar su uso en producción serían necesarias revisiones de seguridad adicionales, más pruebas, mecanismos de recuperación y evaluaciones específicas de cada plataforma.

---

## 📄 Licencia

La licencia del proyecto todavía no ha sido definida.

Hasta que se incorpore una licencia al repositorio, todos los derechos permanecen en manos del titular de los derechos de autor. No debe suponerse que existen permisos para redistribuir, modificar o utilizar comercialmente el proyecto.