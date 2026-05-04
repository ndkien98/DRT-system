package com.dac.drt.controller;

import com.dac.drt.dto.response.ServiceAreaResponse;
import com.dac.drt.dto.response.VirtualStopResponse;
import com.dac.drt.service.VirtualStopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/areas")
@RequiredArgsConstructor
@Tag(name = "Service Areas", description = "Vùng dịch vụ & điểm dừng ảo")
public class ServiceAreaController {

    private final VirtualStopService virtualStopService;

    @GetMapping
    @Operation(summary = "Danh sách vùng dịch vụ")
    public ResponseEntity<List<ServiceAreaResponse>> getAllAreas() {
        return ResponseEntity.ok(virtualStopService.getAllAreas());
    }

    @GetMapping("/{areaId}/stops")
    @Operation(summary = "Điểm dừng ảo trong vùng")
    public ResponseEntity<List<VirtualStopResponse>> getStopsByArea(@PathVariable Long areaId) {
        return ResponseEntity.ok(virtualStopService.getStopsByArea(areaId));
    }

    @GetMapping("/stops")
    @Operation(summary = "Tất cả điểm dừng ảo")
    public ResponseEntity<List<VirtualStopResponse>> getAllStops() {
        return ResponseEntity.ok(virtualStopService.getAllStops());
    }
}
