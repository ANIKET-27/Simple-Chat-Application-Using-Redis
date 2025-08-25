# API Documentation 

All HTTP requests should be sent to the API Gateway.

### Create a New Chat Room

Creates a new chat room with a unique name.

-   **Endpoint:** `POST /api/chatapp/chatrooms`
-   **Description:** Registers a new, uniquely named chat room in the system.
-   **Request Body:**
    ```json
    {
      "roomName": "general"
    }
    ```
-   **Success Response (`201 Created`):**
    ```json
    {
      "status": "success",
      "message": "Chat room 'general' created.",
      "roomId": "general"
    }
    ```
-   **Error Response (`409 Conflict`):**
    ```json
    {
      "status": "error",
      "message": "Chat room 'general' already exists."
    }
    ```

### Join a Chat Room

Adds a participant to an existing chat room's roster.

-   **Endpoint:** `POST /api/chatapp/chatrooms/{roomId}/join`
-   **Request Body:**
    ```json
    {
      "participant": "guest_user"
    }
    ```
-   **Success Response (`200 OK`):**
    ```json
    {
      "status": "success",
      "message": "User 'guest_user' joined room 'general'."
    }
    ```
-   **Error Response (`404 Not Found`):**
    ```json
    {
      "status": "error",
      "message": "Chat room 'general' not found."
    }
    ```

### Send a Message

Submits a new message to a chat room.

-   **Endpoint:** `POST /api/chatapp/messages`
-   **Request Body:**
    ```json
    {
      "roomId": "general",
      "participant": "guest_user",
      "message": "Hello, everyone!"
    }
    ```
-   **Success Response (`200 OK`):**
    ```json
    {
      "status": "success",
      "message": "Message sent and event published."
    }
    ```

### Retrieve Chat History

Fetches the most recent messages from a chat room.

-   **Endpoint:** `GET /api/chatapp/messages/{roomId}`
-   **Query Parameters:** `limit` (Integer, default: 50) - The maximum number of messages to return.
-   **Success Response (`200 OK`):**
    ```json
    {
      "messages": [
        {
          "roomId": "general",
          "participant": "another_user",
          "message": "Hi, guest_user!",
          "timestamp": "2025-08-25T10:31:00.123Z"
        },
        {
          "roomId": "general",
          "participant": "guest_user",
          "message": "Hello, everyone!",
          "timestamp": "2025-08-25T10:30:00.456Z"
        }
      ]
    }
    ```

### Connect for Real-Time Updates (WebSocket)

Establishes a persistent WebSocket connection to receive live messages.

-   **Endpoint:** `ws://localhost:8080/ws/chat/{roomId}`
-   **Description:** Once connected, the server will automatically push new message data to the client whenever a message is sent to the specified `{roomId}`.
-   **Server-to-Client Message Format:**
    ```json
    {
      "roomId": "general",
      "participant": "live_user",
      "message": "This is a real-time message!",
      "timestamp": "2025-08-25T10:32:00.789Z"
    }
    ```
