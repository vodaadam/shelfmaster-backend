# ShelfMaster – Warehouse Management System

**ShelfMaster** je komplexní full-stack aplikace pro správu skladových zásob. Systém umožňuje efektivní evidenci produktů, jejich kategorizaci a sledování fyzického umístění ve skladu.

Projekt je navržen jako **třívrstvá aplikace** s odděleným backendem (REST API) a frontendem (SPA).

---

## Tech Stack

### Backend (Server)
* **Jazyk:** Java 21
* **Framework:** Spring Boot 3.5.5
* **Databáze:** PostgreSQL
* **ORM:** Hibernate / Spring Data JPA
* **Dokumentace:** OpenAPI (Swagger UI)
* **Utility:** Flyway (migrace), Lombok, ModelMapper

### Frontend (Klient)
* **Framework:** Vue.js 3 (Composition API)
* **Build Tool:** Vite
* **HTTP Client:** Axios
* **Styling:** CSS (Scoped)

### Infrastruktura
* **Kontejnerizace:** Docker Compose

---

## Architektura a Datový Model

Aplikace pracuje se třemi hlavními entitami v relační databázi:

```mermaid
classDiagram
    class Product {
        UUID id
        String name
        String description
    }
    class Category {
        UUID id
        String name
    }
    class Stock {
        UUID id
        String warehouseSector
        int quantity
    }

    Product "*" -- "*" Category : "Patří do (M:N)"
    Product "1" -- "*" Stock : "Má zásobu (1:N)"