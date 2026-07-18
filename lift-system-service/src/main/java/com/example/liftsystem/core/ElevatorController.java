package com.example.liftsystem.core;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * The central dispatcher for all elevators.
 */
@Service
public class ElevatorController {

    public static final int MIN_FLOOR = 0;
    public static final int MAX_FLOOR = 10;

    private final List<Elevator> elevators;

    public ElevatorController() {
        this.elevators = new ArrayList<>();
        // Initialize with 3 elevators
        elevators.add(new Elevator("Lift-1"));
        elevators.add(new Elevator("Lift-2"));
        elevators.add(new Elevator("Lift-3"));
    }

    /**
     * Handles an external request (e.g., someone pressing UP/DOWN in a hallway).
     */
    public synchronized void requestElevator(int floor, Direction direction) {
        if (floor < MIN_FLOOR || floor > MAX_FLOOR) {
            throw new IllegalArgumentException("Invalid floor. Must be between " + MIN_FLOOR + " and " + MAX_FLOOR);
        }
        System.out.println("Hallway Request: Floor " + floor + " going " + direction);
        
        Elevator bestElevator = findBestElevator(floor, direction);
        if (bestElevator != null) {
            System.out.println("Assigning to " + bestElevator.getId());
            bestElevator.addStop(floor);
        } else {
            System.out.println("No suitable elevator found right now. Request queued/dropped (in a real system, this would queue).");
        }
    }

    /**
     * Handles an internal request (e.g., someone inside Lift-1 presses floor 5).
     */
    public synchronized void pressInternalButton(String elevatorId, int destinationFloor) {
        if (destinationFloor < MIN_FLOOR || destinationFloor > MAX_FLOOR) {
            throw new IllegalArgumentException("Invalid floor. Must be between " + MIN_FLOOR + " and " + MAX_FLOOR);
        }
        System.out.println("Internal Request: " + elevatorId + " requested floor " + destinationFloor);
        
        for (Elevator elevator : elevators) {
            if (elevator.getId().equals(elevatorId)) {
                elevator.addStop(destinationFloor);
                return;
            }
        }
        System.out.println("Elevator not found: " + elevatorId);
    }

    /**
     * Simulates time passing. Moves all active elevators one step.
     */
    public synchronized void step() {
//        System.out.println("--- Time Step ---");
        for (Elevator elevator : elevators) {
            elevator.step();
        }
    }
    
    public List<Elevator> getStatus() {
        return elevators;
    }

    /**
     * Finds the most optimal elevator for a hallway request.
     * Logic: 
     * 1. Check for an elevator moving in the requested direction that hasn't passed the floor yet.
     * 2. Check for an idle elevator.
     * 3. (Simplified) Just pick the closest idle one, or default to the first one.
     */
    private Elevator findBestElevator(int requestedFloor, Direction requestedDirection) {
        Elevator bestElevator = null;
        int minDistance = Integer.MAX_VALUE;

        for (Elevator elevator : elevators) {
            int currentFloor = elevator.getCurrentFloor();
            Direction currentDir = elevator.getCurrentDirection();
            
            int distance = Math.abs(currentFloor - requestedFloor);

            // 1. Elevator is moving in the same direction and hasn't passed the requested floor
            if (currentDir == requestedDirection) {
                if ((requestedDirection == Direction.UP && currentFloor <= requestedFloor) ||
                    (requestedDirection == Direction.DOWN && currentFloor >= requestedFloor)) {
                    
                    if (distance < minDistance) {
                        minDistance = distance;
                        bestElevator = elevator;
                    }
                }
            } 
            // 2. Elevator is idle
            else if (currentDir == Direction.IDLE) {
                if (distance < minDistance) {
                    minDistance = distance;
                    bestElevator = elevator;
                }
            }
        }
        
        // If all are moving in the wrong direction or have passed it, return the first one (or null to queue)
        // For this basic simulation, we'll just assign it to an idle one if possible, or fallback to Lift-1.
        if (bestElevator == null) {
             for (Elevator elevator : elevators) {
                 if (elevator.getCurrentDirection() == Direction.IDLE) {
                     return elevator;
                 }
             }
             return elevators.get(0); // Fallback: just give it to Lift-1. In a production system, this goes into a global queue.
        }

        return bestElevator;
    }
}
