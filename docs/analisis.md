# Análisis del Proyecto: Academia Backend

## 1. Descripción General

API REST desarrollada con **Spring Boot 4.0.6** y **Java 25** para la gestión de una academia educativa. Permite administrar estudiantes, cursos y matrículas con sus respectivos detalles.

---

## 2. Stack Tecnológico

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 25 | Lenguaje base |
| Spring Boot | 4.0.6 | Framework principal |
| Spring Data JPA | - | Persistencia |
| Spring Validation | - | Validación de entrada |
| PostgreSQL | - | Base de datos |
| Lombok | - | Reducción de boilerplate |
| Jackson | - | Serialización JSON |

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
| Controller | `controller` | Expone endpoints REST, mapeo DTO ↔ Entity |
| Service | `service` | Lógica de negocio |
| Repository | `repo` | Acceso a datos via JPA |
| Model | `model` | Entidades JPA |
| DTO | `dto` | Objetos de transferencia de datos |
| Exception | `exception` | Manejo centralizado de errores |

---

## 4. Modelo de Datos

### Diagrama de relaciones

```
Student  1 ──< Enrollment >── EnrollmentDetail >── Course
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
| enrollmentDate | LocalDate | - |
| student | Student | ManyToOne, FK: fk_ingress_provider |
| details | List\<EnrollmentDetail\> | OneToMany, cascade ALL |
| state | boolean | NOT NULL |

#### `EnrollmentDetail`
| Campo | Tipo | Restricciones |
|---|---|---|
| enrollment | Enrollment | PK compuesta (@IdClass) |
| course | Course | PK compuesta (@IdClass) |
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

> `EnrollmentService` no extiende `CRUDImpl` — solo expone `save()` directamente ya que la matrícula tiene lógica de relaciones más compleja.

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
  "enrollmentDate": "2026-04-25",
  "studentId": 1,
  "state": true,
  "details": [
    {
      "enrollmentId": 1,
      "courseId": 2,
      "classRoom": "A-101"
    }
  ]
}
```

### `EnrollmentDetailDTO`
```json
{
  "enrollmentId": 1,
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
| `enrollmentDate` | `@NotNull` |
| `studentId` | `@NotNull` |
| `details` | `@NotNull`, `@NotEmpty` (al menos un curso) |
| `state` | `@NotNull` |

### EnrollmentDetailDTO
| Campo | Validación |
|---|---|
| `enrollmentId` | `@NotNull` |
| `courseId` | `@NotNull` |
| `classRoom` | `@NotBlank` |

---

## 10. Ejemplos cURL

### Crear Student
```bash
curl -X POST http://localhost:8080/students \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Juan",
    "lastName": "Perez",
    "document": "12345678",
    "age": 20
  }'
```

### Crear Course
```bash
curl -X POST http://localhost:8080/courses \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Matematicas",
    "acronym": "MAT101",
    "state": true
  }'
```

### Crear Enrollment
```bash
curl -X POST http://localhost:8080/enrollments \
  -H "Content-Type: application/json" \
  -d '{
    "enrollmentDate": "2026-04-25",
    "studentId": 1,
    "state": true,
    "details": [
      {
        "enrollmentId": null,
        "courseId": 1,
        "classRoom": "A-101"
      }
    ]
  }'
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
        └── EnrollmentService.java
```
