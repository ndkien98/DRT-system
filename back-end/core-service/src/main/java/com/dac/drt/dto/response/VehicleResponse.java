package com.dac.drt.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleResponse {
    private Long id;
    private String plateNumber;
    private Integer capacity;
    private Integer currentPassengers;
    private String status;
    private Double lat;
    private Double lng;
    private Long areaId;
    private String areaName;
}
