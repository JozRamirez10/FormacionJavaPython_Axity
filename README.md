# Sistema de Renta de Vehículos

Aplicación web full-stack para la gestión operativa de una agencia de renta de vehículos, orientada exclusivamente al personal interno (empleados). Permite administrar clientes, flotilla de vehículos, registro de rentas y devoluciones con control de estado mecánico, así como consultar reportes operativos.

---

## Tecnologías y versiones utilizadas

| Componente | Tecnología | Versión |
| :--- | :--- | :--- |
| Backend | Java / Spring Boot (Maven) | Java 21 / Spring Boot 4.2.0 |
| Seguridad | Spring Security + JWT (`jjwt`) | 0.12.6 |
| Base de datos | PostgreSQL (Docker) | 17 |
| Frontend | Angular (Standalone + Signals) | Angular 22 (CLI 22.2.0) |
| Estilos UI | Bootstrap + Bootstrap Icons | Bootstrap 5 |
| Entorno JS | Node.js / npm | Node 22.23.3 / npm 10.9.9 (compatible con Node 24 LTS) |
| Pruebas | JUnit 5, Mockito y MockMvc | Incluidas en Spring Boot 4.2.0 |

---

## Estructura del repositorio

```text
.
├── compose.yaml                  # Contenedor de PostgreSQL 17
├── docs/                         # Documentación técnica, diseño y patrones
├── renta_vehiculos-backend/      # API REST en Spring Boot
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/axity/renta_vehiculos/
│       │   │   ├── controllers/   # Endpoints REST (/api/**)
│       │   │   ├── dtos/          # Java records para requests/responses
│       │   │   ├── exceptions/    # Excepciones de negocio y @RestControllerAdvice
│       │   │   ├── entities/      # Entidades JPA y enums
│       │   │   ├── repositories/  # Interfaces JpaRepository
│       │   │   ├── security/      # JWT, filtro de autenticación, CORS y SecurityConfig
│       │   │   └── services/      # Reglas de negocio y transacciones
│       │   └── resources/
│       │       ├── application.properties
│       │       ├── schema.sql    # DDL (creación de tablas)
│       │       └── data.sql      # DML (datos iniciales de prueba)
│       └── test/                 # Pruebas unitarias y de integración
└── renta_vehiculos-frontend/     # Aplicación web en Angular 22 + Bootstrap 5
    └── src/app/
        ├── core/
        │   ├── guards/           # Protección de rutas (authGuard)
        │   ├── interceptors/     # Envío de Bearer Token y manejo de 401
        │   ├── models/           # Interfaces TypeScript y tipos compartidos
        │   └── services/         # Servicios HTTP hacia la API
        ├── layout/               # Barra de navegación
        └── pages/                # Login, Clientes, Vehículos, Rentas y Reportes
```

---

## Base de datos y configuración

El esquema relacional consta de **5 tablas** creadas automáticamente al iniciar el backend mediante `schema.sql` y pobladas con datos de prueba desde `data.sql` (`spring.sql.init.mode=always` y `spring.jpa.hibernate.ddl-auto=validate`):

* `employees`: empleados con acceso al sistema (rol único `EMPLOYEE`, contraseñas con BCrypt).
* `clients`: catálogo de clientes.
* `vehicle_categories`: categorías base (`Económico`, `Sedán`, `SUV`).
* `vehicles`: flotilla de vehículos con tarifa diaria, disponibilidad y estado mecánico.
* `rentals`: historial de rentas activas y completadas, con registro de condición inicial y de devolución.

### Parámetros del negocio

Los parámetros generales se administran desde `renta_vehiculos-backend/src/main/resources/application.properties` (sin panel administrativo):

```properties
app.business.currency=MXN
app.business.min-client-age=18
app.business.max-rental-days=30
```

### Credenciales de prueba (cargadas en `data.sql`)

| Número de empleado | Nombre | Contraseña | Rol |
| :--- | :--- | :--- | :--- |
| `EMP-001` | Carlos Mendoza López | `Empleado123!` | `EMPLOYEE` |
| `EMP-002` | Laura Sánchez Rivera | `Empleado123!` | `EMPLOYEE` |

---

## Guía de instalación y ejecución

### Requisitos previos

* Docker y Docker Compose
* JDK 21
* Node.js 22+ (o 24 LTS) y Angular CLI 22

### 1. Descargar el proyecto

Clona el repositorio y entra a la carpeta raíz:

```bash
git clone https://github.com/JozRamirez10/FormacionJavaPython_Axity.git
cd FormacionJavaPython_Axity
```

*(Alternativa: en GitHub puedes descargarlo desde **Code → Download ZIP**, descomprimirlo y abrir una terminal en la carpeta raíz).*

### 2. Levantar PostgreSQL en Docker

Desde la raíz del proyecto, inicia el contenedor de base de datos:

