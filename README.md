# SpringBoot Chat Application 💬

Real-time multi-user chat built with **Spring Boot 3.4**, **WebSocket**, and **STOMP**.
Replaces the original raw-socket Swing app with a modern browser-based UI.

---

## Tech Stack

| Layer       | Technology                     |
|-------------|--------------------------------|
| Backend     | Spring Boot 3.4.3 (Java 21)    |
| Messaging   | WebSocket + STOMP protocol     |
| Fallback    | SockJS (older browser support) |
| Frontend    | HTML5 · CSS3 · Vanilla JS      |
| Template    | Thymeleaf                      |
| Build       | Maven                          |

---

## Project Structure

```
src/main/java/com/chat/
├── ChatApplication.java              ← Spring Boot entry point
├── config/
│   └── WebSocketConfig.java          ← STOMP broker + endpoint config
├── controller/
│   └── ChatController.java           ← Message routing (send / join / leave)
└── model/
    └── ChatMessage.java              ← Message DTO (type, sender, content, time)

src/main/resources/
├── templates/index.html              ← Chat UI (SockJS + STOMP client)
└── application.properties
```

---

## How to Run

### Prerequisites
- Java 21+
- Maven 3.9+

### Steps

```bash
# 1. Clone / unzip the project
cd springboot-chat

# 2. Build
mvn clean package -DskipTests

# 3. Run
mvn spring-boot:run
# OR
java -jar target/springboot-chat-1.0.0.jar
```

Open **http://localhost:8080** in two or more browser tabs, enter different usernames, and start chatting!

---

## WebSocket Flow

```
Browser                           Server
  │                                  │
  │── SockJS connect /ws-chat ──────>│
  │<─ STOMP CONNECTED ───────────────│
  │                                  │
  │── SUBSCRIBE /topic/public ──────>│
  │                                  │
  │── SEND /app/chat.addUser ───────>│ @MessageMapping
  │                                  │──> broadcast JOIN to /topic/public
  │<─ MESSAGE (JOIN event) ──────────│
  │                                  │
  │── SEND /app/chat.sendMessage ───>│ @MessageMapping
  │                                  │──> broadcast to /topic/public
  │<─ MESSAGE (CHAT) ────────────────│
```

---

## Key Differences vs Original Swing App

| Old (Raw Sockets)             | New (Spring Boot)                   |
|-------------------------------|--------------------------------------|
| Custom TCP server on port 6001| STOMP broker via WebSocket port 8080 |
| Java Swing desktop UI         | Modern browser-based UI              |
| Single-threaded I/O           | Spring-managed async message routing |
| Manual socket management      | SimpMessagingTemplate handles it     |
| No disconnect detection       | SessionDisconnectEvent listener      |
| No timestamps                 | Per-message `HH:mm:ss` timestamps   |
