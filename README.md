# CRDT Text Editor

A lightweight collaborative text editor backend and frontend built with Spring Boot (Java 17) and WebSockets, demonstrating a CRDT-based approach to real-time, concurrent text editing. Intended for developers and researchers who want a simple reference implementation of CRDT synchronization over WebSockets with a static HTML frontend.

I inspected the project POM and source layout (Java 17, Spring Boot web + websocket dependencies, and a src tree containing CRDT, controller, config and model packages) to produce this README.

## Features
- CRDT-based text synchronization logic implemented in Java (package: `com.example.crdt.crdt`)
- WebSocket API for real-time collaboration (WebSocket configuration in `WebSocketConfig.java`)
- Simple static HTML frontend served from `src/main/resources` (HTML assets present in the repository)
- Maven build and Spring Boot run support
- Unit testing scaffold via Spring Boot test dependency

## Architecture
- `com.example.crdt.crdt` — core CRDT implementation and synchronization primitives.
- `com.example.crdt.controller` — WebSocket controllers / message handlers that expose the collaboration API.
- `com.example.crdt.config` — WebSocket and general Spring configuration (see `WebSocketConfig.java`).
- `com.example.crdt.model` — message and domain model objects used across the app.
- `src/main/resources` — static frontend HTML/CSS/JS assets served by Spring Boot.

How it fits together:
- The frontend connects to the server over a WebSocket endpoint (configured in `WebSocketConfig`) and sends local edits.
- The server applies CRDT operations and broadcasts merged operations to connected clients.
- Models in `model/` represent operations and document state; controllers handle message routing and session management.

## Stack
- Language(s): Java (primary), HTML (frontend)
- Framework / runtime: Spring Boot 3.2.x (Java 17)
- Notable libraries: spring-boot-starter-web, spring-boot-starter-websocket, spring-boot-starter-test

## Requirements
- Java 17 (or later JVM compatible with compiled bytecode)
- Maven 3.6+ (or a compatible Maven wrapper)
- Recommended: modern browser for the HTML frontend

## Quick start (development)
From a fresh clone, build and run the application with Maven:

```bash
# build
mvn clean package

# run with Maven (development)
mvn spring-boot:run
```
