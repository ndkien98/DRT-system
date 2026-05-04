package com.dac.drt.algorithm;

import com.dac.drt.domain.entity.Vehicle;
import com.dac.drt.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Chọn xe phù hợp nhất cho một booking mới.
 * Tiêu chí: còn capacity, gần pickup nhất, ưu tiên IDLE > EN_ROUTE.
 */
@Component
@RequiredArgsConstructor
public class VehicleSelector {

    private final VehicleRepository vehicleRepository;

    /**
     * Tìm xe tốt nhất cho booking trong vùng dịch vụ.
     *
     * @param areaId ID vùng dịch vụ
     * @param pickupLat Vĩ độ điểm đón
     * @param pickupLng Kinh độ điểm đón
     * @return Xe tốt nhất (gần nhất, còn chỗ), hoặc empty nếu không có xe khả dụng
     */
    public Optional<Vehicle> selectBestVehicle(Long areaId, double pickupLat, double pickupLng) {
        List<Vehicle> candidates = vehicleRepository.findAvailableVehiclesNearPoint(
                areaId, pickupLng, pickupLat
        );

        if (candidates.isEmpty()) {
            return Optional.empty();
        }

        // Vehicle đầu tiên đã được sort theo khoảng cách gần nhất bởi query
        return Optional.of(candidates.get(0));
    }
}
