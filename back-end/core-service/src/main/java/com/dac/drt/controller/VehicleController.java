package com.dac.drt.controller;

import com.dac.drt.dto.request.VehicleLocationUpdate;
import com.dac.drt.dto.response.VehicleResponse;
import com.dac.drt.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
@Tag(name = "Vehicles", description = "Quản lý phương tiện")
public class VehicleController {

    private final VehicleService vehicleService;

    @GetMapping
    @Operation(summary = "Danh sách tất cả xe")
    public ResponseEntity<List<VehicleResponse>> getAllVehicles() {
        return ResponseEntity.ok(vehicleService.getAllVehicles());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Chi tiết xe")
    public ResponseEntity<VehicleResponse> getVehicle(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleService.getVehicle(id));
    }

    @PutMapping("/{id}/location")
    @Operation(summary = "Cập nhật vị trí GPS của xe")
    public ResponseEntity<VehicleResponse> updateLocation(
            @PathVariable Long id,
            @RequestBody VehicleLocationUpdate update) {
        return ResponseEntity.ok(vehicleService.updateLocation(id, update.getLat(), update.getLng()));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Cập nhật trạng thái xe")
    public ResponseEntity<VehicleResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(vehicleService.updateStatus(id, status));
    }
}
