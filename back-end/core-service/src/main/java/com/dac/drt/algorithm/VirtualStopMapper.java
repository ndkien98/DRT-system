package com.dac.drt.algorithm;

import com.dac.drt.config.DrtAlgorithmProperties;
import com.dac.drt.domain.entity.VirtualStop;
import com.dac.drt.repository.VirtualStopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Ánh xạ toạ độ GPS thực tế → Virtual Stop gần nhất.
 * Nếu không tìm thấy stop nào trong bán kính cho phép, trả về empty.
 */
@Component
@RequiredArgsConstructor
public class VirtualStopMapper {

    private final VirtualStopRepository virtualStopRepository;
    private final DrtAlgorithmProperties properties;

    /**
     * Tìm virtual stop gần nhất với toạ độ cho trước.
     *
     * @param lat Vĩ độ
     * @param lng Kinh độ
     * @return Virtual stop gần nhất trong bán kính maxWalkingDistance, hoặc empty
     */
    public Optional<VirtualStop> findNearestStop(double lat, double lng) {
        return virtualStopRepository.findNearestStop(
                lng, lat,
                properties.getMaxWalkingDistanceMeters()
        );
    }

    /**
     * Tìm virtual stop gần nhất với bán kính tuỳ chỉnh.
     */
    public Optional<VirtualStop> findNearestStop(double lat, double lng, double maxDistanceMeters) {
        return virtualStopRepository.findNearestStop(lng, lat, maxDistanceMeters);
    }
}
