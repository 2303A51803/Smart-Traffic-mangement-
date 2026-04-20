package com.smarttraffic.simulator.model;

public class TrafficSignal {

    private Direction direction;
    private SignalColor currentColor;

    public TrafficSignal(Direction direction, SignalColor currentColor) {
        this.direction = direction;
        this.currentColor = currentColor;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public SignalColor getCurrentColor() {
        return currentColor;
    }

    public void setCurrentColor(SignalColor currentColor) {
        this.currentColor = currentColor;
    }
}
