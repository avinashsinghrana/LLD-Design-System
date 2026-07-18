# In-Memory Rate Limiter - Low-Level Design (LLD)

## Project Overview

This project is a Spring Boot application implementing an **In-Memory Rate Limiter**. It is designed to restrict the number of requests a client can make to an API within a specified time frame.

## Architecture & Design Patterns

### 1. Strategy Pattern
The core of this design revolves around the **Strategy Pattern**. We define a common interface `RateLimiterStrategy` with a single method `allowRequest(String key)`. This allows the application to seamlessly switch between different rate-limiting algorithms without altering the service layer logic. 

**Why use it?**
Rate limiting can be implemented in various ways (Token Bucket, Leaky Bucket, Sliding Window, Fixed Window). The strategy pattern encapsulates these algorithms, promoting the Open/Closed Principle (OCP)—we can add new algorithms without modifying existing code.

### 2. Dependency Injection
Spring's DI container is used to inject the chosen strategy into the `RateLimiterService`. In `RateLimiterConfig`, we instantiate and expose a specific strategy implementation as a bean.

### 3. Thread Safety and Concurrency
Since this is an in-memory application handling concurrent web requests, thread safety is crucial:
- **ConcurrentHashMap**: Used to store rate limit data per client/IP key.
- **Synchronization**: `synchronized` blocks and concurrent data structures (like `ConcurrentLinkedQueue`) are used within the strategies to prevent race conditions during token consumption and log updates.

## Supported Algorithms Implemented

### 1. Token Bucket (`TokenBucketStrategy`)
- **Concept:** A bucket has a maximum capacity of tokens. Tokens are added to the bucket at a fixed rate. Each request consumes one token. If the bucket is empty, the request is dropped.
- **Implementation:** Stores the last refill timestamp. On each request, it calculates the elapsed time and adds new tokens proportionally before trying to consume one.

### 2. Sliding Window Log (`SlidingWindowLogStrategy`)
- **Concept:** Keeps a log of timestamps for each request. When a new request comes in, it removes timestamps older than the window size. If the log size is within the limit, the request is allowed.
- **Implementation:** Uses a `ConcurrentLinkedQueue` to store timestamps. It's accurate but can be memory-intensive for high traffic.

### 3. Leaky Bucket (`LeakyBucketStrategy`)
- **Concept:** Requests enter a bucket. The bucket leaks (processes) requests at a constant rate. If the bucket is full, incoming requests are dropped.
- **Implementation:** Simulated similarly to Token Bucket but enforces a strict outflow rate.

## Walkthrough of the Code

1. **Client Request:** A client sends a GET request to `/api/resource?clientId=user123`.
2. **Controller Layer:** `RateLimiterController` receives the request and delegates the check to `RateLimiterService`.
3. **Service Layer:** `RateLimiterService` calls `allowRequest("user123")` on the injected `RateLimiterStrategy`.
4. **Strategy Execution:** The specific strategy (e.g., `TokenBucketStrategy`) fetches the bucket for "user123" from a `ConcurrentHashMap`. It calculates if there are enough tokens/capacity. 
5. **Response:** 
   - If `true`, the controller returns `200 OK`.
   - If `false`, the controller returns `429 Too Many Requests`.

## How to Run
- Navigate to the project root.
- Run `mvn spring-boot:run`
- Test the endpoint: `curl "http://localhost:8080/api/resource?clientId=test"`

To switch algorithms, simply update the bean definition in `RateLimiterConfig.java`.
