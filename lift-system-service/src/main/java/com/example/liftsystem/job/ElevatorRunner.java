package com.example.liftsystem.job;

import com.example.liftsystem.core.Direction;
import com.example.liftsystem.core.Elevator;
import com.example.liftsystem.core.ElevatorController;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ElevatorRunner {

    private final ElevatorController elevatorController;

    @Scheduled(fixedRate = 1000)
    public void runElevator() {
        elevatorController.step();
    }
}
