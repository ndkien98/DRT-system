package com.dac.drt.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse {
    private Long id;
    private Long passengerId;
    private String passengerName;
    private Double pickupLat;
    private Double pickupLng;
    private Double dropoffLat;
    private Double dropoffLng;
    private String pickupStopName;
    private String dropoffStopName;
    private String status;
    private LocalDateTime requestedAt;
    private LocalDateTime etaPickup;
    private LocalDateTime etaDropoff;
    private Long vehicleId;
    private String vehiclePlate;
    private Double estimatedDistanceKm;
    private Double estimatedTimeMinutes;
}
