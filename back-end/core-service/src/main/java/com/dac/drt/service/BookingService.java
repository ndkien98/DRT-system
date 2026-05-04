package com.dac.drt.service;

import com.dac.drt.algorithm.HaversineCalculator;
import com.dac.drt.algorithm.NearestInsertionSolver;
import com.dac.drt.algorithm.NearestInsertionSolver.InsertionResult;
import com.dac.drt.algorithm.NearestInsertionSolver.RouteStop;
import com.dac.drt.algorithm.VehicleSelector;
import com.dac.drt.algorithm.VirtualStopMapper;
import com.dac.drt.domain.entity.*;
import com.dac.drt.domain.enums.BookingStatus;
import com.dac.drt.domain.enums.VehicleStatus;
import com.dac.drt.dto.request.BookingRequest;
import com.dac.drt.dto.response.BookingResponse;
import com.dac.drt.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Service chính xử lý luồng đặt chuyến:
 * 1. Map toạ độ → virtual stop
 * 2. Tìm vùng dịch vụ
 * 3. Chọn xe phù hợp
 * 4. Chạy thuật toán chèn tối ưu
 * 5. Tính ETA
 * 6. Lưu booking
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final PassengerRepository passengerRepository;
    private final ServiceAreaRepository serviceAreaRepository;
    private final VirtualStopMapper virtualStopMapper;
    private final VehicleSelector vehicleSelector;
    private final NearestInsertionSolver insertionSolver;
    private final EtaService etaService;
    private final HaversineCalculator haversine;

    private final GeometryFactory gf = new GeometryFactory(new PrecisionModel(), 4326);

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        log.info("Creating booking for passenger {} : ({},{}) -> ({},{})",
                request.getPassengerId(),
                request.getPickupLat(), request.getPickupLng(),
                request.getDropoffLat(), request.getDropoffLng());

        // 1. Validate passenger
        Passenger passenger = passengerRepository.findById(request.getPassengerId())
                .orElseThrow(() -> new RuntimeException("Passenger not found: " + request.getPassengerId()));

        // 2. Map virtual stops
        VirtualStop pickupStop = virtualStopMapper
                .findNearestStop(request.getPickupLat(), request.getPickupLng())
                .orElseThrow(() -> new RuntimeException(
                        "No virtual stop found near pickup location. Please choose a location within a service area."));

        VirtualStop dropoffStop = virtualStopMapper
                .findNearestStop(request.getDropoffLat(), request.getDropoffLng())
                .orElseThrow(() -> new RuntimeException(
                        "No virtual stop found near dropoff location. Please choose a location within a service area."));

        // 3. Find service area
        Long areaId = pickupStop.getArea().getId();

        // 4. Select vehicle
        double pickupLat = pickupStop.getLocation().getY();
        double pickupLng = pickupStop.getLocation().getX();

        Vehicle vehicle = vehicleSelector.selectBestVehicle(areaId, pickupLat, pickupLng)
                .orElseThrow(() -> new RuntimeException("No available vehicle in service area. Please try again later."));

        // 5. Run insertion algorithm
        List<RouteStop> currentRoute = buildCurrentRoute(vehicle.getId());

        RouteStop pickupRouteStop = new RouteStop(
                pickupStop.getId(), pickupLat, pickupLng,
                "PICKUP", 0, 1
        );
        RouteStop dropoffRouteStop = new RouteStop(
                dropoffStop.getId(),
                dropoffStop.getLocation().getY(),
                dropoffStop.getLocation().getX(),
                "DROPOFF", 0, -1
        );

        InsertionResult result = insertionSolver.findBestInsertion(
                currentRoute, pickupRouteStop, dropoffRouteStop,
                vehicle.getCapacity(), vehicle.getCurrentPassengers()
        );

        if (!result.isFeasible()) {
            throw new RuntimeException("Cannot insert booking into any route. Vehicle is too full or detour exceeds limits.");
        }

        // 6. Calculate ETA
        double vLat = vehicle.getCurrentLocation() != null ? vehicle.getCurrentLocation().getY() : pickupLat;
        double vLng = vehicle.getCurrentLocation() != null ? vehicle.getCurrentLocation().getX() : pickupLng;

        var etaPickup = etaService.calculateEta(vLat, vLng, pickupLat, pickupLng);
        var etaDropoff = etaService.calculateEtaFrom(
                etaPickup,
                pickupLat, pickupLng,
                dropoffStop.getLocation().getY(), dropoffStop.getLocation().getX()
        );

        // 7. Create booking
        Booking booking = Booking.builder()
                .passenger(passenger)
                .pickupCoord(gf.createPoint(new Coordinate(request.getPickupLng(), request.getPickupLat())))
                .dropoffCoord(gf.createPoint(new Coordinate(request.getDropoffLng(), request.getDropoffLat())))
                .pickupStop(pickupStop)
                .dropoffStop(dropoffStop)
                .status(BookingStatus.PENDING)
                .etaPickup(etaPickup)
                .etaDropoff(etaDropoff)
                .vehicle(vehicle)
                .build();

        booking = bookingRepository.save(booking);

        // 8. Update vehicle status
        if (vehicle.getStatus() == VehicleStatus.IDLE) {
            vehicle.setStatus(VehicleStatus.EN_ROUTE);
        }
        vehicle.setCurrentPassengers(vehicle.getCurrentPassengers() + 1);

        double distanceKm = haversine.distanceInKm(
                pickupLat, pickupLng,
                dropoffStop.getLocation().getY(), dropoffStop.getLocation().getX()
        );

        log.info("Booking {} created: vehicle={}, ETA pickup={}, ETA dropoff={}",
                booking.getId(), vehicle.getPlateNumber(), etaPickup, etaDropoff);

        return toResponse(booking, distanceKm);
    }

    public BookingResponse getBooking(Long id) {
        Booking b = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + id));
        return toResponse(b, null);
    }

    public List<BookingResponse> getBookingsByStatus(String status) {
        BookingStatus bs = BookingStatus.valueOf(status.toUpperCase());
        return bookingRepository.findByStatus(bs).stream()
                .map(b -> toResponse(b, null))
                .toList();
    }

    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(b -> toResponse(b, null))
                .toList();
    }

    @Transactional
    public BookingResponse confirmBooking(Long id) {
        Booking b = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + id));
        b.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(b);
        return toResponse(b, null);
    }

    @Transactional
    public BookingResponse cancelBooking(Long id) {
        Booking b = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + id));
        b.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(b);

        // Giảm số khách trên xe
        if (b.getVehicle() != null) {
            Vehicle v = b.getVehicle();
            v.setCurrentPassengers(Math.max(0, v.getCurrentPassengers() - 1));
        }
        return toResponse(b, null);
    }

    /**
     * Build route hiện tại của xe từ các booking đang active.
     */
    private List<RouteStop> buildCurrentRoute(Long vehicleId) {
        List<Booking> activeBookings = bookingRepository.findByVehicleIdAndStatusIn(
                vehicleId, List.of(BookingStatus.CONFIRMED, BookingStatus.PENDING)
        );

        List<RouteStop> route = new ArrayList<>();
        for (Booking b : activeBookings) {
            if (b.getPickupStop() != null && b.getStatus() != BookingStatus.PICKED_UP) {
                route.add(new RouteStop(
                        b.getPickupStop().getId(),
                        b.getPickupStop().getLocation().getY(),
                        b.getPickupStop().getLocation().getX(),
                        "PICKUP", b.getId(), 1
                ));
            }
            if (b.getDropoffStop() != null) {
                route.add(new RouteStop(
                        b.getDropoffStop().getId(),
                        b.getDropoffStop().getLocation().getY(),
                        b.getDropoffStop().getLocation().getX(),
                        "DROPOFF", b.getId(), -1
                ));
            }
        }
        return route;
    }

    private BookingResponse toResponse(Booking b, Double distanceKm) {
        return BookingResponse.builder()
                .id(b.getId())
                .passengerId(b.getPassenger().getId())
                .passengerName(b.getPassenger().getName())
                .pickupLat(b.getPickupCoord().getY())
                .pickupLng(b.getPickupCoord().getX())
                .dropoffLat(b.getDropoffCoord().getY())
                .dropoffLng(b.getDropoffCoord().getX())
                .pickupStopName(b.getPickupStop() != null ? b.getPickupStop().getName() : null)
                .dropoffStopName(b.getDropoffStop() != null ? b.getDropoffStop().getName() : null)
                .status(b.getStatus().name())
                .requestedAt(b.getRequestedAt())
                .etaPickup(b.getEtaPickup())
                .etaDropoff(b.getEtaDropoff())
                .vehicleId(b.getVehicle() != null ? b.getVehicle().getId() : null)
                .vehiclePlate(b.getVehicle() != null ? b.getVehicle().getPlateNumber() : null)
                .estimatedDistanceKm(distanceKm)
                .build();
    }
}
