package com.smarttraffic.simulator.service;

import com.smarttraffic.simulator.model.Ambulance;
import com.smarttraffic.simulator.model.Bus;
import com.smarttraffic.simulator.model.Car;
import com.smarttraffic.simulator.model.Direction;
import com.smarttraffic.simulator.model.Road;
import com.smarttraffic.simulator.model.SignalColor;
import com.smarttraffic.simulator.model.SimulationState;
import com.smarttraffic.simulator.model.TrafficSignal;
import com.smarttraffic.simulator.model.Vehicle;
import com.smarttraffic.simulator.model.VehicleType;
import jakarta.annotation.PostConstruct;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class SimulationService {

    private final Object lock = new Object();
    private final SimulationState state = new SimulationState();

    private int signalTimer = 0;
    private boolean yellowPhase = false;
    private static final int MIN_SIGNAL_TICKS = 18;
    private static final int MAX_SIGNAL_TICKS = 45;

    @PostConstruct
    public void init() {
        synchronized (lock) {
            Map<Direction, TrafficSignal> signals = new EnumMap<>(Direction.class);
            Map<Direction, Road> roads = new EnumMap<>(Direction.class);
            Map<Direction, List<Vehicle>> laneVehicles = new EnumMap<>(Direction.class);

            for (Direction direction : Direction.values()) {
                SignalColor initialColor = (direction == Direction.NORTH || direction == Direction.SOUTH)
                        ? SignalColor.GREEN
                        : SignalColor.RED;

                signals.put(direction, new TrafficSignal(direction, initialColor));
                roads.put(direction, new Road(direction, 100));
                laneVehicles.put(direction, new ArrayList<>());
            }

            state.setSignals(signals);
            state.setRoads(roads);
            state.setLaneVehicles(laneVehicles);
            appendLog("Simulation initialized");
        }
    }

    public SimulationState getState() {
        synchronized (lock) {
            return state;
        }
    }

    public SimulationState startSimulation() {
        synchronized (lock) {
            state.setRunning(true);
            appendLog("Simulation started");
            return state;
        }
    }

    public SimulationState pauseSimulation() {
        synchronized (lock) {
            state.setRunning(false);
            appendLog("Simulation paused");
            return state;
        }
    }

    public SimulationState resetSimulation() {
        synchronized (lock) {
            state.setRunning(false);
            state.setTick(0);
            state.setGreenAxis("NS");
            signalTimer = 0;
            yellowPhase = false;
            for (Direction direction : Direction.values()) {
                state.getLaneVehicles().get(direction).clear();
            }
            setAxisSignals("NS");
            state.getLogs().clear();
            appendLog("Simulation reset");
            return state;
        }
    }

    public SimulationState setSmartMode(boolean smartMode) {
        synchronized (lock) {
            state.setSmartMode(smartMode);
            appendLog("Smart mode set to " + smartMode);
            return state;
        }
    }

    public SimulationState setSpeedMultiplier(double speedMultiplier) {
        synchronized (lock) {
            state.setSpeedMultiplier(Math.max(0.2, Math.min(3.0, speedMultiplier)));
            return state;
        }
    }

    public SimulationState setTrafficDensity(int trafficDensity) {
        synchronized (lock) {
            state.setTrafficDensity(Math.max(0, Math.min(100, trafficDensity)));
            return state;
        }
    }

    public Vehicle addVehicle(VehicleType type, Direction direction) {
        synchronized (lock) {
            String id = UUID.randomUUID().toString().substring(0, 8);
            Vehicle vehicle = createVehicle(type, direction, id);
            List<Vehicle> lane = state.getLaneVehicles().get(direction);
            double spawnPosition = lane.stream()
                    .mapToDouble(Vehicle::getPosition)
                    .min()
                    .orElse(0.0) - 8.0;
            vehicle.setPosition(Math.max(spawnPosition, -60.0));
            lane.add(vehicle);
            appendLog(type + " added at " + direction + " lane");
            return vehicle;
        }
    }

    @Scheduled(fixedRate = 220)
    public void simulationTick() {
        synchronized (lock) {
            if (!state.isRunning()) {
                return;
            }
            state.setTick(state.getTick() + 1);
            updateTrafficSignals();
            handleEmergencyPriority();
            moveVehicles();
            spawnTrafficByDensity();
        }
    }

    public void updateTrafficSignals() {
        signalTimer++;

        if (yellowPhase) {
            if (signalTimer >= 4) {
                String nextAxis = state.getGreenAxis().equals("NS") ? "EW" : "NS";
                setAxisSignals(nextAxis);
                state.setGreenAxis(nextAxis);
                yellowPhase = false;
                signalTimer = 0;
                appendLog("Signal cycle switched to " + nextAxis);
            }
            return;
        }

        int limit = state.isSmartMode() ? smartSignalTickLimit() : 25;
        if (signalTimer < limit) {
            return;
        }

        setAxisSignalsToYellow();
        yellowPhase = true;
        signalTimer = 0;
        appendLog("Signals switched to yellow transition");
    }

    public void moveVehicles() {
        for (Direction direction : Direction.values()) {
            List<Vehicle> lane = state.getLaneVehicles().get(direction);
            lane.sort(Comparator.comparingDouble(Vehicle::getPosition));

            for (Vehicle vehicle : lane) {
                boolean blockedBySignal = mustStopAtRed(direction, vehicle.getPosition());
                if (!blockedBySignal) {
                    vehicle.move(state.getSpeedMultiplier());
                }
            }
            lane.removeIf(vehicle -> vehicle.getPosition() >= 100);
        }
    }

    public void handleEmergencyPriority() {
        for (Direction direction : Direction.values()) {
            boolean hasEmergency = state.getLaneVehicles().get(direction).stream()
                    .anyMatch(vehicle -> vehicle.getType() == VehicleType.AMBULANCE && vehicle.getPosition() < 60);

            if (hasEmergency) {
                setSingleDirectionGreen(direction);
                appendLog("Emergency priority granted for " + direction + " lane");
                yellowPhase = false;
                signalTimer = 0;
                return;
            }
        }
    }

    private Vehicle createVehicle(VehicleType type, Direction direction, String id) {
        return switch (type) {
            case CAR -> new Car(id, direction);
            case BUS -> new Bus(id, direction);
            case AMBULANCE -> new Ambulance(id, direction);
        };
    }

    private void spawnTrafficByDensity() {
        int threshold = Math.max(4, 105 - state.getTrafficDensity());
        if (state.getTick() % threshold != 0) {
            return;
        }

        Direction direction = Direction.values()[(int) (state.getTick() % Direction.values().length)];
        VehicleType type = switch ((int) (state.getTick() % 3)) {
            case 0 -> VehicleType.CAR;
            case 1 -> VehicleType.BUS;
            default -> VehicleType.CAR;
        };

        addVehicle(type, direction);
    }

    private boolean mustStopAtRed(Direction direction, double position) {
        SignalColor color = state.getSignals().get(direction).getCurrentColor();
        return color != SignalColor.GREEN && position >= 44 && position <= 58;
    }

    private void setAxisSignals(String axis) {
        for (Direction direction : Direction.values()) {
            boolean isAxisDirection = axis.equals("NS")
                    ? (direction == Direction.NORTH || direction == Direction.SOUTH)
                    : (direction == Direction.EAST || direction == Direction.WEST);
            state.getSignals().get(direction).setCurrentColor(isAxisDirection ? SignalColor.GREEN : SignalColor.RED);
        }
    }

    private void setSingleDirectionGreen(Direction priorityDirection) {
        for (Direction direction : Direction.values()) {
            state.getSignals().get(direction).setCurrentColor(
                    direction == priorityDirection ? SignalColor.GREEN : SignalColor.RED
            );
        }
        state.setGreenAxis(priorityDirection.name());
    }

    private void setAxisSignalsToYellow() {
        for (Direction direction : Direction.values()) {
            state.getSignals().get(direction).setCurrentColor(SignalColor.YELLOW);
        }
    }

    private int smartSignalTickLimit() {
        int nsLoad = state.getLaneVehicles().get(Direction.NORTH).size() + state.getLaneVehicles().get(Direction.SOUTH).size();
        int ewLoad = state.getLaneVehicles().get(Direction.EAST).size() + state.getLaneVehicles().get(Direction.WEST).size();
        int dominantLoad = Math.max(nsLoad, ewLoad);
        int calculated = MAX_SIGNAL_TICKS - (dominantLoad * 2);
        return Math.max(MIN_SIGNAL_TICKS, Math.min(MAX_SIGNAL_TICKS, calculated));
    }

    private void appendLog(String message) {
        state.getLogs().add("[" + LocalTime.now().withNano(0) + "] " + message);
        if (state.getLogs().size() > 70) {
            state.getLogs().remove(0);
        }
    }
}
