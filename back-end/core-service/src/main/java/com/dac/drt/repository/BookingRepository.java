package com.dac.drt.repository;

import com.dac.drt.domain.entity.Booking;
import com.dac.drt.domain.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByStatus(BookingStatus status);

    List<Booking> findByVehicleId(Long vehicleId);

    List<Booking> findByVehicleIdAndStatusIn(Long vehicleId, List<BookingStatus> statuses);

    List<Booking> findByPassengerId(Long passengerId);

    long countByStatus(BookingStatus status);
}
