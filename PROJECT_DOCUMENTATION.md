# Smart City Traffic Intelligence Platform
**Comprehensive Project Documentation**

## 1. Project Purpose
The **Smart City Traffic Intelligence Platform** is an enterprise-grade, real-time traffic monitoring and alert system. The primary purpose of this project is to simulate, monitor, and manage city-wide traffic congestion using a modern event-driven architecture. 

In a real-world scenario, city planners and traffic control rooms need immediate visibility into traffic bottlenecks to redirect emergency services, adjust traffic light timings, or dispatch authorities. This platform solves that problem by processing thousands of traffic data points in real-time, intelligently filtering out "noise" (normal traffic), and immediately pushing high-priority alerts to a central dashboard.

## 2. How the System Works (Architecture Flow)

1. **Data Generation (Simulation Engine):** The backend contains a sophisticated `TrafficSimulationService` that runs every 5 seconds. It uses a "Random Walk" algorithm to smoothly simulate traffic volume across 5 major city intersections.
2. **Intelligent Alert Logic:** As data is generated, it passes through the `AlertService`. Instead of creating an alert for every single car, the system classifies traffic into four levels: `NORMAL`, `MEDIUM`, `HIGH`, and `CRITICAL`.
3. **Event-Driven Messaging:** If traffic hits a `HIGH` or `CRITICAL` threshold, the backend instantly publishes this data as a message to **Apache Kafka**.
4. **Data Persistence:** All raw traffic data and generated alerts are saved into a **MySQL** database for historical analytics.
5. **Real-time Dashboard:** The React frontend continuously polls the Spring Boot REST APIs to fetch the latest traffic data.
6. **Live Geospatial Mapping:** The React application utilizes Leaflet.js to plot these intersections on a map. As the backend data changes, the map markers instantly pulse and change colors (Green -> Yellow -> Red).

---

## 3. Technologies Used in Detail

### Backend Technologies
*   **Java 17 & Spring Boot 3.x:** The core framework of the application. Spring Boot was chosen for its rapid development capabilities, dependency injection, and enterprise readiness. It handles the REST APIs, database connections, and background scheduling.
*   **Apache Kafka (KRaft Mode):** A distributed event streaming platform. Used for real-time data pipelines. When a traffic jam happens, Kafka ensures that the alert is reliably and instantly broadcasted. We use Kafka 4.x in KRaft mode, which entirely removes the old Zookeeper dependency for a faster, modern setup.
*   **Spring Data JPA & Hibernate:** The ORM (Object-Relational Mapping) layer. It allows us to interact with the database using Java Objects (`TrafficData`, `Alert`) instead of writing raw SQL queries.
*   **MySQL Database:** The relational database used to permanently store our traffic metrics and the lifecycle state of alerts (Acknowledged, Resolved, etc.).

### Frontend Technologies
*   **React 19 (via Vite):** The UI framework. React allows us to build a dynamic, single-page application. Vite was used instead of Create React App because it is significantly faster at compiling and hot-reloading code.
*   **Tailwind CSS v4:** A utility-first CSS framework. It allows us to rapidly build the stunning, dark-mode "Glassmorphic" (frosted glass) aesthetic without leaving our HTML/JSX files.
*   **React-Leaflet & Leaflet.js:** An open-source mapping library. Used to render the interactive "CartoDB Dark Matter" base map and plot our traffic intersections using precise Latitude/Longitude coordinates.
*   **Recharts:** A composable charting library built on React components. Used to render the smooth, gradient-filled Area Chart on the dashboard that tracks live vehicle volume over time.
*   **Axios:** A promise-based HTTP client used to seamlessly fetch JSON data from our Spring Boot REST APIs.
*   **Lucide-React:** Used for the clean, scalable vector icons seen throughout the sidebar and alert tables.

---

## 4. Why this Project Stands Out (For Project Defense)

If you are defending this project, emphasize the following points to your professors/evaluators:
1. **Event-Driven Architecture:** You aren't just doing a basic CRUD (Create, Read, Update, Delete) app. You implemented **Apache Kafka**, which is an industry-standard tool used by companies like Uber and Netflix to handle massive real-time data streams.
2. **Intelligent Deduplication:** Mention the `AlertService`. You didn't just write "if vehicles > 100, make an alert". You implemented logic to prevent alert spam (deduplication) and manage an alert's lifecycle (Acknowledge vs. Resolve).
3. **Algorithm Implementation:** Mention the **Random Walk algorithm** in the simulation engine that mathematically ensures traffic builds up and cools down naturally, rather than generating wildly random numbers. 
4. **Modern UI/UX:** The application doesn't look like a standard bootstrap template. It uses modern design tokens (Tailwind v4), geospatial data visualization (Leaflet), and real-time polling to create a premium command-center feel.
