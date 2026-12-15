# Backend de gestión de proyectos, skills y usuarios

**Asignatura:** Herramientas Informaticas

**Docente:** Jhostin Vacacela

**Estudiante:** Sebastian Sarmiento

**Semestre:** Tercer semestre

## 1. Descripción

API REST que permite administrar proyectos, las habilidades (skills) que cada proyecto requiere y los usuarios asignados a cada skill. Los datos se guardan en una base de datos PostgreSQL.

Relación entre los datos:

```
Proyecto  →  Skills  →  Usuarios
(1 proyecto tiene varias skills, y cada skill tiene varios usuarios)
```

## 2. Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| Kotlin | Lenguaje de programación |
| Spring Boot 3.5 | Framework del backend (API REST) |
| Spring Data JPA / Hibernate | Acceso a la base de datos |
| PostgreSQL | Base de datos |
| Flyway | Control de versiones de la base de datos (migraciones) |
| Bean Validation | Validación de los datos recibidos |
| Maven | Gestión de dependencias y compilación |
| Testcontainers | Pruebas con base de datos real (requiere Docker) |
| GitHub Actions | Compilación y pruebas automáticas |

## 3. Estructura del proyecto

```
src/main/kotlin/.../
├── controller/   Endpoints de la API
├── service/      Lógica de negocio
├── repository/   Acceso a la base de datos
├── model/        Entidades (tablas)
├── dto/          Objetos de entrada y salida de la API
├── exception/    Manejo de errores
└── config/       Configuración (CORS)
src/main/resources/db/migration/   Migraciones SQL (Flyway) que crean y modifican las tablas
```

## 4. Requisitos para ejecutarlo

- JDK 17 o superior (Maven no hace falta instalarlo: el proyecto incluye el Maven Wrapper `mvnw`)
- PostgreSQL con una base de datos llamada `tercer_semestre`
- IntelliJ IDEA (o cualquier IDE con soporte Maven)

## 5. Cómo ejecutarlo

1. Crear la base de datos vacía:
   ```sql
   CREATE DATABASE tercer_semestre;
   ```
2. Abrir la carpeta del proyecto en IntelliJ y esperar a que Maven descargue las dependencias.
3. Ejecutar la clase `ProyectoTercerSemestreBackendApplication`.
4. La API queda disponible en `http://localhost:8081`.

Las tablas se crean automáticamente al iniciar la aplicación mediante las migraciones de `src/main/resources/db/migration` (`V1`: tablas, `V2`: skills únicas por proyecto). Una migración ya aplicada **nunca se edita**: los cambios nuevos van en un archivo nuevo (`V3__...sql`).

**Configuración de la base de datos.** Por defecto se usa el usuario `postgres` con la contraseña `postgres` en `localhost:5432`. Si tu PostgreSQL tiene otros datos, define estas variables de entorno antes de ejecutar (en IntelliJ: Run → Edit Configurations → Environment variables):

```
DB_USER=tu_usuario
DB_PASSWORD=tu_contraseña
```

Si prefieres usar Docker, `docker compose up -d` levanta un PostgreSQL ya configurado con los valores por defecto.

## 6. Cómo probar la API

Abrir el archivo `requests.http` en IntelliJ y ejecutar las peticiones en orden con el botón verde de cada bloque. Incluye ejemplos de creación, consulta, actualización, borrado y casos de error.

## 7. Endpoints

| Recurso | Ruta base |
|---|---|
| Proyectos | `/project` |
| Skills | `/skills` |
| Usuarios | `/users` |
| Proyectos con sus skills y usuarios | `GET /projectSkills` |

Cada recurso permite: listar (`GET`), consultar por id (`GET /{id}`), crear (`POST`), reemplazar (`PUT /{id}`), modificar parcialmente (`PATCH /{id}`) y eliminar (`DELETE /{id}`).

**Códigos de respuesta**

| Código | Significado |
|---|---|
| 200 | Operación correcta |
| 201 | Registro creado |
| 204 | Registro eliminado |
| 400 | Datos inválidos o referencia a un registro que no existe |
| 404 | Registro no encontrado |
| 409 | Correo duplicado, skill repetida en el mismo proyecto, o registro con dependencias (por ejemplo, un proyecto que aún tiene skills) |

## 8. Validaciones y reglas implementadas

- El título del proyecto y el nombre del usuario son obligatorios.
- El correo del usuario debe tener formato válido y no puede repetirse.
- El estado del usuario solo admite `ACTIVE` o `INACTIVE`.
- No se puede crear una skill de un proyecto inexistente, ni un usuario de una skill inexistente.
- No se puede eliminar un proyecto que tiene skills, ni una skill que tiene usuarios.
- Una skill no puede repetirse (misma descripción) dentro de un mismo proyecto.
- El presupuesto (`estimate`) admite hasta 10 dígitos enteros y 2 decimales.
- Los errores de validación y de negocio se devuelven en un mismo formato JSON (`status`, `message`, `details`). Si el JSON enviado es inválido, el mensaje indica el campo con problema.

## 9. Pruebas

```
./mvnw verify          # en Windows: mvnw.cmd verify
```

El test de integración usa Testcontainers y necesita Docker. Si Docker no está instalado, el test se omite automáticamente.