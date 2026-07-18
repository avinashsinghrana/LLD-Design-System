package com.example.liftsystem.core;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Request {
    private int sourceFloor;
    private int destinationFloor;
    private Direction direction;
    
    // For external requests (hallway), we just know where they are and which way they want to go.
    // Destination is set when they get in.
    public Request(int sourceFloor, Direction direction) {
        this.sourceFloor = sourceFloor;
        this.direction = direction;
        this.destinationFloor = -1; // Unset
    }
}
