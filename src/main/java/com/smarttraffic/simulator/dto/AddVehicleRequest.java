package com.smarttraffic.simulator.dto;

import com.smarttraffic.simulator.model.Direction;
import com.smarttraffic.simulator.model.VehicleType;
import jakarta.validation.constraints.NotNull;

public class AddVehicleRequest {

    @NotNull
    private VehicleType type;

    @NotNull
    private Direction direction;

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
}
