export const API_BASE_URL = '/api';
export const WS_URL = '/ws';

// Hanoi map center
export const MAP_CENTER = { lat: 21.018, lng: 105.798 } as const;
export const MAP_ZOOM = 14;

// Booking status colors
export const STATUS_COLORS: Record<string, string> = {
  PENDING: '#f59e0b',
  CONFIRMED: '#3b82f6',
  PICKED_UP: '#8b5cf6',
  COMPLETED: '#10b981',
  CANCELLED: '#ef4444',
  REJECTED: '#6b7280',
};

// Vehicle status colors
export const VEHICLE_STATUS_COLORS: Record<string, string> = {
  IDLE: '#10b981',
  EN_ROUTE: '#3b82f6',
  FULL: '#f59e0b',
  OFFLINE: '#6b7280',
};
