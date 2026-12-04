[README-backend.md](https://github.com/user-attachments/files/35885531/README-backend.md)
# TrackDev — Backend

API REST de **TrackDev**, una aplicación web para el **control de horas, costos y rentabilidad en proyectos de software**.
La interfaz web está en [vickott/TrackDev-frontend](https://github.com/vickott/TrackDev-frontend).

Trabajo Práctico Integrador de la Tecnicatura Universitaria en Programación (2026).
Autores: **Pablo Bossio** y **Victoria Basso Peretti**.

---

## Qué hace

Permite registrar clientes, proyectos, módulos, tareas y perfiles de desarrolladores. Cada tarea se **asigna a un operador** y recibe una **estimación** de horas; después se cargan las **horas reales** trabajadas. Con esos datos la API calcula desvíos (estimado vs. real), costo y rentabilidad por proyecto, y genera **alertas** cuando una tarea o un proyecto consume el 80 % (advertencia) o el 100 % (crítico) de las horas o del costo estimado.

### Reglas de negocio principales

- No se pueden cargar horas reales sobre una tarea **sin estimación**.
- El **costo por hora se congela** al cargar cada registro: si después cambia el costo del perfil, los registros anteriores no se modifican.
- Una estimación **no se puede modificar** si la tarea ya tiene horas cargadas.
- Los proyectos **cancelados o finalizados** no se pueden editar ni recibir módulos nuevos. Un proyecto cancelado puede reactivarse.
- Clientes, perfiles y usuarios no se borran: se **desactivan** (y los clientes pueden reactivarse).

### Roles

| Rol | Permisos |
|---|---|
| **ADMIN** | Crea, edita y desactiva clientes, proyectos, módulos, tareas, estimaciones, perfiles y usuarios. Consulta reportes, alertas y las horas de todo el equipo. |
| **OPERADOR** | Consulta sus tareas asignadas y carga, edita o elimina sus propias horas. |

---

## Tecnologías

- **Java 21** y **Spring Boot 4.1**
- Spring Web, Spring Data JPA (Hibernate) y Bean Validation
- **Spring Security** con autenticación por **JWT** (jjwt)
- **PostgreSQL** como base de datos
- **Flyway** para las migraciones
- Lombok y Maven

---

## Cómo levantarlo

### Requisitos

- JDK 21 o superior
- PostgreSQL (probado con la versión 17)
- No hace falta instalar Maven: el proyecto incluye el *wrapper* (`mvnw`)

### 1. Crear la base de datos

Con pgAdmin o `psql`, como usuario administrador de PostgreSQL:

```sql
CREATE USER controlhoras_app WITH PASSWORD 'admin';
CREATE DATABASE controlhoras OWNER controlhoras_app;
```

Las tablas **no** se crean a mano: las crea Flyway al iniciar la aplicación.

### 2. Ejecutar

```bash
git clone https://github.com/PabloBossio/TrackDev.git
cd TrackDev
./mvnw spring-boot:run        # en Windows: mvnw.cmd spring-boot:run
```

También se puede abrir el proyecto en IntelliJ IDEA y ejecutar `ControlApplication`.

La API queda disponible en **http://localhost:8080/api**.

### 3. Primer ingreso

La migración inicial crea un usuario administrador:

| Email | Contraseña |
|---|---|
| `admin@trackdev.com` | `admin1234` |

Es solo para uso local: conviene cambiarla en cualquier otro entorno. Los demás usuarios los crea el administrador.

### Configuración

Todos los valores se pueden cambiar con variables de entorno (entre paréntesis, el valor por defecto):

| Variable | Para qué sirve |
|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME` | Conexión a PostgreSQL (`localhost`, `5432`, `controlhoras`) |
| `DB_USERNAME`, `DB_PASSWORD` | Usuario de la base (`controlhoras_app`, `admin`) |
| `SERVER_PORT` | Puerto de la API (`8080`) |
| `JWT_SECRET` | Clave para firmar los tokens. **Cambiarla fuera del entorno local** |
| `JWT_EXPIRATION_MS` | Duración del token (`86400000`, 24 horas) |
| `CORS_ALLOWED_ORIGINS` | Orígenes permitidos para el frontend (`http://localhost:3000,http://localhost:5173`) |

---

## Estructura del proyecto

```
src/main/java/com/Trackdev/control/
├── Controller/   Endpoints REST
├── Service/      Lógica y reglas de negocio
├── Repository/   Acceso a datos (Spring Data JPA)
├── Entity/       Entidades JPA y enumerados de estados y roles
├── Dto/          Objetos de entrada y salida de la API
├── Mapper/       Conversión entre entidades y DTOs
├── Security/     Filtro y servicio de JWT
├── Config/       Configuración de seguridad y CORS
└── Exception/    Excepciones propias y manejo global de errores

src/main/resources/
├── application.yml
└── db/migration/ Migraciones de Flyway (V1 tablas, V2 administrador inicial, V3 asignación de tareas)
```

---

## API

Todos los endpoints, salvo el login, requieren el encabezado `Authorization: Bearer <token>`.

| Recurso | Endpoints principales |
|---|---|
| Autenticación | `POST /api/auth/login` → devuelve el token y los datos del usuario |
| Perfiles | `GET`, `POST /api/perfiles` · `PUT`, `DELETE /api/perfiles/{id}` |
| Usuarios | `GET`, `POST /api/usuarios` · `PUT`, `DELETE /api/usuarios/{id}` |
| Clientes | `GET`, `POST /api/clientes` · `PUT`, `DELETE /api/clientes/{id}` · `PATCH /api/clientes/{id}/reactivar` |
| Proyectos | `GET`, `POST /api/proyectos` · `GET`, `PUT /api/proyectos/{id}` · `PATCH /api/proyectos/{id}/cancelar` · `PATCH /api/proyectos/{id}/reactivar` |
| Módulos | `GET /api/modulos?proyectoId=` · `POST /api/modulos` · `PUT`, `DELETE /api/modulos/{id}` |
| Tareas | `GET /api/tareas?moduloId=` · `GET /api/tareas/disponibles` · `GET /api/tareas/mias` · `POST /api/tareas` · `PUT`, `DELETE /api/tareas/{id}` |
| Estimación | `GET`, `POST`, `PUT`, `DELETE /api/tareas/{tareaId}/estimacion` |
| Registros de horas | `GET /api/registros-tiempo?tareaId=` · `GET /api/registros-tiempo/mios` · `GET /api/registros-tiempo/todos` (filtros `desde`, `hasta`, `proyectoId`, `usuarioId`) · `POST /api/registros-tiempo` · `PUT`, `DELETE /api/registros-tiempo/{id}` |
| Reportes | `GET /api/reportes/proyectos/{id}/rentabilidad` · `GET /api/reportes/{proyectos\|modulos\|tareas}/{id}/desvio` |
| Alertas | `GET /api/alertas` |

### Errores

Los errores se devuelven con el formato `{ timestamp, status, error, message }`:

| Código | Cuándo |
|---|---|
| `400` | Datos inválidos |
| `401` / `403` | Sin sesión o sin permiso para la operación |
| `404` | Recurso no encontrado |
| `409` | Se viola una regla de negocio (por ejemplo, cargar horas sin estimación) |
