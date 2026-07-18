package com.example.liftsystem.controller;

import com.example.liftsystem.core.Direction;
import com.example.liftsystem.core.Elevator;
import com.example.liftsystem.core.ElevatorController;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/lifts")
@RequiredArgsConstructor
public class LiftController {

    private final ElevatorController elevatorController;

    @PostMapping("/request")
    public ResponseEntity<String> requestElevator(@RequestParam int floor, @RequestParam Direction direction) {
        elevatorController.requestElevator(floor, direction);
        return ResponseEntity.ok("Hallway request registered for Floor " + floor + " going " + direction);
    }

    @PostMapping("/{elevatorId}/press")
    public ResponseEntity<String> pressInternalButton(@PathVariable String elevatorId, @RequestParam int destinationFloor) {
        elevatorController.pressInternalButton(elevatorId, destinationFloor);
        return ResponseEntity.ok("Internal button pressed in " + elevatorId + " for Floor " + destinationFloor);
    }

    @PostMapping("/step")
    public ResponseEntity<String> step() {
        elevatorController.step();
        return ResponseEntity.ok("Time stepped forward. Check status.");
    }

    @GetMapping("/status")
    public ResponseEntity<List<String>> getStatus() {
        List<String> status = elevatorController.getStatus().stream()
                .map(Elevator::toString)
                .collect(Collectors.toList());
        return ResponseEntity.ok(status);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }
}
