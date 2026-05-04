# Análisis del Proyecto: Academia Backend

## 1. Descripción General

API REST desarrollada con **Spring Boot 4.0.6** y **Java 25** para la gestión de una academia educativa. Permite administrar estudiantes, cursos y matrículas con sus respectivos detalles.

---

## 2. Stack Tecnológico

| Tecnología | Versión | Scope | Uso |
|---|---|---|---|
| Java | 25 | - | Lenguaje base |
| Spring Boot | 4.0.6 | - | Framework principal |
| Spring Web MVC | managed by Boot | compile | Capa REST (controllers, serialización HTTP) |
| Spring Data JPA | managed by Boot | compile | Persistencia y acceso a datos |
| Spring Validation | managed by Boot | compile | Validación de requests con `@Valid` |
| Hibernate | managed by Boot | compile | Implementación JPA (ORM) |
| Jackson | managed by Boot | compile | Serialización/deserialización JSON |
| PostgreSQL Driver | managed by Boot | runtime | Conexión a base de datos PostgreSQL |
| Lombok | managed by Boot | compile (APT) | Reducción de boilerplate (getters, constructores, etc.) |
| Spring Boot DevTools | managed by Boot | runtime | Recarga automática en desarrollo |
| Spring Boot Test (JPA) | managed by Boot | test | Tests de integración con JPA |
| Spring Boot Test (Web) | managed by Boot | test | Tests de capa web (MockMvc) |

---

## 3. Arquitectura

El proyecto sigue una arquitectura en capas clásica:

```
Controller  →  Service  →  Repository  →  Base de datos
     ↑              ↑
    DTO           Entity
```

### Capas

| Capa | Paquete | Responsabilidad |
|---|---|---|
| Controller | `controller` | Expone endpoints REST, recibe DTOs, devuelve respuestas HTTP |
| Service | `service` | Lógica de negocio, resolución de entidades, construcción de agregados |
| Repository | `repo` | Acceso a datos via JPA |
| Model | `model` | Entidades JPA |
| DTO | `dto` | Objetos de transferencia de datos |
| Exception | `exception` | Manejo centralizado de errores |

> Los controllers solo conocen su propio service. La lógica de resolución de entidades (buscar Student por ID, buscar Course por ID) vive en `EnrollmentServiceImpl`, no en el controller.

---

## 4. Modelo de Datos

### Diagrama de relaciones

```
https://drive.google.com/file/d/1zRc3xoRfS25Y31q0BddEpfQoczw3b204/view?usp=sharing
```

### Entidades

#### `Student`
| Campo | Tipo | Restricciones |
|---|---|---|
| Id | Long | PK, auto-generado |
| name | String | NOT NULL, max 50 chars |
| lastName | String | NOT NULL, max 50 chars |
| document | String | NOT NULL, solo alfanumérico (DNI) |
| age | byte | NOT NULL |

#### `Course`
| Campo | Tipo | Restricciones |
|---|---|---|
| Id | Long | PK, auto-generado |
| name | String | NOT NULL, max 50 chars |
| acronym | String | NOT NULL, max 10 chars, solo mayúsculas/números |
| state | boolean | NOT NULL |

#### `Enrollment`
| Campo | Tipo | Restricciones |
|---|---|---|
| Id | Long | PK, auto-generado |
| enrollmentDate | LocalDateTime | default: fecha y hora actual (`LocalDateTime.now()`) |
| student | Student | ManyToOne, FK: fk_ingress_provider |
| details | List\<EnrollmentDetail\> | OneToMany, cascade ALL |
| state | boolean | NOT NULL |

#### `EnrollmentDetail`
| Campo | Tipo | Restricciones |
|---|---|---|
| enrollment | Enrollment | PK compuesta (`EnrollmentDetailPK`) |
| course | Course | PK compuesta (`EnrollmentDetailPK`) |
| classRoom | String | - |

> `EnrollmentDetail` usa clave primaria compuesta (`EnrollmentDetailPK`) formada por `enrollment_id` + `course_id`.

---

## 5. Capa de Servicio

### Patrón genérico CRUD

`CRUDImpl<T, ID>` implementa `ICRUD<T, ID>` y centraliza las 5 operaciones básicas para cualquier entidad:

```
ICRUD<T, ID>
    └── CRUDImpl<T, ID>  (abstract)
            ├── StudentServiceImpl   → IStudentService
            └── CourseServiceImpl    → ICourseService
```

#### Comportamiento de `CRUDImpl`

