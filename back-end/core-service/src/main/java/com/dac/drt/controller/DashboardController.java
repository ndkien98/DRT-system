package com.dac.drt.controller;

import com.dac.drt.domain.enums.BookingStatus;
import com.dac.drt.domain.enums.VehicleStatus;
import com.dac.drt.dto.response.DashboardStats;
import com.dac.drt.repository.BookingRepository;
import com.dac.drt.repository.VehicleRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Thống kê điều hành")
public class DashboardController {

    private final BookingRepository bookingRepository;
    private final VehicleRepository vehicleRepository;

    @GetMapping("/stats")
    @Operation(summary = "Thống kê tổng quan")
    public ResponseEntity<DashboardStats> getStats() {
        long totalBookings = bookingRepository.count();
        long pending = bookingRepository.countByStatus(BookingStatus.PENDING);
        long active = bookingRepository.countByStatus(BookingStatus.CONFIRMED)
                + bookingRepository.countByStatus(BookingStatus.PICKED_UP);
        long completed = bookingRepository.countByStatus(BookingStatus.COMPLETED);

        var allVehicles = vehicleRepository.findAll();
        long totalVehicles = allVehicles.size();
        long idle = allVehicles.stream().filter(v -> v.getStatus() == VehicleStatus.IDLE).count();
        long enRoute = allVehicles.stream().filter(v -> v.getStatus() == VehicleStatus.EN_ROUTE).count();

        double avgUtilization = allVehicles.isEmpty() ? 0 :
                allVehicles.stream()
                        .mapToDouble(v -> (double) v.getCurrentPassengers() / v.getCapacity() * 100)
                        .average()
                        .orElse(0);

        return ResponseEntity.ok(DashboardStats.builder()
                .totalBookings(totalBookings)
                .pendingBookings(pending)
                .activeBookings(active)
                .completedBookings(completed)
                .totalVehicles(totalVehicles)
                .idleVehicles(idle)
                .enRouteVehicles(enRoute)
                .avgCapacityUtilization(Math.round(avgUtilization * 10.0) / 10.0)
                .build());
    }
}
