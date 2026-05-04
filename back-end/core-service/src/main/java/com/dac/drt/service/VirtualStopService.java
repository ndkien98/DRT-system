package com.dac.drt.service;

import com.dac.drt.domain.entity.VirtualStop;
import com.dac.drt.dto.response.ServiceAreaResponse;
import com.dac.drt.dto.response.VirtualStopResponse;
import com.dac.drt.repository.ServiceAreaRepository;
import com.dac.drt.repository.VirtualStopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VirtualStopService {

    private final VirtualStopRepository virtualStopRepository;
    private final ServiceAreaRepository serviceAreaRepository;

    public List<ServiceAreaResponse> getAllAreas() {
        return serviceAreaRepository.findByActiveTrue().stream()
                .map(a -> ServiceAreaResponse.builder()
                        .id(a.getId())
                        .name(a.getName())
                        .active(a.getActive())
                        .build())
                .toList();
    }

    public List<VirtualStopResponse> getStopsByArea(Long areaId) {
        return virtualStopRepository.findByAreaId(areaId).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<VirtualStopResponse> getAllStops() {
        return virtualStopRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private VirtualStopResponse toResponse(VirtualStop vs) {
        return VirtualStopResponse.builder()
                .id(vs.getId())
                .name(vs.getName())
                .lat(vs.getLocation().getY())
                .lng(vs.getLocation().getX())
                .areaId(vs.getArea().getId())
                .build();
    }
}
