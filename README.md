# Ratón de Biblioteca - Backend

API REST para el proyecto **Ratón de Biblioteca**, una plataforma para acercar la literatura colombiana a sus lectores. El backend está desarrollado con Spring Boot y PostgreSQL.

- Frontend: [COUDEX_FRONT_GROUP_6](https://github.com/Andresflorezdev/COUDEX_FRONT_GROUP_6)
- Diseño y scripts de base de datos: [Estructura_de_Base_de_Datos](https://github.com/Andresflorezdev/Estructura_de_Base_de_Datos)

## Tecnologías

| Tecnología | Uso |
| --- | --- |
| Java 25 | Lenguaje de programación |
| Spring Boot 3.5.16 | Aplicación y configuración del backend |
| Spring Web | Endpoints HTTP |
| Spring Data JPA | Persistencia relacional |
| PostgreSQL | Base de datos |
| SpringDoc OpenAPI 2.10.1 | Documentación Swagger/OpenAPI |
| Maven Wrapper | Gestión y ejecución del proyecto |
| IntelliJ IDEA | Editor de código y entorno de desarrollo |

## Arquitectura

El backend usa una arquitectura monolítica por capas: una sola aplicación Spring Boot organiza la API en controladores, servicios, repositorios y modelos JPA. Los DTOs definen los datos de entrada y salida; el manejador global convierte las excepciones en respuestas HTTP.

```mermaid
flowchart LR
    Cliente["Cliente HTTP<br/>Swagger o Postman"]
    Controladores["Controladores REST<br/>Pedidos y Usuarios"]
    DTO["DTOs<br/>solicitudes y respuestas"]
    Servicios["Servicios<br/>validaciones y reglas"]
    Modelos["Modelos JPA<br/>PedidoUsuario y Usuario"]
    Repositorios["Repositorios Spring Data JPA"]
    PostgreSQL[("PostgreSQL")]
    Errores["Manejo global de excepciones"]
    BCrypt["PasswordEncoder<br/>BCrypt"]

    Cliente --> Controladores
    Controladores <--> DTO
    Controladores --> Servicios
    Servicios --> Modelos
    Modelos --> Repositorios
    Repositorios --> PostgreSQL
    Servicios -. excepciones .-> Errores
    Errores --> Controladores
    Servicios -. cifrado de contraseñas .-> BCrypt
```

## Modelo de datos

El siguiente diagrama ERD muestra las tablas del esquema y sus relaciones. `detalle_pedido` conecta los libros incluidos en cada pedido y conserva la cantidad y el precio unitario.

```mermaid
erDiagram
    USUARIOS ||--o{ PEDIDOS_USUARIO : realiza
    PEDIDOS_USUARIO ||--o{ DETALLE_PEDIDO : contiene
    LIBRO ||--o{ DETALLE_PEDIDO : incluye

    USUARIOS {
        bigint id_usuario PK "IDENTITY"
        enum rol "rol_usuario"
        varchar nombres "100"
        varchar apellidos "100"
        varchar correo "100 UNIQUE"
        varchar telefono "10"
        varchar password "255"
        timestamptz fecha_registro
        boolean activo
    }

    PEDIDOS_USUARIO {
        bigint id_pedido PK "IDENTITY"
        integer id_direccion
        timestamptz fecha_pedido
        enum estado "estado_pedido"
        numeric subtotal "10,2"
        numeric costo_envio "10,2"
        numeric total "10,2"
        bigint id_usuario FK
    }

    DETALLE_PEDIDO {
        integer id_detalle PK "IDENTITY"
        bigint id_pedido FK
        varchar id_libro FK "10"
        integer cantidad
        numeric precio_unitario "10,2"
    }

    LIBRO {
        varchar id_libro PK "10"
        varchar titulo "200"
        varchar autor "150"
        text descripcion
        varchar editorial "150"
        date fecha_publicacion
        enum categoria "categoria_libro"
        enum region "region_libro"
        numeric precio "10,2"
        integer stock
        text imagen_url
        boolean activo
    }
```

## Estructura del proyecto

```text
.
├── pom.xml
├── mvnw
├── mvnw.cmd
├── README.md
├── .env.example
└── src
    ├── main
    │   ├── java/com/codex/biblioteca_api
    │   │   ├── auth
    │   │   │   └── PasswordConfig.java
    │   │   ├── controller
    │   │   │   ├── PedidoUsuarioController.java
    │   │   │   └── UsuarioController.java
    │   │   ├── dto
    │   │   │   ├── PedidoRequestDTO.java
    │   │   │   ├── PedidoResponseDTO.java
    │   │   │   ├── UsuarioResponse.java
    │   │   │   └── UsuarioUpdateRequest.java
    │   │   ├── exception
    │   │   │   ├── CorreoDuplicadoException.java
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   └── RecursoNoEncontradoException.java
    │   │   ├── model
    │   │   │   ├── EstadoPedido.java
    │   │   │   ├── PedidoUsuario.java
    │   │   │   ├── RolUsuario.java
    │   │   │   └── Usuario.java
    │   │   ├── repository
    │   │   │   ├── PedidoUsuarioRepository.java
    │   │   │   └── UsuarioRepository.java
    │   │   ├── service
    │   │   │   ├── PedidoUsuarioService.java
    │   │   │   └── UsuarioService.java
    │   │   └── BibliotecaApiApplication.java
    │   └── resources
    │       └── application.properties
    └── test
        └── java/com/codex/biblioteca_api
            └── BibliotecaApiApplicationTests.java
```

## Requisitos y configuración

- JDK 25.
- PostgreSQL con la base de datos y el esquema creados.

La configuración usa las variables `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRETO`, `JWT_MINUTOS` y `CORS_ORIGENES`. Para crear la configuración local, duplica `.env.example` en la raíz del proyecto y nombra la copia `.env`. Completa `DB_PASSWORD` con la contraseña local de PostgreSQL y `JWT_SECRETO` con una clave aleatoria de al menos 32 caracteres. `CORS_ORIGENES` acepta orígenes separados por comas; escribe cada origen con protocolo y puerto, sin barra final. Configura el dominio real del frontend en producción. La aplicación carga `.env` y `.gitignore` lo excluye del repositorio; conserva `.env.example` sin credenciales reales.


La API queda disponible en `http://localhost:8080`.

### Swagger

- Interfaz: `http://localhost:8080/swagger-ui.html`
- Especificación OpenAPI: `http://localhost:8080/v3/api-docs`



## Endpoints

### Autenticación

| Método | Ruta | Descripción |
| --- | --- | --- |
| `POST` | `/api/auth/registro` | Público: registrar una cuenta |
| `POST` | `/api/auth/login` | Público: iniciar sesión y obtener un JWT y un refresh token |
| `POST` | `/api/auth/refresh` | Público: renovar el JWT usando un refresh token |
| `POST` | `/api/auth/recuperar-password` | Público: actualizar contraseña con el correo de la cuenta |
| `GET` | `/api/auth/me` | Obtener el perfil (requiere sesión) |

El JWT de acceso dura `JWT_MINUTOS`; el refresh token dura `JWT_REFRESH_DIAS` (30 por defecto). Guarda ambos en el frontend. Cuando el JWT caduque, envía `POST /api/auth/refresh` con `{ "refreshToken": "..." }`, reemplaza ambos tokens con los valores nuevos y reintenta la solicitud original. Al cerrar sesión, elimina ambos tokens del navegador. Los refresh tokens son JWT sin estado: el backend no puede revocarlos antes de su vencimiento y un refresh token copiado sigue siendo válido hasta que expire. No requieren tabla ni migración.

### Libros

| Método | Ruta | Descripción |
| --- | --- | --- |
| `GET` | `/api/libros` | Público: listar con filtros opcionales y paginación |
| `GET` | `/api/libros/{id}` | Público: obtener un libro |
| `POST` | `/api/libros` | Crear un libro y subir su portada como multipart (requiere rol admin) |
| `PUT` | `/api/libros/{id}` | Actualizar un libro como JSON o multipart con portada opcional (requiere rol admin) |
| `PATCH` | `/api/libros/{id}/activar` | Reactivar un libro (requiere rol admin) |
| `DELETE` | `/api/libros/{id}` | Desactivar un libro (requiere rol admin) |
| `DELETE` | `/api/libros/{id}/permanente` | Eliminar físicamente un libro sin pedidos asociados (requiere rol admin) |

El listado acepta `buscar`, `categoria`, `region`, `precioMin`, `precioMax`, `pagina` (desde 0) y `tamano` (8 por defecto, máximo 100). La respuesta paginada contiene los libros en `content` y metadatos como `totalElements` y `totalPages`.
El borrado físico responde `409 Conflict` si el libro aparece en algún pedido, para conservar el historial de compras. En ese caso se puede usar el borrado lógico existente.

Los campos de administración `formato`, `paginas` e `idioma` se agregan al esquema desde el modelo JPA al iniciar la aplicación. En las solicitudes de creación y edición se envía `anio` como año original de publicación; la API lo guarda en `fecha_publicacion` usando el primer día de ese año. El año se puede corregir posteriormente al editar el libro.

Para subir portadas, crea un bucket público en Supabase Storage y configura estas cinco variables en el entorno del backend: `SUPABASE_S3_ENDPOINT`, `SUPABASE_S3_REGION`, `SUPABASE_S3_BUCKET`, `SUPABASE_S3_ACCESS_KEY` y `SUPABASE_S3_SECRET_ACCESS_KEY`. La API deriva la URL pública desde el endpoint y firma las cargas con AWS Signature V4 usando el cliente HTTP del JDK; no requiere el SDK de AWS. No expongas las claves S3 en el frontend. Al crear, el administrador envía todos los campos del libro y el archivo de portada en un solo `POST /api/libros` como `multipart/form-data`; el campo `imagen` aparece como selector de archivo en Swagger y es obligatorio. Para editar, `PUT /api/libros/{id}` acepta JSON o `multipart/form-data`; en este último caso `imagen` es opcional y, si no se adjunta, se conserva la portada actual. Se aceptan PNG, JPEG, GIF, WebP, AVIF, HEIC, BMP, TIFF, ICO y SVG de hasta 5 MB.

### Pedidos

| Método | Ruta | Descripción |
| --- | --- | --- |
| `POST` | `/api/pedidos` | Crear un pedido para el usuario autenticado (requiere sesión) |
| `GET` | `/api/pedidos` | Listar pedidos (requiere sesión; user ve los propios, admin puede filtrar todos) |
| `GET` | `/api/pedidos/{id}` | Obtener un pedido (requiere sesión; propio o cualquier usuario si es admin) |
| `GET` | `/api/pedidos/{id}/detalles` | Consultar libros, cantidades y precios guardados (requiere sesión; pedido propio o admin) |
| `PUT` | `/api/pedidos/{id}` | Actualizar un pedido (requiere rol admin) |
| `DELETE` | `/api/pedidos/{id}` | Eliminar un pedido (requiere rol admin) |

Al crear un pedido se envía `productos` como una lista de `{ "id_libro": "L001", "cantidad": 2 }`. No se envían `id_direccion`, `idUsuario`, fecha, estado, subtotal ni costo de envío: esos datos no se solicitan en el flujo actual y los valores calculados se generan en el servidor. El backend consulta los precios, valida disponibilidad y guarda cada línea en `detalle_pedido` con el precio unitario al momento de la compra. El costo de envío queda en cero hasta definir una regla. Las líneas se consultan en `/api/pedidos/{id}/detalles`.


### Usuarios

| Método | Ruta | Descripción |
| --- | --- | --- |
| `GET` | `/api/usuarios` | Listar usuarios (requiere rol admin) |
| `GET` | `/api/usuarios/{id}` | Obtener usuario (requiere sesión; propio o cualquiera si es admin) |
| `PUT` | `/api/usuarios/{id}` | Actualizar usuario (requiere sesión; propio o cualquiera si es admin) |
| `PATCH` | `/api/usuarios/{id}/password` | Cambiar contraseña (requiere sesión; propia cuenta o admin) |
| `PATCH` | `/api/usuarios/{id}/activar` | Activar cuenta (requiere rol admin) |
| `DELETE` | `/api/usuarios/{id}` | Desactivar la cuenta propia (requiere sesión) |

La actualización de usuario recibe nombres, apellidos, correo y teléfono. No recibe `rol`; los roles se asignan directamente en la base de datos. El registro público crea las cuentas con rol `user`.

Con sesión, el usuario cambia su contraseña desde `/api/usuarios/{id}/password` y envía `passwordNueva` junto con `confirmarPassword`, sin ingresar la contraseña anterior. Sin sesión, `/api/auth/recuperar-password` recibe `correo`, `passwordNueva` y `confirmarPassword`; responde con el mismo mensaje exista o no una cuenta para ese correo. Este flujo académico no verifica la identidad antes de cambiar la contraseña.

## Equipo Coudex

Proyecto colaborativo del Grupo 6, desarrollado como proyecto integrador del bootcamp de Desarrollo Web Full-Stack Java de Generation.

- Felipe Flórez
- Santiago López
- Felipe Ortiz Gamboa
- Jenssen Quintero
