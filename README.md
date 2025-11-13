# Box Delivery Service

A Spring Boot REST API for managing delivery boxes and items with battery and weight constraints.

## Features

- Create delivery boxes with battery and weight limits
- Load items into boxes with validation
- Check loaded items for a box
- Find available boxes for loading (battery > 25%, IDLE state)
- Check battery level for boxes
- Input validation and error handling

## Assumptions Made

- Box State Management: Simple state transitions with basic validation
- Item Uniqueness: Item codes must be unique across the system
- Battery Management: Static battery levels (no charging/discharging simulation)
- Weight Calculation: Current weight is calculated from loaded items
- Data Persistence: H2 in-memory database for simplicity
- Error Handling: Comprehensive error responses with meaningful messages
- API Design: RESTful endpoints with consistent response format

## Technology Stack

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- H2 In-Memory Database
- Maven
- JUnit 5 & Mockito

## Build and Run

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Build the Application
```bash
mvn clean compile