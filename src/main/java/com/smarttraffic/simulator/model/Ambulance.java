package com.smarttraffic.simulator.model;

public class Ambulance extends Vehicle {

    public Ambulance(String id, Direction direction) {
        super(id, VehicleType.AMBULANCE, direction);
        setEmergency(true);
    }

    @Override
    public double getBaseSpeed() {
        return 2.2;
    }

    @Override
    public double getPriorityFactor() {
        return 2.0;
    }
}
