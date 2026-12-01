# EduFix - Backend

Backend del proyecto EduFix. Está formado por dos microservicios Spring Boot independientes que exponen una API REST y guardan sus datos en bases de datos MySQL separadas.

## Integrantes

- Rodrigo Pérez
- Héctor Villacura

## Repositorios y planificación

- Aplicación Android: [ironpi1/EduFix](https://github.com/ironpi1/EduFix)
- Backend: [hector-941D/EduFix-Back](https://github.com/hector-941D/EduFix-Back)
- Tablero Trello: [Caso Desarrollo Móvil](https://trello.com/b/qubNraLq/caso-desarrollo-movil)

## Microservicios

| Servicio | Carpeta | Puerto | Base de datos | Entidad principal |
|---|---|---:|---|---|
| Usuarios | `EduFix/` | 8081 | `usuarios_db` | `Usuario` |
| Tickets | `Ticket/` | 8082 | `tickets_db` | `Ticket` |

### Usuarios

Administra el registro, inicio de sesión y consulta de usuarios. La entidad `Usuario` contiene `id`, `rut`, `nombre`, `contrasena` y `rol`. La contraseña se guarda con BCrypt. Las respuestas de la API no incluyen el hash: el campo `contrasena` se devuelve vacío.

### Tickets

Administra reportes con los campos `id`, `titulo`, `ubicacion`, `descripcion`, `estado` e `imagenUri`. Los tickets nuevos usan el estado `Pendiente` cuando no se especifica otro. `imagenUri` es texto largo en la base de datos; el cliente puede enviar contenido Base64 como texto si necesita guardar una imagen.

## Requisitos

- Java 21.
- MySQL en ejecución.
- Permisos de MySQL para crear las bases `usuarios_db` y `tickets_db` si todavía no existen.

Los valores de conexión de desarrollo están en `EduFix/src/main/resources/application.properties` y `Ticket/src/main/resources/application.properties`. Ambos servicios usan actualmente el usuario `root` sin contraseña; cambia estos valores si tu configuración local es distinta. No uses esas credenciales de desarrollo en producción.

## Cómo ejecutar

Abre dos terminales desde la carpeta raíz del repositorio. Asegúrate primero de que MySQL esté iniciado.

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

Terminal 1:

```bash
cd EduFix
./mvnw spring-boot:run
```

Terminal 2:

```bash
cd Ticket
./mvnw spring-boot:run
```

La API de usuarios queda disponible en `http://localhost:8081` y la de tickets en `http://localhost:8082`. La configuración crea las bases de datos automáticamente cuando el usuario de MySQL tiene permisos para hacerlo.

## Endpoints

Todas las rutas usan JSON. Envía `Content-Type: application/json` cuando la petición incluya un cuerpo.

### Usuarios — puerto 8081

| Método | Ruta | Descripción | Cuerpo |
|---|---|---|---|
| `POST` | `/api/usuarios` | Registra un usuario. Responde `201`; si el RUT ya existe, `400`. | `{"rut":"12345678-9","nombre":"Ana","contrasena":"clave","rol":"alumno"}` |
| `POST` | `/api/usuarios/login` | Inicia sesión. Responde `200` o `401` si las credenciales no son válidas. | `{"rut":"12345678-9","contrasena":"clave"}` |
| `GET` | `/api/usuarios` | Lista los usuarios. | — |
| `GET` | `/api/usuarios/{rut}` | Busca por RUT. Responde `404` si no existe. | — |
| `PUT` | `/api/usuarios/{rut}` | Actualiza el nombre, rol y, si se envía, contraseña. Responde `404` si no existe. | `{"rut":"12345678-9","nombre":"Ana","contrasena":"nueva-clave","rol":"alumno"}` |
| `DELETE` | `/api/usuarios/{rut}` | Elimina por RUT. Responde `204` o `404` si no existe. | — |

### Tickets — puerto 8082

| Método | Ruta | Descripción | Cuerpo |
|---|---|---|---|
| `GET` | `/api/tickets` | Lista los tickets. | — |
| `GET` | `/api/tickets/{id}` | Busca un ticket por su ID. Responde `404` si no existe. | — |
| `POST` | `/api/tickets` | Crea un ticket. `titulo` y `ubicacion` no pueden estar vacíos; el estado predeterminado es `Pendiente`. Responde `201` o `400` si falla la validación. | `{"titulo":"Fuga de agua","ubicacion":"Sala 1","descripcion":"Revisar llave","imagenUri":null}` |
| `PUT` | `/api/tickets/{id}` | Actualiza los datos del ticket. Responde `404` si no existe y `400` si el título o la ubicación están vacíos. | `{"titulo":"Fuga de agua","ubicacion":"Sala 1","descripcion":"Revisar llave","estado":"Pendiente","imagenUri":null}` |
| `PATCH` | `/api/tickets/{id}/estado` | Cambia el estado. Los valores aceptados son `Pendiente` y `Resuelto`; responde `400` para otro valor y `404` si no existe el ticket. | `{"estado":"Resuelto"}` |
| `DELETE` | `/api/tickets/{id}` | Elimina el ticket. Responde `204`. | — |

## Ejecutar las pruebas

Cada microservicio tiene sus propias pruebas. Una vez que los directorios `target/` hayan sido retirados del seguimiento de Git, ejecuta en cada carpeta:

```powershell
.\mvnw.cmd clean test
```

En macOS o Linux, usa `./mvnw clean test`.
