```mermaid
classDiagram
    direction TB
    class User {
        Integer id
        String email
        String passwordHash
        UserRole role
        boolean active
    }
    class Client {
        Integer id
        String firstName
        String lastName
        String dni
        String email
        String phone
        boolean active
    }
    class Province {
        Integer id
        String name
        boolean active
    }
    class City {
        Integer id
        String name
        boolean active
    }
    class Property {
        Integer id
        String title
        String address
        BigDecimal price
        BigDecimal maintenanceFee
        PropertyType propertyType
        PropertyStatus status
        boolean active
    }
    class Rental {
        Integer id
        LocalDate startDate
        LocalDate endDate
        boolean active
    }
    class RentalRate {
        Integer id
        YearMonth effectivePeriod
        BigDecimal monthlyRent
        boolean active
    }
    class Task {
        Integer id
        String title
        TaskStatus status
        BigDecimal cost
        LocalDateTime createdAt
        LocalDateTime completedAt
        boolean active
    }
    class Expense {
        Integer id
        String description
        ExpenseCategory category
        BigDecimal amount
        YearMonth period
        LocalDate date
        boolean active
    }
    class Charge {
        Integer id
        String description
        ChargeConcept concept
        BigDecimal amount
        YearMonth period
        boolean active
    }
    class Payment {
        Integer id
        BigDecimal amount
        LocalDate date
        PaymentMethod method
        boolean active
    }
    User "0..1" -- "0..1" Client : user
    Province "1" -- "0..*" City : province
    City "1" -- "0..*" Property : city
    Client "1" -- "0..*" Property : owner
    Property "1" -- "0..*" Rental : property
    Client "1" -- "0..*" Rental : tenant
    Rental "1" -- "1..*" RentalRate : rental
    Property "1" -- "0..*" Task : property
    Property "1" -- "0..*" Expense : property
    Task "0..1" -- "0..1" Expense : task
    Property "1" -- "0..*" Charge : property
    Client "1" -- "0..*" Charge : responsible
    Rental "0..1" -- "0..*" Charge : rental
    Expense "0..1" -- "1" Charge : expense
    Charge "1" -- "0..*" Payment : charge
```
