# Ratón de Biblioteca - Backend

API backend del proyecto **Ratón de Biblioteca**, una plataforma para acercar la literatura colombiana a sus lectores. Este repositorio sirve como base para construir los servicios que conectarán la aplicación con PostgreSQL.

El frontend del proyecto está en [COUDEX_FRONT_GROUP_6](https://github.com/Andresflorezdev/COUDEX_FRONT_GROUP_6)
El diseño y los scripts de la base de datos están en [Estructura_de_Base_de_Datos](https://github.com/Andresflorezdev/Estructura_de_Base_de_Datos).

## Estado actual

El proyecto está en una etapa inicial. Actualmente incluye la aplicación base de Spring Boot y dependencias para trabajar con Spring Web MVC, Spring Data JPA, PostgreSQL y documentación OpenAPI. Todavía no contiene endpoints REST, entidades JPA ni repositorios, y no está configurada la conexión a una base de datos.

El modelo relacional previsto para el proyecto contempla usuarios, libros, pedidos y detalles de pedido. La implementación de esos componentes y su integración con el frontend están pendientes.

## Tecnologías

| Tecnología | Uso |
| --- | --- |
| Java 25 | Lenguaje de programación |
| Spring Boot 4.2.0 | Aplicación y configuración del backend |
| Spring Web MVC | Base para crear endpoints HTTP |
| Spring Data JPA | Persistencia relacional |
| PostgreSQL | Base de datos prevista |
| SpringDoc OpenAPI 3.2.1 | Soporte para documentación OpenAPI |
| Maven 3.10.2 | Gestión y ejecución del proyecto |

## Requisitos

- JDK 25.
- PostgreSQL para ejecutar el backend con la persistencia prevista.

El repositorio incluye Maven Wrapper, por lo que no es necesario instalar Maven por separado.

## Configuración

Antes de iniciar la aplicación, configura la conexión a PostgreSQL mediante las propiedades estándar de Spring Boot:

```text
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/raton_de_biblioteca
SPRING_DATASOURCE_USERNAME=<usuario>
SPRING_DATASOURCE_PASSWORD=<contraseña>
```

La base de datos debe existir. Actualmente el repositorio no incluye scripts de creación de esquema ni carga de datos; prepara el esquema por separado antes de conectar la aplicación.

## Ejecución

En Windows PowerShell, desde la raíz del proyecto:

```powershell
.\mvnw.cmd spring-boot:run
```

Para compilar y ejecutar las pruebas:

```powershell
.\mvnw.cmd test
```

Para generar el paquete:

```powershell
.\mvnw.cmd package
```

La aplicación se configura con el nombre `biblioteca-api`. No hay rutas HTTP de negocio implementadas todavía.

## Estructura actual

```text
.
|-- pom.xml
|-- mvnw
|-- mvnw.cmd
`-- src/
    |-- main/
    |   |-- java/com/codex/biblioteca_api/
    |   |   `-- BibliotecaApiApplication.java
    |   `-- resources/
    |       `-- application.properties
    `-- test/
        `-- java/com/codex/biblioteca_api/
            `-- BibliotecaApiApplicationTests.java
```

## Equipo Coudex

Proyecto colaborativo del Grupo 6, desarrollado como proyecto integrador del bootcamp de Desarrollo Web Full-Stack Java de Generation.

- Felipe Flórez
- Santiago López
- Felipe Ortiz Gamboa
- Jenssen Quintero