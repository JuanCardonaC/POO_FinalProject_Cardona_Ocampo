# Movie Rental System

Proyecto Final — Programación Orientada a Objetos (Java)

## 1. Integrantes

| Nombre | Código |
|---|---|
| Diego Alejandro Ocampo Ospina | 57972 |
| Juan Felipe Cardona Cardenas | 64154 |

## 2. Descripción general

**Movie Rental System** es una aplicación de consola de uso interno para los empleados de una tienda de alquiler de películas. El sistema separa el catálogo de títulos (`Movie`) de los ejemplares físicos individuales (`MovieCopy`), permitiendo gestionar categorías, películas (estrenos y regulares con tarifas polimórficas), clientes, empleados, alquileres, devoluciones con cálculo de multas, pagos, reportes, persistencia binaria, exportación/importación CSV y recomendaciones de películas para apoyar la atención al cliente.

## 3. Estructura del proyecto

```text
POO_FinalProject_Cardona_Ocampo/
├── src/
│   ├── domain/                  # Entidades, enums y reglas de negocio (sin consola ni archivos)
│   │   ├── Category.java
│   │   ├── CopyStatus.java
│   │   ├── Customer.java
│   │   ├── Employee.java
│   │   ├── Movie.java
│   │   ├── MovieCopy.java
│   │   ├── NewReleaseMovie.java
│   │   ├── Payment.java
│   │   ├── PaymentMethod.java
│   │   ├── PaymentType.java
│   │   ├── Person.java
│   │   ├── RegularMovie.java
│   │   ├── Rental.java
│   │   ├── RentalItem.java
│   │   ├── RentalStatus.java
│   │   └── Store.java
│   ├── data/                    # Serialización, CSV y carga de datos de ejemplo
│   │   ├── CsvExporter.java
│   │   ├── CsvImporter.java
│   │   ├── SampleDataLoader.java
│   │   └── StorePersistence.java
│   └── ui/                      # Menús modulares de consola
│       ├── CatalogMenu.java
│       ├── InputReader.java
│       ├── Main.java
│       ├── PeopleMenu.java
│       ├── RentalMenu.java
│       └── ReportAndDataMenu.java
├── docs/
│   └── demo-input.txt           # Script de entrada de la demostración
├── README.md
└── .gitignore
```

## 4. Requisitos e instrucciones para compilar y ejecutar

### Requisitos
- Java JDK 25 o superior (verificado con JDK 26.0.1).
- Sin dependencias externas ni frameworks (solo biblioteca estándar de Java).

### Compilar y ejecutar en Windows (PowerShell)

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out ui.Main
```

### Ejecutar el guion de demostración

```powershell
Get-Content docs\demo-input.txt | java -cp out ui.Main
```

### Desde VS Code
1. Abrir la carpeta raíz del repositorio en VS Code con la extensión *Extension Pack for Java*.
2. Abrir `src/ui/Main.java` y presionar **Run** sobre el método `main`.

## 5. Ejemplo de entrada y salida

Tomado de una ejecución real usando [docs/demo-input.txt](docs/demo-input.txt) (carga datos de ejemplo, crea el alquiler `R-0004`, registra una devolución con 3 días de retraso y cobra la multa, consulta recomendaciones para `CUS-01` y verifica ingresos totales):

```text
========================================
          MOVIE RENTAL SYSTEM           
========================================
No saved store found. Starting with an empty store.
Load sample data? (y/n): y
Sample data loaded.

============== MAIN MENU ===============
1. Movies
2. Categories
3. Customers
4. Employees
5. Rentals
6. Reports & Decision Support
7. Data
8. Save and Exit
0. Exit without Saving
========================================
Select an option: 5

--- Rentals Menu ---
1. Create rental              6. Filter rentals by due date
2. Return rental              7. Find rentals by customer
3. Cancel rental              8. View rental details (by ID)
4. List all rentals           9. Register extra payment
5. Filter rentals by status   0. Back
Option: 1
Customer ID: CUS-03
Employee ID: EMP-01
Available movies and copies:
  MOV-01  Dune: Messiah            [New Release] Max 3 d | Copies: MOV-01-C2, MOV-01-C3
  MOV-02  Mad Max: Fury Road       [Regular    ] Max 7 d | Copies: MOV-02-C2
  MOV-03  John Wick                [Regular    ] Max 7 d | Copies: MOV-03-C1, MOV-03-C2
  MOV-04  Project Hail Mary        [New Release] Max 3 d | Copies: MOV-04-C2, MOV-04-C3
  MOV-05  Interstellar             [Regular    ] Max 7 d | Copies: MOV-05-C2
  MOV-06  Super Troopers 3         [New Release] Max 3 d | Copies: MOV-06-C1, MOV-06-C2
  MOV-07  The Grand Budapest Hotel [Regular    ] Max 7 d | Copies: MOV-07-C2
  MOV-08  The Odyssey              [New Release] Max 3 d | Copies: MOV-08-C1, MOV-08-C2
