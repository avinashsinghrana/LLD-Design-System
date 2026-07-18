# Payment Gateway System LLD

## Overview
This project contains a Low-Level Design (LLD) implementation of a **Payment Gateway System** using Java and Spring Boot. The service handles different payment methods (e.g., Credit Card, UPI), tracks transaction statuses, and abstracts external payment processing logic securely and scalably.

## System Architecture
The application follows a standard layered architecture:
- **Controllers**: Exposes REST APIs to the client (Merchants/Users).
- **Services**: Contains the core business logic (orchestrating the payment process).
- **Factories / Strategies**: Design patterns used for decoupling the diverse logic associated with different payment mechanisms.
- **Repositories**: Manages the persistence of `Transaction` data (using a thread-safe in-memory store for this demo).

## Design Patterns Used

### 1. Strategy Pattern
**Why**: A Payment Gateway handles multiple payment options (Credit Card, UPI, Net Banking, Wallets). Each of these methods requires different validation, external API calls, and logic.
**How**: We defined a `PaymentStrategy` interface with a `processPayment()` method. We then created concrete implementations: `CreditCardPaymentStrategy` and `UpiPaymentStrategy`. This adheres strictly to the Open/Closed Principle—new payment methods can be added by just creating a new strategy class without modifying the existing service layer.

### 2. Factory Design Pattern
**Why**: To dynamically determine and provide the correct strategy implementation at runtime based on the client's `PaymentMethod` request parameter.
**How**: `PaymentStrategyFactory` is created as a Spring Component. It accepts a `List<PaymentStrategy>` injected by Spring (all classes implementing `PaymentStrategy`), and organizes them into a Map (`Map<PaymentMethod, PaymentStrategy>`). When a payment arrives, `factory.getStrategy(request.getPaymentMethod())` efficiently retrieves the necessary logic block.

### 3. Repository Pattern
**Why**: To decouple the data access logic from business logic.
**How**: `TransactionRepository` acts as a data access layer. It uses a `ConcurrentHashMap` to simulate a thread-safe database for in-memory LLD demonstrations, abstracting away the CRUD operations.

### 4. Singleton Pattern (via Spring IOC)
**Why**: We only need one instance of our Services, Controllers, and Factories.
**How**: Utilizing Spring's `@Service`, `@Repository`, and `@Component` annotations, the container handles instance creation and dependency injection securely, treating these classes as singletons.

## Walkthrough: How the Code Works

1. **Request Reception**: The client sends a POST request to `/api/v1/payments/process` containing the `merchantId`, `amount`, `paymentMethod`, and `paymentDetails`.
2. **Service Delegation**: The `PaymentController` forwards the validated request to the `PaymentService`.
3. **Transaction Initialization**: The `PaymentService` creates a new `Transaction` model, generates a UUID, sets its status to `PENDING`, and saves it via `TransactionRepository`.
4. **Strategy Resolution**: The service calls `PaymentStrategyFactory.getStrategy(request.getPaymentMethod())` to fetch the right execution strategy (e.g., `UpiPaymentStrategy`).
5. **Execution**: The chosen strategy validates the `paymentDetails` (e.g., checking if `upiId` is present) and mimics the call to the external banking networks.
6. **Persistence and Response**: Based on the boolean result returned by the strategy, the `PaymentService` updates the `Transaction` status to either `SUCCESS` or `FAILED`, saves the update to the repository, and returns a sanitized `PaymentResponse` back to the client.
