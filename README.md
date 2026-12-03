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
    │   │   │   ├── UsuarioCreateRequest.java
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

La conexión se configura mediante las variables `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`, referenciadas desde `src/main/resources/application.properties`. El archivo `.env.example` muestra los nombres y el formato; Spring Boot no carga archivos `.env` automáticamente, así que configura las variables en IntelliJ o en el entorno desde el que inicies la aplicación. No guardes la contraseña real en el repositorio.

En IntelliJ IDEA, abre **Run > Edit Configurations**, selecciona `BibliotecaApiApplication` y agrega las variables en **Environment variables**. Para una ejecución temporal desde PowerShell:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/Raton_de_biblioteca"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<tu-contraseña-local>"
.\mvnw.cmd spring-boot:run
```

Hibernate usa `ddl-auto=validate`, por lo que valida el esquema existente y no lo crea ni modifica.


La API queda disponible en `http://localhost:8080`.

### Swagger

- Interfaz: `http://localhost:8080/swagger-ui.html`
- Especificación OpenAPI: `http://localhost:8080/v3/api-docs`



## Endpoints

### Pedidos

| Método | Ruta | Descripción |
| --- | --- | --- |
| `POST` | `/api/pedidos` | Crear un pedido |
| `GET` | `/api/pedidos` | Listar pedidos y aplicar filtros opcionales |
| `GET` | `/api/pedidos/{id}` | Obtener un pedido |
| `PUT` | `/api/pedidos/{id}` | Actualizar un pedido |
| `DELETE` | `/api/pedidos/{id}` | Eliminar un pedido |


### Usuarios

| Método | Ruta | Descripción |
| --- | --- | --- |
| `POST` | `/api/usuarios` | Crear un usuario |
| `GET` | `/api/usuarios` | Listar usuarios activos |
| `GET` | `/api/usuarios/{id}` | Obtener un usuario |
| `PUT` | `/api/usuarios/{id}` | Actualizar un usuario |
| `DELETE` | `/api/usuarios/{id}` | Desactivar un usuario |

## Equipo Coudex

Proyecto colaborativo del Grupo 6, desarrollado como proyecto integrador del bootcamp de Desarrollo Web Full-Stack Java de Generation.

- Felipe Flórez
- Santiago López
- Felipe Ortiz Gamboa
- Jenssen Quintero
