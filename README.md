# 🏨 AirbnbApp - Spring Boot Project

A scalable, robust hotel booking platform designed to handle real-time room searches, guest management, and secure online transactions. This application features a highly optimized inventory management system to eliminate overbooking and dynamically adjust room rates.

---

## 🚀 Key Features

### 🔐 Authentication & Authorization
* **Secure Onboarding:** Full user registration and login endpoints.
* **Token-Based Security:** Stateless JWT authentication for API protection.
* **Role-Based Access Control (RBAC):** Distinct permissions for `Admin` and `User` roles.
* **Method-Level Security:** Fine-grained access control using Spring Security's `@PreAuthorize`.

### 🏢 Hotel & Room Management
* **Hotel Operations:** Complete CRUD capabilities to create, update, and view hotel profiles.
* **Status Control:** Toggle visibility via activate/deactivate hotel triggers.
* **Rich Content:** Support for hotel photo uploads and granular amenity profiling.
* **Room Architecture:** Flexible configurations for room types, specific capacities, and room-level amenities.

### 📊 Advanced Inventory Management
* **Daily Tracking:** Precise, per-day room inventory monitoring.
* **Concurrency Control:** Booked count tracking mechanisms to prevent accidental overbooking.
* **Inventory Toggles:** Administrative ability to close room availability for specific dates.
* **Dynamic Pricing:** Integrated support for pricing adjustments using a calculated `surgeFactor`.

### 🧳 Guest Management
* **Multi-Guest Support:** Ability to link multiple guests to a single reservation.
* **Data Association:** Direct database relationships mapping guests to historical booking files.

### 💳 Payment Integration
* **Stripe Gateway:** Secure, production-ready credit card processing.
* **Audit Trails:** Complete logging of transaction IDs and real-time payment status tracking.
* **Hooked Workflow:** Automatic booking confirmation triggered only upon successful payment verification.

---

## 🔄 Booking Workflow

The application enforces a strict, transactional multi-step checkout funnel:

```text
  [ Create Booking ] 
          │
          ▼
   [ Add Guests ] 
          │
          ▼
 [ Stripe Payment ] 
          │
          ▼
[ Confirm Booking ]
```

---

## 🛠️ Technical Architecture & Design

### REST API Development
* Built following strict **RESTful API** design principles.
* Decoupled data layers using **DTO (Data Transfer Object)** request/response models.
* Robust input data validation using Spring Validation annotations.

### Database Architecture
* Fully normalized relational schema optimizing data integrity.
* Structured mappings utilizing JPA/Hibernate annotations:
  * `@OneToOne` (e.g., User Profile mappings)
  * `@OneToMany` / `@ManyToOne` (e.g., Hotels to Rooms, Bookings to Guests)
  * `@ManyToMany` with configured explicit Join Tables (e.g., Rooms to Amenities)

### Resilient Error Handling
* **Global Exception Handler:** Centralized `@ControllerAdvice` layer intercepting application errors.
* **Custom Domain Exceptions:** Custom-typed exceptions for precise runtime error contexts (e.g., `InventoryUnavailableException`).
* **Standardized Responses:** Uniform, predictable API error payloads across all endpoints.

---

## 💻 Tech Stack

* **Backend Framework:** Spring Boot 3.x
* **Security:** Spring Security, JWT (JSON Web Tokens)
* **Database Layer:** Spring Data JPA, Hibernate
* **Payment Processing:** Stripe Java SDK
* **Build Tool:** Maven / Gradle
