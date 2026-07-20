# airBnbApp-Spring-boot-Project
AirBnbApp-Spring-boot-Project

Developed a scalable hotel booking platform that enables users to search hotels, book rooms, manage guests, and make secure online payments via Stripe. Implemented JWT-based authentication, inventory management to prevent overbooking, dynamic pricing support, and role-based authorization using Spring Security.

Key Functionalities:

Authentication & Authorization
-User Registration
-User Login
-JWT Authentication
-Role-Based Authorization (Admin/User)
-Protected APIs using Spring Security
-Method-level security using @PreAuthorize


Hotel Management
-Create Hotel
-Update Hotel
-View Hotel Details
-Activate/Deactivate Hotels
-Upload Hotel Photos
-Manage Amenities

Room Management
-Create Rooms
-Update Rooms
-Room Capacity
-Room Type Management


Inventory Management(This is one of the strongest features of your project)
-Per-day room inventory tracking
-Booked count management
-Total room availability
-Close inventory for specific dates
-Dynamic pricing support (surgeFactor)
-Prevent overbooking
-Room Amenities

Booking System
-Booking Initialization
-Guest Addition
-Booking Review
-Booking Confirmation
-Booking Status Management

Booking Flow:
Create Booking
↓
Add Guests
↓
Payment
↓
Confirm Booking

Guest Management
-Add Multiple Guests
-Associate Guests with Bookings
-Maintain Guest History


Payment Integration
-Stripe Payment Gateway Integration
-Payment Records
-Transaction IDs
-Payment Status Tracking
-Booking Confirmation After Payment

REST API Development
-CRUD APIs
-DTO-based request/response models
-Validation
-Exception handling

Database Design
-One-to-One
-One-to-Many
-Many-to-Many
-Join Tables
-Proper normalization


Exception Handling
-Global Exception Handler
-Custom Exceptions
-Standard API Error Responses
