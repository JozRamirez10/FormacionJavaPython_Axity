# Diseño Previo a la Codificación

## 1. Modelo Entidad-Relación

Se diseñaron 5 tablas principales:

```mermaid
erDiagram
    EMPLOYEES ||--o{ RENTALS : "registra"
    CLIENTS ||--o{ RENTALS : "solicita"
    VEHICLE_CATEGORIES ||--o{ VEHICLES : "clasifica"
    VEHICLES ||--o{ RENTALS : "es_asignado_en"

    EMPLOYEES {
        BIGINT id PK
        VARCHAR employee_number UK
        VARCHAR full_name
        DATE birth_date
        VARCHAR phone_number
        VARCHAR password_hash
        VARCHAR role
    }

    CLIENTS {
        BIGINT id PK
        VARCHAR full_name
        VARCHAR address
        DATE birth_date
        VARCHAR phone_number
    }

    VEHICLE_CATEGORIES {
        BIGINT id PK
        VARCHAR name UK
        VARCHAR description
    }

    VEHICLES {
        BIGINT id PK
        VARCHAR plate_number UK
        VARCHAR brand
        VARCHAR model
        INTEGER model_year
        VARCHAR features
        BIGINT category_id FK
        NUMERIC daily_rate
        VARCHAR status
        VARCHAR condition_status
    }

    RENTALS {
        BIGINT id PK
        BIGINT client_id FK
        BIGINT vehicle_id FK
        BIGINT employee_id FK
        DATE start_date
        DATE end_date
        DATE return_date
        NUMERIC daily_rate
        NUMERIC total_amount
        VARCHAR initial_condition
        VARCHAR return_condition
        VARCHAR status
    }
```

## 2. Arquitectura general

```mermaid
flowchart LR
    subgraph Frontend [Angular 22]
        UI[Componentes + Signals]
        GUARD[AuthGuard]
        INT[JWT Interceptor]
        SVC_FE[Servicios HTTP]
        UI --> GUARD --> SVC_FE --> INT
    end

    subgraph Backend [Spring Boot 4.2.0]
        SEC[Spring Security + Filtro JWT]
        CTRL[Controllers + DTOs]
        SVC[Services]
        REPO[JPA Repositories]
        ERR[GlobalExceptionHandler]
        SEC --> CTRL --> SVC --> REPO
        CTRL -.-> ERR
    end

    subgraph Database [Docker - PostgreSQL 17]
        DB[(BD Relacional)]
    end

    INT -->|REST + Bearer Token| SEC
    REPO -->|JDBC / Hibernate| DB
```

## 3. Flujo de Renta y Devolución

```mermaid
sequenceDiagram
    actor Emp as Empleado
    participant FE as Angular
    participant API as RentalController
    participant SVC as RentalService
    participant DB as PostgreSQL

    Note over Emp,DB: Proceso de Renta
    Emp->>FE: Elige cliente, vehículo disponible (ve su estado) y fechas
    FE->>API: POST /api/rentals (JWT)
    API->>SVC: createRental(request, employeeNumber)
    SVC->>DB: Consulta cliente, vehículo y empleado
    alt No disponible o con falla mecánica
        SVC-->>API: BusinessException (409)
        API-->>FE: Mensaje de error
    else Disponible
        SVC->>SVC: Valida fechas y calcula total
        SVC->>DB: Guarda Rental (ACTIVE) y cambia Vehicle a RENTED
        SVC-->>API: 201 Created
        API-->>FE: Confirmación de renta
    end

    Note over Emp,DB: Proceso de Devolución
    Emp->>FE: Selecciona renta activa, fecha y estado de regreso
    FE->>API: PATCH /api/rentals/{id}/return (JWT)
    API->>SVC: registerReturn(id, returnRequest)
    SVC->>DB: Busca renta ACTIVE
    SVC->>DB: Marca Rental como COMPLETED y guarda returnCondition
    alt Regresa con falla mecánica
        SVC->>DB: Vehicle -> UNAVAILABLE + MECHANICAL_FAILURE
    else Regresa bien o con detalles menores
        SVC->>DB: Vehicle -> AVAILABLE + returnCondition
    end
    SVC-->>API: 200 OK
    API-->>FE: Vehículo actualizado
```

## 4. Pseudocódigo de los procesos principales

### Crear una renta

```text
createRental(clientId, vehicleId, startDate, endDate, employeeNumber):
    si endDate < startDate:
        lanzar BusinessException("La fecha de fin no puede ser anterior a la de inicio")

    dias = max(1, diasEntre(startDate, endDate))
    si dias > maxRentalDays:
        lanzar BusinessException("Se excede el máximo de días permitido")

    client = buscarCliente(clientId)   // 404 si no existe
    vehicle = buscarVehiculo(vehicleId) // 404 si no existe

    si vehicle.conditionStatus == MECHANICAL_FAILURE:
        lanzar BusinessException("El vehículo tiene fallas mecánicas")

    si vehicle.status != AVAILABLE:
        lanzar BusinessException("El vehículo no está disponible")

    total = dias * vehicle.dailyRate

    // Transacción (@Transactional)
    crear Rental con status = ACTIVE, initialCondition = vehicle.conditionStatus, dailyRate = vehicle.dailyRate, totalAmount = total
    vehicle.status = RENTED
    guardar rental y vehicle

    retornar RentalResponse
```

### Registrar una devolución

```text
registerReturn(rentalId, returnDate, returnCondition):
    rental = buscarRenta(rentalId) // 404 si no existe

    si rental.status != ACTIVE:
        lanzar BusinessException("Esta renta ya fue devuelta")

    si returnDate < rental.startDate:
        lanzar BusinessException("La fecha de devolución no puede ser menor al inicio")

    // Transacción (@Transactional)
    rental.returnDate = returnDate
    rental.returnCondition = returnCondition
    rental.status = COMPLETED

    vehicle = rental.vehicle
    vehicle.conditionStatus = returnCondition
    si returnCondition == MECHANICAL_FAILURE:
        vehicle.status = UNAVAILABLE
    si no:
        vehicle.status = AVAILABLE

    guardar rental y vehicle
    retornar RentalResponse
```