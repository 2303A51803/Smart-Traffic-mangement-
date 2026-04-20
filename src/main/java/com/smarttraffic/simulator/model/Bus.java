package com.smarttraffic.simulator.model;

public class Bus extends Vehicle {

    public Bus(String id, Direction direction) {
        super(id, VehicleType.BUS, direction);
    }

    @Override
    public double getBaseSpeed() {
        return 1.2;
    }
}
