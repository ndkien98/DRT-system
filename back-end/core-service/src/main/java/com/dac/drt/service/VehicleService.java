package com.dac.drt.service;

import com.dac.drt.domain.entity.Vehicle;
import com.dac.drt.domain.enums.VehicleStatus;
import com.dac.drt.dto.response.VehicleResponse;
import com.dac.drt.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    public List<VehicleResponse> getAllVehicles() {
        return vehicleRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public VehicleResponse getVehicle(Long id) {
        Vehicle v = vehicleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehicle not found: " + id));
        return toResponse(v);
    }

    @Transactional
    public VehicleResponse updateLocation(Long vehicleId, double lat, double lng) {
        Vehicle v = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found: " + vehicleId));
        v.setCurrentLocation(geometryFactory.createPoint(new Coordinate(lng, lat)));
        vehicleRepository.save(v);
        return toResponse(v);
    }

    @Transactional
    public VehicleResponse updateStatus(Long vehicleId, String status) {
        Vehicle v = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found: " + vehicleId));
        v.setStatus(VehicleStatus.valueOf(status));
        vehicleRepository.save(v);
        return toResponse(v);
    }

    private VehicleResponse toResponse(Vehicle v) {
        return VehicleResponse.builder()
                .id(v.getId())
                .plateNumber(v.getPlateNumber())
                .capacity(v.getCapacity())
                .currentPassengers(v.getCurrentPassengers())
                .status(v.getStatus().name())
                .lat(v.getCurrentLocation() != null ? v.getCurrentLocation().getY() : null)
                .lng(v.getCurrentLocation() != null ? v.getCurrentLocation().getX() : null)
                .areaId(v.getArea() != null ? v.getArea().getId() : null)
                .areaName(v.getArea() != null ? v.getArea().getName() : null)
                .build();
    }
}
