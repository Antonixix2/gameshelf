# GameShelf

Gestor de bibliotecas de videojuegos: catálogo con búsqueda, biblioteca personal con estados,
favoritos, valoraciones y panel de administración.

Proyecto Intermodular · 2.º DAW · Curso 2026-2027

**Autor:** Antonio Gómez Boatella

## Arquitectura

Patrón **MVC** de Spring sobre una **arquitectura en capas**:

```
Navegador → Spring Security → Controlador (@Controller)
          → Servicio (@Service) → Repositorio (JpaRepository) → MySQL
Controlador → Vista Thymeleaf → HTML al navegador
```

- **Modelo:** entidades JPA (`model`), DTO de formularios (`dto`), lógica de negocio (`service`) y acceso a datos (`repository`).
- **Vista:** plantillas Thymeleaf con Bootstrap 5 (`src/main/resources/templates`).
- **Controlador:** clases `@Controller` que reciben las peticiones y eligen la vista (`controller`).

La explicación completa está en `docs/Arquitectura_GameShelf.pdf`.

## Tecnologías

Java 21 · Spring Boot 3.5 (Web, Thymeleaf, Data JPA, Validation, Security) · MySQL 8 · Bootstrap 5 · Lombok · Maven · JUnit 5 + Mockito · Docker Compose

## Cómo abrir y ejecutar

Requisitos: JDK 21, Maven (o el que trae IntelliJ IDEA) y Docker.

1. Abrir la carpeta del proyecto en IntelliJ IDEA (File › Open › `pom.xml` › Open as Project).
   IntelliJ descarga las dependencias de Maven automáticamente.
2. Copiar `.env.example` como `.env` y poner las contraseñas.
3. Arrancar la base de datos:
   ```bash
   docker compose up -d db
   ```
4. Ejecutar `GameShelfApplication` desde el IDE, o por terminal:
   ```bash
   mvn spring-boot:run
   ```
5. Abrir http://localhost:8080

En el perfil `dev` se crea un usuario administrador de prueba (`admin` / `admin1234`) y varios géneros.

Ejecutar las pruebas (usan H2 en memoria, no necesitan MySQL):
```bash
mvn test
```

Levantar aplicación y base de datos juntas en contenedores:
```bash
docker compose up -d --build
```

## Estructura de carpetas

```
gameshelf/
├── pom.xml                      Dependencias y build (Maven)
├── Dockerfile                   Imagen de la aplicación
├── docker-compose.yml           MySQL + aplicación
├── .env.example                 Plantilla de variables de entorno
├── docs/                        Documentación (PDF de arquitectura y diagramas)
└── src/
    ├── main/java/com/gameshelf/
    │   ├── GameShelfApplication.java   Clase de arranque
    │   ├── config/        Seguridad y datos iniciales
    │   ├── controller/    Controladores (C de MVC)
    │   ├── service/       Interfaces de lógica de negocio
    │   │   └── impl/      Implementaciones
    │   ├── repository/    Acceso a datos (Spring Data JPA)
    │   ├── model/         Entidades JPA y enumerados
    │   ├── dto/           Objetos de formulario con validación
    │   ├── mapper/        Conversión entidad ↔ DTO
    │   └── exception/     Excepciones y @ControllerAdvice
    ├── main/resources/
    │   ├── application*.properties   Configuración por perfil (dev, prod)
    │   ├── static/        css/, js/, img/
    │   └── templates/     Vistas Thymeleaf (fragments, games, library, auth, admin, error)
    └── test/
        ├── java/com/gameshelf/   Pruebas (JUnit 5 + Mockito)
        └── resources/            Configuración del perfil test (H2)
```

## Pantalla CRUD: gestión de juegos

Ruta `/admin/games` (solo `ROLE_ADMIN`). Una sola página que trabaja con la API REST
`/api/admin/games` mediante AJAX (`static/js/admin-games.js`), sin recargar:

| Operación | Interfaz | API |
|-----------|----------|-----|
| Consultar | Tabla con búsqueda, filtros por género y plataforma, orden por columnas y paginación | `GET /api/admin/games` |
| Crear | Formulario en ventana modal | `POST /api/admin/games` |
| Modificar | Botón *Editar*: carga los datos actuales en el formulario | `PUT /api/admin/games/{id}` |
| Eliminar | Botón *Eliminar* con ventana de confirmación | `DELETE /api/admin/games/{id}` |

- **Validación** en el navegador y en el servidor (`GameForm`): campos obligatorios, longitudes,
  formato de URL de portada, rango de fechas y título no repetido en la misma plataforma.
- **Errores** en JSON (`ApiExceptionHandler`): cada mensaje aparece junto a su campo.
- **Seguridad**: solo administradores; token CSRF en todas las peticiones que modifican datos.
- **Pruebas**: `GameServiceImplTest` (unitarias) y `GameAdminRestControllerTest` (integración con H2).

## Estado

Esqueleto de la arquitectura: las capas, entidades, rutas de lectura y vistas básicas están creadas.
Las operaciones de escritura (biblioteca, valoraciones, administración) se desarrollan según la planificación.
