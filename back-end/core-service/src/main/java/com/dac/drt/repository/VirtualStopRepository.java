package com.dac.drt.repository;

import com.dac.drt.domain.entity.VirtualStop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VirtualStopRepository extends JpaRepository<VirtualStop, Long> {

    List<VirtualStop> findByAreaId(Long areaId);

    /**
     * Tìm virtual stop gần nhất với toạ độ cho trước, trong bán kính maxDistanceMeters.
     */
    @Query(value = """
        SELECT * FROM virtual_stops vs
        WHERE ST_DWithin(
            vs.location::geography,
            ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography,
            :maxDistance
        )
        ORDER BY ST_Distance(
            vs.location::geography,
            ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography
        )
        LIMIT 1
        """, nativeQuery = true)
    Optional<VirtualStop> findNearestStop(
            @Param("lng") double lng,
            @Param("lat") double lat,
            @Param("maxDistance") double maxDistance
    );
}