Copy code to add (Enter to finish): MOV-06-C1
  Added copy MOV-06-C1 (Super Troopers 3).
Copy code to add (Enter to finish):
Rental days: 2
Rental R-0004 created. Base total: 16000 COP | Due date: 2026-11-30
  Payment method: 1. CASH | 2. CARD | 3. TRANSFER
  Select method (1-3): 1
Initial payment recorded. Remaining balance: 0 COP

Option: 2
Rental ID to return: R-0004
Return date (yyyy-MM-dd, Enter for today): 2026-12-03
Rental R-0004 marked as RETURNED.
Late fee (3 day(s) late): 12000 COP
  Payment method: 1. CASH | 2. CARD | 3. TRANSFER
  Select method (1-3): 2
Late fee payment recorded.
Remaining balance: 0 COP

Select an option: 6
Option: 6
Customer ID: CUS-01
Recommendations for Ana Martinez:
ID       Title                    Type         Category     Reason                            
----------------------------------------------------------------------------------------------
MOV-03   John Wick                Regular      Action       based on your history in Action   
MOV-04   Project Hail Mary        New Release  Sci-Fi       based on your history in Sci-Fi   
MOV-06   Super Troopers 3         New Release  Comedy       most rented in the store          
MOV-07   The Grand Budapest Hotel Regular      Comedy       most rented in the store          
MOV-08   The Odyssey              New Release  Drama        most rented in the store          

