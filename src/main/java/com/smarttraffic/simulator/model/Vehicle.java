package com.smarttraffic.simulator.model;

public abstract class Vehicle {

    private String id;
    private VehicleType type;
    private Direction direction;
    private double position;
    private double speed;
    private boolean emergency;

    protected Vehicle(String id, VehicleType type, Direction direction) {
        this.id = id;
        this.type = type;
        this.direction = direction;
        this.position = 0;
        this.speed = getBaseSpeed();
        this.emergency = false;
    }

    public abstract double getBaseSpeed();

    public double getPriorityFactor() {
        return emergency ? 1.7 : 1.0;
    }

    public void move(double speedMultiplier) {
        this.position += this.speed * this.getPriorityFactor() * speedMultiplier;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public VehicleType getType() {
        return type;
    }

    public void setType(VehicleType type) {
        this.type = type;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public double getPosition() {
        return position;
    }

    public void setPosition(double position) {
        this.position = position;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public boolean isEmergency() {
        return emergency;
    }

    public void setEmergency(boolean emergency) {
        this.emergency = emergency;
    }
}