```bash
docker compose up -d
```

Verifica que el contenedor `java-python-final-project` esté activo y saludable:

```bash
docker ps
```

*(Opcional) Para inspeccionar las tablas una vez que arranque el backend:*

```bash
docker exec -it java-python-final-project psql -U postgres -d postgres -c "\dt"
```

### 3. Iniciar el Backend (Spring Boot)

En una terminal, entra a la carpeta del backend y ejecuta la aplicación:

```bash
cd renta_vehiculos-backend
./mvnw spring-boot:run
```

El servicio quedará disponible en `http://localhost:8080`. Al arrancar, ejecutará `schema.sql`, cargará los registros iniciales de `data.sql` y validará las entidades JPA.

### 4. Iniciar el Frontend (Angular)

En otra terminal, entra a la carpeta del frontend, instala las dependencias y levanta el servidor de desarrollo:

```bash
cd renta_vehiculos-frontend
npm install
ng serve
```

Abre el navegador en `http://localhost:4200`.

---

## Reglas de negocio implementadas

* **Acceso restringido:** todos los endpoints `/api/**` (excepto `/api/auth/login`) requieren un token JWT válido con rol `EMPLOYEE`.
* **Clientes:** validación de edad mínima (`18` años por defecto) y bloqueo de eliminación si el cliente tiene rentas registradas.
* **Vehículos:** placas únicas normalizadas en mayúsculas; no se puede asignar manualmente el estado `RENTED`; un vehículo con `MECHANICAL_FAILURE` pasa automáticamente a `UNAVAILABLE` y no puede rentarse; no se permite eliminar vehículos con historial de rentas.
* **Rentas y devoluciones:** solo se permiten rentas sobre vehículos en estado `AVAILABLE` y sin fallas mecánicas; valida fechas y límite máximo de días (`30`); calcula el monto total (`días * tarifa diaria`); marca el vehículo como `RENTED` de forma transaccional. Al registrar una devolución, actualiza el estado mecánico del vehículo y lo libera (`AVAILABLE`) o lo bloquea (`UNAVAILABLE`) si regresa con falla mecánica.
* **Reportes:** consulta de rentas realizadas con filtro de fechas e ingresos totales, rentas activas en curso y resumen de disponibilidad de la flotilla.

---

## Endpoints principales de la API

| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Autenticación de empleado y generación de JWT |
| `GET` | `/api/categories` | Listado de categorías de vehículos |
| `GET / POST` | `/api/clients` | Listar/buscar clientes (`?search=`) y crear cliente |
| `GET / PUT / DELETE` | `/api/clients/{id}` | Consultar, actualizar o eliminar un cliente |
| `GET / POST` | `/api/vehicles` | Listar vehículos (`?categoryId=&status=`) y registrar nuevo |
| `GET` | `/api/vehicles/available` | Listar solo vehículos disponibles para renta |
| `GET / PUT / DELETE` | `/api/vehicles/{id}` | Consultar, actualizar o eliminar un vehículo |
| `GET / POST` | `/api/rentals` | Listar rentas (`?status=`) y registrar nueva renta |
| `GET` | `/api/rentals/{id}` | Consultar detalle de una renta |
| `PATCH` | `/api/rentals/{id}/return` | Registrar devolución y actualizar condición del vehículo |
| `GET` | `/api/reports/rentals` | Reporte de rentas e ingresos (`?from=&to=`) |
| `GET` | `/api/reports/active-rentals` | Reporte de rentas activas |
| `GET` | `/api/reports/vehicle-availability` | Reporte de disponibilidad de la flotilla |

---

## Pruebas

### Pruebas automatizadas (Backend)

Con el contenedor de PostgreSQL encendido, ejecuta toda la suite desde la carpeta `backend/`:

```bash
./mvnw test
```

La suite cubre:

* **Pruebas unitarias de servicios (JUnit 5 + Mockito):** `AuthServiceTest`, `ClientServiceTest`, `VehicleCategoryServiceTest`, `VehicleServiceTest`, `RentalServiceTest` y `ReportServiceTest`.
* **Pruebas unitarias de seguridad:** `JwtServiceTest` (generación, extracción de empleado, validación y expiración de tokens).
* **Pruebas unitarias de controladores (MockMvc standalone + GlobalExceptionHandler):** `AuthControllerTest`, `ClientControllerTest`, `VehicleCategoryControllerTest`, `VehicleControllerTest`, `RentalControllerTest` y `ReportControllerTest`.
* **Prueba de integración (`SecurityIntegrationTest`):** valida el flujo completo contra PostgreSQL (rechazo `401` sin token, rechazo por credenciales inválidas, login real con `EMP-001`, consulta autenticada de vehículos/reportes y creación de cliente con rollback transaccional).

### Flujo de prueba manual recomendado

