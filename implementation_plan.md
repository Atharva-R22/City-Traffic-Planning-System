# Smart City Traffic Intelligence Platform - Simplified 10-Day Plan

Based on your strict requirements, we are completely removing Docker, Complex Microservices, and advanced configurations. We will build a **Single Spring Boot Application (Monolith)** with an integrated React frontend or simple standalone React app, using a zero-config local database (H2). 

## 10-Day Roadmap

*   **Day 1: Project Scaffolding & Setup** (Setting up Spring Boot, H2 Database, Basic Entity)
*   **Day 2: Traffic Simulation Engine** (A simple Spring `@Scheduled` task to generate fake traffic data automatically)
*   **Day 3: Core Business Logic & APIs** (Service layer to process data and REST APIs to fetch it)
*   **Day 4: Simple Local Kafka Setup** (One local Kafka topic, simple producer/consumer in the same app)
*   **Day 5: Alert Generation Logic** (If traffic density > 80%, trigger a Kafka event and print an alert)
*   **Day 6: Frontend React Setup** (Vite + React + Tailwind CSS)
*   **Day 7: API Integration** (Connect React to Spring Boot to show traffic data in a simple table)
*   **Day 8: Map Visualization** (Integrate Leaflet.js to show traffic points on a simple map)
*   **Day 9: Dashboard & Analytics** (Add Chart.js to show traffic trends)
*   **Day 10: Polish, Bug Fixes & Documentation**

---

## Proposed Changes for Day 1

We will initialize the Spring Boot backend in `c:\Users\HP\Traffic-PlanningSystem\backend`.

### Technology Choices for Day 1:
*   **Spring Boot 3.x**
*   **H2 Database**: An in-memory database. *Why?* Because it requires ZERO installation or configuration. It runs entirely inside Spring Boot and is perfect for college projects.
*   **Spring Data JPA**: For simple database operations.
*   **Spring Web**: For REST APIs.

### Files to Create:

#### [NEW] `backend/pom.xml`
Standard Maven configuration with Web, JPA, and H2 dependencies.

#### [NEW] `backend/src/main/resources/application.properties`
Simple properties to enable the H2 console and set the server port to 8080.

#### [NEW] `backend/src/main/java/com/traffic/TrafficApplication.java`
The main Spring Boot entry point.

#### [NEW] `backend/src/main/java/com/traffic/model/TrafficData.java`
A simple entity class with fields:
*   `id`
*   `locationName`
*   `latitude`
*   `longitude`
*   `vehicleCount`
*   `status` (e.g., "NORMAL", "CONGESTION")

#### [NEW] `backend/src/main/java/com/traffic/repository/TrafficDataRepository.java`
A simple JPA interface to save and retrieve traffic data.

#### [NEW] `backend/src/main/java/com/traffic/controller/TestController.java`
A basic "Hello World" endpoint just to verify the server is running correctly.

## User Review Required

> [!IMPORTANT]
> **Database Choice:** I proposed **H2 Database** because it requires no installation and keeps things extremely simple. If you prefer **MySQL**, please let me know, but note that MySQL requires you to install it manually on your Windows machine.
> 
> **Kafka:** We will use a standard local Kafka installation for Day 4. I will provide simple commands to start it when we get there.
>
> Please **approve this plan**, and I will immediately generate the Day 1 code directly into your workspace folder!
