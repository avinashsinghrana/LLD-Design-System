package com.example.liftsystem.core;

import lombok.Getter;

import java.util.TreeSet;

/**
 * Represents a single Elevator and implements the LOOK algorithm.
 */
public class Elevator {

    @Getter
    private final String id;
    
    @Getter
    private int currentFloor;
    
    @Getter
    private Direction currentDirection;

    @Getter
    private DoorState doorState;

    // Requests for the elevator to stop when moving UP
    private final TreeSet<Integer> upStops;
    
    // Requests for the elevator to stop when moving DOWN
    private final TreeSet<Integer> downStops;

    public Elevator(String id) {
        this.id = id;
        this.currentFloor = 0;
        this.currentDirection = Direction.IDLE;
        this.doorState = DoorState.CLOSED;
        this.upStops = new TreeSet<>();
        
        this.downStops = new TreeSet<>(); 
    }

    /**
     * Adds a stop to the elevator's internal queue.
     */
    public synchronized void addStop(int floor) {
        if (this.currentDirection == Direction.IDLE) {
            if (floor > currentFloor) {
                this.currentDirection = Direction.UP;
            } else if (floor < currentFloor) {
                this.currentDirection = Direction.DOWN;
            }
            // If floor == currentFloor, it remains IDLE, and step() will open doors.
        }

        if (floor > currentFloor) {
            upStops.add(floor);
        } else if (floor < currentFloor) {
            downStops.add(floor);
        } else {
            // Request is for the CURRENT floor. 
            if (currentDirection == Direction.DOWN) {
                downStops.add(floor);
            } else {
                upStops.add(floor);
            }
        }
    }

    /**
     * Moves the elevator one step (floor) according to the LOOK algorithm.
     */
    public synchronized void step() {
        // 1. If doors are open, this step's time is spent just closing them.
        if (doorState == DoorState.OPEN) {
            doorState = DoorState.CLOSED;
            System.out.println("[" + id + "] Doors CLOSED at Floor: " + currentFloor);
            
            // Re-evaluate direction if we were idle
            if (currentDirection == Direction.IDLE) {
                if (!upStops.isEmpty()) currentDirection = Direction.UP;
                else if (!downStops.isEmpty()) currentDirection = Direction.DOWN;
            }
            return; 
        }

        // 2. If idle, check if someone just pushed a button
        if (currentDirection == Direction.IDLE) {
            if (upStops.contains(currentFloor)) {
                openDoors(upStops);
                return;
            } else if (downStops.contains(currentFloor)) {
                openDoors(downStops);
                return;
            }
            
            // Wake up if there are pending stops (e.g., button pushed elsewhere)
            if (!upStops.isEmpty()) {
                currentDirection = Direction.UP;
            } else if (!downStops.isEmpty()) {
                currentDirection = Direction.DOWN;
            } else {
                return; // Nothing to do
            }
        }

        // 3. Move based on current direction
        if (currentDirection == Direction.UP) {
            processUp();
        } else if (currentDirection == Direction.DOWN) {
            processDown();
        }
    }

    private void processUp() {
        // 1. First, check if we need to open doors at the CURRENT floor
        // (This happens if someone pressed the button right after the doors closed)
        if (upStops.contains(currentFloor)) {
            openDoors(upStops);
            return;
        }

        // 2. Check if there are any stops ABOVE the current floor
        Integer nextStop = upStops.higher(currentFloor);
        if (nextStop == null) {
            // No more stops above. Clear anomalies and switch direction.
            upStops.clear();
            if (!downStops.isEmpty()) {
                currentDirection = Direction.DOWN;
                processDown();
            } else {
                currentDirection = Direction.IDLE;
            }
            return;
        }

        // 3. Move up
        currentFloor++;
        System.out.println("[" + id + "] Moving UP. Now at Floor: " + currentFloor + " next stop : " + nextStop);

        // 4. Did we just arrive at a stop?
        if (upStops.contains(currentFloor)) {
            openDoors(upStops);
        }
    }

    private void processDown() {
        // 1. First, check if we need to open doors at the CURRENT floor
        if (downStops.contains(currentFloor)) {
            openDoors(downStops);
            return;
        }

        // 2. Check if there are any stops BELOW the current floor
        Integer nextStop = downStops.lower(currentFloor);
        if (nextStop == null) {
            // No more stops below. Clear anomalies and switch direction.
            downStops.clear();
            if (!upStops.isEmpty()) {
                currentDirection = Direction.UP;
                processUp();
            } else {
                currentDirection = Direction.IDLE;
            }
            return;
        }

        // 3. Move down
        currentFloor--;
        System.out.println("[" + id + "] Moving DOWN. Now at Floor: " + currentFloor + " next stop: " + nextStop);

        // 4. Did we just arrive at a stop?
        if (downStops.contains(currentFloor)) {
            openDoors(downStops);
        }
    }
    
    private void openDoors(TreeSet<Integer> stops) {
        this.doorState = DoorState.OPEN;
        System.out.println(">>> [" + id + "] STOPPING at Floor " + currentFloor + " (Doors OPEN)");
        stops.remove(currentFloor);
    }
    
    @Override
    public String toString() {
        return "Elevator{" +
                "id='" + id + '\'' +
                ", currentFloor=" + currentFloor +
                ", currentDirection=" + currentDirection +
                ", doorState=" + doorState +
                ", upStops=" + upStops +
                ", downStops=" + downStops +
                '}';
    }

    public String status() {
        if (currentDirection == Direction.UP) {
            return "Current Floor: " + currentFloor + " >> Moving UP " + (upStops.isEmpty() ? "" : "[ Upcoming stop ]" + upStops);
        } else if (currentDirection == Direction.DOWN) {
            return "Current Floor: " + currentFloor + " >> Moving UP " + (downStops.isEmpty() ? "" : "[ Upcoming stop ]" + downStops);
        } else {
            return "Elevator is Idle at Floor: " + currentFloor ;
        }
    }
}
