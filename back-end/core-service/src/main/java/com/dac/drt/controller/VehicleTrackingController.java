package com.dac.drt.controller;

import com.dac.drt.dto.request.VehicleLocationUpdate;
import com.dac.drt.dto.response.VehicleResponse;
import com.dac.drt.service.VehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

/**
 * WebSocket handler cho realtime vehicle tracking.
 * Tài xế gửi vị trí → server broadcast tới tất cả subscribers.
 */
@Controller
@RequiredArgsConstructor
public class VehicleTrackingController {

    private final VehicleService vehicleService;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Tài xế gửi cập nhật vị trí tới /app/vehicle/location
     * Server broadcast tới /topic/vehicles
     */
    @MessageMapping("/vehicle/location")
    public void updateVehicleLocation(VehicleLocationUpdate update) {
        VehicleResponse response = vehicleService.updateLocation(
                update.getVehicleId(), update.getLat(), update.getLng()
        );
        messagingTemplate.convertAndSend("/topic/vehicles", response);
    }
}