| Método | Comportamiento |
|---|---|
| `save(T)` | Persiste la entidad |
| `update(ID, T)` | Busca por ID (lanza `ModelNotFoundException` si no existe), luego guarda |
| `findAll()` | Retorna todas las entidades |
| `findById(ID)` | Retorna entidad o lanza `ModelNotFoundException` |
| `delete(ID)` | Verifica existencia y elimina, o lanza `ModelNotFoundException` |

### `EnrollmentService`

No extiende `CRUDImpl` — implementa su propia lógica por la complejidad de relaciones:

| Método | Comportamiento |
|---|---|
| `save(EnrollmentDTO)` | Resuelve estudiante y cursos por ID, construye la entidad y persiste con sus detalles en cascada |
| `getCourseStudentMap()` | Retorna `Map<String, List<String>>` con cursos y sus estudiantes usando programación funcional |

---

## 6. DTOs

Implementados como **Java Records** (inmutables). Separan la API pública del modelo de persistencia.

### `StudentDTO`
```json
{
  "idStudent": 1,
  "name": "Juan",
  "lastName": "Perez",
  "document": "12345678",
  "age": 20
}
```

### `CourseDTO`
```json
{
  "idCourse": 1,
  "name": "Matematicas",
  "acronym": "MAT101",
  "state": true
}
```

### `EnrollmentDTO`
```json
{
  "idEnrollment": 1,
  "enrollmentDate": "2026-05-03T10:00:00",
  "studentId": 1,
  "state": true,
  "details": [
    {
      "courseId": 2,
      "classRoom": "A-101"
    }
  ]
}
```

> `enrollmentDate` es opcional en el request. Si se omite, se asigna `LocalDateTime.now()` automáticamente.

### `EnrollmentDetailDTO`
```json
{
  "courseId": 2,
  "classRoom": "A-101"
}
```

> `EnrollmentDTO` y `EnrollmentDetailDTO` usan `@JsonInclude(NON_NULL)` para omitir campos nulos en la respuesta.

---

## 7. Endpoints REST

### Students — `/students`

| Método | Endpoint | Body | Respuesta | Descripción |
|---|---|---|---|---|
| GET | `/students` | — | `200 List<StudentDTO>` | Lista todos |
| GET | `/students/sorted-by-age` | — | `200 List<StudentDTO>` | Lista ordenados por edad DESC |
| GET | `/students/{id}` | — | `200 StudentDTO` | Busca por ID |
| POST | `/students` | `StudentDTO` | `201 StudentDTO` | Crea estudiante |
| PUT | `/students/{id}` | `StudentDTO` | `200 StudentDTO` | Actualiza |
| DELETE | `/students/{id}` | — | `204` | Elimina |

### Courses — `/courses`

| Método | Endpoint | Body | Respuesta | Descripción |
|---|---|---|---|---|
| GET | `/courses` | — | `200 List<CourseDTO>` | Lista todos |
| GET | `/courses/{id}` | — | `200 CourseDTO` | Busca por ID |
| POST | `/courses` | `CourseDTO` | `201 CourseDTO` | Crea curso |
| PUT | `/courses/{id}` | `CourseDTO` | `200 CourseDTO` | Actualiza |
| DELETE | `/courses/{id}` | — | `204` | Elimina |

### Enrollments — `/enrollments`

| Método | Endpoint | Body | Respuesta | Descripción |
|---|---|---|---|---|
| POST | `/enrollments` | `EnrollmentDTO` | `201 EnrollmentDTO` | Crea matrícula con detalles |
| GET | `/enrollments/courses-students` | — | `200 Map<String, List<String>>` | Cursos y sus estudiantes matriculados |

---

## 8. Manejo de Excepciones

Centralizado en `GlobalErrorHandler` (`@RestControllerAdvice`):

| Excepción | HTTP Status | Descripción |
|---|---|---|
| `ModelNotFoundException` | `404 Not Found` | Entidad no encontrada por ID |
| `MethodArgumentNotValidException` | `400 Bad Request` | Fallo en validaciones `@Valid` |
| `Exception` | `500 Internal Server Error` | Cualquier error no controlado |

### Respuesta de error (`CustomErrorResponse`)
```json
{
  "datetime": "2026-04-25T10:30:00",
  "message": "ID NOT FOUND: 99",
  "path": "uri=/students/99"
}
```

---

## 9. Validaciones por DTO

### StudentDTO
| Campo | Validación |
|---|---|
| `name` | `@NotBlank`, `@Size(min=3, max=50)` |
| `lastName` | `@NotBlank`, `@Size(min=3, max=50)` |
| `document` | `@NotBlank`, `@Size(min=3, max=8)`, `@Pattern` alfanumérico |
| `age` | `@NotNull`, `@Positive` |

