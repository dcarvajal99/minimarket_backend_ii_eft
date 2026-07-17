# MiniMarket Plus — Backend (Evaluación Final Transversal)

Microservicio backend de **MiniMarket Plus** (Desarrollo Backend II, PBY2202 — Duoc UC).
Esta entrega corresponde a la **Evaluación Final Transversal (EFT, Semana 9)** e **integra todo
lo trabajado durante el semestre** en una única solución coherente, probada y documentada:

- **Microservicios REST** con arquitectura por capas (productos, categorías, inventario,
  carrito, ventas, detalle de ventas y usuarios).
- **Seguridad con JWT** (autenticación stateless) + **BCrypt** + **autorización por roles (RBAC)**.
- **Pruebas unitarias** con JUnit 5 + Mockito y **cobertura** con JaCoCo (48 pruebas en verde).
- **Documentación OpenAPI (OAS 3)** con springdoc + **HATEOAS** (enlaces hipermedia HAL).

## Stack

- Java 17 · Spring Boot 3.4.1 · Maven
- Spring Web · Spring Data JPA · H2 (en memoria)
- **Spring Security 6** + **jjwt 0.12.6** (JWT) + BCrypt
- **springdoc-openapi-starter-webmvc-ui 2.7.0** (OpenAPI / Swagger UI)
- **spring-boot-starter-hateoas** (EntityModel / CollectionModel / WebMvcLinkBuilder)
- **spring-boot-starter-validation** (Bean Validation)
- **JaCoCo 0.8.12** (cobertura) · JUnit 5 · Mockito · MockMvc

## Cómo ejecutar

```bash
./mvnw spring-boot:run
```

La aplicación arranca en `http://localhost:8080` y carga datos semilla: cuatro roles del
negocio y un usuario por rol, además de un catálogo de ejemplo.

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin123` | ROLE_ADMIN |
| `cajero` | `cajero123` | ROLE_CAJERO |
| `bodeguero` | `bodega123` | ROLE_BODEGUERO |
| `cliente` | `cliente123` | ROLE_CLIENTE |

## Seguridad: autenticación JWT y autorización por roles

La autenticación es **stateless con JSON Web Tokens**. El flujo es:

1. `POST /api/auth/login` con `{ "username": "...", "password": "..." }` devuelve un token JWT.
2. El cliente envía ese token en la cabecera `Authorization: Bearer <token>` en cada petición.
3. Un filtro (`OncePerRequestFilter`) valida el token y reconstruye la identidad del usuario.

Matriz de acceso (RBAC):

| Operación | Roles autorizados |
|---|---|
| Consultar catálogo (GET productos/categorías) | Cualquier usuario autenticado |
| Gestionar productos y categorías (POST/PUT/DELETE) | ROLE_ADMIN |
| Registrar movimientos de inventario | ROLE_ADMIN, ROLE_BODEGUERO |
| Registrar ventas y detalle de ventas | ROLE_ADMIN, ROLE_CAJERO |
| Gestionar usuarios | ROLE_ADMIN |

Semántica de errores: `401 Unauthorized` sin token o token inválido; `403 Forbidden` con token
válido pero rol insuficiente.

## Documentación de la API

| Recurso | URL |
|---|---|
| **Swagger UI** (portal interactivo) | http://localhost:8080/swagger-ui/index.html |
| **Documento OpenAPI (JSON)** | http://localhost:8080/v3/api-docs |
| Consola H2 | http://localhost:8080/h2-console |

Las rutas de Swagger y del documento OpenAPI son públicas. Para probar los endpoints protegidos,
pulsa **Authorize** en Swagger UI y pega el token obtenido en `/api/auth/login`.

## HATEOAS

Las respuestas incluyen enlaces hipermedia en formato HAL (`application/hal+json`). Ejemplo de
`GET /api/productos/1`:

```json
{
  "id": 1, "nombre": "Agua Mineral 1L", "precio": 890.0, "stock": 50,
  "categoria": { "id": 1, "nombre": "Bebidas" },
  "_links": {
    "self":      { "href": "http://localhost:8080/api/productos/1" },
    "productos": { "href": "http://localhost:8080/api/productos" },
    "categoria": { "href": "http://localhost:8080/api/productos/1/categoria" }
  }
}
```

`GET /api/productos/{id}/categoria` expone la categoría como subrecurso navegable, también con
enlaces HATEOAS (`self`, `producto`, `productos`).

## Pruebas y cobertura

```bash
./mvnw test
```

Ejecuta **197 pruebas** (servicios y controladores con Mockito, entidades y DTOs como POJO,
seguridad JWT y HATEOAS con MockMvc, protección XSS y manejo global de errores). Tras la
ejecución, el reporte de cobertura JaCoCo queda en `target/site/jacoco/index.html`. La cobertura
total es del **97,8 %** de instrucciones (100 % en config, exception, hateoas, controllers y
seguridad; 98,7 % en servicios; ~94 % en dto, mapper y entidades).

## Estructura

```
src/main/java/com/minimarket/
├── common/          Constantes (roles, mensajes, tipos de movimiento)
├── config/          OpenApiConfig (metadatos OAS, esquema JWT) · DataLoader (datos semilla)
├── controller/      Controladores REST con OpenAPI + HATEOAS
├── entity/          Entidades JPA con @Schema + Bean Validation + equals/hashCode/toString
├── exception/       Excepciones de dominio + @RestControllerAdvice (manejo global de errores)
├── repository/      Repositorios Spring Data JPA
├── service/         Interfaces + lógica de negocio (impl)
└── security/        JWT (util, filter), config (Spring Security), controller (login), model, service
```

## Integración del semestre

| Semana | Aporte integrado |
|---|---|
| S3 | Seguridad JWT stateless + BCrypt + RBAC |
| S4–S5 | Pruebas unitarias (JUnit + Mockito) + JaCoCo |
| S6 | Login, matriz de roles, excepciones de dominio, manejo global de errores |
| S7 | Documentación OpenAPI (OAS 3) con springdoc |
| S8 | HATEOAS (enlaces hipermedia HAL) |
| **S9 (EFT)** | **Integración de todo lo anterior en un backend coherente** |
