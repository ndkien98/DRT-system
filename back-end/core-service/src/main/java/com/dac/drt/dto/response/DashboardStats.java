package com.dac.drt.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStats {
    private long totalBookings;
    private long pendingBookings;
    private long activeBookings;
    private long completedBookings;
    private long totalVehicles;
    private long idleVehicles;
    private long enRouteVehicles;
    private double avgCapacityUtilization;
}
