# Chat Application: System Design & Architecture

## 1. Introduction

This document outlines the architecture and design principles of the real-time chat application. The system is built as a set of distributed microservices that communicate asynchronously, designed for scalability, resilience, and maintainability. It fulfills all requirements of the assignment, including room management, messaging, and real-time notifications, using Java, Spring Boot, and Redis.

---

## 2. Architecture Overview: Event-Driven Microservices

The system is built on an **event-driven microservice architecture**. This means that instead of services calling each other directly, they communicate by publishing events to a central message broker (Redis Pub/Sub). This decouples the services, allowing them to be developed, deployed, and scaled independently.

The application is composed of four distinct microservices:

-   **API Gateway (`api-gateway`):** The single entry point for all external traffic. It acts as a reverse proxy, routing client requests to the appropriate internal service. This simplifies the client-side logic and provides a unified interface to the system.
-   **Room Service (`room-service`):** This service is the sole authority for managing chat rooms. Its responsibilities are strictly limited to creating rooms, adding participants, and verifying if a room exists. It owns all room-related data.
-   **Message Service (`message-service`):** This service handles the core messaging logic. Its responsibilities are to accept and save new messages to the chat history (a Redis List) and then publish a `NewMessageEvent` to a central Redis Pub/Sub channel. It is completely unaware of which services, if any, are listening for its events.
-   **WebSocket Service (`websocket-service`):** This service manages all persistent WebSocket connections from clients. It subscribes to the `NewMessageEvent` channel. When it receives an event, it identifies the relevant clients(i.e Frontend) connected to that room and pushes the new message to them in real-time.

---

## 3. Key Design Decisions

Several key architectural decisions were made to ensure the system is robust and scalable.

-   **Microservices over Monolith:** A microservice architecture was chosen to ensure separation of concerns, scalability, and flexibility. One key reason was the requirement to demonstrate real-time communication using Pub/Sub, which provides meaningful benefits in a distributed microservice setup but offers little value in a monolithic application.


-   **Event-Driven Communication (Redis Pub/Sub):** Instead of using direct REST API calls between services (which creates tight coupling), we use Redis Pub/Sub as an asynchronous message broker. When the `message-service` publishes an event, it doesn't need to know who is listening. This makes the system highly resilient; if the `websocket-service` is temporarily down, the `message-service` can continue to accept and save messages without interruption.

-   **API Gateway Pattern:** All client-facing traffic is routed through a dedicated API Gateway. This provides a single, consistent entry point to the system, which is crucial for managing security, rate-limiting, and routing logic in one place without cluttering the downstream services.

-   **Dedicated WebSocket Service:** Managing a large number of persistent WebSocket connections is a stateful and resource-intensive task. By isolating this responsibility in its own service, we prevent it from impacting the performance of the core stateless services (`room-service` and `message-service`). This is a critical pattern for building scalable real-time applications.

-   **SOLID Principles & Design Patterns:** At the code level (Low-Level Design), the system adheres to SOLID principles.
    -   **Single Responsibility Principle:** Each class and service has one job.
    -   **Repository Pattern:** Data access logic is encapsulated in repository classes, abstracting the database from the business logic.
    -   **DTOs (Data Transfer Objects):** Immutable Java records are used for all API contracts, ensuring clear and safe data transfer.

---

## 4. Technology Stack

| Component            | Technology              | Justification                                                                                                |
| -------------------- |-------------------------|--------------------------------------------------------------------------------------------------------------|
| Language/Framework   | Java 17 & Spring Boot 3 | A modern, robust, and widely-adopted ecosystem for building high-performance, enterprise-grade applications. |
| API Gateway          | Spring Cloud Gateway    | The standard, feature-rich solution for building API gateways in the Spring ecosystem.                       |
| Database/Broker      | Redis                   | Used for its high-performance data structures (List, Set, Hash) and its powerful Pub/Sub messaging system.   |
| Real-time Comms      | Spring Boot WebSocket   | Provides a standard and efficient implementation for handling WebSocket connections.                         |
| Testing              | JUnit 5, Mockito        | A comprehensive testing stack for unit.                                                                      |

---

## 5. How to Run the Project

The entire application is containerized and can be run with a single command using Docker and Docker Compose.

### Prerequisites:

-   Docker and Docker Compose must be installed.
-   Each microservice must have its own multi-stage `Dockerfile`.

## 5. How to Run the Project

The entire application can be run easily using Docker Compose or manually for development purposes.

### Prerequisites:

-   Docker and Docker Compose (for Option 1).
-   Java 17+ and Maven (for Option 2).
-   Redis installed and running locally (for Option 2).

### Run the Application:

#### 1: Docker Compose For Setting up Infa.

1.  Navigate to the root directory of the project (where `docker-compose.yml` is located).
2.  Run the following command:
    ```bash
    docker compose up --build
    ```
    This command will build a Docker image and start a Redis container.

---

#### 2: Run Manually the SpringBoot Application in the same order.

1.  Make sure Redis is already installed and running locally (e.g., by starting `redis-server`).
2.  Start the microservices one by one in the following order, as services depend on the discovery service being available first. Run each command in a separate terminal.

    ```bash
    # Discovery Service (port 8761)
    cd discovery-service
    mvn spring-boot:run
    ```

    ```bash
    # Room Service (port 8081)
    cd room-service
    mvn spring-boot:run
    ```

    ```bash
    # Message Service (port 8082)
    cd message-service
    mvn spring-boot:run
    ```

    ```bash
    # WebSocket Service (port 8083)
    cd websocket-service
    mvn spring-boot:run
    ```

    ```bash
    # API Gateway (port 8080, entry point for clients)
    cd api-gateway
    mvn spring-boot:run
    ```

### Accessing the Application:

-   The **API Gateway** is available at `http://localhost:8080`.
-   The **WebSocket endpoint** is available at `ws://localhost:8080/ws/chat/{roomId}`. The **WebSocket endpoint** is available at `ws://localhost:8080/ws/chat/{roomId}`.


## 7. Areas for Improvement

While the current architecture is robust, several areas can be enhanced to build a production-grade system.

-   **Enhanced Durability and Persistence:**
    -   **Persistent Chat History:** The **Message Service** should save messages to a persistent database like **PostgreSQL** or **MongoDB** for long-term storage, using Redis as a cache for recent messages.
    -   **Robust Message Broker:** Migrating from Redis Pub/Sub to **RabbitMQ** or **Apache Kafka** would provide guaranteed message delivery, preventing data loss during service outages.
-   **Security Implementation:**
    -   **Authentication & Authorization:** Introduce a dedicated **Authentication Service** to manage user identity. Use **JWT (JSON Web Tokens)** to secure all endpoints via the API Gateway.
-   **System Observability:**
    -   **Centralized Logging, Metrics, and Tracing:** Integrate an observability stack like **OpenTelemetry** for tracing and **Prometheus** for metrics.
