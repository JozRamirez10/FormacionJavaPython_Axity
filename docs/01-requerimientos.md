# Requerimientos y Funcionalidad del Sistema

## Descripción general

Este proyecto es un sistema web para gestionar la renta de vehículos en mostrador. El cliente no entra a la plataforma; todo el flujo lo opera el empleado después de iniciar sesión con su número de empleado y contraseña.

## Requerimientos funcionales

* **RF-01 Login con JWT:** El empleado inicia sesión con `employeeNumber` y contraseña para recibir un token JWT.
* **RF-02 Endpoints protegidos:** Todas las rutas bajo `/api/**` (menos `/api/auth/login`) requieren un token válido con rol `EMPLOYEE`.
* **RF-03 Categorías:** Consulta de las categorías precargadas (`Económico`, `Sedán`, `SUV`) para clasificar vehículos y filtrar búsquedas.
* **RF-04 Gestión de clientes:** Alta, consulta, búsqueda por nombre, edición y eliminación de clientes (nombre completo, dirección, fecha de nacimiento y teléfono).
* **RF-05 Gestión de vehículos:** CRUD de la flotilla con placa única, marca, modelo, año, características (`features`), categoría, tarifa diaria, disponibilidad y estado mecánico.
* **RF-06 Consulta de disponibilidad:** Listado de vehículos que estén en estado `AVAILABLE` y sin fallas mecánicas para poder asignarlos a una renta.
* **RF-07 Registro de rentas:** Asociar un cliente, un vehículo disponible y el empleado autenticado para un rango de fechas (`startDate` a `endDate`). Al iniciar se muestra el estado actual del vehículo y se calcula el total.
* **RF-08 Registro de devoluciones:** Cerrar una renta activa indicando la fecha de devolución y el estado en el que regresa el vehículo para liberarlo o bloquearlo.
* **RF-09 Reportes básicos:** Tres vistas de consulta: rentas realizadas, rentas activas y disponibilidad actual de vehículos.

## Reglas de negocio

1. **Bloqueo al rentar:** Cuando se crea una renta, el vehículo cambia a `RENTED` y no se puede volver a asignar hasta que se devuelva.
2. **Fallas mecánicas:** Si un vehículo tiene condición `MECHANICAL_FAILURE` (al registrarlo, editarlo o devolverlo), su estado pasa automáticamente a `UNAVAILABLE` y no aparece disponible para renta.
3. **Cálculo de tarifa:** `endDate` debe ser mayor o igual a `startDate`. Los días se calculan con `Math.max(1, ChronoUnit.DAYS.between(startDate, endDate))` (se cobra mínimo 1 día si inicia y termina el mismo día) y el total es `dias * vehicle.dailyRate`.
4. **Parámetros en `application.properties`:** Como no se requiere interfaz de administración, se definieron tres parámetros en el archivo de propiedades:
   * `app.business.currency=MXN` (moneda base)
   * `app.business.min-client-age=18` (edad mínima para registrar clientes)
   * `app.business.max-rental-days=30` (límite máximo de días por renta)
5. **Integridad de datos:** No se pueden eliminar clientes o vehículos que ya tengan rentas en el historial, ni cambiar manualmente el estado de un vehículo que está actualmente `RENTED`.
6. **Rol único:** Solo se maneja el rol `EMPLOYEE` y los usuarios iniciales se cargan desde `data.sql`.

## Requerimientos técnicos

* **Backend:** Java 21, Maven 3.6.3+, Spring Boot 4.2.0, Spring Security con JWT y PostgreSQL 17 en Docker.
* **Frontend:** Angular 22 con Node.js 24 LTS.
* **Buenas prácticas:** Uso de DTOs, validaciones con `@Valid`, manejo global de excepciones (`@RestControllerAdvice`), separación por capas y pruebas unitarias/integración.
* **Inicialización de BD:** `schema.sql` y `data.sql` ejecutados por Spring Boot con `spring.jpa.hibernate.ddl-auto=validate`.