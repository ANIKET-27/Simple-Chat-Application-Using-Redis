# Chat Application: Manual Testing Guide 

This guide provides a comprehensive set of test scenarios to manually verify every feature of the chat application. It includes the `curl` commands to interact with the API and the `redis-cli` commands to verify the state of the database.

---

## Prerequisites

-   All microservices (**api-gateway**, **room-service**, **message-service**, **websocket-service**, and **discovery-service**) are running.
-   The Redis container is running.
-   You have three terminal windows open:
    1.  **Terminal 1:** For `curl` API requests.
    2.  **Terminal 2:** For `redis-cli` database verification (`docker exec -it <redis-container-name> redis-cli`).
    3.  **Terminal 3:** For a WebSocket client like `wscat`.

---

## Scenario 1: The Happy Path (Room Creation, Joining, and Messaging)

**Objective:** Verify the core functionality of creating a room, having users join, sending messages, and retrieving the history.

### Step 1.1: Create Two Chat Rooms

-   **Action:** In **Terminal 1**, create a room named "general".
    ```bash
    curl -X POST http://localhost:8080/api/chatapp/chatrooms \
    -H "Content-Type: application/json" \
    -d '{ "roomName": "general" }'
    ```
-   **Action:** In **Terminal 1**, create a second room named "tech".
    ```bash
    curl -X POST http://localhost:8080/api/chatapp/chatrooms \
    -H "Content-Type: application/json" \
    -d '{ "roomName": "tech" }'
    ```
-   **Verification:** In **Terminal 2** (`redis-cli`), check the global set of rooms.
    ```redis
    SMEMBERS chatrooms
    ```
-   **Expected Output:** You should see both `"general"` and `"tech"`.

### Step 1.2: Join the "general" Room

-   **Action:** In **Terminal 1**, have two different users join the "general" room.
    ```bash
    # User 'alice' joins
    curl -X POST http://localhost:8080/api/chatapp/chatrooms/general/join \
    -H "Content-Type: application/json" \
    -d '{ "participant": "alice" }'

    # User 'bob' joins
    curl -X POST http://localhost:8080/api/chatapp/chatrooms/general/join \
    -H "Content-Type: application/json" \
    -d '{ "participant": "bob" }'
    ```
-   **Verification:** In **Terminal 2**, check the participants for the "general" room.
    ```redis
    SMEMBERS room:general:participants
    ```
-   **Expected Output:** You should see both `"alice"` and `"bob"`.

### Step 1.3: Send a Sequence of Messages

-   **Action:** In **Terminal 1**, send three messages in order.
    ```bash
    # Message 1
    curl -X POST http://localhost:8080/api/chatapp/messages \
    -H "Content-Type: application/json" \
    -d '{ "roomId": "general", "participant": "alice", "message": "Hi everyone!" }'

    # Message 2
    curl -X POST http://localhost:8080/api/chatapp/messages \
    -H "Content-Type: application/json" \
    -d '{ "roomId": "general", "participant": "bob", "message": "Hey Alice, how are you?" }'

    # Message 3
    curl -X POST http://localhost:8080/api/chatapp/messages \
    -H "Content-Type: application/json" \
    -d '{ "roomId": "general", "participant": "alice", "message": "Doing great, thanks!" }'
    ```

### Step 1.4: Retrieve and Verify Chat History

-   **Action:** In **Terminal 1**, retrieve the chat history for the "general" room.
    ```bash
    curl -X GET "http://localhost:8080/api/chatapp/messages/general?limit=10"
    ```
-   **Verification:** The API response should show the three messages in the correct reverse chronological order (most recent first).
    ```json
    {
      "messages": [
        { "participant": "alice", "message": "Doing great, thanks!", "...": "..." },
        { "participant": "bob", "message": "Hey Alice, how are you?", "...": "..." },
        { "participant": "alice", "message": "Hi everyone!", "...": "..." }
      ]
    }
    ```

---

## Scenario 2: Error Handling 🐞

**Objective:** Verify that the system handles invalid requests gracefully.

### Step 2.1: Attempt to Create a Duplicate Room

-   **Action:** In **Terminal 1**, try to create the "general" room again.
    ```bash
    curl -i -X POST http://localhost:8080/api/chatapp/chatrooms \
    -H "Content-Type: application/json" \
    -d '{ "roomName": "general" }'
    ```
-   **Verification:** The response should have an **HTTP status of 409 Conflict**.
    ```http
    HTTP/1.1 409 Conflict
    ...
    {"status":"error","message":"Chat room 'general' already exists."}
    ```

### Step 2.2: Attempt to Join a Non-Existent Room

-   **Action:** In **Terminal 1**, try to join a room that was never created.
    ```bash
    curl -i -X POST http://localhost:8080/api/chatapp/chatrooms/random-room/join \
    -H "Content-Type: application/json" \
    -d '{ "participant": "charlie" }'
    ```
-   **Verification:** The response should have an **HTTP status of 404 Not Found**.
    ```http
    HTTP/1.1 404 Not Found
    ...
    {"status":"error","message":"Chat room 'random-room' not found."}
    ```

---

## Scenario 3: Real-Time Asynchronous Delivery Verification ⚡

**Objective:** Prove that the event-driven flow is working by observing a message being published by one service and received by another, which then pushes it to a live client.

### Step 3.1: Set Up the Listeners

1.  **Action 1:** In **Terminal 2** (`redis-cli`), start monitoring all commands sent to Redis. This will allow us to see the `PUBLISH` event.
    ```redis
    MONITOR
    ```
    You will see a stream of `OK` and other commands.

2.  **Action 2:** In **Terminal 3**, connect a WebSocket client to the "tech" room. We use `wscat` here, but any WebSocket client will work.
    ```bash
    wscat -c ws://localhost:8080/ws/chat/tech
    ```
    You should see a "connected" message. Keep this terminal visible.

### Step 3.2: Trigger the Event

-   **Action:** In **Terminal 1**, send a single message to the "tech" room. This is the event trigger.
    ```bash
    curl -X POST http://localhost:8080/api/chatapp/messages \
    -H "Content-Type: application/json" \
    -d '{ "roomId": "tech", "participant": "diana", "message": "Is the real-time system working?" }'
    ```

### Step 3.3: Observe the Asynchronous Flow

**IMMEDIATELY**, you will see the following happen in your other terminals:

-   **In Terminal 2 (Redis Monitor):** You will see the `message-service` publish the event to the central channel.
    ```
    ... "PUBLISH" "chat-messages" "{\"roomId\":\"tech\",\"participant\":\"diana\",\"message\":\"Is the real-time system working?\",...}"
    ```
-   **In Terminal 3 (WebSocket Client):** You will see the `websocket-service` push the message payload it received from the Redis event.
    ```
    < {"roomId":"tech","participant":"diana","message":"Is the real-time system working?","timestamp":"..."}
    ```

This sequence proves that the **message-service** and **websocket-service** are successfully communicating asynchronously through Redis Pub/Sub, delivering the message in real-time.