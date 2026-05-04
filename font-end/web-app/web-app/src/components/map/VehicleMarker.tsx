import { Marker, Popup } from 'react-leaflet';
import L from 'leaflet';
import type { Vehicle } from '../../types';
import { VEHICLE_STATUS_COLORS } from '../../utils/constants';

interface VehicleMarkerProps {
  vehicle: Vehicle;
}

function createVehicleIcon(status: string) {
  const color = VEHICLE_STATUS_COLORS[status] || '#6b7280';
  return L.divIcon({
    className: 'vehicle-marker',
    html: `
      <div style="
        width: 36px; height: 36px;
        background: ${color};
        border: 3px solid white;
        border-radius: 50%;
        display: flex; align-items: center; justify-content: center;
        font-size: 16px;
        box-shadow: 0 2px 8px rgba(0,0,0,0.3);
        transition: transform 0.3s;
      ">🚐</div>
    `,
    iconSize: [36, 36],
    iconAnchor: [18, 18],
    popupAnchor: [0, -20],
  });
}

export default function VehicleMarker({ vehicle }: VehicleMarkerProps) {
  if (!vehicle.lat || !vehicle.lng) return null;

  return (
    <Marker
      position={[vehicle.lat, vehicle.lng]}
      icon={createVehicleIcon(vehicle.status)}
    >
      <Popup>
        <div style={{ minWidth: 160 }}>
          <strong>{vehicle.plateNumber}</strong>
          <div style={{ fontSize: 12, marginTop: 4, color: '#94a3b8' }}>
            Trạng thái: <span style={{ color: VEHICLE_STATUS_COLORS[vehicle.status] }}>{vehicle.status}</span>
          </div>
          <div style={{ fontSize: 12, color: '#94a3b8' }}>
            Khách: {vehicle.currentPassengers}/{vehicle.capacity}
          </div>
        </div>
      </Popup>
    </Marker>
  );
}
