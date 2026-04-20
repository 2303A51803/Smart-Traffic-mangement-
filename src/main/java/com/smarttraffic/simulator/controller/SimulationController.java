package com.smarttraffic.simulator.controller;

import com.smarttraffic.simulator.dto.AddVehicleRequest;
import com.smarttraffic.simulator.model.Direction;
import com.smarttraffic.simulator.model.SimulationState;
import com.smarttraffic.simulator.model.Vehicle;
import com.smarttraffic.simulator.model.VehicleType;
import com.smarttraffic.simulator.service.SimulationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SimulationController {

    private final SimulationService simulationService;

    public SimulationController(SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    @PostMapping("/start")
    public ResponseEntity<SimulationState> start() {
        return ResponseEntity.ok(simulationService.startSimulation());
    }

    @PostMapping("/pause")
    public ResponseEntity<SimulationState> pause() {
        return ResponseEntity.ok(simulationService.pauseSimulation());
    }

    @PostMapping("/reset")
    public ResponseEntity<SimulationState> reset() {
        return ResponseEntity.ok(simulationService.resetSimulation());
    }

    @PostMapping("/addVehicle")
    public ResponseEntity<Vehicle> addVehicle(@Valid @RequestBody AddVehicleRequest request) {
        return ResponseEntity.ok(simulationService.addVehicle(request.getType(), request.getDirection()));
    }

    @PostMapping("/speed")
    public ResponseEntity<SimulationState> setSpeed(@RequestParam("value") double value) {
        return ResponseEntity.ok(simulationService.setSpeedMultiplier(value));
    }

    @PostMapping("/density")
    public ResponseEntity<SimulationState> setDensity(@RequestParam("value") int value) {
        return ResponseEntity.ok(simulationService.setTrafficDensity(value));
    }

    @PostMapping("/smartMode")
    public ResponseEntity<SimulationState> setSmartMode(@RequestParam("enabled") boolean enabled) {
        return ResponseEntity.ok(simulationService.setSmartMode(enabled));
    }

    @GetMapping("/state")
    public ResponseEntity<SimulationState> state() {
        return ResponseEntity.ok(simulationService.getState());
    }

    @PostMapping("/addVehicleQuick")
    public ResponseEntity<Vehicle> addVehicleQuick(
            @RequestParam("type") VehicleType type,
            @RequestParam("direction") Direction direction
    ) {
        return ResponseEntity.ok(simulationService.addVehicle(type, direction));
    }
}