Option: 5
Total store income: 105000 COP
```

## 6. Tabla CRUD y restricciones de integridad

| Entidad | Crear | Leer / Buscar / Filtrar | Actualizar | Eliminar / Alternativa | Restricciones aplicadas |
|---|---|---|---|---|---|
| **Category** | Sí | Sí (listar, buscar por ID) | Nombre y descripción | **Eliminar** (`removeCategory`) | Solo se elimina si ninguna película (activa o inactiva) usa la categoría. Alternativa: reasignar categoría de esas películas. |
| **Movie** (`NewReleaseMovie` / `RegularMovie`) | Sí | Sí (todas, disponibles, por categoría, coincidencia parcial de título y detalle) | Cambiar categoría (`setCategory`) | **Eliminar** sin historial (`removeMovie`) o **Desactivar** (`deactivate`) | Si tiene alquileres asociados no se elimina; se desactiva (y solo si ninguna copia está `RENTED`). Título, año y duración no se editan. |
| **MovieCopy** | Sí (`addCopy`) | Sí (en detalle y búsqueda por **código exacto** `MOV-01-C1`) | Cambiar estado (`markAsDamaged`, `retire`) | **Eliminar** sin historial (`removeCopy`) o **Retirar** (`retire`) | Código único global. Si tiene alquileres asociados no se elimina; se retira. No se retira ni elimina si está `RENTED`. |
| **Customer** | Sí | Sí (listar y buscar por ID con historial) | Teléfono y email | **Eliminar** sin historial (`removeCustomer`) o **Desactivar** (`deactivate`) | Si tiene alquileres asociados no se elimina; se desactiva (solo si no tiene alquileres activos). Máximo 3 alquileres activos simultáneos. |
| **Employee** | Sí | Sí (listar y buscar por ID) | Cargo, teléfono y email | **Desactivar** (`deactivate`) | Nunca se elimina para conservar trazabilidad. Inactivo no puede registrar nuevos alquileres. |
| **Rental** | Sí (`createRental`) | Sí (todos, por ID, por cliente, filtro por estado, filtro por fecha prevista, vencidos y por período) | Devolver (`returnRental`) o Anular (`cancelRental`) | **Anular** (`CANCELLED`) | Registro histórico: nunca se edita ni se elimina. Solo se devuelve o anula si está `ACTIVE`; la devolución libera las copias. |
| **RentalItem** | Sí (interno al crear alquiler) | Sí (en detalle de alquiler) | No permitido | No permitido | Guarda una instantánea (`price`) calculada al crear el alquiler; no cambia posteriormente. |
| **Payment** | Sí (`registerPayment`) | Sí (en detalle de alquiler) | No permitido (inmutable) | No permitido | Sin setters. Rechaza montos `<= 0`, alquileres `CANCELLED` y sobrepagos mayores a `getBalanceDue()`. |

## 7. Componente de apoyo a decisiones y reportes

1. **Recomendaciones de películas** (`Store.recommendMovies(Customer customer)`): usa únicamente `ArrayList` y ciclos simples (sin librerías externas ni mapas). Consulta `customer.getRentedCategories()` (categorías distintas de alquileres no cancelados ordenadas de mayor a menor frecuencia), recomienda películas disponibles no alquiladas previamente por el cliente hasta completar **5**, y completa si faltan con las disponibles más alquiladas de toda la tienda sin duplicados.
2. **Alertas de alquileres próximos a vencer o vencidos** (`Store.getDueSoonOrOverdueRentals(referenceDate, daysAhead)`): identifica alquileres activos que ya están vencidos (`OVERDUE`) o cuya fecha prevista de devolución está dentro de la ventana de días indicada (`DUE SOON`).
3. **Reportes por período** (`Store.getRentalsByPeriod` y `Store.getReturnsByPeriod`): listan los alquileres iniciados y las devoluciones registradas dentro de un rango de fechas dado.

## 8. Persistencia y formato de archivos CSV

### Persistencia binaria
- Archivo: `storage/store.ser` (crea la carpeta `storage/` automáticamente si no existe).
- Implementada en `data.StorePersistence` mediante `ObjectOutputStream` y `ObjectInputStream` con `try-with-resources`.
- Serializa el objeto raíz `Store` completo. Al guardar escribe primero en `storage/store.ser.tmp` y luego reemplaza el archivo final para evitar corrupción si ocurre un fallo a mitad de escritura.

### Exportación CSV (carpeta `exports/`)
- `exports/movies.csv`: `id,title,type,category,releaseYear,durationMinutes,active,totalCopies,availableCopies`
- `exports/customers.csv`: `id,fullName,phone,email,active,activeRentals`
- `exports/rentals.csv` (una fila por ítem): `rentalId,customerId,employeeId,rentalDate,dueDate,returnDate,status,movieId,copyCode,days,subtotal`
- `exports/overdue_rentals.csv`: `rentalId,customerId,customerName,dueDate,daysLate,estimatedLateFees,balanceDue`

### Importación CSV de películas
- Implementada en `data.CsvImporter.importMovies(...)`.
- Columnas esperadas (la primera línea de encabezado se ignora): `id,title,releaseYear,durationMinutes,type,categoryId,copies` donde `type` es `NEW_RELEASE` o `REGULAR`.
- Valida cada fila pasando por `store.registerMovie(...)` y genera códigos de copia únicos (`<movieId>-C1`, `<movieId>-C2`, ...) mediante `movie.addCopy(...)`. Las filas inválidas se reportan con su número de línea sin detener la importación.

## 9. Diagrama de clases

```mermaid
classDiagram
direction TB
    class Category {
        -String id
        -String name
        -String description
        +getId() String
        +getName() String
        +getDescription() String
        +setName(String name) void
        +setDescription(String description) void
        +toString() String
    }

    class Movie {
        -String id
        -String title
        -int releaseYear
        -int durationMinutes
        -boolean active
        -Category category
        -ArrayList~MovieCopy~ copies
        +addCopy(String code) MovieCopy
        +removeCopy(String code) void
        +findCopyByCode(String code) MovieCopy
        +getAvailableCopies() List~MovieCopy~
        +isAvailable() boolean
        +deactivate() void
        +setCategory(Category category) void
        +getId() String
        +getTitle() String
        +getReleaseYear() int
        +getDurationMinutes() int
        +isActive() boolean
        +getCategory() Category
        +getCopies() List~MovieCopy~
        +calculateRentalPrice(int days) double*
        +calculateLateFee(int daysLate) double*
        +getMaxRentalDays() int*
        +getTypeName() String*
        +toString() String
    }

    class NewReleaseMovie {
        -double DAILY_RATE$
        -double LATE_FEE_PER_DAY$
        -int MAX_RENTAL_DAYS$
        +calculateRentalPrice(int days) double
        +calculateLateFee(int daysLate) double
        +getMaxRentalDays() int
        +getTypeName() String
    }

    class RegularMovie {
        -double DAILY_RATE$
        -int LONG_RENTAL_MIN_DAYS$
        -double LONG_RENTAL_DISCOUNT$
        -double LATE_FEE_PER_DAY$
        -int MAX_RENTAL_DAYS$
        +calculateRentalPrice(int days) double
        +calculateLateFee(int daysLate) double
        +getMaxRentalDays() int
        +getTypeName() String
    }

    class MovieCopy {
        -String code
        -Movie movie
        -CopyStatus status
        +getCode() String
        +getMovie() Movie
        +getStatus() CopyStatus
        +isAvailable() boolean
        +markAsRented() void
        +markAsReturned() void
        +markAsDamaged() void
        +retire() void
        +toString() String
    }

    class CopyStatus {
        AVAILABLE
        RENTED
        DAMAGED
        RETIRED
    }

    class Person {
        -String id
        -String fullName
        -String phone
        -String email
        +getId() String
        +getFullName() String
        +getPhone() String
        +getEmail() String
        +setPhone(String phone) void
        +setEmail(String email) void
        +getRole() String*
        +toString() String
    }

    class Customer {
        -int MAX_ACTIVE_RENTALS$
        -boolean active
        -ArrayList~Rental~ rentalHistory
        +isActive() boolean
        +canRent() boolean
        +countActiveRentals() int
        +hasActiveRentals() boolean
        +addRental(Rental rental) void
        +getRentedCategories() List~Category~
        +deactivate() void
        +getRentalHistory() List~Rental~
        +getRole() String
    }

    class Employee {
        -String position
        -boolean active
        +getPosition() String
        +isActive() boolean
        +setPosition(String position) void
        +deactivate() void
        +getRole() String
    }

    class Rental {
        -String id
        -Customer customer
        -Employee employee
        -LocalDate rentalDate
        -LocalDate dueDate
        -LocalDate returnDate
        -RentalStatus status
        -String cancellationReason
        -ArrayList~RentalItem~ items
        -ArrayList~Payment~ payments
        +calculateBaseTotal() double
        +calculateLateFees(LocalDate date) double
        +getDaysLate(LocalDate date) int
        +isOverdue(LocalDate today) boolean
        +registerReturn(LocalDate date) void
        +cancel(String reason) void
        +addPayment(Payment payment) void
        +getBalanceDue() double
        +getId() String
        +getCustomer() Customer
        +getEmployee() Employee
        +getRentalDate() LocalDate
        +getDueDate() LocalDate
        +getReturnDate() LocalDate
        +getStatus() RentalStatus
        +getCancellationReason() String
        +getItems() List~RentalItem~
        +getPayments() List~Payment~
        +toString() String
    }

    class RentalStatus {
        ACTIVE
        RETURNED
        CANCELLED
    }

    class RentalItem {
        -MovieCopy copy
        -int days
        -double price
        +getCopy() MovieCopy
        +getDays() int
        +getMovie() Movie
        +getSubtotal() double
        +calculateLateFee(int daysLate) double
        +toString() String
    }

    class Payment {
        -String id
        -double amount
        -LocalDate date
        -PaymentType type
        -PaymentMethod method
        +getId() String
        +getAmount() double
        +getDate() LocalDate
        +getType() PaymentType
        +getMethod() PaymentMethod
        +toString() String
    }

    class PaymentType {
        RENTAL
        LATE_FEE
    }

    class PaymentMethod {
        CASH
        CARD
        TRANSFER
    }

    class Store {
        -String name
        -ArrayList~Category~ categories
        -ArrayList~Movie~ movies
        -ArrayList~Customer~ customers
        -ArrayList~Employee~ employees
        -ArrayList~Rental~ rentals
        +addCategory(Category category) void
        +removeCategory(String id) void
        +findCategoryById(String id) Category
        +registerMovie(Movie movie) void
        +findMovieById(String id) Movie
        +deactivateMovie(String id) void
        +removeMovie(String id) void
        +findCopyByCode(String code) MovieCopy
        +removeCopy(String code) void
        +getMoviesByCategory(Category category) List~Movie~
        +getAvailableMovies() List~Movie~
        +searchMoviesByTitle(String text) List~Movie~
        +registerCustomer(Customer customer) void
        +findCustomerById(String id) Customer
        +deactivateCustomer(String id) void
        +removeCustomer(String id) void
        +registerEmployee(Employee employee) void
        +findEmployeeById(String id) Employee
        +deactivateEmployee(String id) void
        +createRental(Customer customer, Employee employee, List~MovieCopy~ copies, int days) Rental
        +returnRental(String rentalId, LocalDate returnDate) double
        +cancelRental(String rentalId, String reason) void
        +findRentalById(String id) Rental
        +registerPayment(String rentalId, double amount, PaymentType type, PaymentMethod method) void
        +getOverdueRentals(LocalDate today) List~Rental~
        +getDueSoonOrOverdueRentals(LocalDate referenceDate, int daysAhead) List~Rental~
        +getRentalsByStatus(RentalStatus status) List~Rental~
        +getRentalsByDueDate(LocalDate dueDate) List~Rental~
        +getRentalsByPeriod(LocalDate startDate, LocalDate endDate) List~Rental~
        +getReturnsByPeriod(LocalDate startDate, LocalDate endDate) List~Rental~
        +calculateTotalIncome() double
        +recommendMovies(Customer customer) List~Movie~
        +getName() String
        +getCategories() List~Category~
        +getMovies() List~Movie~
        +getCustomers() List~Customer~
        +getEmployees() List~Employee~
        +getRentals() List~Rental~
    }

    <<abstract>> Movie
    <<enumeration>> CopyStatus
    <<abstract>> Person
    <<enumeration>> RentalStatus
    <<enumeration>> PaymentType
    <<enumeration>> PaymentMethod

    Movie <|-- NewReleaseMovie
    Movie <|-- RegularMovie
    Person <|-- Customer
    Person <|-- Employee
    Store "1" o-- "0..*" Category
    Store "1" o-- "0..*" Movie
    Store "1" o-- "0..*" Customer
    Store "1" o-- "0..*" Employee
    Store "1" o-- "0..*" Rental
    Movie "1" *-- "0..*" MovieCopy : copies
    Rental "1" *-- "1..*" RentalItem : items
    Rental "1" *-- "0..*" Payment : payments
    Movie "0..*" --> "1" Category : belongs to
    RentalItem "0..*" --> "1" MovieCopy : rents
    Rental "0..*" --> "1" Employee : registered by
    Customer "1" -- "0..*" Rental : rents
    MovieCopy --> CopyStatus
    Rental --> RentalStatus
    Payment --> PaymentType
    Payment --> PaymentMethod
