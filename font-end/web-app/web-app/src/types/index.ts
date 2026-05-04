// ===== Domain Types =====

export interface Coordinate {
  lat: number;
  lng: number;
}

export interface ServiceArea {
  id: number;
  name: string;
  active: boolean;
}

export interface VirtualStop {
  id: number;
  name: string;
  lat: number;
  lng: number;
  areaId: number;
}

export interface Vehicle {
  id: number;
  plateNumber: string;
  capacity: number;
  currentPassengers: number;
  status: 'IDLE' | 'EN_ROUTE' | 'FULL' | 'OFFLINE';
  lat: number | null;
  lng: number | null;
  areaId: number | null;
  areaName: string | null;
}

export interface Booking {
  id: number;
  passengerId: number;
  passengerName: string;
  pickupLat: number;
  pickupLng: number;
  dropoffLat: number;
  dropoffLng: number;
  pickupStopName: string | null;
  dropoffStopName: string | null;
  status: BookingStatus;
  requestedAt: string;
  etaPickup: string | null;
  etaDropoff: string | null;
  vehicleId: number | null;
  vehiclePlate: string | null;
  estimatedDistanceKm: number | null;
  estimatedTimeMinutes: number | null;
}

export type BookingStatus =
  | 'PENDING'
  | 'CONFIRMED'
  | 'PICKED_UP'
  | 'COMPLETED'
  | 'CANCELLED'
  | 'REJECTED';

export interface DashboardStats {
  totalBookings: number;
  pendingBookings: number;
  activeBookings: number;
  completedBookings: number;
  totalVehicles: number;
  idleVehicles: number;
  enRouteVehicles: number;
  avgCapacityUtilization: number;
}

// ===== API Request Types =====

export interface BookingRequest {
  passengerId: number;
  pickupLat: number;
  pickupLng: number;
  dropoffLat: number;
  dropoffLng: number;
}

export interface VehicleLocationUpdate {
  vehicleId: number;
  lat: number;
  lng: number;
}
