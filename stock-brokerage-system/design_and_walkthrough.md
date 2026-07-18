# Stock Brokerage System - Low-Level Design (LLD)

## Overview
This project is a Spring Boot application simulating the core backend of a Stock Brokerage System. It handles user portfolios, orders (Market/Limit, Buy/Sell), and a Matching Engine to execute trades.

## System Architecture

1.  **Models (Entities)**
    *   `User`: Represents a trader in the system.
    *   `Portfolio`: Contains a user's `Position`s (held stocks) and their available cash balance.
    *   `Stock`: Metadata for a tradable asset.
    *   `Order`: Represents an intent to buy or sell a stock. Tracks execution state and quantity.

2.  **Repositories**
    *   In-memory `ConcurrentHashMap` based repositories (`OrderRepository`, `PortfolioRepository`, `StockRepository`, `UserRepository`) simulate a high-performance database tier suitable for the quick read/write needs of a trading engine.

3.  **Services**
    *   `OrderService`: Entry point for placing orders. Validates resources and delegates to the matching engine.
    *   `PortfolioService`: Manages user funds and stock positions. Handles locking resources before trade execution and updating balances after trade execution.

4.  **Matching Engine**
    *   `MatchingEngine`: Manages multiple `OrderBook`s (one per stock). It provides thread-safety by locking operations on a per-stock basis.
    *   `OrderBook`: Maintains two Priority Queues per stock (Buy Orders & Sell Orders) sorted by Price and Timestamp.

## Design Patterns Used

1.  **Strategy Pattern**
    *   *Where:* `OrderExecutionStrategy` interface and its implementations (`LimitOrderExecutionStrategy`, `MarketOrderExecutionStrategy`).
    *   *Why:* The logic for matching and executing a limit order differs significantly from a market order. The Strategy pattern allows the `MatchingEngine` to switch execution algorithms dynamically based on the `OrderType` without cluttering the engine with massive `if-else` blocks.

2.  **Observer Pattern**
    *   *Where:* `OrderUpdateListener` implemented by `PortfolioService`, triggered by execution strategies.
    *   *Why:* When trades happen deep inside the matching engine's execution strategies, other parts of the system (like portfolios, notifications, or historical trade logs) need to know. Using an observer decouples the matching engine from the portfolio management logic.

3.  **State Pattern (Simplified via Enums)**
    *   *Where:* `OrderStatus` (PENDING, PARTIALLY_EXECUTED, EXECUTED, CANCELLED, REJECTED).
    *   *Why:* Orders transition through well-defined states. While a full interface-based State pattern can be overkill, the robust use of enums and state transition logic inside the execution strategies ensures an order's state accurately reflects its lifecycle.

## Code Walkthrough

1.  **Placing an Order:**
    *   A client calls `OrderService.placeOrder(newOrder)`.
    *   The service first consults `PortfolioService.verifyAndLockResources()`.
        *   If it's a BUY order, funds are deducted from the user's available balance and "locked".
        *   If it's a SELL order, the stock shares are deducted from the user's position.
    *   If validation fails, the order is marked `REJECTED`.
    *   If successful, it's saved as `PENDING` and passed to the `MatchingEngine`.

2.  **Matching Process:**
    *   `MatchingEngine.processOrder()` acquires a reentrant lock specific to the requested stock symbol to prevent race conditions from concurrent orders on the same stock.
    *   It selects the appropriate `OrderExecutionStrategy` (Market or Limit) and calls `execute()`.

3.  **Execution & Updating:**
    *   The strategy checks the `OrderBook`'s Priority Queues (e.g., a Buy order looks at the Min-Heap of Sell orders).
    *   While the order is not fully filled and matching resting orders exist, trades are generated.
    *   Both the Maker (resting) and Taker (new) orders update their `executedQuantity` and `OrderStatus`.
    *   For every match, the strategy fires `listener.onOrderMatched()`.
    *   `PortfolioService` receives this event. It calculates the final trade value, updates the buyer's stock position and average price, and credits the seller's available balance. Any leftover locked funds (from a limit price being higher than the execution price) are refunded to the buyer.

## Handling Concurrency

-   **Data Structures:** Used `ConcurrentHashMap` for repositories to allow thread-safe reads/writes.
-   **Granular Locking:** Used `ReentrantLock` per stock symbol in the `MatchingEngine`. This ensures that processing an order for `AAPL` doesn't block orders for `TSLA`, providing high throughput.
-   **Priority Queues:** Although `PriorityQueue` is not thread-safe, access to it is safely guarded by the per-stock `ReentrantLock`.
-   **Object Monitors:** `synchronized (portfolio)` is used inside `PortfolioService` to prevent race conditions when a user is placing multiple orders or their orders are getting filled simultaneously.
