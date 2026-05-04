package com.dac.drt.repository;

import com.dac.drt.domain.entity.Vehicle;
import com.dac.drt.domain.enums.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByStatus(VehicleStatus status);

    List<Vehicle> findByAreaId(Long areaId);

    /**
     * Tìm xe khả dụng (IDLE hoặc EN_ROUTE còn chỗ) trong vùng,
     * sắp xếp theo khoảng cách tới điểm đón.
     */
    @Query(value = """
        SELECT * FROM vehicles v
        WHERE v.area_id = :areaId
          AND v.status IN ('IDLE', 'EN_ROUTE')
          AND v.current_passengers < v.capacity
        ORDER BY ST_Distance(
            v.current_location::geography,
            ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography
        )
        """, nativeQuery = true)
    List<Vehicle> findAvailableVehiclesNearPoint(
            @Param("areaId") Long areaId,
            @Param("lng") double lng,
            @Param("lat") double lat
    );
}