### CourseDTO
| Campo | Validación |
|---|---|
| `name` | `@NotBlank` |
| `acronym` | `@NotBlank`, `@Size(min=3, max=10)`, `@Pattern` solo mayúsculas/números |
| `state` | `@NotNull` |

### EnrollmentDTO
| Campo | Validación |
|---|---|
| `enrollmentDate` | opcional — si no se envía, toma `LocalDateTime.now()` |
| `studentId` | `@NotNull` |
| `details` | `@NotNull`, `@NotEmpty` (al menos un curso) |
| `state` | `@NotNull` |

### EnrollmentDetailDTO
| Campo | Validación |
|---|---|
| `enrollmentId` | sin validación (se ignora en el request, se resuelve del padre) |
| `courseId` | `@NotNull` |
| `classRoom` | `@NotBlank` |

---

## 10. Ejemplos CURL

> Orden recomendado para probar: crear cursos → crear estudiantes → registrar matrículas → consultar mapa.

### Students

```bash
# Listar todos
curl -X GET http://localhost:8080/students

# Listar ordenados por edad descendente
curl -X GET http://localhost:8080/students/sorted-by-age

# Buscar por ID
curl -X GET http://localhost:8080/students/1

# Crear
curl -X POST http://localhost:8080/students \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Jaime",
    "lastName": "Medina",
    "document": "12345678",
    "age": 22
  }'

# Actualizar
curl -X PUT http://localhost:8080/students/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Jaime",
    "lastName": "Medina",
    "document": "12345678",
    "age": 25
  }'

# Eliminar
curl -X DELETE http://localhost:8080/students/1
```

### Courses

```bash
# Listar todos
curl -X GET http://localhost:8080/courses

# Buscar por ID
curl -X GET http://localhost:8080/courses/1

# Crear
curl -X POST http://localhost:8080/courses \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Programación",
    "acronym": "PROG",
    "state": true
  }'

# Actualizar
curl -X PUT http://localhost:8080/courses/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Programación Avanzada",
    "acronym": "PROG",
    "state": true
  }'

# Eliminar
curl -X DELETE http://localhost:8080/courses/1
```

### Enrollments

```bash
# Registrar matrícula con fecha explícita
curl -X POST http://localhost:8080/enrollments \
  -H "Content-Type: application/json" \
  -d '{
    "enrollmentDate": "2026-05-03T10:00:00",
    "studentId": 1,
    "details": [
      { "courseId": 1, "classRoom": "Aula A" },
      { "courseId": 2, "classRoom": "Aula B" }
    ],
    "state": true
  }'

# Registrar matrícula sin fecha (usa fecha de hoy automáticamente)
curl -X POST http://localhost:8080/enrollments \
  -H "Content-Type: application/json" \
  -d '{
    "studentId": 1,
    "details": [
      { "courseId": 1, "classRoom": "Aula A" }
    ],
    "state": true
  }'

# Consultar mapa de cursos y sus estudiantes matriculados
curl -X GET http://localhost:8080/enrollments/courses-students
```

#### Ejemplo de respuesta `GET /enrollments/courses-students`
```json
{
  "Programación": ["Jaime Medina"],
  "Base de Datos": ["Mito X", "Code Y"]
}
```

---

## 11. Estructura de Paquetes

```
pe.edu.academiabackend
├── AcademiaBackendApplication.java
├── controller
│   ├── StudentController.java
│   ├── CourseController.java
│   └── EnrollmentController.java
├── dto
│   ├── StudentDTO.java
│   ├── CourseDTO.java
│   ├── EnrollmentDTO.java
│   └── EnrollmentDetailDTO.java
├── exception
│   ├── ModelNotFoundException.java
│   ├── CustomErrorResponse.java
│   └── GlobalErrorHandler.java
├── model
│   ├── Student.java
│   ├── Course.java
│   ├── Enrollment.java
│   ├── EnrollmentDetail.java
│   └── EnrollmentDetailPK.java
├── repo
│   ├── IGenericRepo.java
│   ├── IStudentRepo.java
│   ├── ICourseRepo.java
│   └── IEnrollmentRepo.java
└── service
    ├── ICRUD.java
    ├── IStudentService.java
    ├── ICourseService.java
    ├── IEnrollmentService.java
    └── impl
        ├── CRUDImpl.java
        ├── StudentServiceImpl.java
        ├── CourseServiceImpl.java
        └── EnrollmentServiceImpl.java
```
