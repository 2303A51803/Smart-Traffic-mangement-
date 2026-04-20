package com.smarttraffic.simulator.model;

public class Car extends Vehicle {

    public Car(String id, Direction direction) {
        super(id, VehicleType.CAR, direction);
    }

    @Override
    public double getBaseSpeed() {
        return 1.8;
    }
}