```

## 10. Reglas de negocio y constantes

Moneda: pesos colombianos (**COP**).

| Clase | Constante | Valor | Regla |
|---|---|---|---|
| `NewReleaseMovie` | `DAILY_RATE` | `8000.0` | Tarifa diaria de estreno |
| `NewReleaseMovie` | `LATE_FEE_PER_DAY` | `4000.0` | Multa por día de retraso |
| `NewReleaseMovie` | `MAX_RENTAL_DAYS` | `3` | Plazo máximo de alquiler |
| `RegularMovie` | `DAILY_RATE` | `4000.0` | Tarifa diaria regular |
| `RegularMovie` | `LONG_RENTAL_MIN_DAYS` | `5` | Días mínimos para descuento |
| `RegularMovie` | `LONG_RENTAL_DISCOUNT` | `0.15` | 15 % de descuento cuando `days >= 5` |
| `RegularMovie` | `LATE_FEE_PER_DAY` | `2000.0` | Multa por día de retraso |
| `RegularMovie` | `MAX_RENTAL_DAYS` | `7` | Plazo máximo de alquiler |
| `Customer` | `MAX_ACTIVE_RENTALS` | `3` | Máximo de alquileres activos por cliente |

Reglas adicionales clave:
- Un alquiler cuenta como **1** respecto a `MAX_ACTIVE_RENTALS` sin importar cuántas copias incluya.
- `Store.createRental(...)` valida cliente, empleado, copias disponibles sin repetidos y rango de días antes de modificar estado alguno.
- Al anular un alquiler (`CANCELLED`), los pagos previos se conservan por trazabilidad pero se excluyen de `Store.calculateTotalIncome()` (reembolso gestionado fuera del sistema) y `getBalanceDue()` retorna `0`.
- Validaciones de persona: teléfono solo dígitos de 7 a 15 caracteres; email no vacío con `@`.
