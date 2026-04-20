package com.smarttraffic.simulator.model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class SimulationState {

    private boolean running;
    private boolean smartMode;
    private double speedMultiplier;
    private int trafficDensity;
    private long tick;
    private String greenAxis;

    private Map<Direction, TrafficSignal> signals;
    private Map<Direction, Road> roads;
    private Map<Direction, List<Vehicle>> laneVehicles;
    private List<String> logs;

    public SimulationState() {
        this.running = false;
        this.smartMode = false;
        this.speedMultiplier = 1.0;
        this.trafficDensity = 50;
        this.tick = 0;
        this.greenAxis = "NS";
        this.signals = new EnumMap<>(Direction.class);
        this.roads = new EnumMap<>(Direction.class);
        this.laneVehicles = new EnumMap<>(Direction.class);
        this.logs = new ArrayList<>();
    }

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    public boolean isSmartMode() {
        return smartMode;
    }

    public void setSmartMode(boolean smartMode) {
        this.smartMode = smartMode;
    }

    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    public void setSpeedMultiplier(double speedMultiplier) {
        this.speedMultiplier = speedMultiplier;
    }

    public int getTrafficDensity() {
        return trafficDensity;
    }

    public void setTrafficDensity(int trafficDensity) {
        this.trafficDensity = trafficDensity;
    }

    public long getTick() {
        return tick;
    }

    public void setTick(long tick) {
        this.tick = tick;
    }

    public String getGreenAxis() {
        return greenAxis;
    }

    public void setGreenAxis(String greenAxis) {
        this.greenAxis = greenAxis;
    }

    public Map<Direction, TrafficSignal> getSignals() {
        return signals;
    }

    public void setSignals(Map<Direction, TrafficSignal> signals) {
        this.signals = signals;
    }

    public Map<Direction, Road> getRoads() {
        return roads;
    }

    public void setRoads(Map<Direction, Road> roads) {
        this.roads = roads;
    }

    public Map<Direction, List<Vehicle>> getLaneVehicles() {
        return laneVehicles;
    }

    public void setLaneVehicles(Map<Direction, List<Vehicle>> laneVehicles) {
        this.laneVehicles = laneVehicles;
    }

    public List<String> getLogs() {
        return logs;
    }

    public void setLogs(List<String> logs) {
        this.logs = logs;
    }
}
