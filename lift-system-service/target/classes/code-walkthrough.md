# Complete Lift System Walkthrough

This document serves as a comprehensive guide to understanding the Multi-Elevator System implementation, specifically tailored for explaining your design in an Object-Oriented Design (OOD) interview.

## 1. System Architecture

The system is designed with a clear separation of concerns, heavily utilizing the **Dispatcher Pattern**.

```mermaid
classDiagram
    class LiftController {
        +requestElevator(floor, direction)
        +pressInternalButton(elevatorId, destinationFloor)
        +step()
        +getStatus()
    }
    class ElevatorController {
        -List~Elevator~ elevators
        +requestElevator(floor, direction)
        +pressInternalButton(elevatorId, destinationFloor)
        +step()
        -findBestElevator(floor, direction): Elevator
    }
    class Elevator {
        -String id
        -int currentFloor
        -Direction currentDirection
        -DoorState doorState
        -TreeSet~Integer~ upStops
        -TreeSet~Integer~ downStops
        +addStop(floor)
        +step()
        -processUp()
        -processDown()
        -openDoors()
    }
    class Direction {
        <<enumeration>>
        UP
        DOWN
        IDLE
    }
    class DoorState {
        <<enumeration>>
        OPEN
        CLOSED
    }

    LiftController --> ElevatorController : Delegates HTTP requests
    ElevatorController --> Elevator : Manages & Dispatches to
    Elevator *-- Direction : Uses
    Elevator *-- DoorState : Uses
```

## 2. Core Logic: The LOOK Algorithm

The system implements the **LOOK Algorithm** (a more efficient variation of the SCAN algorithm).
In the LOOK algorithm, an elevator continues traveling in its current direction as long as there are pending requests in that direction. Once the highest (or lowest) requested floor is reached, it reverses direction or goes idle.

### Data Structures for the Queues
Each `Elevator` maintains two separate queues using `TreeSet<Integer>`:
1. **`upStops`**: Stores all stops requested for when the elevator is traveling UP.
2. **`downStops`**: Stores all stops requested for when the elevator is traveling DOWN.

> [!TIP]
> **Why `TreeSet`?** A `TreeSet` automatically keeps elements sorted natively (in $O(\log n)$ time) and guarantees uniqueness. This is critical because it allows us to use `TreeSet.higher()` and `TreeSet.lower()` to instantly find the next stop in $O(\log n)$ time!

## 3. Elevator State Machine

The elevator moves predictably through a series of states. It uses manual "time steps" to simulate the time taken to open doors, let passengers on/off, and travel between floors.

```mermaid
stateDiagram-v2
    [*] --> IDLE : Initialized
    
    IDLE --> UP : Request Above
    IDLE --> DOWN : Request Below
    IDLE --> DoorsOPEN : Request at Current Floor
    
    UP --> DoorsOPEN : Reach Requested Floor
    UP --> UP : step() (Move +1)
    
    DOWN --> DoorsOPEN : Reach Requested Floor
    DOWN --> DOWN : step() (Move -1)
    
    DoorsOPEN --> DoorsCLOSED : step() (Passengers enter/exit)
    
    DoorsCLOSED --> IDLE : No more stops
    DoorsCLOSED --> UP : Stops remaining above
    DoorsCLOSED --> DOWN : Stops remaining below
```

## 4. Sequence: Handling a Hallway Request

When a user presses a button in the hallway, the `ElevatorController` must figure out which elevator is best suited for the job.

```mermaid
sequenceDiagram
    actor User
    participant Controller as ElevatorController
    participant Lift1 as Elevator (Lift-1)
    participant Lift2 as Elevator (Lift-2)

    User->>Controller: requestElevator(Floor 5, DOWN)
    
    Note over Controller: Runs findBestElevator()
    Controller->>Lift1: check currentFloor & direction
    Controller->>Lift2: check currentFloor & direction
    
    Note over Controller: Chooses Lift-1 (e.g. it is IDLE or already going UP towards 5)
    
    Controller->>Lift1: addStop(5)
    
    Note right of Lift1: Adds 5 to upStops or downStops
```

### The `findBestElevator()` Algorithm
The dispatcher tries to minimize wait times:
1. **Best Match**: It looks for an elevator that is already moving in the requested direction, AND has not yet passed the requested floor.
2. **Fallback 1**: If no moving elevator is suitable, it looks for an `IDLE` elevator.
3. **Fallback 2**: If all elevators are busy and moving away, it defaults to queuing the request on the first available elevator (in a production system, this would go into a global waiting queue).

## 5. Walkthrough of the `step()` Function

The `step()` function inside `Elevator.java` is the heart of the system. It is called repeatedly to simulate time passing.

```java
public synchronized void step() {
    // 1. Time spent at the floor
    if (doorState == DoorState.OPEN) {
        doorState = DoorState.CLOSED;
        System.out.println("[" + id + "] Doors CLOSED at Floor: " + currentFloor);
        // ... evaluate next direction
        return; // Exits early! Taking 1 "tick" of time just to close doors
    }

    // 2. Wake up logic
    if (currentDirection == Direction.IDLE) {
        // ... Check if we need to open doors here, otherwise change direction to UP/DOWN
    }

    // 3. Movement
    if (currentDirection == Direction.UP) {
        processUp();
    } else if (currentDirection == Direction.DOWN) {
        processDown();
    }
}
```

### Deep Dive: `processUp()`
The bug we fixed earlier involved this specific logic. It must happen in a very specific order to be completely safe:

```java
private void processUp() {
    // 1. Check if we need to open doors at the CURRENT floor FIRST
    if (upStops.contains(currentFloor)) {
        openDoors(upStops);
        return;
    }

    // 2. Verify there are still stops ABOVE us
    Integer nextStop = upStops.higher(currentFloor);
    if (nextStop == null) {
        // We reached the top of our queue! Reverse direction.
        upStops.clear();
        currentDirection = Direction.DOWN; 
        // ...
        return;
    }

    // 3. Physically move the elevator
    currentFloor++;

    // 4. Did we just arrive at a stop?
    if (upStops.contains(currentFloor)) {
        openDoors(upStops);
    }
}
```

By verifying the next stop with `upStops.higher()`, the elevator is guaranteed to never enter an infinite loop!