1. Ingresar a `http://localhost:4200` (redirige automáticamente a `/login`).
2. Iniciar sesión con `EMP-001` / `Empleado123!`.
3. En **Clientes**, registrar un cliente nuevo y comprobar que rechaza fechas de nacimiento de menores de edad.
4. En **Vehículos**, verificar que el vehículo `PQR-606` (Mazda CX-5) aparece como `No disponible` / `Falla mecánica` y filtrar por categoría o estado.
5. En **Rentas**, crear una nueva renta seleccionando un vehículo disponible (verificando que `PQR-606` no aparece en la lista y que se muestra la condición actual y el cálculo del total).
6. En **Rentas**, registrar la devolución de una renta activa con estado `Falla mecánica` y comprobar en **Vehículos** y **Reportes** que quedó marcado como `No disponible`.
7. En **Reportes**, revisar las tres pestañas: *Rentas realizadas*, *Rentas activas* y *Disponibilidad de vehículos*.

---

## Arquitectura y patrones aplicados

* **Arquitectura en capas (Controller → Service → Repository):** separa el manejo HTTP, la lógica de negocio transaccional y el acceso a datos.
* **DTO (Data Transfer Object):** uso de `record` en Java 21 para desacoplar las entidades JPA de los contratos JSON y aplicar validaciones declarativas (`@Valid`).
* **Repository:** abstracción de persistencia con Spring Data JPA.
* **Inyección de dependencias:** inyección por constructor en Spring y función `inject()` en servicios/componentes standalone de Angular.
* **Cadena de filtros e interceptores:** `JwtAuthenticationFilter` en el backend y `jwtInterceptor` + `authGuard` en el frontend para autenticación stateless.
* **Manejo centralizado de errores:** `@RestControllerAdvice` (`GlobalExceptionHandler`) que estandariza respuestas de error (`400`, `401`, `404`, `500`) consumidas por el frontend.

La documentación detallada de arquitectura, modelo de datos y decisiones de diseño se encuentra en la carpeta `docs/`.

---

## Estado de cumplimiento y alcance

### Puntos completados

* **Base de datos e infraestructura:** PostgreSQL 17 en Docker (`compose.yaml`), scripts DDL (`schema.sql`) y DML (`data.sql`) con las 5 tablas y datos semilla.
* **Backend API REST:** Java 21, Maven y Spring Boot 4.2.0 con arquitectura en capas, DTOs (`record`), validaciones declarativas (`@Valid`) y manejo global de excepciones (`@RestControllerAdvice`).
* **Parámetros del negocio:** configurados en `application.properties` (`currency`, `min-client-age`, `max-rental-days`).
* **Seguridad y acceso:** Spring Security stateless con BCrypt, JWT (`jjwt` 0.12.6), rol único `EMPLOYEE` y CORS para `http://localhost:4200`.
* **Funcionalidades principales:** consulta de categorías, CRUD de clientes (con edad mínima y bloqueo de borrado si tienen historial de rentas), CRUD de vehículos (con bloqueo por `MECHANICAL_FAILURE`), flujo transaccional de rentas y devoluciones, y los 3 reportes operativos.
* **Pruebas backend:** pruebas unitarias de servicios, `JwtService` y controladores (JUnit 5, Mockito y MockMvc), además de una prueba de integración (`SecurityIntegrationTest`).
* **Frontend:** Angular 22 + Bootstrap 5 con login, interceptor JWT, `authGuard`, barra de navegación y las 4 vistas (`Clientes`, `Vehículos`, `Rentas` y `Reportes`).
* **Documentación:** `docs/` con documentación técnica/diseño y `README.md` con guía de instalación, ejecución y pruebas.

### Puntos no incluidos o decisiones de simplificación

* **Panel administrativo / CRUD de empleados:** fuera de alcance por diseño; los empleados se cargan en `data.sql` y los parámetros en `application.properties`.
* **Pruebas automatizadas en frontend:** el proyecto Angular se generó con `--skip-tests` por tiempo; la interfaz se validó con pruebas manuales de extremo a extremo.
* **Documentación interactiva (Swagger/OpenAPI):** no se integró `springdoc` para evitar incompatibilidades con Spring Boot 4.2.0; los endpoints se detallan en este `README.md`.
* **Caché o manejo de estado global en Angular:** se omitió intencionalmente para que las pantallas y filtros reflejen siempre los datos actuales de la base de datos.
* **Restricción de rentas simultáneas por cliente:** no se limitó a un solo vehículo activo por cliente; el bloqueo aplica a nivel vehículo (una sola renta activa por auto a la vez).
* **Migraciones con Flyway/Liquibase:** se optó por `schema.sql` y `data.sql` ejecutados por Spring Boot al iniciar.
* **Versión de Node.js:** desarrollado y probado con Node.js 22.23.3 (compatible con la recomendación de Node.js 24 LTS).
