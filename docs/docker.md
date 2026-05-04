# Docker — Academia Backend

## Requisitos

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) instalado y corriendo

---

## Integración automática con Spring Boot

Spring Boot 3.1+ puede levantar el `docker-compose.yml` automáticamente al dar play si se agrega la siguiente dependencia en el `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-docker-compose</artifactId>
    <scope>runtime</scope>
    <optional>true</optional>
</dependency>
```

### Comportamiento con la dependencia activa

| Evento | Acción automática |
|---|---|
| Play en la aplicación | Ejecuta `docker compose up`, espera `healthy` y arranca Spring |
| Stop en la aplicación | Ejecuta `docker compose stop` |

> Sin esta dependencia el contenedor debe levantarse manualmente con `docker compose up -d` antes de dar play.

---

## Configuración

| Parámetro | Valor |
|---|---|
| Imagen | `postgres:16-alpine` |
| Contenedor | `academia_db` |
| Usuario | `postgres` |
| Contraseña | `postgres` |
| Base de datos | `db_academy` |
| Puerto host | `5434` |
| Puerto contenedor | `5432` |
| Volumen | `academia_data` |

---

## Comandos

### Levantar la base de datos
```bash
docker compose up -d
```

### Ver logs en tiempo real
```bash
docker compose logs -f postgres
```

### Detener (los datos persisten)
```bash
docker compose down
```

### Detener y eliminar todos los datos
```bash
docker compose down -v
```

### Verificar que el contenedor está healthy
```bash
docker compose ps
```

---

## Comportamiento al iniciar

| Situación | Qué hace Docker |
|---|---|
| Primera vez (sin volumen) | Crea el cluster PostgreSQL y la BD `db_academy` |
| Siguientes veces (volumen existente) | Arranca directamente sin modificar los datos |

El **healthcheck** verifica cada 10 segundos que PostgreSQL esté listo y aceptando conexiones en `db_academy` antes de reportar el contenedor como `healthy`.

---

## Conexión desde la aplicación

El `application.yaml` ya apunta a esta configuración:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5434/db_academy
    username: postgres
    password: postgres
```

No se requiere ningún cambio adicional. Levanta el contenedor y da play a la aplicación.
