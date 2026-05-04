package com.dac.drt.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VehicleLocationUpdate {

    @NotNull
    private Long vehicleId;

    @NotNull
    private Double lat;

    @NotNull
    private Double lng;
}
