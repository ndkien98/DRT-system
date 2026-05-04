package com.dac.drt.repository;

import com.dac.drt.domain.entity.ServiceArea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ServiceAreaRepository extends JpaRepository<ServiceArea, Long> {

    List<ServiceArea> findByActiveTrue();

    /**
     * Kiểm tra toạ độ có nằm trong vùng dịch vụ hay không.
     */
    @Query(value = "SELECT * FROM service_areas sa WHERE sa.active = true AND ST_Contains(sa.boundary, ST_SetSRID(ST_MakePoint(:lng, :lat), 4326))", nativeQuery = true)
    List<ServiceArea> findAreasContainingPoint(@Param("lng") double lng, @Param("lat") double lat);
}
