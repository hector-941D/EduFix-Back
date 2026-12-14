# EduFix: Backend (microservicios Spring Boot)

Backend del proyecto EduFix. Está formado por **dos microservicios Spring Boot independientes** que exponen una API REST. Cada uno tiene su propia base de datos PostgreSQL.

Proyecto de la Evaluación Final Transversal (EFT), asignatura Desarrollo de Aplicaciones Móviles.

## Integrantes

- **Rodrigo Pérez** (`ironpi1`): aplicación Android.
- **Héctor Villacura** (`hector-941D`): backend y microservicios.

## Repositorios y planificación

- Aplicación Android: [ironpi1/EduFix](https://github.com/ironpi1/EduFix)
- Backend: [hector-941D/EduFix-Back](https://github.com/hector-941D/EduFix-Back)
- Tablero Trello: [Caso Desarrollo Móvil](https://trello.com/b/qubNraLq/caso-desarrollo-movil)

## Microservicios

| Servicio | Carpeta | Puerto | Base de datos | Entidad principal |
|---|---|---:|---|---|
| Usuarios | `EduFix/` | 8081 | PostgreSQL (`usuarios_db`) | `Usuario` |
| Tickets | `Ticket/` | 8082 | PostgreSQL (`tickets_db`) | `Ticket` |

### Usuarios (`EduFix/`)
Registro, inicio de sesión, recuperación y cambio de contraseña, gestión de usuarios y roles.

- `Usuario`: `id`, `rut`, `nombre`, `contrasena`, `rol`, `debeCambiarContrasena`.
- Las contraseñas se guardan con **BCrypt**. Ninguna respuesta de la API devuelve el hash: el campo `contrasena` sale vacío.
- Al arrancar, `DataInitializer` crea un administrador inicial si no existe (ver más abajo).

### Tickets (`Ticket/`)
Reportes de incidencias.

- `Ticket`: `id`, `titulo`, `ubicacion`, `descripcion`, `estado`, `imagenUri`, `creadoPor`.
- El estado predeterminado es `Pendiente`. Valores válidos: `Pendiente`, `En proceso`, `Resuelto`.
- `imagenUri` admite texto largo: la app envía la imagen codificada en **Base64**.

### Roles (`Rol`, enum)

| Rol | Permisos en tickets | Permisos en usuarios |
|---|---|---|
| `SOLICITANTE` | Crear y ver sus tickets | Ninguno |
| `MANTENIMIENTO` | Ver todos y cambiar estado | Ninguno |
| `SUPERVISOR` | Ver todos y cambiar estado | Ninguno |
| `ADMINISTRADOR` | Todo, incluido eliminar | Listar, cambiar rol |

El rol llega en el header `X-Rol`. Un rol inexistente o sin permiso responde `403` con `{"error": "Sin permisos"}`.

> Es un control simple para la demostración: no hay tokens ni JWT. En producción debería reemplazarse por autenticación real.

## Requisitos

- **Java 21**.
- **Maven** (o el wrapper `mvnw` incluido).
- **PostgreSQL** en ejecución, con una base por servicio (`usuarios_db` y `tickets_db`).

### Variables de entorno

Los dos servicios leen su configuración de `application.yaml` con estas variables:

| Variable | Uso | Ejemplo |
|---|---|---|
| `DB_URL` | Conexión JDBC | `jdbc:postgresql://localhost:5432/usuarios_db` |
| `DB_USERNAME` | Usuario de la base | `postgres` |
| `DB_PASSWORD` | Contraseña de la base | `********` |
| `PORT` | Puerto HTTP (opcional) | `8081` |
| `CORS_ORIGINS` | Orígenes permitidos (opcional) | `http://localhost:3000` |

También puedes poner estas variables en un archivo `.env` (o `.env.properties`) dentro de la carpeta del servicio. Ese archivo **no** se sube al repositorio.

Las tablas se crean solas al arrancar (`ddl-auto: update`).

## Ejecución en local

Abre dos terminales en la carpeta raíz del repositorio y asegúrate de que PostgreSQL esté iniciado.

### Windows (PowerShell)

Terminal 1:
```powershell
cd EduFix
.\mvnw.cmd spring-boot:run
```

Terminal 2:
```powershell
cd Ticket
.\mvnw.cmd spring-boot:run
```

### macOS o Linux

```bash
cd EduFix && ./mvnw spring-boot:run     # Terminal 1
cd Ticket && ./mvnw spring-boot:run     # Terminal 2
```

Servicios locales:
- Usuarios: `http://localhost:8081`
- Tickets: `http://localhost:8082`

## Despliegue en Render (Docker)

Cada servicio tiene su `Dockerfile`: compila con Maven y Java 21, y ejecuta solo el `.jar` en una imagen liviana.

En Render, crea **un Web Service por microservicio**, apuntando a la carpeta correspondiente (`EduFix/` o `Ticket/`), y configura las variables `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`.

URLs de producción usadas por la app:
- Usuarios: `https://edufix-back.onrender.com/`
- Tickets: `https://edufix-back-ticket.onrender.com/`

Cada servicio expone un endpoint de salud (`/api/health`) para comprobar que está activo.

> El plan gratuito de Render se duerme tras un rato sin uso y tarda cerca de un minuto en despertar. Revísalo antes de una demostración.

## Administrador inicial

Al arrancar, si no existe, se crea:
- RUT: `admin@edufix`
- Contraseña: `Admin123`
- Rol: `ADMINISTRADOR`

Solo para desarrollo y demostración. Cámbiala antes de cualquier uso real.

## Endpoints

Todas las rutas usan JSON. Envía `Content-Type: application/json` cuando haya cuerpo.

### Usuarios — puerto 8081

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/usuarios` | Registra un usuario (siempre `SOLICITANTE`). | `201`, `400` si el RUT ya existe |
| `POST` | `/api/usuarios/login` | Inicia sesión. | `200`, `401` |
| `POST` | `/api/usuarios/recuperar` | Genera una clave temporal. | `200` con `contrasenaTemporal`, `404` |
| `PUT` | `/api/usuarios/{rut}/contrasena` | Cambia la contraseña con la actual. | `200`, `401`, `400` si la nueva es corta, `404` |
| `GET` | `/api/usuarios` | Lista usuarios. Requiere `ADMINISTRADOR`. | `200`, `403` |
| `GET` | `/api/usuarios/{rut}` | Busca por RUT. | `200`, `404` |
| `PUT` | `/api/usuarios/{rut}` | Actualiza nombre, rol y contraseña opcional. | `200`, `404` |
| `PUT` | `/api/usuarios/{rut}/rol` | Cambia el rol. Requiere `ADMINISTRADOR`. | `200`, `400` si el rol no existe, `403`, `404` |
| `DELETE` | `/api/usuarios/{rut}` | Elimina por RUT. | `204`, `404` |

Ejemplo de registro:
```json
{"rut":"12345678-9","nombre":"Ana","contrasena":"clave1234","rol":"SOLICITANTE"}
```

Ejemplo de login:
```json
{"rut":"12345678-9","contrasena":"clave1234"}
```

### Tickets — puerto 8082

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `GET` | `/api/tickets` | Lista tickets. Acepta `?creadoPor={rut}`. | `200` |
| `GET` | `/api/tickets/{id}` | Busca por ID. | `200`, `404` |
| `POST` | `/api/tickets` | Crea un ticket. `titulo` y `ubicacion` son obligatorios. | `201`, `400` |
| `PUT` | `/api/tickets/{id}` | Actualiza el ticket completo. | `200`, `400`, `404` |
| `PATCH` | `/api/tickets/{id}/estado` | Cambia el estado. Requiere `X-Rol` con permiso. | `200`, `400` si el estado no es válido, `403`, `404` |
| `DELETE` | `/api/tickets/{id}` | Elimina. Requiere `ADMINISTRADOR` en `X-Rol`. | `204`, `403` |

Ejemplo de creación:
```json
{"titulo":"Fuga de agua","ubicacion":"Sala 1","descripcion":"Revisar llave","creadoPor":"12345678-9","imagenUri":null}
```

Ejemplo de cambio de estado (header `X-Rol: MANTENIMIENTO`):
```json
{"estado":"Resuelto"}
```

## Pruebas

Cada microservicio tiene sus propias pruebas (JUnit y Mockito) para servicios y controladores. Ejecútalas en cada carpeta:

```powershell
.\mvnw.cmd clean test
```

En macOS o Linux, usa `./mvnw clean test`.

## Colección de Postman

> Completar: agregar la colección exportada en `postman/EduFix.postman_collection.json` y cita aquí su ubicación.

## Estructura de cada microservicio

```
EduFix/ (o Ticket/)
├── Dockerfile
├── pom.xml
└── src/main
    ├── java/com/EduFix/...
    │   ├── Config/        # DataInitializer (administrador inicial)
    │   ├── Controller/    # Endpoints REST
    │   ├── Model/         # Entidades y enum Rol
    │   ├── Repository/    # Acceso a datos (Spring Data JPA)
    │   ├── Service/       # Lógica de negocio y validaciones
    │   └── salud/         # Endpoint de salud para Render
    └── resources/application.yaml
```# EduFix: Backend (microservicios Spring Boot)

Backend del proyecto EduFix. Está formado por **dos microservicios Spring Boot independientes** que exponen una API REST. Cada uno tiene su propia base de datos PostgreSQL.

Proyecto de la Evaluación Final Transversal (EFT), asignatura Desarrollo de Aplicaciones Móviles.

## Integrantes

- **Rodrigo Pérez** (`ironpi1`): aplicación Android.
- **Héctor Villacura** (`hector-941D`): backend y microservicios.

## Repositorios y planificación

- Aplicación Android: [ironpi1/EduFix](https://github.com/ironpi1/EduFix)
- Backend: [hector-941D/EduFix-Back](https://github.com/hector-941D/EduFix-Back)
- Tablero Trello: [Caso Desarrollo Móvil](https://trello.com/b/qubNraLq/caso-desarrollo-movil)

## Microservicios

| Servicio | Carpeta | Puerto | Base de datos | Entidad principal |
|---|---|---:|---|---|
| Usuarios | `EduFix/` | 8081 | PostgreSQL (`usuarios_db`) | `Usuario` |
| Tickets | `Ticket/` | 8082 | PostgreSQL (`tickets_db`) | `Ticket` |

### Usuarios (`EduFix/`)
Registro, inicio de sesión, recuperación y cambio de contraseña, gestión de usuarios y roles.

- `Usuario`: `id`, `rut`, `nombre`, `contrasena`, `rol`, `debeCambiarContrasena`.
- Las contraseñas se guardan con **BCrypt**. Ninguna respuesta de la API devuelve el hash: el campo `contrasena` sale vacío.
- Al arrancar, `DataInitializer` crea un administrador inicial si no existe (ver más abajo).

### Tickets (`Ticket/`)
Reportes de incidencias.

- `Ticket`: `id`, `titulo`, `ubicacion`, `descripcion`, `estado`, `imagenUri`, `creadoPor`.
- El estado predeterminado es `Pendiente`. Valores válidos: `Pendiente`, `En proceso`, `Resuelto`.
- `imagenUri` admite texto largo: la app envía la imagen codificada en **Base64**.

### Roles (`Rol`, enum)

| Rol | Permisos en tickets | Permisos en usuarios |
|---|---|---|
| `SOLICITANTE` | Crear y ver sus tickets | Ninguno |
| `MANTENIMIENTO` | Ver todos y cambiar estado | Ninguno |
| `SUPERVISOR` | Ver todos y cambiar estado | Ninguno |
| `ADMINISTRADOR` | Todo, incluido eliminar | Listar, cambiar rol |

El rol llega en el header `X-Rol`. Un rol inexistente o sin permiso responde `403` con `{"error": "Sin permisos"}`.

> Es un control simple para la demostración: no hay tokens ni JWT. En producción debería reemplazarse por autenticación real.

## Requisitos

- **Java 21**.
- **Maven** (o el wrapper `mvnw` incluido).
- **PostgreSQL** en ejecución, con una base por servicio (`usuarios_db` y `tickets_db`).

### Variables de entorno

Los dos servicios leen su configuración de `application.yaml` con estas variables:

| Variable | Uso | Ejemplo |
|---|---|---|
| `DB_URL` | Conexión JDBC | `jdbc:postgresql://localhost:5432/usuarios_db` |
| `DB_USERNAME` | Usuario de la base | `postgres` |
| `DB_PASSWORD` | Contraseña de la base | `********` |
| `PORT` | Puerto HTTP (opcional) | `8081` |
| `CORS_ORIGINS` | Orígenes permitidos (opcional) | `http://localhost:3000` |

También puedes poner estas variables en un archivo `.env` (o `.env.properties`) dentro de la carpeta del servicio. Ese archivo **no** se sube al repositorio.

Las tablas se crean solas al arrancar (`ddl-auto: update`).

## Ejecución en local

Abre dos terminales en la carpeta raíz del repositorio y asegúrate de que PostgreSQL esté iniciado.

### Windows (PowerShell)

Terminal 1:
```powershell
cd EduFix
.\mvnw.cmd spring-boot:run
```

Terminal 2:
```powershell
cd Ticket
.\mvnw.cmd spring-boot:run
```

### macOS o Linux

```bash
cd EduFix && ./mvnw spring-boot:run     # Terminal 1
cd Ticket && ./mvnw spring-boot:run     # Terminal 2
```

Servicios locales:
- Usuarios: `http://localhost:8081`
- Tickets: `http://localhost:8082`

## Despliegue en Render (Docker)

Cada servicio tiene su `Dockerfile`: compila con Maven y Java 21, y ejecuta solo el `.jar` en una imagen liviana.

En Render, crea **un Web Service por microservicio**, apuntando a la carpeta correspondiente (`EduFix/` o `Ticket/`), y configura las variables `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`.

URLs de producción usadas por la app:
- Usuarios: `https://edufix-back.onrender.com/`
- Tickets: `https://edufix-back-ticket.onrender.com/`

Cada servicio expone un endpoint de salud (`/api/health`) para comprobar que está activo.

> El plan gratuito de Render se duerme tras un rato sin uso y tarda cerca de un minuto en despertar. Revísalo antes de una demostración.

## Administrador inicial

Al arrancar, si no existe, se crea:
- RUT: `admin@edufix`
- Contraseña: `Admin123`
- Rol: `ADMINISTRADOR`

Solo para desarrollo y demostración. Cámbiala antes de cualquier uso real.

## Endpoints

Todas las rutas usan JSON. Envía `Content-Type: application/json` cuando haya cuerpo.

### Usuarios — puerto 8081

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `POST` | `/api/usuarios` | Registra un usuario (siempre `SOLICITANTE`). | `201`, `400` si el RUT ya existe |
| `POST` | `/api/usuarios/login` | Inicia sesión. | `200`, `401` |
| `POST` | `/api/usuarios/recuperar` | Genera una clave temporal. | `200` con `contrasenaTemporal`, `404` |
| `PUT` | `/api/usuarios/{rut}/contrasena` | Cambia la contraseña con la actual. | `200`, `401`, `400` si la nueva es corta, `404` |
| `GET` | `/api/usuarios` | Lista usuarios. Requiere `ADMINISTRADOR`. | `200`, `403` |
| `GET` | `/api/usuarios/{rut}` | Busca por RUT. | `200`, `404` |
| `PUT` | `/api/usuarios/{rut}` | Actualiza nombre, rol y contraseña opcional. | `200`, `404` |
| `PUT` | `/api/usuarios/{rut}/rol` | Cambia el rol. Requiere `ADMINISTRADOR`. | `200`, `400` si el rol no existe, `403`, `404` |
| `DELETE` | `/api/usuarios/{rut}` | Elimina por RUT. | `204`, `404` |

Ejemplo de registro:
```json
{"rut":"12345678-9","nombre":"Ana","contrasena":"clave1234","rol":"SOLICITANTE"}
```

Ejemplo de login:
```json
{"rut":"12345678-9","contrasena":"clave1234"}
```

### Tickets — puerto 8082

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `GET` | `/api/tickets` | Lista tickets. Acepta `?creadoPor={rut}`. | `200` |
| `GET` | `/api/tickets/{id}` | Busca por ID. | `200`, `404` |
| `POST` | `/api/tickets` | Crea un ticket. `titulo` y `ubicacion` son obligatorios. | `201`, `400` |
| `PUT` | `/api/tickets/{id}` | Actualiza el ticket completo. | `200`, `400`, `404` |
| `PATCH` | `/api/tickets/{id}/estado` | Cambia el estado. Requiere `X-Rol` con permiso. | `200`, `400` si el estado no es válido, `403`, `404` |
| `DELETE` | `/api/tickets/{id}` | Elimina. Requiere `ADMINISTRADOR` en `X-Rol`. | `204`, `403` |

Ejemplo de creación:
```json
{"titulo":"Fuga de agua","ubicacion":"Sala 1","descripcion":"Revisar llave","creadoPor":"12345678-9","imagenUri":null}
```

Ejemplo de cambio de estado (header `X-Rol: MANTENIMIENTO`):
```json
{"estado":"Resuelto"}
```

## Pruebas

Cada microservicio tiene sus propias pruebas (JUnit y Mockito) para servicios y controladores. Ejecútalas en cada carpeta:

```powershell
.\mvnw.cmd clean test
```

En macOS o Linux, usa `./mvnw clean test`.

## Colección de Postman

> Completar: agregar la colección exportada en `postman/EduFix.postman_collection.json` y cita aquí su ubicación.

## Estructura de cada microservicio

```
EduFix/ (o Ticket/)
├── Dockerfile
├── pom.xml
└── src/main
    ├── java/com/EduFix/...
    │   ├── Config/        # DataInitializer (administrador inicial)
    │   ├── Controller/    # Endpoints REST
    │   ├── Model/         # Entidades y enum Rol
    │   ├── Repository/    # Acceso a datos (Spring Data JPA)
    │   ├── Service/       # Lógica de negocio y validaciones
    │   └── salud/         # Endpoint de salud para Render
    └── resources/application.yaml
```
